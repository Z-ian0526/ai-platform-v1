<template>
  <div class="mining-page preview-page">
    <!-- 顶部导航 -->
    <div class="preview-topbar">
      <el-button icon="el-icon-arrow-left" size="small" @click="goBack">返回列表</el-button>
      <div class="preview-title">
        <h2>数据集预览 - {{ dataset.datasetName || '' }}</h2>
        <span class="version-selector">
          当前版本:
          <el-select v-model="versionId" size="small" @change="switchVersion" style="width:140px">
            <el-option v-for="v in versions" :key="v.id" :label="v.versionNo" :value="v.id" />
          </el-select>
        </span>
      </div>
      <el-button type="primary" size="small" icon="el-icon-download" @click="downloadVersion">
        下载完整数据集
      </el-button>
    </div>

    <div class="preview-layout" v-loading="loading">
      <!-- 左侧：文件树 -->
      <aside class="file-tree-panel">
        <div class="panel-header">
          <h4>📁 文件结构</h4>
          <span class="file-count">{{ fileCount }} 个文件</span>
        </div>
        <el-tree
          :data="treeData"
          :props="treeProps"
          node-key="id"
          :expand-on-click-node="false"
          highlight-current
          @node-click="handleNodeClick"
          default-expand-all
        >
          <span class="tree-node" slot-scope="scope">
            <i :class="scope.data.entryType === 'DIR' ? 'el-icon-folder' : 'el-icon-document'"></i>
            <span>{{ scope.data.label }}</span>
            <span v-if="scope.data.entryType === 'FILE'" class="node-size">
              {{ formatFileSize(scope.data.fileSize) }}
            </span>
          </span>
        </el-tree>
      </aside>

      <!-- 右侧：主内容区 -->
      <main class="preview-main">
        <!-- 统计区 -->
        <section class="stats-section">
          <h4>📊 文件类型分布</h4>
          <div class="stats-grid">
            <div v-for="(count, ext) in extensionStats" :key="ext" class="stat-item">
              <div class="stat-ext">{{ ext }}</div>
              <div class="stat-bar-bg">
                <div class="stat-bar" :style="{ width: barPercent(count) + '%' }"></div>
              </div>
              <div class="stat-count">{{ count }}</div>
            </div>
          </div>
        </section>

        <!-- 样本预览区 -->
        <section class="samples-section" v-if="samples.images && samples.images.length">
          <h4>🖼 图片样本（随机抽取 {{ samples.images.length }} 张）</h4>
          <div class="image-grid">
            <div v-for="img in samples.images" :key="img.fileTreeId" class="image-card"
                 @click="previewImage(img)">
              <img v-if="imagePreviewUrlMap[img.fileTreeId]"
                   :src="imagePreviewUrlMap[img.fileTreeId]"
                   class="sample-thumb" />
              <div v-else class="sample-thumb sample-thumb-placeholder">
                {{ imagePreviewLoadingMap[img.fileTreeId] ? '加载中' : '预览失败' }}
              </div>
              <div class="image-name">{{ img.name }}</div>
            </div>
          </div>
        </section>

        <section class="samples-section" v-if="samples.texts && samples.texts.length">
          <h4>📄 文本样本</h4>
          <div v-for="txt in samples.texts" :key="txt.name" class="text-sample-card">
            <div class="text-sample-name">{{ txt.name }}</div>
            <pre class="text-sample-content">{{ txt.preview }}</pre>
          </div>
        </section>

        <!-- 单文件预览弹窗 -->
        <section class="single-file-section" v-if="singlePreview">
          <h4>📎 文件预览: {{ singlePreview.entryName }}</h4>
          <div class="single-preview-body">
            <template v-if="singlePreview.previewType === 'IMAGE'">
              <img v-if="getSinglePreviewImageUrl(singlePreview.fileTreeId)"
                   :src="getSinglePreviewImageUrl(singlePreview.fileTreeId)"
                   class="single-preview-image" />
              <div v-else class="single-preview-image-placeholder">图片加载中</div>
            </template>
            <el-table v-else-if="singlePreview.previewType === 'TABLE'"
                      :data="singleTableRows" border size="mini" max-height="400">
              <el-table-column v-for="col in singleTableCols" :key="col.prop"
                               :label="col.label" :prop="col.prop" min-width="100" />
            </el-table>
            <pre v-else-if="singlePreview.previewType === 'TEXT'"
                 class="single-preview-text">{{ singlePreview.text }}</pre>
            <el-empty v-else description="该格式暂不支持在线预览，可下载文件查看" />
          </div>
          <el-button size="small" type="primary" icon="el-icon-download"
                     @click="downloadSingleFile(singleFileTreeId)">
            下载此文件
          </el-button>
        </section>
      </main>
    </div>
  </div>
