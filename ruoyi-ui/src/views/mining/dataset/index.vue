<template>
  <div class="mining-page">
    <section class="page-head">
      <div class="page-head-main">
        <div>
          <h2>高质量数据集管理</h2>
          <p>统一维护专业、场景、类别、版本文件、解析状态和预览信息。</p>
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
          <el-form-item label="专业">
            <el-select
              v-model="queryParams.datasetSceneId"
              clearable
              placeholder="全部专业"
              @change="getList"
            >
              <el-option
                v-for="item in specialtyOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="场景">
            <el-select
              v-model="queryParams.taskScene"
              clearable
              placeholder="全部场景"
              @change="getList"
            >
              <el-option
                v-for="item in taskSceneOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="类别">
            <el-select
              v-model="queryParams.dataType"
              clearable
              placeholder="全部类别"
              @change="getList"
            >
              <el-option
                v-for="item in dataTypes"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="名称">
            <el-input v-model="queryParams.datasetName" clearable placeholder="数据集名称" @keyup.enter.native="getList" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" @click="getList">查询</el-button>
            <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </section>

    <section class="table-card">
      <div class="table-head">
        <div>
          <h3>数据集列表</h3>
          <p>展开数据集可查看历史版本、上传新版本、预览或下载版本文件。</p>
        </div>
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
                  <el-radio-group
                    v-model="scope.row.versionSubsetFilter"
                    size="mini"
                    @change="handleVersionSubsetChange(scope.row)"
                  >
                    <el-radio-button label="TRAIN">训练集</el-radio-button>
                    <el-radio-button label="TEST">测试集</el-radio-button>
                  </el-radio-group>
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
                :data="filteredRowVersions(scope.row)"
                size="mini"
                border
                class="version-table"
                empty-text="暂无版本记录"
              >
                <el-table-column label="版本号" prop="versionNo" width="100">
                  <template slot-scope="versionScope">
                    <el-tag
                      size="mini"
                      :type="isCurrentSubsetVersion(scope.row, versionScope.row) ? 'success' : 'info'"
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
                <el-table-column label="用途" width="90">
                  <template slot-scope="versionScope">
                    <el-tag size="mini" :type="subsetTypeTagType(versionScope.row.subsetType)">
                      {{ subsetTypeName(versionScope.row.subsetType) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="上传人" prop="createdBy" width="100" />
                <el-table-column label="上传时间" prop="createdTime" width="170" />
                <el-table-column label="说明" prop="remark" min-width="140" show-overflow-tooltip />
                <el-table-column label="操作" width="160">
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
                      v-if="archiveView !== 'archived' && !isCurrentSubsetVersion(scope.row, versionScope.row)"
                      type="text"
                      icon="el-icon-check"
                      v-hasPermi="['mining:dataset:edit']"
                      @click="setCurrentVersion(scope.row, versionScope.row)"
                    >
                      设为当前{{ subsetTypeName(versionScope.row.subsetType) }}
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
        <el-table-column label="专业" prop="datasetSceneName" width="130">
          <template slot-scope="scope">{{ scope.row.datasetSceneName || '-' }}</template>
        </el-table-column>
        <el-table-column label="场景" prop="taskScene" width="130">
          <template slot-scope="scope">{{ taskSceneName(scope.row.taskScene) }}</template>
        </el-table-column>
        <el-table-column label="类别" prop="dataType" width="120">
          <template slot-scope="scope">{{ dataTypeName(scope.row.dataType) }}</template>
        </el-table-column>
        <el-table-column label="当前训练集" prop="currentTrainVersionNo" width="110">
          <template slot-scope="scope">{{ scope.row.currentTrainVersionNo || '-' }}</template>
        </el-table-column>
        <el-table-column label="当前测试集" prop="currentTestVersionNo" width="110">
          <template slot-scope="scope">{{ scope.row.currentTestVersionNo || '-' }}</template>
        </el-table-column>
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

    <el-dialog title="上传数据集" :visible.sync="uploadDialogVisible" width="620px" append-to-body :close-on-click-modal="false">
      <el-form ref="uploadForm" :model="uploadForm" :rules="uploadRules" label-width="110px" size="small">
        <el-form-item label="数据集名称" prop="datasetName">
          <el-input v-model="uploadForm.datasetName" placeholder="请输入数据集名称" />
        </el-form-item>
        <el-form-item label="专业" prop="datasetSceneId">
          <el-select
            v-model="uploadForm.datasetSceneId"
            placeholder="请选择专业"
            style="width: 100%"
          >
            <el-option
              v-for="item in specialtyOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="场景" prop="taskScene">
          <el-select v-model="uploadForm.taskScene" placeholder="请选择场景" style="width: 100%">
            <el-option v-for="item in taskSceneOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="类别" prop="dataType">
          <el-select v-model="uploadForm.dataType" placeholder="请选择类别" style="width: 100%">
            <el-option v-for="item in dataTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <div class="type-hint">选择文件后自动识别，可在提交前修改。</div>
        </el-form-item>
        <el-form-item label="用途" prop="subsetType">
          <el-radio-group v-model="uploadForm.subsetType">
            <el-radio-button label="TRAIN">训练集</el-radio-button>
            <el-radio-button label="TEST">测试集</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="uploadForm.description" type="textarea" :rows="3" placeholder="请输入数据集说明" />
        </el-form-item>
        <el-form-item label="数据文件" prop="file">
          <el-upload
            ref="datasetUpload"
            class="dataset-archive-uploader"
            drag
            action="#"
            :auto-upload="false"
            :limit="1"
            :file-list="fileList"
            :on-change="handleFileChange"
            :on-exceed="handleDatasetFileExceed"
            :on-remove="handleFileRemove"
            @drop.native="handleDatasetDrop"
            accept=".zip"
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              将数据集 ZIP 文件拖到这里，或<em>点击选择</em>
            </div>
            <div class="upload-drop-hint">
              仅支持 .zip 格式压缩数据集，系统会自动解压并识别文件结构。
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="uploadDialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" :loading="uploading" @click="submitUpload">提交上传</el-button>
      </div>
    </el-dialog>

    <el-dialog title="上传新版本" :visible.sync="versionDialogVisible" width="560px" append-to-body :close-on-click-modal="false">
      <el-form ref="versionForm" :model="versionForm" :rules="versionRules" label-width="90px" size="small">
        <el-form-item label="数据集">
          <el-input :value="activeDataset ? activeDataset.datasetName : ''" disabled />
        </el-form-item>
        <el-form-item label="版本号" prop="versionNo">
          <el-input v-model="versionForm.versionNo" placeholder="例如 v1.1" />
        </el-form-item>
        <el-form-item label="用途" prop="subsetType">
          <el-radio-group v-model="versionForm.subsetType">
            <el-radio-button label="TRAIN">训练集</el-radio-button>
            <el-radio-button label="TEST">测试集</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="版本说明">
          <el-input v-model="versionForm.remark" type="textarea" :rows="3" placeholder="请输入本次版本说明" />
        </el-form-item>
        <el-form-item label="版本文件" prop="file">
          <el-upload
            ref="versionUpload"
            class="dataset-archive-uploader"
            drag
            action="#"
            :auto-upload="false"
            :limit="1"
            :file-list="versionFileList"
            :on-change="handleVersionFileChange"
            :on-exceed="handleVersionFileExceed"
            :on-remove="handleVersionFileRemove"
            @drop.native="handleVersionDrop"
            accept=".zip"
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              将数据集 ZIP 文件拖到这里，或<em>点击选择</em>
            </div>
            <div class="upload-drop-hint">
              仅支持 .zip 格式压缩数据集，系统会自动解压并识别文件结构。
            </div>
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
  getNextDatasetVersionNo,
  listDataset,
  listDatasetVersions,
  purgeDataset,
  setCurrentDatasetVersion,
  uploadDatasetVersion
} from '@/api/mining/dataset'
import { downloadMiningFile, uploadMiningFile } from '@/api/mining/file'
import { listCategoryStandard } from '@/api/resource/categoryStandard'
import { detectDatasetType } from '@/utils/datasetType'
import {
  CATEGORY_TYPE,
  DATA_CATEGORY_OPTIONS,
  TASK_SCENE_OPTIONS,
  optionLabel,
  toCategoryOptions,
  toSpecialtyOptions
} from '@/views/mining/common/classificationOptions'

export default {
  name: 'MiningDataset',
  data() {
    return {
      loading: false,
      queryParams: { datasetName: undefined, datasetSceneId: undefined, taskScene: undefined, dataType: undefined },
      archiveView: 'active',
      allDatasetList: [],
      expandedDatasetIds: [],
      bulkDeleting: false,
      specialtyOptions: [],
      taskSceneOptions: TASK_SCENE_OPTIONS.slice(),
      dataTypes: DATA_CATEGORY_OPTIONS.slice(),
      uploadDialogVisible: false,
      uploading: false,
      fileList: [],
      uploadForm: { datasetName: '', datasetSceneId: undefined, taskScene: '', dataType: '', subsetType: 'TRAIN', description: '', file: null },
      detectedDataType: '',
      uploadRules: {
        datasetName: [{ required: true, message: '请输入数据集名称', trigger: 'blur' }],
        datasetSceneId: [{ required: true, message: '请选择专业', trigger: 'change' }],
        taskScene: [{ required: true, message: '请选择场景', trigger: 'change' }],
        dataType: [{ required: true, message: '请选择类别', trigger: 'change' }],
        file: [{ required: true, message: '请选择数据文件', trigger: 'change' }]
      },
      versionDialogVisible: false,
      versionUploading: false,
      activeDataset: null,
      versionFileList: [],
      versionForm: { versionNo: '', subsetType: 'TRAIN', remark: '', file: null },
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
    this.loadCategoryStandards()
    this.getList()
  },
  methods: {
    loadCategoryStandards() {
      return Promise.all([
        listCategoryStandard({ categoryType: CATEGORY_TYPE.SPECIALTY }),
        listCategoryStandard({ categoryType: CATEGORY_TYPE.SCENE }),
        listCategoryStandard({ categoryType: CATEGORY_TYPE.CATEGORY })
      ]).then(([specialtyRes, sceneRes, categoryRes]) => {
        this.specialtyOptions = toSpecialtyOptions(specialtyRes.data || [])
        const scenes = toCategoryOptions(sceneRes.data || [])
        const categories = toCategoryOptions(categoryRes.data || [])
        this.taskSceneOptions = scenes.length ? scenes : TASK_SCENE_OPTIONS.slice()
        this.dataTypes = categories.length ? categories : DATA_CATEGORY_OPTIONS.slice()
      }).catch(() => {
        this.specialtyOptions = []
        this.taskSceneOptions = TASK_SCENE_OPTIONS.slice()
        this.dataTypes = DATA_CATEGORY_OPTIONS.slice()
      })
    },
    getList() {
      this.loading = true
      const versionStateMap = new Map(this.allDatasetList.map(item => [
        item.id,
        {
          versions: item.versions || [],
          versionLoading: item.versionLoading || false,
          versionSubsetFilter: item.versionSubsetFilter || 'TRAIN'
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
          versionLoading: versionStateMap.has(item.id) ? versionStateMap.get(item.id).versionLoading : false,
          versionSubsetFilter: versionStateMap.has(item.id)
            ? versionStateMap.get(item.id).versionSubsetFilter : 'TRAIN'
        }))
      }).finally(() => { this.loading = false })
    },
    handleArchiveViewChange() {
      this.expandedDatasetIds = []
      this.queryParams.pageNum = 1
      this.getList()
    },
    openUploadDialog() {
      this.uploadDialogVisible = true
      this.loadCategoryStandards().finally(() => {
        this.$nextTick(this.resetUploadForm)
      })
    },
    resetUploadForm() {
      const firstSpecialty = this.specialtyOptions[0]
      this.fileList = []
      this.detectedDataType = ''
      this.uploadForm = {
        datasetName: '',
        datasetSceneId: firstSpecialty ? firstSpecialty.value : undefined,
        taskScene: '',
        dataType: '',
        subsetType: 'TRAIN',
        description: '',
        file: null
      }
      if (this.$refs.uploadForm) this.$refs.uploadForm.clearValidate()
      if (this.$refs.datasetUpload) this.$refs.datasetUpload.clearFiles()
    },
    handleFileChange(file, fileList) {
      if (!this.isDatasetZipFile(file)) {
        this.showDatasetZipWarning()
        this.handleFileRemove()
        return
      }
      this.fileList = fileList.slice(-1)
      this.uploadForm.file = file.raw
      this.detectedDataType = detectDatasetType(file.raw)
      if (this.isValidDataType(this.detectedDataType)) {
        this.uploadForm.dataType = this.detectedDataType
      }
      if (this.$refs.uploadForm) this.$refs.uploadForm.clearValidate('file')
    },
    handleFileRemove() {
      this.fileList = []
      this.uploadForm.file = null
      if (this.$refs.datasetUpload) this.$refs.datasetUpload.clearFiles()
    },
    handleDatasetDrop(event) {
      this.handleDatasetArchiveDrop(event)
    },
    handleDatasetFileExceed(files) {
      this.replaceWithLastZipFile(files, 'datasetUpload')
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
            taskScene: this.uploadForm.taskScene,
            dataType: this.uploadForm.dataType,
            subsetType: this.uploadForm.subsetType,
            dataTypeSource: this.uploadForm.dataType === this.detectedDataType && this.isValidDataType(this.detectedDataType) ? 'AUTO' : 'MANUAL',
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
      this.refreshTableLayout()
      if (this.expandedDatasetIds.includes(row.id)) this.loadVersions(row)
    },
    isExpanded(row) {
      return this.expandedDatasetIds.includes(row.id)
    },
    toggleVersionPanel(row) {
      if (this.isExpanded(row)) {
        this.expandedDatasetIds = this.expandedDatasetIds.filter(id => id !== row.id)
        this.refreshTableLayout()
        return
      }
      this.expandedDatasetIds = [row.id]
      this.refreshTableLayout()
      this.loadVersions(row)
    },
    loadVersions(row) {
      if (!row.versionSubsetFilter) {
        this.$set(row, 'versionSubsetFilter', 'TRAIN')
      }
      this.$set(row, 'versionLoading', true)
      return listDatasetVersions(row.id, false, row.versionSubsetFilter).then(res => {
        this.$set(row, 'versions', res.data || [])
      }).finally(() => {
        this.$set(row, 'versionLoading', false)
        this.refreshTableLayout()
      })
    },
    handleVersionSubsetChange(row) {
      this.loadVersions(row)
    },
    filteredRowVersions(row) {
      const subsetType = row.versionSubsetFilter || 'TRAIN'
      return (row.versions || []).filter(item => (item.subsetType || 'TRAIN') === subsetType)
    },
    refreshTableLayout() {
      this.$nextTick(() => {
        if (this.$refs.datasetTable && this.$refs.datasetTable.doLayout) {
          this.$refs.datasetTable.doLayout()
        }
      })
    },
    openVersionDialog(row) {
      this.activeDataset = row
      this.versionFileList = []
      getNextDatasetVersionNo(row.id).then(res => {
        this.versionForm = {
          versionNo: res.data || '',
          subsetType: row.versionSubsetFilter || 'TRAIN',
          remark: '',
          file: null
        }
        this.versionDialogVisible = true
        this.$nextTick(() => {
          if (this.$refs.versionForm) this.$refs.versionForm.clearValidate()
          if (this.$refs.versionUpload) this.$refs.versionUpload.clearFiles()
        })
      })
    },
    handleVersionFileChange(file, fileList) {
      if (!this.isDatasetZipFile(file)) {
        this.showDatasetZipWarning()
        this.handleVersionFileRemove()
        return
      }
      this.versionFileList = fileList.slice(-1)
      this.versionForm.file = file.raw
      if (this.$refs.versionForm) this.$refs.versionForm.clearValidate('file')
    },
    handleVersionFileRemove() {
      this.versionFileList = []
      this.versionForm.file = null
      if (this.$refs.versionUpload) this.$refs.versionUpload.clearFiles()
    },
    handleVersionDrop(event) {
      this.handleDatasetArchiveDrop(event)
    },
    handleVersionFileExceed(files) {
      this.replaceWithLastZipFile(files, 'versionUpload')
    },
    handleDatasetArchiveDrop(event) {
      const files = Array.prototype.slice.call(
        event && event.dataTransfer && event.dataTransfer.files ? event.dataTransfer.files : []
      )
      if (!files.length) return
      const zipFile = this.pickLastZipFile(files)
      if (!zipFile) {
        this.showDatasetZipWarning()
        return
      }
      if (files.length > 1 && files.some(file => !this.isDatasetZipFile(file))) {
        this.showDatasetZipWarning(true)
      }
    },
    replaceWithLastZipFile(files, uploadRef) {
      const list = Array.prototype.slice.call(files || [])
      const zipFile = this.pickLastZipFile(list)
      if (!zipFile) {
        this.showDatasetZipWarning()
        return
      }
      if (list.length > 1 && list.some(file => !this.isDatasetZipFile(file))) {
        this.showDatasetZipWarning(true)
      }
      const uploader = this.$refs[uploadRef]
      if (!uploader) return
      uploader.clearFiles()
      uploader.handleStart(zipFile)
    },
    isDatasetZipFile(file) {
      const name = (file && file.name ? file.name : '').toLowerCase()
      return /\.zip$/.test(name)
    },
    pickLastZipFile(files) {
      const list = Array.prototype.slice.call(files || [])
      for (let index = list.length - 1; index >= 0; index--) {
        if (this.isDatasetZipFile(list[index])) return list[index]
      }
      return null
    },
    showDatasetZipWarning(hasMixedFiles) {
      const message = hasMixedFiles ? '已忽略非 .zip 文件，仅保留 ZIP 压缩包' : '仅支持 .zip 格式数据集压缩包'
      const now = Date.now()
      if (this.lastDatasetZipWarning === message && now - (this.lastDatasetZipWarningTime || 0) < 300) return
      this.lastDatasetZipWarning = message
      this.lastDatasetZipWarningTime = now
      this.$message.warning(message)
    },
    submitVersion() {
      this.$refs.versionForm.validate(valid => {
        if (!valid || !this.activeDataset) return
        const formData = new FormData()
        formData.append('file', this.versionForm.file)
        formData.append('versionNo', this.versionForm.versionNo)
        formData.append('subsetType', this.versionForm.subsetType)
        formData.append('remark', this.versionForm.remark || '')
        const subsetType = this.versionForm.subsetType
        this.versionUploading = true
        uploadDatasetVersion(this.activeDataset.id, formData).then(() => {
          const datasetId = this.activeDataset.id
          this.$message.success('新版本已上传并设为当前版本')
          this.versionDialogVisible = false
          this.expandedDatasetIds = [datasetId]
          return this.getList().then(() => {
            const freshDataset = this.allDatasetList.find(item => item.id === datasetId)
            if (freshDataset) {
              this.$set(freshDataset, 'versionSubsetFilter', subsetType)
              return this.loadVersions(freshDataset)
            }
          })
        }).finally(() => { this.versionUploading = false })
      })
    },
    setCurrentVersion(dataset, version) {
      setCurrentDatasetVersion(dataset.id, version.id).then(() => {
        dataset.currentVersionId = version.id
        dataset.currentVersionNo = version.versionNo
        if (version.subsetType === 'TEST') {
          dataset.currentTestVersionId = version.id
          dataset.currentTestVersionNo = version.versionNo
        } else {
          dataset.currentTrainVersionId = version.id
          dataset.currentTrainVersionNo = version.versionNo
        }
        this.$message.success('当前版本已切换')
      })
    },
    isCurrentSubsetVersion(dataset, version) {
      if (!dataset || !version) return false
      return version.subsetType === 'TEST'
        ? Number(version.id) === Number(dataset.currentTestVersionId)
        : Number(version.id) === Number(dataset.currentTrainVersionId)
    },
    subsetTypeName(subsetType) {
      return subsetType === 'TEST' ? '测试集' : '训练集'
    },
    subsetTypeTagType(subsetType) {
      return subsetType === 'TEST' ? 'warning' : 'success'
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
      this.queryParams = { datasetName: undefined, datasetSceneId: undefined, taskScene: undefined, dataType: undefined }
      this.getList()
    },

    // ======== v2 新增方法 ========

    openPreview(dataset, version) {
      const versionId = version ? version.id
        : (dataset.currentTrainVersionId || dataset.currentTestVersionId || dataset.currentVersionId)
      if (!versionId) {
        this.$message.warning('该数据集没有当前版本，请先上传版本')
        return
      }
      const subsetType = version ? (version.subsetType || 'TRAIN')
        : (dataset.currentTrainVersionId ? 'TRAIN' : (dataset.currentTestVersionId ? 'TEST' : undefined))
      this.$router.push({
        path: '/mining/dataset/' + dataset.id + '/preview',
        query: subsetType ? { versionId, subsetType } : { versionId }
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
      return optionLabel(this.dataTypes, type)
    },
    taskSceneName(type) {
      return optionLabel(this.taskSceneOptions, type)
    },
    isValidDataType(type) {
      return !!(type && this.dataTypes.some(item => item.value === type))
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
.page-head h2,
.table-head h3 {
  margin: 0 0 6px;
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
.table-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}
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
.version-table ::v-deep .cell {
  padding-left: 12px;
  padding-right: 12px;
}
.version-table ::v-deep .el-button--text {
  padding-top: 0;
  padding-bottom: 0;
}
.version-table ::v-deep .el-button + .el-button {
  margin-left: 12px;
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
.type-hint { margin-top: 5px; color: #909399; font-size: 12px; }
.danger-text { color: var(--mono-danger); }
.dataset-archive-uploader {
  width: 100%;
  max-width: 560px;
}
.dataset-archive-uploader ::v-deep .el-upload {
  display: block;
  width: 100%;
}
.dataset-archive-uploader ::v-deep .el-upload-dragger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 152px;
  border-color: #c9d5e7;
  border-radius: 8px;
  background: #f8fbff;
  transition: border-color .18s ease, background-color .18s ease, box-shadow .18s ease;
}
.dataset-archive-uploader ::v-deep .el-upload-dragger:hover,
.dataset-archive-uploader ::v-deep .el-upload-dragger:focus {
  border-color: #0f766e;
  background: #f2fbf9;
  box-shadow: 0 8px 20px rgba(15, 118, 110, .08);
}
.dataset-archive-uploader ::v-deep .el-icon-upload {
  margin: 0 0 8px;
  color: #0f766e;
  font-size: 38px;
  line-height: 1;
}
.dataset-archive-uploader ::v-deep .el-upload__text {
  color: #1f2a44;
  font-size: 14px;
  line-height: 1.5;
}
.dataset-archive-uploader ::v-deep .el-upload__text em {
  color: #0f766e;
  font-style: normal;
  font-weight: 700;
}
.upload-drop-hint {
  margin-top: 8px;
  padding: 0 16px;
  color: #8a93a5;
  font-size: 12px;
  line-height: 1.5;
  text-align: center;
}
.dataset-archive-uploader ::v-deep .el-upload-list {
  max-width: 560px;
}
@media (max-width: 760px) {
  .mining-page { padding: 16px; }
  .page-head-main,
  .page-tools,
  .table-head,
  .version-toolbar { align-items: flex-start; flex-direction: column; }
  .dataset-name-cell { align-items: flex-start; flex-direction: column; gap: 6px; }
  .compact-query-form ::v-deep .el-select,
  .compact-query-form ::v-deep .el-input { width: 100%; }
}
</style>
