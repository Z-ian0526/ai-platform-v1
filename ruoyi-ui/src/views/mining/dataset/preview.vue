<template>
  <div class="mining-page preview-page">
    <div class="preview-topbar">
      <div class="preview-title">
        <el-button icon="el-icon-arrow-left" size="small" @click="goDatasetList">数据集管理</el-button>
        <h2>数据集预览</h2>
        <div class="preview-selectors">
          <label class="preview-selector">
            <span>数据集</span>
            <el-select
              v-model="datasetId"
              size="small"
              filterable
              placeholder="请选择数据集"
              @change="switchDataset"
            >
              <el-option
                v-for="item in datasetOptions"
                :key="item.id"
                :label="item.datasetName"
                :value="item.id"
              />
            </el-select>
          </label>
          <label class="preview-selector">
            <span>版本</span>
            <el-select
              v-model="versionId"
              size="small"
              placeholder="请选择版本"
              @change="switchVersion"
            >
              <el-option
                v-for="v in filteredVersions"
                :key="v.id"
                :label="versionOptionLabel(v)"
                :value="v.id"
              />
            </el-select>
          </label>
          <label class="preview-selector purpose-selector">
            <span>用途</span>
            <el-radio-group v-model="subsetFilter" size="small" @change="switchSubsetFilter">
              <el-radio-button label="ALL">全部</el-radio-button>
              <el-radio-button label="TRAIN">训练集</el-radio-button>
              <el-radio-button label="TEST">测试集</el-radio-button>
            </el-radio-group>
          </label>
        </div>
      </div>
      <div class="preview-topbar-actions">
        <el-button size="small" icon="el-icon-refresh" :loading="rebuilding" :disabled="!versionId" @click="rebuildPreview">
          重建预览
        </el-button>
        <el-button type="primary" size="small" icon="el-icon-download" :disabled="!versionId" @click="downloadVersion">
        下载完整数据集
        </el-button>
      </div>
    </div>

    <div class="preview-layout" :class="{ 'is-tree-collapsed': fileTreeCollapsed }" v-loading="loading">
      <aside class="file-tree-panel">
        <button
          v-if="fileTreeCollapsed"
          type="button"
          class="tree-collapsed-trigger"
          title="展开文件结构"
          @click="fileTreeCollapsed = false"
        >
          <i class="el-icon-folder-opened"></i>
          <span>文件结构</span>
        </button>

        <template v-else>
          <div class="panel-header">
            <h4><i class="el-icon-folder-opened"></i> 文件结构</h4>
            <div class="panel-actions">
              <span class="file-count">{{ fileCount }} 个文件</span>
              <el-tag v-if="fileTreeLimited" size="mini" type="warning">
                仅展示前 {{ returnedFileTreeNodes }} 个节点
              </el-tag>
              <el-button
                type="text"
                size="mini"
                icon="el-icon-arrow-left"
                title="收起文件结构"
                @click="fileTreeCollapsed = true"
              />
            </div>
          </div>
          <el-tree
            :data="treeData"
            :props="treeProps"
            node-key="id"
            :expand-on-click-node="false"
            highlight-current
            lazy
            :load="loadTreeNode"
            @node-click="handleNodeClick"
          >
            <span
              class="tree-node"
              :class="{ 'is-unavailable': scope.data.entryType === 'FILE' && scope.data.available === false }"
              slot-scope="scope"
            >
              <i :class="scope.data.entryType === 'DIR' ? 'el-icon-folder' : 'el-icon-document'"></i>
              <span class="tree-label">{{ scope.data.label }}</span>
              <i
                v-if="scope.data.entryType === 'FILE' && scope.data.available === false"
                class="el-icon-warning-outline missing-file-icon"
                title="文件已丢失，可重建预览"
              ></i>
              <span v-if="scope.data.entryType === 'FILE'" class="node-size">
                {{ formatFileSize(scope.data.fileSize) }}
              </span>
            </span>
          </el-tree>
        </template>
      </aside>

      <main class="preview-main">
        <section class="overview-section">
          <div class="section-head compact">
            <div>
              <h3>概览与样本</h3>
              <p>查看文件类型占比，并从少量样本快速进入预览。</p>
            </div>
          </div>

          <div class="overview-grid">
            <div class="distribution-panel">
              <div ref="typePieChart" class="type-pie-chart"></div>
              <div class="type-legend">
                <div v-for="item in extensionChartData" :key="item.name" class="legend-row">
                  <span class="legend-dot" :style="{ background: item.color }"></span>
                  <span class="legend-name">{{ item.name }}</span>
                  <span class="legend-value">{{ item.value }}</span>
                </div>
              </div>
            </div>

            <div class="sample-panel">
              <el-empty v-if="!sampleItems.length" description="暂无可展示样本" :image-size="72" />
              <div v-for="group in groupedSamples" :key="group.type" class="sample-group">
                <div class="sample-group-title">
                  <span>{{ sampleTypeName(group.type) }}</span>
                  <em>{{ group.items.length }} 个样本</em>
                </div>
                <div class="sample-list">
                  <div
                    v-for="sample in group.items"
                    :key="sample.fileTreeId"
                    class="sample-card"
                    :class="{ 'is-unavailable': sample.available === false }"
                    @click="previewSample(sample)"
                  >
                    <div class="sample-icon">
                      <i :class="sampleIcon(sample.type)"></i>
                    </div>
                    <div class="sample-content">
                      <div class="sample-name">{{ sample.name }}</div>
                      <div class="sample-meta">
                        {{ sample.ext || '-' }} · {{ formatFileSize(sample.fileSize) }}
                      </div>
                      <div v-if="sample.type === 'TEXT' && sample.preview" class="sample-text">
                        {{ compactText(sample.preview) }}
                      </div>
                      <div v-else-if="sample.type === 'TABLE'" class="sample-table-mini">
                        {{ sampleTableSummary(sample) }}
                      </div>
                      <div v-else class="sample-path">{{ sample.path }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section class="single-file-section">
          <div class="section-head">
            <div>
              <h3>当前文件预览</h3>
              <p>{{ singlePreview ? singlePreview.entryPath || singlePreview.entryName : '从左侧文件结构中选择文件查看内容。' }}</p>
            </div>
            <el-button
              v-if="singlePreview"
              size="small"
              type="primary"
              plain
              icon="el-icon-download"
              @click="downloadSingleFile(singleFileTreeId)"
            >
              下载此文件
            </el-button>
          </div>

          <el-empty
            v-if="!singlePreview"
            description="请选择一个文件"
            :image-size="96"
          />
          <div v-else class="single-preview-body">
            <template v-if="singlePreview.previewType === 'IMAGE'">
              <img
                v-if="singlePreviewUrl"
                :src="singlePreviewUrl"
                class="single-preview-image"
              />
              <div v-else class="single-preview-placeholder">图片加载中</div>
            </template>

            <el-table
              v-else-if="singlePreview.previewType === 'TABLE'"
              :data="singleTableRows"
              border
              size="mini"
              height="100%"
            >
              <el-table-column
                v-for="col in singleTableCols"
                :key="col.prop"
                :label="col.label"
                :prop="col.prop"
                min-width="120"
                show-overflow-tooltip
              />
            </el-table>

            <pre v-else-if="singlePreview.previewType === 'TEXT'" class="single-preview-text">{{ singlePreview.text }}</pre>

            <pre
              v-else-if="singlePreview.previewType === 'WORD' && singlePreview.text"
              class="single-preview-text word-preview"
            >{{ singlePreview.text }}</pre>

            <div v-else-if="singlePreview.previewType === 'WORD'" class="single-preview-placeholder">
              {{ singlePreview.message || '该 Word 文件暂不支持在线预览，可下载文件查看。' }}
            </div>

            <template v-else-if="singlePreview.previewType === 'AUDIO'">
              <audio
                v-if="singlePreviewUrl"
                ref="singlePreviewAudio"
                :src="singlePreviewUrl"
                class="single-preview-audio"
                controls
                preload="metadata"
                @loadedmetadata="handleAudioLoadedMetadata"
                @timeupdate="handleAudioTimeUpdate"
                @ended="handleAudioEnded"
                @error="handleAudioError"
              >
                Your browser does not support audio playback.
              </audio>
              <div v-else class="single-preview-placeholder">
                {{ audioPreviewLoadingMap[singlePreview.fileTreeId] ? '音频加载中' : '音频加载失败' }}
              </div>
              <div v-if="audioPreviewError" class="single-preview-audio-meta error">
                {{ audioPreviewError }}
              </div>
              <div v-else-if="audioDuration > 0" class="single-preview-audio-meta">
                {{ formatAudioTime(audioCurrentTime) }} / {{ formatAudioTime(audioDuration) }}
              </div>
            </template>

            <template v-else-if="singlePreview.previewType === 'VIDEO'">
              <video
                v-if="singlePreviewUrl"
                :src="singlePreviewUrl"
                class="single-preview-video"
                controls
                preload="metadata"
              >
                Your browser does not support video playback.
              </video>
              <div v-else class="single-preview-placeholder">
                {{ videoPreviewLoadingMap[singlePreview.fileTreeId] ? '视频加载中' : '视频加载失败' }}
              </div>
              <div v-if="videoPreviewError" class="single-preview-audio-meta error">
                {{ videoPreviewError }}
              </div>
            </template>

            <el-empty v-else description="该格式暂不支持在线预览，可下载文件查看" />
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
require('echarts/theme/macarons')
import {
  getDataset,
  listDataset,
  listDatasetVersions,
  previewDatasetV2,
  previewVersionFile,
  getVersionFileTree,
  rebuildDatasetPreview,
  getVersionFileContentUrl,
  getVersionFileBlob,
  getVersionDownloadUrl,
  getVersionFileDownloadUrl
} from '@/api/mining/dataset'

const TYPE_COLORS = ['#2563eb', '#0f766e', '#d97706', '#7c3aed', '#dc2626', '#64748b', '#0891b2']

export default {
  name: 'MiningDatasetPreview',
  data() {
    return {
      datasetId: null,
      versionId: null,
      dataset: {},
      datasetOptions: [],
      versions: [],
      subsetFilter: 'ALL',
      loading: false,
      rebuilding: false,
      fileTree: [],
      treeData: [],
      fileNodeMap: null,
      fileCount: 0,
      fileTreeLimited: false,
      returnedFileTreeNodes: 0,
      extensionStats: {},
      samples: {},
      typePieChart: null,
      fileTreeCollapsed: false,
      imagePreviewUrlMap: {},
      imagePreviewLoadingMap: {},
      audioPreviewUrlMap: {},
      audioPreviewLoadingMap: {},
      videoPreviewUrlMap: {},
      videoPreviewLoadingMap: {},
      audioDuration: 0,
      audioCurrentTime: 0,
      audioPreviewError: '',
      videoPreviewError: '',
      singlePreview: null,
      singleFileTreeId: null,
      singlePreviewUrl: '',
      singlePreviewLoading: false,
      audioLastTimeUpdateAt: 0,
      treeProps: {
        children: 'children',
        label: 'label',
        isLeaf: 'leaf'
      }
    }
  },
  computed: {
    extensionChartData() {
      return Object.keys(this.extensionStats || {}).map((ext, index) => ({
        name: ext.toUpperCase(),
        value: this.extensionStats[ext],
        color: TYPE_COLORS[index % TYPE_COLORS.length]
      }))
    },
    sampleItems() {
      const items = this.samples && this.samples.items
      if (items && items.length) return items
      const legacyItems = []
      ;((this.samples && this.samples.images) || []).forEach(item => legacyItems.push({ ...item, type: 'IMAGE' }))
      ;((this.samples && this.samples.texts) || []).forEach(item => legacyItems.push({ ...item, type: 'TEXT' }))
      return legacyItems
    },
    groupedSamples() {
      const order = ['IMAGE', 'VIDEO', 'AUDIO', 'TABLE', 'TEXT', 'WORD', 'FILE']
      const groups = {}
      this.sampleItems.forEach(item => {
        const type = item.type || 'FILE'
        if (!groups[type]) groups[type] = []
        groups[type].push(item)
      })
      return order.filter(type => groups[type] && groups[type].length)
        .map(type => ({ type, items: groups[type] }))
    },
    filteredVersions() {
      if (this.subsetFilter === 'ALL') return this.versions
      return this.versions.filter(item => (item.subsetType || 'TRAIN') === this.subsetFilter)
    },
    singleTableCols() {
      const rows = this.singlePreview && this.singlePreview.rows
      if (!rows || !rows.length) return []
      return rows[0].map((val, i) => ({
        label: String(val || ('列' + (i + 1))),
        prop: 'c' + i
      }))
    },
    singleTableRows() {
      const rows = this.singlePreview && this.singlePreview.rows
      if (!rows) return []
      return rows.slice(1).map(row => {
        const item = {}
        row.forEach((val, ci) => { item['c' + ci] = val })
        return item
      })
    }
  },
  watch: {
    extensionStats: {
      deep: true,
      handler() {
        this.$nextTick(this.renderTypePieChart)
      }
    },
    fileTreeCollapsed() {
      this.$nextTick(this.resizeTypePieChart)
    }
  },
  created() {
    this._fileNodeMap = new Map()
    this.datasetId = Number(this.$route.params.id)
    this.versionId = this.$route.query.versionId ? Number(this.$route.query.versionId) : null
    this.subsetFilter = this.$route.query.subsetType || 'ALL'
    this.loadData()
  },
  mounted() {
    this.initTypePieChart()
    window.addEventListener('resize', this.resizeTypePieChart)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeTypePieChart)
    if (this.typePieChart) {
      this.typePieChart.dispose()
      this.typePieChart = null
    }
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        if (!this.datasetOptions.length) await this.loadDatasetOptions()

        const dsRes = await getDataset(this.datasetId)
        this.dataset = dsRes.data || {}

        const verRes = await listDatasetVersions(this.datasetId, false, this.versionSubsetParam())
        this.versions = this.normalizeVersions(verRes.data || [])
        if (!this.versionId && this.filteredVersions.length) {
          this.versionId = this.filteredVersions[0].id
        }
        if (this.versionId && !this.filteredVersions.some(item => Number(item.id) === Number(this.versionId))) {
          this.versionId = this.filteredVersions.length ? this.filteredVersions[0].id : null
        }

        if (this.versionId) {
          await this.loadPreview()
        }
      } finally {
        this.loading = false
      }
    },
    async loadDatasetOptions() {
      const res = await listDataset({})
      const rows = res.rows || res.data || []
      this.datasetOptions = rows
        .filter(item => item.status !== 'PURGED')
        .map(item => ({
          ...item,
          id: Number(item.id)
        }))
    },
    async loadPreview() {
      try {
        const res = await previewDatasetV2(this.datasetId, this.versionId)
        const data = res.data || {}
        this.fileTree = data.fileTree || []
        this.fileCount = data.fileCount || 0
        this.fileTreeLimited = !!data.fileTreeLimited
        this.returnedFileTreeNodes = data.returnedFileTreeNodes || this.fileTree.length
        this.extensionStats = data.extensionStats || {}
        this.samples = data.samples || {}
        this.treeData = this.buildTreeData(this.fileTree)
        this.$nextTick(this.renderTypePieChart)
      } catch (e) {
        console.error('加载预览失败', e)
      }
    },
    resetPreviewState() {
      this.singlePreview = null
      this.singleFileTreeId = null
      this.singlePreviewUrl = ''
      this.singlePreviewLoading = false
      this.fileTree = []
      this.treeData = []
      if (this._fileNodeMap) this._fileNodeMap.clear()
      this.fileCount = 0
      this.fileTreeLimited = false
      this.returnedFileTreeNodes = 0
      this.extensionStats = {}
      this.samples = {}
      this.resetAudioPreviewState()
      this.videoPreviewError = ''
    },
    buildTreeData(flatList) {
      if (!flatList || !flatList.length) return []
      return flatList.map(node => this.toTreeNode(node))
    },
    toTreeNode(node) {
      const item = {
          id: node.id,
          label: node.entryName,
          entryType: node.entryType,
          fileExt: node.fileExt,
          fileSize: node.fileSize,
          entryPath: node.entryPath,
          objectKey: node.objectKey,
          available: node.available,
          leaf: node.entryType !== 'DIR',
          children: []
      }
      if (this._fileNodeMap) this._fileNodeMap.set(item.id, item)
      return item
    },
    loadTreeNode(node, resolve) {
      if (node.level === 0) {
        resolve(this.treeData)
        return
      }
      const data = node.data || {}
      if (!data.id || data.entryType !== 'DIR') {
        resolve([])
        return
      }
      getVersionFileTree(this.datasetId, this.versionId, {
        parentId: data.id,
        pageNum: 1,
        pageSize: 200
      }).then(res => {
        const payload = res.data || {}
        resolve((payload.rows || []).map(item => this.toTreeNode(item)))
      }).catch(() => {
        this.$message.warning('加载目录失败')
        resolve([])
      })
    },
    switchVersion(versionId) {
      this.versionId = versionId
      this.resetPreviewState()
      this.loadPreview()
    },
    async switchSubsetFilter() {
      const verRes = await listDatasetVersions(this.datasetId, false, this.versionSubsetParam())
      this.versions = this.normalizeVersions(verRes.data || [])
      this.versionId = this.filteredVersions.length ? this.filteredVersions[0].id : null
      this.resetPreviewState()
      if (this.versionId) {
        this.loadPreview()
      }
    },
    versionSubsetParam() {
      return this.subsetFilter === 'ALL' ? undefined : this.subsetFilter
    },
    async switchDataset(datasetId) {
      if (Number(this.$route.params.id) === Number(datasetId)) return
      this.datasetId = Number(datasetId)
      this.versionId = null
      this.subsetFilter = 'ALL'
      this.versions = []
      this.resetPreviewState()
      await this.$router.replace({
        path: '/mining/dataset/' + this.datasetId + '/preview'
      })
      this.loadData()
    },
    handleNodeClick(data) {
      if (!data || data.entryType !== 'FILE') return
      if (data.available === false) {
        this.$message.warning('文件已丢失，可尝试重建预览')
        return
      }
      this.openFilePreview(data.id)
    },
    previewSample(sample) {
      if (!sample || !sample.fileTreeId) return
      if (sample.available === false) {
        this.$message.warning('文件已丢失，可尝试重建预览')
        return
      }
      this.openFilePreview(sample.fileTreeId)
    },
    openFilePreview(fileTreeId) {
      this.singleFileTreeId = fileTreeId
      this.singlePreview = null
      this.singlePreviewUrl = ''
      this.singlePreviewLoading = true
      this.resetAudioPreviewState()
      this.videoPreviewError = ''
      previewVersionFile(this.datasetId, this.versionId, fileTreeId).then(res => {
        if (this.singleFileTreeId !== fileTreeId) return
        this.singlePreview = res.data || {}
        if (this.singlePreview.previewType === 'IMAGE') {
          return this.loadSinglePreviewUrl(fileTreeId)
        } else if (this.singlePreview.previewType === 'AUDIO') {
          this.$set(this.audioPreviewLoadingMap, fileTreeId, true)
          return this.loadSinglePreviewUrl(fileTreeId)
        } else if (this.singlePreview.previewType === 'VIDEO') {
          this.$set(this.videoPreviewLoadingMap, fileTreeId, true)
          return this.loadSinglePreviewUrl(fileTreeId)
        }
        this.singlePreviewLoading = false
      }).catch(() => {
        this.singlePreviewLoading = false
        this.$message.warning('文件预览失败')
      })
    },
    loadSinglePreviewUrl(fileTreeId) {
      return getVersionFileContentUrl(this.datasetId, this.versionId, fileTreeId).then(res => {
        if (this.singleFileTreeId !== fileTreeId) return
        const data = res.data || {}
        this.singlePreviewUrl = this.normalizePreviewUrl(data.url)
      }).catch(() => {
        if (this.singleFileTreeId !== fileTreeId) return
        this.singlePreviewUrl = ''
        if (this.singlePreview && this.singlePreview.previewType === 'AUDIO') {
          this.audioPreviewError = 'audio load failed'
        } else if (this.singlePreview && this.singlePreview.previewType === 'VIDEO') {
          this.videoPreviewError = 'video load failed'
        }
      }).finally(() => {
        if (this.singleFileTreeId === fileTreeId) this.singlePreviewLoading = false
        this.$delete(this.audioPreviewLoadingMap, fileTreeId)
        this.$delete(this.videoPreviewLoadingMap, fileTreeId)
      })
    },
    normalizePreviewUrl(url) {
      if (!url) return ''
      if (/^https?:\/\//i.test(url)) return url
      const base = process.env.VUE_APP_BASE_API || ''
      return base + url
    },
    initTypePieChart() {
      if (!this.$refs.typePieChart) return
      this.typePieChart = echarts.init(this.$refs.typePieChart, 'macarons')
      this.renderTypePieChart()
    },
    renderTypePieChart() {
      if (!this.$refs.typePieChart) return
      if (!this.typePieChart) this.initTypePieChart()
      if (!this.typePieChart) return
      const data = this.extensionChartData
      this.typePieChart.setOption({
        color: data.map(item => item.color),
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        series: [{
          type: 'pie',
          radius: ['48%', '72%'],
          center: ['50%', '50%'],
          avoidLabelOverlap: true,
          label: {
            formatter: '{b}\n{d}%',
            color: '#334155',
            fontSize: 11
          },
          labelLine: {
            length: 8,
            length2: 6
          },
          data
        }]
      })
    },
    resizeTypePieChart() {
      if (this.typePieChart) this.typePieChart.resize()
    },
    async ensureImagePreviewUrl(fileTreeId) {
      if (!fileTreeId || this.imagePreviewUrlMap[fileTreeId] || this.imagePreviewLoadingMap[fileTreeId]) return
      this.$set(this.imagePreviewLoadingMap, fileTreeId, true)
      try {
        const blob = await getVersionFileBlob(this.datasetId, this.versionId, fileTreeId)
        this.$set(this.imagePreviewUrlMap, fileTreeId, URL.createObjectURL(blob))
      } catch (e) {
        console.error('加载图片预览失败', e)
        this.$set(this.imagePreviewUrlMap, fileTreeId, '')
      } finally {
        this.$delete(this.imagePreviewLoadingMap, fileTreeId)
      }
    },
    clearImagePreviewUrls() {
      Object.keys(this.imagePreviewUrlMap).forEach(key => {
        const url = this.imagePreviewUrlMap[key]
        if (url) URL.revokeObjectURL(url)
      })
      this.imagePreviewUrlMap = {}
      this.imagePreviewLoadingMap = {}
    },
    async ensureAudioPreviewUrl(fileTreeId) {
      if (!fileTreeId || this.audioPreviewUrlMap[fileTreeId] || this.audioPreviewLoadingMap[fileTreeId]) return
      this.$set(this.audioPreviewLoadingMap, fileTreeId, true)
      try {
        const blob = await getVersionFileBlob(this.datasetId, this.versionId, fileTreeId)
        const audioBlob = this.ensureAudioBlobType(blob, this.singlePreview && this.singlePreview.fileExt)
        this.$set(this.audioPreviewUrlMap, fileTreeId, URL.createObjectURL(audioBlob))
      } catch (e) {
        console.error('加载音频预览失败', e)
        this.audioPreviewError = '音频加载失败'
        this.$set(this.audioPreviewUrlMap, fileTreeId, '')
      } finally {
        this.$delete(this.audioPreviewLoadingMap, fileTreeId)
      }
    },
    clearAudioPreviewUrls() {
      Object.keys(this.audioPreviewUrlMap).forEach(key => {
        const url = this.audioPreviewUrlMap[key]
        if (url) URL.revokeObjectURL(url)
      })
      this.audioPreviewUrlMap = {}
      this.audioPreviewLoadingMap = {}
    },
    async ensureVideoPreviewUrl(fileTreeId) {
      if (!fileTreeId || this.videoPreviewUrlMap[fileTreeId] || this.videoPreviewLoadingMap[fileTreeId]) return
      this.$set(this.videoPreviewLoadingMap, fileTreeId, true)
      try {
        const blob = await getVersionFileBlob(this.datasetId, this.versionId, fileTreeId)
        const videoBlob = this.ensureVideoBlobType(blob, this.singlePreview && this.singlePreview.fileExt)
        this.$set(this.videoPreviewUrlMap, fileTreeId, URL.createObjectURL(videoBlob))
      } catch (e) {
        console.error('加载视频预览失败', e)
        this.videoPreviewError = '视频加载失败'
        this.$set(this.videoPreviewUrlMap, fileTreeId, '')
      } finally {
        this.$delete(this.videoPreviewLoadingMap, fileTreeId)
      }
    },
    clearVideoPreviewUrls() {
      Object.keys(this.videoPreviewUrlMap).forEach(key => {
        const url = this.videoPreviewUrlMap[key]
        if (url) URL.revokeObjectURL(url)
      })
      this.videoPreviewUrlMap = {}
      this.videoPreviewLoadingMap = {}
    },
    resetAudioPreviewState() {
      this.audioDuration = 0
      this.audioCurrentTime = 0
      this.audioLastTimeUpdateAt = 0
      this.audioPreviewError = ''
    },
    ensureAudioBlobType(blob, ext) {
      if (blob && blob.type && blob.type.toLowerCase().startsWith('audio/')) return blob
      const mime = this.guessAudioMimeType(ext)
      return mime ? new Blob([blob], { type: mime }) : blob
    },
    ensureVideoBlobType(blob, ext) {
      if (blob && blob.type && blob.type.toLowerCase().startsWith('video/')) return blob
      const mime = this.guessVideoMimeType(ext)
      return mime ? new Blob([blob], { type: mime }) : blob
    },
    guessAudioMimeType(ext) {
      switch ((ext || '').toLowerCase()) {
        case 'wav': return 'audio/wav'
        case 'mp3': return 'audio/mpeg'
        case 'flac': return 'audio/flac'
        case 'ogg':
        case 'opus': return 'audio/ogg'
        case 'm4a': return 'audio/mp4'
        case 'aac': return 'audio/aac'
        case 'webm': return 'audio/webm'
        default: return ''
      }
    },
    guessVideoMimeType(ext) {
      switch ((ext || '').toLowerCase()) {
        case 'mp4':
        case 'm4v': return 'video/mp4'
        case 'webm': return 'video/webm'
        case 'mov': return 'video/quicktime'
        default: return ''
      }
    },
    handleAudioLoadedMetadata(event) {
      const audio = event && event.target
      this.audioDuration = audio && Number.isFinite(audio.duration) ? audio.duration : 0
      this.audioCurrentTime = audio && Number.isFinite(audio.currentTime) ? audio.currentTime : 0
      this.audioPreviewError = this.audioDuration > 0 ? '' : '未能读取音频时长'
    },
    handleAudioTimeUpdate(event) {
      const now = Date.now()
      if (now - this.audioLastTimeUpdateAt < 500) return
      this.audioLastTimeUpdateAt = now
      const audio = event && event.target
      this.audioCurrentTime = audio && Number.isFinite(audio.currentTime) ? audio.currentTime : 0
    },
    handleAudioEnded() {
      this.audioCurrentTime = this.audioDuration || this.audioCurrentTime
    },
    handleAudioError() {
      this.audioPreviewError = '音频解码或加载失败'
    },
    formatAudioTime(seconds) {
      const value = Number(seconds) || 0
      if (value > 0 && value < 10) return value.toFixed(2) + 's'
      const total = Math.floor(value)
      const minutes = Math.floor(total / 60)
      const rest = String(total % 60).padStart(2, '0')
      return minutes + ':' + rest
    },
    getSinglePreviewImageUrl(fileTreeId) {
      if (!this.imagePreviewUrlMap[fileTreeId]) this.ensureImagePreviewUrl(fileTreeId)
      return this.imagePreviewUrlMap[fileTreeId] || ''
    },
    getSinglePreviewAudioUrl(fileTreeId) {
      if (!this.audioPreviewUrlMap[fileTreeId]) this.ensureAudioPreviewUrl(fileTreeId)
      return this.audioPreviewUrlMap[fileTreeId] || ''
    },
    getSinglePreviewVideoUrl(fileTreeId) {
      if (!this.videoPreviewUrlMap[fileTreeId]) this.ensureVideoPreviewUrl(fileTreeId)
      return this.videoPreviewUrlMap[fileTreeId] || ''
    },
    rebuildPreview() {
      if (!this.datasetId || !this.versionId || this.rebuilding) return
      this.rebuilding = true
      rebuildDatasetPreview(this.datasetId, this.versionId).then(() => {
        this.$message.success('预览已重建')
        this.resetPreviewState()
        return this.loadPreview()
      }).catch(() => {
        this.$message.error('重建预览失败，请确认原始压缩包仍存在')
      }).finally(() => {
        this.rebuilding = false
      })
    },
    downloadVersion() {
      const filename = (this.dataset.name || this.dataset.datasetName || 'dataset') + '.zip'
      this.downloadByBlob(
        getVersionDownloadUrl(this.datasetId, this.versionId),
        filename
      )
    },
    downloadSingleFile(fileTreeId) {
      const id = fileTreeId || this.singleFileTreeId
      if (!id) return
      // 从文件树中查找文件名
      const node = this.findFileTreeNode(this.fileTree, id)
      const filename = node
        ? (node.entryName || 'download')
        : ((this.singlePreview && this.singlePreview.entryName) || 'download')
      this.downloadByBlob(
        getVersionFileDownloadUrl(this.datasetId, this.versionId, id),
        filename
      )
    },

    // 通用 Blob 下载（带 JWT 认证）
    downloadByBlob(url, filename) {
      const loading = this.$loading({
        lock: true, text: '正在下载，请稍候', spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.7)'
      })
      import('@/utils/request').then(({ default: request }) => {
        request({ url, method: 'get', responseType: 'blob' }).then(data => {
          const blob = new Blob([data])
          const link = document.createElement('a')
          link.href = window.URL.createObjectURL(blob)
          link.download = filename
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
          window.URL.revokeObjectURL(link.href)
        }).catch(() => {
          this.$message.error('下载失败，请重试')
        }).finally(() => loading.close())
      })
    },

    // 在文件树查找节点
    findFileTreeNode(nodes, fileTreeId) {
      if (this._fileNodeMap && this._fileNodeMap.has(fileTreeId)) return this._fileNodeMap.get(fileTreeId)
      if (!nodes) return null
      for (const node of nodes) {
        if (node.id === fileTreeId) return node
        if (node.children) {
          const found = this.findFileTreeNode(node.children, fileTreeId)
          if (found) return found
        }
      }
      return null
    },
    goDatasetList() {
      this.$router.push('/mining/dataset')
    },
    normalizeVersions(list) {
      return list.map(item => ({
        ...item,
        subsetType: item.subsetType || 'TRAIN'
      }))
    },
    versionOptionLabel(version) {
      const subsetName = version.subsetType === 'TEST' ? '测试集' : '训练集'
      return version.versionNo + ' · ' + subsetName
    },
    sampleTypeName(type) {
      const map = {
        IMAGE: '图片',
        VIDEO: '视频',
        AUDIO: '音频',
        TABLE: '表格',
        TEXT: '文本',
        WORD: 'Word',
        FILE: '其他'
      }
      return map[type] || '其他'
    },
    sampleIcon(type) {
      const map = {
        IMAGE: 'el-icon-picture-outline',
        VIDEO: 'el-icon-video-camera',
        AUDIO: 'el-icon-headset',
        TABLE: 'el-icon-s-grid',
        TEXT: 'el-icon-document',
        WORD: 'el-icon-document-copy',
        FILE: 'el-icon-files'
      }
      return map[type] || 'el-icon-files'
    },
    sampleTableSummary(sample) {
      const rows = sample.rows || []
      if (!rows.length) return sample.preview || '可点击查看表格内容'
      const colCount = rows[0] ? rows[0].length : 0
      return rows.length + ' 行 · ' + colCount + ' 列'
    },
    compactText(value) {
      return String(value || '').replace(/\s+/g, ' ').trim().slice(0, 96)
    },
    formatFileSize(size) {
      if (size == null) return '-'
      if (size < 1024) return size + ' B'
      if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
      return (size / 1024 / 1024).toFixed(1) + ' MB'
    }
  }
}
</script>