</template>

<script>
import {
  getDataset,
  listDatasetVersions,
  previewDatasetV2,
  getVersionFileTree,
  previewVersionFile,
  getVersionFileBlob,
  getVersionDownloadUrl,
  getVersionFileDownloadUrl
} from '@/api/mining/dataset'

export default {
  name: 'MiningDatasetPreview',
  data() {
    return {
      datasetId: null,
      versionId: null,
      dataset: {},
      versions: [],
      loading: false,
      fileTree: [],
      treeData: [],
      fileCount: 0,
      extensionStats: {},
      samples: {},
      imagePreviewUrlMap: {},
      imagePreviewLoadingMap: {},
      singlePreview: null,
      singleFileTreeId: null,
      treeProps: {
        children: 'children',
        label: 'label'
      }
    }
  },
  computed: {
    singleTableCols() {
      const rows = this.singlePreview && this.singlePreview.rows
      if (!rows || !rows.length) return []
      return rows[0].map((val, i) => ({
        label: '列' + (i + 1),
        prop: 'c' + i
      }))
    },
    singleTableRows() {
      const rows = this.singlePreview && this.singlePreview.rows
      if (!rows) return []
      return rows.slice(1).map((row, ri) => {
        const item = {}
        row.forEach((val, ci) => { item['c' + ci] = val })
        return item
      })
    }
  },
  created() {
    this.datasetId = this.$route.params.id
    this.versionId = this.$route.query.versionId ? Number(this.$route.query.versionId) : null
    this.loadData()
  },
  beforeDestroy() {
    this.clearImagePreviewUrls()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        // 加载数据集信息
        const dsRes = await getDataset(this.datasetId)
        this.dataset = dsRes.data || {}

        // 加载版本列表
        const verRes = await listDatasetVersions(this.datasetId)
        this.versions = verRes.data || []
        if (!this.versionId && this.versions.length) {
          this.versionId = this.versions[0].id
        }

        // 加载预览数据
        if (this.versionId) {
          await this.loadPreview()
        }
      } finally {
        this.loading = false
      }
    },
    async loadPreview() {
      try {
        const res = await previewDatasetV2(this.datasetId, this.versionId)
        const data = res.data || {}
        this.fileTree = data.fileTree || []
        this.fileCount = data.fileCount || 0
        this.extensionStats = data.extensionStats || {}
        this.samples = data.samples || {}
        this.treeData = this.buildTreeData(this.fileTree)
        await this.loadImagePreviews()
      } catch (e) {
        console.error('加载预览失败', e)
      }
    },
    buildTreeData(flatList) {
      if (!flatList || !flatList.length) return []
      const map = {}
      const roots = []
      // 第一遍：建索引
      flatList.forEach(node => {
        map[node.id] = {
          id: node.id,
          label: node.entryName,
          entryType: node.entryType,
          fileExt: node.fileExt,
          fileSize: node.fileSize,
          entryPath: node.entryPath,
          objectKey: node.objectKey,
          children: []
        }
      })
      // 第二遍：挂树
      flatList.forEach(node => {
        const item = map[node.id]
        if (node.parentId && map[node.parentId]) {
          map[node.parentId].children.push(item)
        } else {
          roots.push(item)
        }
      })
      return roots
    },
    switchVersion(versionId) {
      this.singlePreview = null
      this.singleFileTreeId = null
      this.versionId = versionId
      this.clearImagePreviewUrls()
      this.loadPreview()
    },
    handleNodeClick(data) {
      if (!data || data.entryType !== 'FILE') {
        this.singlePreview = null
        return
      }
      this.singleFileTreeId = data.id
      previewVersionFile(this.datasetId, this.versionId, data.id).then(res => {
        this.singlePreview = res.data || {}
        if (this.singlePreview.previewType === 'IMAGE') {
          this.ensureImagePreviewUrl(data.id)
        }
      }).catch(() => {
        this.$message.warning('文件预览失败')
      })
    },
    async loadImagePreviews() {
      const images = (this.samples && this.samples.images) || []
      await Promise.all(images.map(img => this.ensureImagePreviewUrl(img.fileTreeId)))
    },
    async ensureImagePreviewUrl(fileTreeId) {
      if (!fileTreeId || this.imagePreviewUrlMap[fileTreeId] || this.imagePreviewLoadingMap[fileTreeId]) {
        return
      }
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
    getSinglePreviewImageUrl(fileTreeId) {
      if (!this.imagePreviewUrlMap[fileTreeId]) {
        this.ensureImagePreviewUrl(fileTreeId)
      }
      return this.imagePreviewUrlMap[fileTreeId] || ''
    },
    previewImage(img) {
      this.singleFileTreeId = img.fileTreeId
      previewVersionFile(this.datasetId, this.versionId, img.fileTreeId).then(res => {
        this.singlePreview = res.data || {}
        if (this.singlePreview.previewType === 'IMAGE') {
          this.ensureImagePreviewUrl(img.fileTreeId)
        }
      }).catch(() => {
        this.$message.warning('图片预览失败')
      })
    },
    downloadVersion() {
      window.open(getVersionDownloadUrl(this.datasetId, this.versionId), '_blank')
    },
    downloadSingleFile(fileTreeId) {
      const id = fileTreeId || this.singleFileTreeId
      if (!id) return
      window.open(getVersionFileDownloadUrl(this.datasetId, this.versionId, id), '_blank')
    },
    goBack() {
      this.$router.go(-1)
    },
    barPercent(count) {
      const max = Math.max(1, ...Object.values(this.extensionStats))
      return Math.round((count / max) * 100)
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
.preview-page { padding: 16px 20px; }
.preview-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 14px 20px;
  background: #fff;
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  box-shadow: 0 10px 24px rgba(35,43,74,.06);
}
.preview-title { flex:1; display: flex; align-items: center; gap: 14px; }
.preview-title h2 { margin:0; font-size:18px; color:#1f2a44; }
.version-selector { font-size:13px; color:#667085; }

.preview-layout {
  display: flex;
  gap: 16px;
  margin-top: 16px;
  min-height: calc(100vh - 200px);
}

/* 文件树 */
.file-tree-panel {
  flex: 0 0 clamp(260px, 18vw, 340px);
  min-width: 0;
  background: #fff;
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  box-shadow: 0 10px 24px rgba(35,43,74,.06);
  overflow: auto;
}
.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid #e7eaf3;
}
.panel-header h4 { margin:0; font-size:14px; color:#1f2a44; }
.file-count { font-size:12px; color:#667085; }
.tree-node { font-size:13px; display:flex; align-items:center; gap:6px; }
.tree-node i { color:#909399; }
.node-size { margin-left:auto; font-size:11px; color:#bbb; }

/* 主内容区 */
.preview-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.stats-section,
.samples-section,
.single-file-section {
  background: #fff;
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  box-shadow: 0 10px 24px rgba(35,43,74,.06);
  padding: 16px;
}
.stats-section h4,
.samples-section h4,
.single-file-section h4 {
  margin: 0 0 12px;
  font-size: 14px;
  color: #1f2a44;
}

.stats-grid { display:flex; flex-direction:column; gap:8px; }
.stat-item { display:flex; align-items:center; gap:8px; }
.stat-ext {
  width: 50px;
  font-size: 12px;
  font-weight: 600;
  color: #6554e8;
  text-transform: uppercase;
}
.stat-bar-bg {
  flex: 1;
  height: 8px;
  background: #eef0f6;
  border-radius: 4px;
  overflow: hidden;
}
.stat-bar {
  height: 100%;
  background: linear-gradient(90deg, #6554e8, #9089f0);
  border-radius: 4px;
  transition: width .3s;
}
.stat-count {
  width: 40px;
  font-size: 12px;
  color: #667085;
  text-align: right;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 12px;
}
.image-card {
  cursor: pointer;
  border: 1px solid #eef0f6;
  border-radius: 6px;
  overflow: hidden;
  transition: border-color .2s;
}
.image-card:hover { border-color: #6554e8; }
.sample-thumb {
  width: 100%;
  aspect-ratio: 4 / 3;
  object-fit: cover;
  display: block;
}
.sample-thumb-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f6f8fa;
  color: #909399;
  font-size: 12px;
}
.image-name {
  padding: 4px 6px;
  font-size: 11px;
  color: #667085;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.text-sample-card {
  margin-bottom: 12px;
  border: 1px solid #eef0f6;
  border-radius: 6px;
  overflow: hidden;
}
.text-sample-name {
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 600;
  color: #6554e8;
  background: #f8f7ff;
}
.text-sample-content {
  margin: 0;
  padding: 12px;
  font-size: 12px;
  color: #303133;
  background: #fafbfc;
  max-height: 200px;
  overflow: auto;
  white-space: pre-wrap;
}

.single-preview-body { margin-bottom: 12px; }
.single-preview-image { display:block; max-width:100%; max-height:500px; object-fit:contain; }
.single-preview-image-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  background: #f6f8fa;
  color: #909399;
  font-size: 13px;
}
.single-preview-text {
  max-height: 400px;
  padding: 12px;
  background: #f6f8fa;
  font-size: 12px;
  overflow: auto;
  white-space: pre-wrap;
}

@media (max-width: 760px) {
  .preview-layout { flex-direction: column; }
  .file-tree-panel { width: 100%; max-height: 200px; }
}
</style>
