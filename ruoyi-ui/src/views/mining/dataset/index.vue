<template>
  <div class="mining-page">
    <MiningNav />

    <section class="page-head">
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
    </section>

    <section class="filter-card">
      <el-form :inline="true" size="small" class="query-form">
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
          <el-input v-model="queryParams.datasetName" clearable placeholder="数据集名称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="getList">查询</el-button>
          <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </section>

    <section class="table-card">
      <div class="table-head">
        <div>
          <h3>数据集列表</h3>
          <p>展开数据集可查看历史版本、上传新版本、预览或下载版本文件。</p>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="datasetList"
        border
        class="mining-table"
        row-key="id"
        @expand-change="handleExpand"
      >
        <el-table-column type="expand" width="48">
          <template slot-scope="scope">
            <div class="version-panel">
              <div class="version-toolbar">
                <div>
                  <strong>版本记录</strong>
                  <span>当前版本：{{ scope.row.currentVersionNo || '-' }}</span>
                </div>
                <div>
                  <el-button
                    size="mini"
                    icon="el-icon-edit"
                    v-hasPermi="['mining:dataset:edit']"
                    @click="openTypeDialog(scope.row)"
                  >
                    修改数据类型
                  </el-button>
                  <el-button
                    size="mini"
                    type="primary"
                    icon="el-icon-upload2"
                    v-hasPermi="['mining:dataset:upload']"
                    @click="openVersionDialog(scope.row)"
                  >
                    上传新版本
                  </el-button>
                  <el-button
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
                    <el-button type="text" icon="el-icon-view" @click="openPreview(scope.row, versionScope.row)">
                      预览
                    </el-button>
                    <el-button type="text" icon="el-icon-download" @click="downloadVersionFile(versionScope.row)">
                      下载
                    </el-button>
                    <el-button
                      v-if="versionScope.row.id !== scope.row.currentVersionId"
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
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数据集名称" prop="datasetName" min-width="190" />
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
              {{ scope.row.status || '待维护' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" prop="updatedTime" width="180">
          <template slot-scope="scope">
            {{ scope.row.updatedTime || scope.row.updateTime || scope.row.createTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" icon="el-icon-view"
              @click="openPreview(scope.row)">
              预览
            </el-button>
            <el-button type="text" icon="el-icon-download"
              @click="downloadVersion(scope.row)">
              下载
            </el-button>
            <el-button type="text" icon="el-icon-delete" class="danger-text"
              v-hasPermi="['mining:dataset:remove']"
              @click="handleDeleteDataset(scope.row)">
              归档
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

    <el-dialog title="修改数据类型" :visible.sync="typeDialogVisible" width="420px" append-to-body>
      <el-select v-model="editDataType" placeholder="请选择数据类型" style="width: 100%">
        <el-option v-for="item in dataTypes" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <div slot="footer">
        <el-button size="small" @click="typeDialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" :loading="typeSaving" @click="saveDataType">保存</el-button>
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
import MiningNav from '../components/MiningNav'
import {
  addDataset,
  deleteDataset,
  deleteDatasetVersion,
  listDataset,
  listDatasetVersions,
  setCurrentDatasetVersion,
  updateDataset,
  uploadDatasetVersion,
  getVersionDownloadUrl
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
  components: { MiningNav },
  data() {
    return {
      loading: false,
      queryParams: { dataType: undefined, datasetName: undefined },
      datasetList: [],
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
      typeDialogVisible: false,
      typeSaving: false,
      editDataset: null,
      editDataType: '',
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
  created() {
    this.loadScenes()
    this.getList()
  },
  methods: {
    getList() {
      this.loading = true
      listDataset(this.queryParams).then(res => {
        const rows = res.rows || res.data || []
        this.datasetList = rows.filter(item => item.status !== 'DELETED').map(item => ({
          ...item,
          versions: [],
          versionLoading: false
        }))
      }).finally(() => { this.loading = false })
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
      this.$confirm('确认删除场景“' + item.sceneName + '”吗？', '提示', {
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
          this.$message.success('数据集已上传，初始版本为 v1.0')
          this.uploadDialogVisible = false
          this.getList()
        }).finally(() => { this.uploading = false })
      })
    },
    handleExpand(row, expandedRows) {
      if (expandedRows.some(item => item.id === row.id)) this.loadVersions(row)
    },
    loadVersions(row) {
      this.$set(row, 'versionLoading', true)
      listDatasetVersions(row.id).then(res => {
        this.$set(row, 'versions', res.data || [])
      }).finally(() => { this.$set(row, 'versionLoading', false) })
    },
    openVersionDialog(row) {
      this.activeDataset = row
      this.versionFileList = []
      // 先确保 versions 已加载，再计算下一版本号
      const versions = row.versions || []
      if (versions.length === 0) {
        // 尚未展开过行，先加载版本再打开弹窗
        listDatasetVersions(row.id).then(res => {
          const loaded = res.data || []
          this.$set(row, 'versions', loaded)
          const nextIndex = loaded.length
          this.versionForm = { versionNo: 'v1.' + nextIndex, remark: '', file: null }
          this.versionDialogVisible = true
          this.$nextTick(() => {
            if (this.$refs.versionForm) this.$refs.versionForm.clearValidate()
            if (this.$refs.versionUpload) this.$refs.versionUpload.clearFiles()
          })
        })
        return
      }
      const nextIndex = versions.length
      this.versionForm = { versionNo: 'v1.' + nextIndex, remark: '', file: null }
      this.versionDialogVisible = true
      this.$nextTick(() => {
        if (this.$refs.versionForm) this.$refs.versionForm.clearValidate()
        if (this.$refs.versionUpload) this.$refs.versionUpload.clearFiles()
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
          this.$message.success('新版本已上传并设为当前版本')
          this.versionDialogVisible = false
          this.loadVersions(this.activeDataset)
          this.getList()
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
      this.$confirm('确认删除版本“' + version.versionNo + '”吗？文件记录将保留。', '提示', {
        type: 'warning'
      }).then(() => deleteDatasetVersion(dataset.id, version.id))
        .then(() => {
          this.loadVersions(dataset)
          this.$message.success('版本已删除')
        }).catch(() => {})
    },
    handleDeleteDataset(row) {
      this.$confirm('确认归档数据集“' + row.datasetName + '”吗？历史版本和文件不会删除。', '提示', {
        type: 'warning'
      }).then(() => deleteDataset(row.id))
        .then(() => {
          this.datasetList = this.datasetList.filter(item => item.id !== row.id)
          this.$message.success('数据集已归档')
        }).catch(() => {})
    },
    openTypeDialog(row) {
      this.editDataset = row
      this.editDataType = row.dataType || 'OTHER'
      this.typeDialogVisible = true
    },
    saveDataType() {
      if (!this.editDataset || !this.editDataType) return
      this.typeSaving = true
      updateDataset({ id: this.editDataset.id, dataType: this.editDataType }).then(() => {
        this.editDataset.dataType = this.editDataType
        this.editDataset.dataTypeSource = 'MANUAL'
        this.typeDialogVisible = false
        this.$message.success('数据类型已修改')
      }).finally(() => { this.typeSaving = false })
    },
    resetQuery() {
      this.queryParams = { dataType: undefined, datasetName: undefined }
      this.getList()
    },

    // ======== v2 新增方法 ========

    // 跳转到预览页（统一入口：外层传 dataset，展开面板传 dataset + version）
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

    // 下载当前版本的完整 ZIP（外层表格用）
    downloadVersion(row) {
      const versionId = row.currentVersionId
      if (!versionId) {
        this.$message.warning('该数据集没有当前版本')
        return
      }
      window.open(getVersionDownloadUrl(row.id, versionId), '_blank')
    },

    // 下载指定版本的文件（展开面板内用）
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
        DISABLED: 'info',
        DELETED: 'danger'
      }
      return map[status] || 'info'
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
.filter-card,
.table-card {
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35, 43, 74, .06);
}
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 24px 26px;
  background: linear-gradient(135deg, #fff 0%, #f5f2ff 60%, #eef8ff 100%);
}
.eyebrow {
  display: inline-flex;
  padding: 5px 10px;
  border-radius: 8px;
  background: rgba(104, 91, 238, .1);
  color: #6554e8;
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
.filter-card { margin-top: 16px; padding: 18px 18px 0; }
.query-form { display: flex; flex-wrap: wrap; align-items: center; }
.table-card { margin-top: 16px; padding: 18px; }
.table-head { margin-bottom: 14px; }
.mining-table { width: 100%; }
.version-panel { padding: 12px 16px 18px; background: #f8fafc; }
.version-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
}
.version-toolbar span { margin-left: 14px; color: #667085; font-size: 12px; }
.scene-delete { float: right; margin-top: 11px; color: #f56c6c; }
.scene-add-option { color: #409eff; font-weight: 600; border-top: 1px solid #ebeef5; }
.type-hint { margin-top: 5px; color: #909399; font-size: 12px; }
.danger-text { color: var(--mono-danger); }
@media (max-width: 760px) {
  .mining-page { padding: 16px; }
  .page-head,
  .version-toolbar { align-items: flex-start; flex-direction: column; }
}
</style>