<style scoped>
.preview-page {
  padding: 16px 20px;
  background: #f6f8fb;
}
.preview-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 18px;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  box-shadow: 0 10px 24px rgba(31, 41, 55, .06);
}
.preview-title {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}
.preview-title h2 {
  margin: 0;
  font-size: 18px;
  color: #1f2937;
  white-space: nowrap;
}
.preview-topbar-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 0 0 auto;
}
.preview-selectors {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.preview-selector {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #667085;
  white-space: nowrap;
}
.preview-selector ::v-deep .el-select {
  width: 190px;
}
.purpose-selector ::v-deep .el-radio-button__inner {
  min-width: 64px;
  border-color: #dbe3ef;
  color: #0f766e;
}
.purpose-selector ::v-deep .el-radio-button__orig-radio:checked + .el-radio-button__inner {
  border-color: #0f766e;
  background: #0f766e;
  box-shadow: -1px 0 0 0 #0f766e;
  color: #fff;
}
.preview-selector ::v-deep .el-input__inner {
  height: 36px;
  line-height: 36px;
  border-color: #dbe3ef;
  border-radius: 6px;
  color: #1f2937;
  font-weight: 600;
}
.preview-layout {
  display: grid;
  grid-template-columns: 300px minmax(300px, .58fr) minmax(520px, 1fr);
  gap: 14px;
  margin-top: 14px;
  height: calc(100vh - 176px);
  min-height: 560px;
  overflow: hidden;
}
.preview-layout.is-tree-collapsed {
  grid-template-columns: 52px minmax(320px, .58fr) minmax(560px, 1fr);
}
.file-tree-panel,
.overview-section,
.single-file-section {
  min-width: 0;
  min-height: 0;
  background: rgba(255, 255, 255, .9);
  border: 1px solid rgba(226, 232, 240, .95);
  border-radius: 8px;
  box-shadow: 0 12px 30px rgba(31, 41, 55, .07);
  backdrop-filter: blur(10px);
}
.file-tree-panel {
  position: relative;
  overflow: hidden;
}
.file-tree-panel ::v-deep .el-tree {
  height: calc(100% - 52px);
  padding: 8px 10px 14px;
  overflow: auto;
  background: transparent;
}
.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  height: 52px;
  padding: 0 12px 0 14px;
  border-bottom: 1px solid #e5e7eb;
}
.panel-header h4 {
  margin: 0;
  font-size: 14px;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 6px;
}
.panel-actions {
  display: flex;
  align-items: center;
  gap: 6px;
}
.file-count {
  font-size: 12px;
  color: #667085;
}
.tree-collapsed-trigger {
  width: 100%;
  height: 100%;
  border: 0;
  background: rgba(255, 255, 255, .78);
  color: #2563eb;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
}
.tree-collapsed-trigger span {
  writing-mode: vertical-rl;
  letter-spacing: 2px;
  font-size: 13px;
  font-weight: 600;
}
.tree-node {
  width: 100%;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
}
.tree-node i {
  color: #64748b;
}
.tree-node.is-unavailable {
  color: #9ca3af;
  cursor: not-allowed;
}
.tree-node.is-unavailable i {
  color: #f59e0b;
}
.missing-file-icon {
  flex: 0 0 auto;
}
.tree-label {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.node-size {
  margin-left: auto;
  flex: 0 0 auto;
  font-size: 11px;
  color: #94a3b8;
}
.preview-main {
  grid-column: 2 / 4;
  min-width: 0;
  min-height: 0;
  display: grid;
  grid-template-columns: minmax(300px, .58fr) minmax(520px, 1fr);
  gap: 14px;
}
.overview-section,
.single-file-section {
  display: flex;
  flex-direction: column;
  padding: 16px;
  overflow: hidden;
}
.section-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}
.section-head.compact {
  margin-bottom: 10px;
}
.section-head h3 {
  margin: 0;
  font-size: 16px;
  color: #1f2937;
}
.section-head p {
  margin: 6px 0 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.45;
}
.overview-grid {
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
  overflow: auto;
  padding-right: 2px;
}
.distribution-panel {
  display: grid;
  grid-template-columns: minmax(140px, 1fr) minmax(110px, 140px);
  align-items: center;
  gap: 10px;
  min-height: 190px;
  padding: 10px;
  border: 1px solid #edf0f6;
  border-radius: 8px;
  background: #fbfcff;
}
.type-pie-chart {
  width: 100%;
  height: 170px;
}
.type-legend {
  display: flex;
  flex-direction: column;
  gap: 7px;
  min-width: 0;
}
.legend-row {
  display: grid;
  grid-template-columns: 10px 1fr auto;
  align-items: center;
  gap: 8px;
  min-width: 0;
  font-size: 12px;
  color: #475569;
}
.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
.legend-name {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.legend-value {
  color: #0f172a;
  font-weight: 600;
}
.sample-panel {
  min-width: 0;
}
.sample-group + .sample-group {
  margin-top: 12px;
}
.sample-group-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 7px;
  color: #1f2937;
  font-size: 13px;
  font-weight: 600;
}
.sample-group-title em {
  color: #94a3b8;
  font-size: 12px;
  font-style: normal;
  font-weight: 400;
}
.sample-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
}
.sample-card {
  display: flex;
  gap: 9px;
  min-width: 0;
  padding: 9px;
  border: 1px solid #edf0f6;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: border-color .2s, box-shadow .2s, transform .2s;
}
.sample-card:hover {
  border-color: #2563eb;
  box-shadow: 0 8px 18px rgba(37, 99, 235, .12);
  transform: translateY(-1px);
}
.sample-card.is-unavailable {
  color: #9ca3af;
  background: #f8fafc;
  cursor: not-allowed;
}
.sample-card.is-unavailable:hover {
  border-color: #f59e0b;
  box-shadow: none;
  transform: none;
}
.sample-icon {
  flex: 0 0 32px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: #2563eb;
  background: #eff6ff;
}
.sample-content {
  min-width: 0;
  flex: 1;
}
.sample-name {
  color: #1f2937;
  font-size: 13px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.sample-meta,
.sample-path,
.sample-table-mini,
.sample-text {
  margin-top: 4px;
  color: #667085;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.single-file-section {
  min-height: 0;
}
.single-preview-body {
  flex: 1;
  min-height: 0;
  overflow: auto;
}
.single-preview-image {
  display: block;
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  margin: 0 auto;
}
.single-preview-video {
  display: block;
  width: 100%;
  height: 100%;
  max-height: 100%;
  background: #111827;
  border-radius: 8px;
}
.single-preview-audio {
  width: 100%;
  max-width: 680px;
  display: block;
}
.single-preview-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 260px;
  height: 100%;
  border-radius: 8px;
  background: #f8fafc;
  color: #667085;
  font-size: 13px;
  text-align: center;
  padding: 20px;
}
.single-preview-audio-meta {
  margin-top: 8px;
  font-size: 12px;
  color: #667085;
}
.single-preview-audio-meta.error {
  color: #f56c6c;
}
.single-preview-text {
  min-height: 100%;
  margin: 0;
  padding: 14px;
  background: #f8fafc;
  border: 1px solid #edf0f6;
  border-radius: 8px;
  color: #334155;
  font-size: 12px;
  line-height: 1.6;
  overflow: auto;
  white-space: pre-wrap;
}
.word-preview {
  font-size: 13px;
  line-height: 1.8;
  background: #fff;
}
@media (max-width: 1280px) {
  .preview-layout {
    grid-template-columns: 280px minmax(280px, .52fr) minmax(460px, 1fr);
  }
  .preview-layout.is-tree-collapsed {
    grid-template-columns: 52px minmax(280px, .52fr) minmax(460px, 1fr);
  }
}
@media (max-width: 1100px) {
  .preview-layout,
  .preview-layout.is-tree-collapsed {
    height: auto;
    min-height: 0;
    overflow: visible;
    grid-template-columns: 1fr;
  }
  .file-tree-panel {
    max-height: 260px;
  }
  .preview-main {
    grid-column: auto;
    grid-template-columns: 1fr;
  }
  .overview-section,
  .single-file-section {
    min-height: 360px;
  }
}
@media (max-width: 760px) {
  .preview-page {
    padding: 12px;
  }
  .preview-topbar,
  .preview-title,
  .preview-selectors,
  .preview-topbar-actions,
  .preview-selector,
  .section-head {
    align-items: flex-start;
    flex-direction: column;
  }
  .preview-selector,
  .preview-topbar-actions,
  .preview-selector ::v-deep .el-select {
    width: 100%;
  }
  .distribution-panel {
    grid-template-columns: 1fr;
  }
}
</style>
