<template>
  <div class="mining-page">
    <section class="page-head">
      <div class="page-head-main">
        <div>
          <div class="eyebrow">资源库</div>
          <h2>高质量数据集管理</h2>
          <p>统一维护所属场景、数据类型、版本文件、解析状态和预览信息。</p>
        </div>
        <el-button
          type="primary"
          icon="el-icon-upload"
          v-hasPermi="['mining:dataset:upload']"
          @click="openUploadDialog"
        >
          上传数据集
        </el-button>
      </div>

      <div class="page-tools">
        <el-radio-group v-model="archiveView" size="small" @change="handleArchiveViewChange">
          <el-radio-button label="active">未归档数据集</el-radio-button>
          <el-radio-button label="archived">已归档数据集</el-radio-button>
        </el-radio-group>

        <el-form :inline="true" size="small" class="query-form compact-query-form" @submit.native.prevent>
          <el-form-item label="数据类型">
            <el-select
              v-model="queryParams.dataType"
              clearable
              placeholder="全部"
            >
              <el-option
                v-for="item in dataTypes"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="关键词">
            <el-input v-model="queryParams.datasetName" clearable placeholder="数据集名称" @keyup.enter.native="getList" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" @click="getList">查询</el-button>
            <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-button
          v-if="archiveView === 'archived' && datasetList.length"
          size="small"
          type="danger"
          plain
          icon="el-icon-delete"
          :loading="bulkDeleting"
          v-hasPermi="['mining:dataset:remove']"
          @click="deleteAllArchived"
        >
          全部删除
        </el-button>
      </div>
    </section>

    <section class="table-card">
      <div class="table-head">
        <div>
          <h3>数据集列表</h3>
          <p>展开数据集可查看历史版本、上传新版本、预览或下载版本文件。</p>
        </div>
      </div>

      <el-table
        ref="datasetTable"
        v-loading="loading"
        :data="datasetList"
        border
        class="mining-table"
        row-key="id"
        :expand-row-keys="expandedDatasetIds"
        @expand-change="handleExpand"
      >
        <el-table-column type="expand" width="1" class-name="hidden-expand-column">
          <template slot-scope="scope">
            <div class="version-panel">
              <div class="version-toolbar">
                <div class="version-title">
                  <strong>版本记录</strong>
                  <span>当前版本：{{ scope.row.currentVersionNo || '-' }}</span>
                </div>
                <div class="version-actions">
                  <el-button
                    v-if="archiveView !== 'archived'"
                    size="mini"
                    type="primary"
                    icon="el-icon-upload2"
                    v-hasPermi="['mining:dataset:upload']"
                    @click="openVersionDialog(scope.row)"
                  >
                    上传新版本
                  </el-button>
                  <el-button
                    v-if="archiveView !== 'archived'"
                    size="mini"
                    type="danger"
                    plain
                    icon="el-icon-folder-delete"
                    v-hasPermi="['mining:dataset:remove']"
                    @click="handleDeleteDataset(scope.row)"
                  >
                    归档数据集
                  </el-button>
                </div>
              </div>
              <el-table
                v-loading="scope.row.versionLoading"
                :data="scope.row.versions || []"
                size="mini"
                border
                empty-text="暂无版本记录"
              >
                <el-table-column label="版本号" prop="versionNo" width="100">
                  <template slot-scope="versionScope">
                    <el-tag
                      size="mini"
                      :type="versionScope.row.id === scope.row.currentVersionId ? 'success' : 'info'"
                    >
                      {{ versionScope.row.versionNo }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="原文件名" prop="originalName" min-width="180" />
                <el-table-column label="文件大小" width="110">
                  <template slot-scope="versionScope">
                    {{ formatFileSize(versionScope.row.fileSize) }}
                  </template>
                </el-table-column>
                <el-table-column label="上传人" prop="createdBy" width="100" />
                <el-table-column label="上传时间" prop="createdTime" width="170" />
                <el-table-column label="说明" prop="remark" min-width="140" show-overflow-tooltip />
                <el-table-column label="操作" width="290" fixed="right">
                  <template slot-scope="versionScope">
                    <el-button
                      v-if="archiveView !== 'archived'"
                      type="text"
                      icon="el-icon-download"
                      @click="downloadVersionFile(versionScope.row)"
                    >
                      下载
                    </el-button>
                    <el-button type="text" icon="el-icon-view" @click="openPreview(scope.row, versionScope.row)">
                      预览
                    </el-button>
                    <el-button
                      v-if="archiveView !== 'archived' && versionScope.row.id !== scope.row.currentVersionId"
                      type="text"
                      icon="el-icon-check"
                      v-hasPermi="['mining:dataset:edit']"
                      @click="setCurrentVersion(scope.row, versionScope.row)"
                    >
                      设为当前
                    </el-button>
                    <el-button
                      v-if="versionScope.row.id !== scope.row.currentVersionId"
                      type="text"
                      icon="el-icon-delete"
                      class="danger-text"
                      v-hasPermi="['mining:dataset:remove']"
                      @click="deleteVersion(scope.row, versionScope.row)"
                    >
                      {{ archiveView === 'archived' ? '删除' : '归档' }}
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数据集名称" prop="datasetName" min-width="260">
          <template slot-scope="scope">
            <div class="dataset-name-cell">
              <span class="dataset-name-text">{{ scope.row.datasetName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="所属场景" prop="datasetSceneName" width="150">
          <template slot-scope="scope">{{ scope.row.datasetSceneName || '-' }}</template>
        </el-table-column>
        <el-table-column label="数据类型" prop="dataType" width="120">
          <template slot-scope="scope">{{ dataTypeName(scope.row.dataType) }}</template>
        </el-table-column>
        <el-table-column label="当前版本" prop="currentVersionNo" width="110" />
        <el-table-column label="状态" prop="status" width="130">
          <template slot-scope="scope">
            <el-tag size="mini" :type="statusType(scope.row.status)">
              {{ statusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" prop="updatedTime" width="180">
          <template slot-scope="scope">
            {{ scope.row.updatedTime || scope.row.updateTime || scope.row.createTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="text"
              class="version-toggle-action"
              :icon="isExpanded(scope.row) ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"
              @click.stop="toggleVersionPanel(scope.row)"
            >
              {{ isExpanded(scope.row) ? '收起版本' : '查看版本' }}
            </el-button>
            <el-button type="text" icon="el-icon-view"
              @click="openPreview(scope.row)">
              预览
            </el-button>
            <el-button
              v-if="archiveView === 'archived'"
              type="text"
              icon="el-icon-refresh-left"
              v-hasPermi="['mining:dataset:edit']"
              @click="restoreArchivedDataset(scope.row)">
              恢复
            </el-button>
            <el-button
              v-if="archiveView !== 'archived'"
              type="text"
              icon="el-icon-folder-delete"
              class="danger-text"
              v-hasPermi="['mining:dataset:remove']"
              @click="handleDeleteDataset(scope.row)">
              归档
            </el-button>
            <el-button
              v-else
              type="text"
              icon="el-icon-delete"
              class="danger-text"
              v-hasPermi="['mining:dataset:remove']"
              @click="deleteArchivedDataset(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog title="上传数据集" :visible.sync="uploadDialogVisible" width="620px" append-to-body>
      <el-form ref="uploadForm" :model="uploadForm" :rules="uploadRules" label-width="110px" size="small">
        <el-form-item label="数据集名称" prop="datasetName">
          <el-input v-model="uploadForm.datasetName" placeholder="请输入数据集名称" />
        </el-form-item>
        <el-form-item label="所属场景" prop="datasetSceneId">
          <el-select
            v-model="uploadForm.datasetSceneId"
            placeholder="请选择所属场景"
            style="width: 100%"
            @change="handleSceneChange"
          >
            <el-option
              v-for="item in scenes"
              :key="item.id"
              :label="item.sceneName"
              :value="item.id"
            >
              <span>{{ item.sceneName }}</span>
              <i
                v-if="item.sceneCode !== 'GENERAL'"
                v-hasPermi="['mining:datasetScene:remove']"
                class="el-icon-delete scene-delete"
                title="删除场景"
                @click.stop="removeScene(item)"
              />
            </el-option>
            <el-option
              v-hasPermi="['mining:datasetScene:add']"
              class="scene-add-option"
              label="+ 新增场景"
              value="__ADD__"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="数据类型" prop="dataType">
          <el-select v-model="uploadForm.dataType" placeholder="请选择数据类型" style="width: 100%">
            <el-option v-for="item in dataTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <div class="type-hint">选择文件后自动识别，可在提交前修改。</div>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="uploadForm.description" type="textarea" :rows="3" placeholder="请输入数据集说明" />
        </el-form-item>
        <el-form-item label="数据文件" prop="file">
          <el-upload
            ref="datasetUpload"
            action="#"
            :auto-upload="false"
            :limit="1"
            :file-list="fileList"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            accept=".zip,.tar,.gz,.tar.gz,.tgz,.bz2,.7z,.rar"
          >
            <el-button size="small" type="primary" plain>选择ZIP文件</el-button>
            <div slot="tip" class="el-upload__tip">支持 .zip .tar .gz .7z .rar 格式的压缩数据集，系统会自动解压并识别文件结构。</div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="uploadDialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" :loading="uploading" @click="submitUpload">提交上传</el-button>
      </div>
    </el-dialog>

    <el-dialog title="新增所属场景" :visible.sync="sceneDialogVisible" width="420px" append-to-body>
      <el-input v-model.trim="sceneName" maxlength="128" show-word-limit placeholder="请输入场景名称" />
      <div slot="footer">
        <el-button size="small" @click="sceneDialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" :loading="sceneSaving" @click="saveScene">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="上传新版本" :visible.sync="versionDialogVisible" width="560px" append-to-body>
      <el-form ref="versionForm" :model="versionForm" :rules="versionRules" label-width="90px" size="small">
        <el-form-item label="数据集">
          <el-input :value="activeDataset ? activeDataset.datasetName : ''" disabled />
        </el-form-item>
        <el-form-item label="版本号" prop="versionNo">
          <el-input v-model="versionForm.versionNo" placeholder="例如 v1.1" />
        </el-form-item>
        <el-form-item label="版本说明">
          <el-input v-model="versionForm.remark" type="textarea" :rows="3" placeholder="请输入本次版本说明" />
        </el-form-item>
        <el-form-item label="版本文件" prop="file">
          <el-upload
            ref="versionUpload"
            action="#"
            :auto-upload="false"
            :limit="1"
            :file-list="versionFileList"
            :on-change="handleVersionFileChange"
            :on-remove="handleVersionFileRemove"
          >
            <el-button size="small" type="primary" plain>选择文件</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="versionDialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" :loading="versionUploading" @click="submitVersion">
          上传并设为当前版本
        </el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import {
  addDataset,
  changeDatasetStatus,
  deleteDataset,
  deleteDatasetVersion,
  getNextDatasetVersionNo,
  listDataset,
  listDatasetVersions,
  purgeDataset,
  setCurrentDatasetVersion,
  uploadDatasetVersion
} from '@/api/mining/dataset'
import {
  addDatasetScene,
  deleteDatasetScene,
  listDatasetScenes
} from '@/api/mining/datasetScene'
import { downloadMiningFile, uploadMiningFile } from '@/api/mining/file'
import { detectDatasetType } from '@/utils/datasetType'

export default {
  name: 'MiningDataset',
  data() {
    return {
      loading: false,
      queryParams: { dataType: undefined, datasetName: undefined },
      archiveView: 'active',
      allDatasetList: [],
      expandedDatasetIds: [],
      bulkDeleting: false,
      scenes: [],
      dataTypes: [
        { label: '图像', value: 'IMAGE' },
        { label: '文本', value: 'TEXT' },
        { label: '表格', value: 'TABLE' },
        { label: '语音', value: 'AUDIO' },
        { label: '其他', value: 'OTHER' }
      ],
      uploadDialogVisible: false,
      uploading: false,
      fileList: [],
      uploadForm: { datasetName: '', datasetSceneId: undefined, dataType: '', description: '', file: null },
      detectedDataType: '',
      uploadRules: {
        datasetName: [{ required: true, message: '请输入数据集名称', trigger: 'blur' }],
        datasetSceneId: [{ required: true, message: '请选择所属场景', trigger: 'change' }],
        dataType: [{ required: true, message: '请选择数据类型', trigger: 'change' }],
        file: [{ required: true, message: '请选择数据文件', trigger: 'change' }]
      },
      sceneDialogVisible: false,
      sceneName: '',
      sceneSaving: false,
      versionDialogVisible: false,
      versionUploading: false,
      activeDataset: null,
      versionFileList: [],
      versionForm: { versionNo: '', remark: '', file: null },
      versionRules: {
        versionNo: [{ required: true, message: '请输入版本号', trigger: 'blur' }],
        file: [{ required: true, message: '请选择版本文件', trigger: 'change' }]
      },
    }
  },
  computed: {
    datasetList() {
      return this.allDatasetList.filter(item => {
        const archived = item.status === 'DELETED'
        const purged = item.status === 'PURGED'
        return this.archiveView === 'archived' ? archived : (!archived && !purged)
      })
    }
  },
  created() {
    this.loadScenes()
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      const versionStateMap = new Map(this.allDatasetList.map(item => [
        item.id,
        {
          versions: item.versions || [],
          versionLoading: item.versionLoading || false
        }
      ]))
      const params = {
        ...this.queryParams,
        archiveView: this.archiveView
      }
      return listDataset(params).then(res => {
        const rows = res.rows || res.data || []
        this.allDatasetList = rows.map(item => ({
          ...item,
          versions: versionStateMap.has(item.id) ? versionStateMap.get(item.id).versions : [],
          versionLoading: versionStateMap.has(item.id) ? versionStateMap.get(item.id).versionLoading : false
        }))
      }).finally(() => { this.loading = false })
    },
    handleArchiveViewChange() {
      this.expandedDatasetIds = []
      this.queryParams.pageNum = 1
      this.getList()
    },
    loadScenes() {
      return listDatasetScenes().then(res => { this.scenes = res.data || [] })
    },
    handleSceneChange(value) {
      if (value === '__ADD__') {
        this.uploadForm.datasetSceneId = undefined
        this.sceneName = ''
        this.sceneDialogVisible = true
      }
    },
    saveScene() {
      if (!this.sceneName) {
        this.$message.warning('请输入场景名称')
        return
      }
      this.sceneSaving = true
      addDatasetScene({ sceneName: this.sceneName }).then(res => {
        this.sceneDialogVisible = false
        return this.loadScenes().then(() => {
          if (res.data) this.uploadForm.datasetSceneId = res.data.id
        })
      }).finally(() => { this.sceneSaving = false })
    },
    removeScene(item) {
      this.$confirm("确认删除场景 " + item.sceneName + " 吗？", "提示", {
        type: 'warning'
      }).then(() => deleteDatasetScene(item.id))
        .then(() => {
          if (this.uploadForm.datasetSceneId === item.id) this.uploadForm.datasetSceneId = undefined
          this.loadScenes()
          this.$message.success('场景已删除')
        }).catch(() => {})
    },
    openUploadDialog() {
      this.uploadDialogVisible = true
      this.$nextTick(this.resetUploadForm)
    },
    resetUploadForm() {
      const general = this.scenes.find(item => item.sceneCode === 'GENERAL')
      this.fileList = []
      this.detectedDataType = ''
      this.uploadForm = {
        datasetName: '',
        datasetSceneId: general ? general.id : undefined,
        dataType: '',
        description: '',
        file: null
      }
      if (this.$refs.uploadForm) this.$refs.uploadForm.clearValidate()
      if (this.$refs.datasetUpload) this.$refs.datasetUpload.clearFiles()
    },
    handleFileChange(file, fileList) {
      this.fileList = fileList.slice(-1)
      this.uploadForm.file = file.raw
      this.detectedDataType = detectDatasetType(file.raw)
      this.uploadForm.dataType = this.detectedDataType
      if (this.$refs.uploadForm) this.$refs.uploadForm.clearValidate('file')
    },
    handleFileRemove() {
      this.fileList = []
      this.uploadForm.file = null
    },
    submitUpload() {
      this.$refs.uploadForm.validate(valid => {
        if (!valid) return
        const formData = new FormData()
        formData.append('file', this.uploadForm.file)
        formData.append('bizType', 'DATASET')
        this.uploading = true
        uploadMiningFile(formData).then(res => {
          const record = res.data || {}
          return addDataset({
            datasetName: this.uploadForm.datasetName,
            datasetSceneId: this.uploadForm.datasetSceneId,
            dataType: this.uploadForm.dataType,
            dataTypeSource: this.uploadForm.dataType === this.detectedDataType ? 'AUTO' : 'MANUAL',
            storageLocation: String(record.id || ''),
            owner: this.$store && this.$store.getters ? this.$store.getters.name : '',
            status: 'PENDING_PARSE',
            description: this.uploadForm.description || ''
          })
        }).then(() => {
          this.$message.success('上传成功')
          this.uploadDialogVisible = false
          this.queryParams.pageNum = 1
          return this.getList()
        }).finally(() => { this.uploading = false })
      })
    },
    handleExpand(row, expandedRows) {
      this.expandedDatasetIds = expandedRows.map(item => item.id)
      if (this.expandedDatasetIds.includes(row.id)) this.loadVersions(row)
    },
    isExpanded(row) {
      return this.expandedDatasetIds.includes(row.id)
    },
    toggleVersionPanel(row) {
      if (this.isExpanded(row)) {
        this.expandedDatasetIds = this.expandedDatasetIds.filter(id => id !== row.id)
        return
      }
      this.expandedDatasetIds = [row.id]
      this.loadVersions(row)
    },
    loadVersions(row) {
      this.$set(row, 'versionLoading', true)
      return listDatasetVersions(row.id).then(res => {
        this.$set(row, 'versions', res.data || [])
      }).finally(() => { this.$set(row, 'versionLoading', false) })
    },
    openVersionDialog(row) {
      this.activeDataset = row
      this.versionFileList = []
      getNextDatasetVersionNo(row.id).then(res => {
        this.versionForm = { versionNo: res.data || '', remark: '', file: null }
        this.versionDialogVisible = true
        this.$nextTick(() => {
          if (this.$refs.versionForm) this.$refs.versionForm.clearValidate()
          if (this.$refs.versionUpload) this.$refs.versionUpload.clearFiles()
        })
      })
    },
    handleVersionFileChange(file, fileList) {
      this.versionFileList = fileList.slice(-1)
      this.versionForm.file = file.raw
      if (this.$refs.versionForm) this.$refs.versionForm.clearValidate('file')
    },
    handleVersionFileRemove() {
      this.versionFileList = []
      this.versionForm.file = null
    },
    submitVersion() {
      this.$refs.versionForm.validate(valid => {
        if (!valid || !this.activeDataset) return
        const formData = new FormData()
        formData.append('file', this.versionForm.file)
        formData.append('versionNo', this.versionForm.versionNo)
        formData.append('remark', this.versionForm.remark || '')
        this.versionUploading = true
        uploadDatasetVersion(this.activeDataset.id, formData).then(() => {
          const datasetId = this.activeDataset.id
          this.$message.success('新版本已上传并设为当前版本')
          this.versionDialogVisible = false
          this.expandedDatasetIds = [datasetId]
          return this.getList().then(() => {
            const freshDataset = this.allDatasetList.find(item => item.id === datasetId)
            if (freshDataset) return this.loadVersions(freshDataset)
          })
        }).finally(() => { this.versionUploading = false })
      })
    },
    setCurrentVersion(dataset, version) {
      setCurrentDatasetVersion(dataset.id, version.id).then(() => {
        dataset.currentVersionId = version.id
        dataset.currentVersionNo = version.versionNo
        this.$message.success('当前版本已切换')
      })
    },
    deleteVersion(dataset, version) {
      const action = this.archiveView === 'archived' ? '删除' : '归档'
      this.$confirm("确认" + action + "版本 " + version.versionNo + " 吗？文件记录将保留。", "提示", {
        type: 'warning'
      }).then(() => deleteDatasetVersion(dataset.id, version.id))
        .then(() => {
          this.loadVersions(dataset)
          this.$message.success('版本已' + action)
        }).catch(() => {})
    },
    handleDeleteDataset(row) {
      this.$confirm("确认归档数据集 " + row.datasetName + " 吗？历史版本和文件不会删除。", "提示", {
        type: 'warning'
      }).then(() => deleteDataset(row.id))
        .then(() => {
          this.allDatasetList = this.allDatasetList.map(item => (
            item.id === row.id ? { ...item, status: 'DELETED' } : item
          ))
          this.$message.success('数据集已归档')
        }).catch(() => {})
    },
    deleteArchivedDataset(row) {
      this.$confirm("确认删除已归档数据集 " + row.datasetName + " 吗？删除后将不再显示在归档列表。", "删除数据集", {
        type: 'warning',
        confirmButtonText: '删除',
        confirmButtonClass: 'el-button--danger'
      }).then(() => purgeDataset(row.id))
        .then(() => {
          this.allDatasetList = this.allDatasetList.filter(item => item.id !== row.id)
          this.$message.success('已删除')
        }).catch(() => {})
    },
    restoreArchivedDataset(row) {
      this.$confirm("确认恢复已归档数据集 " + row.datasetName + " 吗？恢复后将回到未归档列表。", "恢复数据集", {
        type: 'warning',
        confirmButtonText: '恢复'
      }).then(() => changeDatasetStatus(row.id, 'AVAILABLE'))
        .then(() => {
          this.allDatasetList = this.allDatasetList.filter(item => item.id !== row.id)
          this.$message.success('数据集已恢复')
        }).catch(() => {})
    },
    deleteAllArchived() {
      const archivedItems = this.datasetList.slice()
      if (!archivedItems.length) return
      this.$confirm("确认删除当前筛选下的 " + archivedItems.length + " 个已归档数据集吗？", "全部删除", {
        type: 'warning',
        confirmButtonText: '全部删除',
        confirmButtonClass: 'el-button--danger'
      }).then(() => {
        this.bulkDeleting = true
        return Promise.all(archivedItems.map(item => purgeDataset(item.id)))
      }).then(() => {
        const ids = archivedItems.map(item => item.id)
        this.allDatasetList = this.allDatasetList.filter(item => !ids.includes(item.id))
        this.$message.success('已删除全部归档数据集')
      }).finally(() => { this.bulkDeleting = false }).catch(() => {})
    },
    resetQuery() {
      this.queryParams = { dataType: undefined, datasetName: undefined }
      this.getList()
    },

    // ======== v2 新增方法 ========

    openPreview(dataset, version) {
      const versionId = version ? version.id : dataset.currentVersionId
      if (!versionId) {
        this.$message.warning('该数据集没有当前版本，请先上传版本')
        return
      }
      this.$router.push({
        path: '/mining/dataset/' + dataset.id + '/preview',
        query: { versionId }
      })
    },

    downloadVersionFile(version) {
      if (!version.fileRecordId) return
      downloadMiningFile(version.fileRecordId).then(blob => {
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = version.originalName || version.versionNo
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
      })
    },

    dataTypeName(type) {
      const item = this.dataTypes.find(value => value.value === type)
      return item ? item.label : (type || '-')
    },
    formatFileSize(size) {
      if (size === null || size === undefined) return '-'
      if (size < 1024) return size + ' B'
      if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
      return (size / 1024 / 1024).toFixed(1) + ' MB'
    },
    statusType(status) {
      const map = {
        AVAILABLE: 'success',
        PARSING: 'warning',
        PENDING_PARSE: 'info',
        PARSE_FAILED: 'danger',
        DELETED: 'danger'
      }
      return map[status] || 'info'
    },
    statusName(status) {
      const map = {
        AVAILABLE: '可用',
        PENDING_PARSE: '待解析',
        PARSING: '解析中',
        PARSE_FAILED: '解析失败',
        DELETED: '已归档'
      }
      return map[status] || '未知'
    }
  }
}
</script>

<style scoped>
.mining-page {
  min-height: calc(100vh - 84px);
  padding: 24px;
  box-sizing: border-box;
  background: #f4f7fb;
}
.page-head,
.table-card {
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35, 43, 74, .06);
}
.page-head {
  display: block;
  padding: 18px 22px 16px;
  background: linear-gradient(135deg, #fff 0%, #f7fbff 100%);
}
.page-head-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
}
.eyebrow {
  display: inline-flex;
  padding: 5px 10px;
  border-radius: 8px;
  background: rgba(15, 118, 110, .1);
  color: #0f766e;
  font-size: 12px;
  font-weight: 600;
}
.page-head h2,
.table-head h3 {
  margin: 12px 0 6px;
  color: #1f2a44;
  font-size: 22px;
  line-height: 1.35;
}
.table-head h3 { margin-top: 0; font-size: 16px; }
.page-head p,
.table-head p { margin: 0; color: #667085; font-size: 13px; line-height: 1.7; }
.page-tools {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid #e7eaf3;
}
.query-form { display: flex; flex-wrap: wrap; align-items: center; }
.compact-query-form { gap: 4px 8px; }
.compact-query-form ::v-deep .el-form-item { margin-right: 0; margin-bottom: 0; }
.compact-query-form ::v-deep .el-select,
.compact-query-form ::v-deep .el-input { width: 180px; }
.table-card { margin-top: 16px; padding: 18px; }
.table-head { margin-bottom: 14px; }
.mining-table { width: 100%; }
.hidden-expand-column ::v-deep .cell { padding: 0; }
.mining-table ::v-deep .el-table__expand-column .cell { display: none; }
.mining-table ::v-deep .el-table__expanded-cell[class*=cell] {
  padding: 0;
  background: #f8fafc;
}
.dataset-name-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.version-toggle-action {
  color: #0f766e;
  font-weight: 600;
}
.version-toggle-action:hover,
.version-toggle-action:focus {
  color: #0b5f59;
}
.dataset-name-text {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.version-panel {
  margin: 0;
  padding: 12px 16px 14px;
  background: #f8fafc;
  border-left: 3px solid #0f766e;
  box-shadow: inset 0 1px 0 #edf1f5;
}
.version-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}
.version-title,
.version-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.version-toolbar span { margin-left: 0; color: #667085; font-size: 12px; }
.scene-delete { float: right; margin-top: 11px; color: #f56c6c; }
.scene-add-option { color: #409eff; font-weight: 600; border-top: 1px solid #ebeef5; }
.type-hint { margin-top: 5px; color: #909399; font-size: 12px; }
.danger-text { color: var(--mono-danger); }
@media (max-width: 760px) {
  .mining-page { padding: 16px; }
  .page-head-main,
  .page-tools,
  .version-toolbar { align-items: flex-start; flex-direction: column; }
  .dataset-name-cell { align-items: flex-start; flex-direction: column; gap: 6px; }
  .compact-query-form ::v-deep .el-select,
  .compact-query-form ::v-deep .el-input { width: 100%; }
}
</style>
