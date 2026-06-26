<template>
  <div class="app-container model-page">
    <MiningNav />

    <div class="page-toolbar">
      <el-form :model="queryParams" inline class="query-form">
        <el-form-item>
          <el-input
            v-model="queryParams.modelName"
            clearable
            prefix-icon="el-icon-search"
            placeholder="模型名称"
            @keyup.enter.native="getList"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="getList">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="success" icon="el-icon-upload2" @click="openUploadDialog">
        上传镜像
      </el-button>
    </div>

    <el-alert
      title="镜像上传后由平台统一导入并自动部署，运行成功后可在模型试验场中共享测试。"
      type="info"
      :closable="false"
      show-icon
      class="flow-tip"
    />

    <el-table :data="modelList" v-loading="loading" border>
      <el-table-column label="模型名称" min-width="220" show-overflow-tooltip>
        <template slot-scope="scope">
          <span class="model-name">{{ scope.row.modelName }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="modelType" label="模型类型" width="130">
        <template slot-scope="scope">{{ scope.row.modelType || '通用模型' }}</template>
      </el-table-column>
      <el-table-column prop="versionNo" label="版本" width="100">
        <template slot-scope="scope">{{ scope.row.versionNo || '1.0.0' }}</template>
      </el-table-column>
      <el-table-column label="运行状态" width="130">
        <template slot-scope="scope">
          <el-tag :type="statusType(scope.row.deployStatus || scope.row.status)" size="small">
            {{ statusText(scope.row.deployStatus || scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="apiUrl" label="推理接口" min-width="240" show-overflow-tooltip />
      <el-table-column label="操作" width="330" fixed="right">
        <template slot-scope="scope">
          <el-button
            v-if="scope.row.deployStatus === 'RUNNING'"
            size="mini"
            type="primary"
            @click="openTest(scope.row)"
          >
            进入试验场
          </el-button>
          <el-button
            v-if="scope.row.deployStatus === 'RUNNING'"
            size="mini"
            type="warning"
            :loading="actionId === scope.row.id"
            @click="handleStop(scope.row)"
          >
            停止
          </el-button>
          <el-button
            v-if="scope.row.deployStatus === 'STOPPED'"
            size="mini"
            type="success"
            :loading="actionId === scope.row.id"
            @click="handleStart(scope.row)"
          >
            启动
          </el-button>
          <el-button
            v-if="scope.row.deployStatus !== 'RUNNING'"
            size="mini"
            type="danger"
            @click="handleDelete(scope.row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      title="上传 Docker 镜像"
      :visible.sync="uploadDialogVisible"
      width="720px"
      :close-on-click-modal="false"
      :before-close="handleUploadDialogClose"
      @closed="resetUploadForm"
    >
        <el-steps :active="uploading ? 1 : 0" simple finish-status="success" class="upload-steps">
          <el-step title="填写镜像信息" icon="el-icon-upload" />
          <el-step title="准备镜像并部署" icon="el-icon-cpu" />
          <el-step title="健康检查" icon="el-icon-circle-check" />
        </el-steps>

      <el-form ref="uploadForm" :model="uploadForm" :rules="rules" label-width="120px">
        <el-form-item label="模型名称" prop="modelName">
          <el-input
            v-model.trim="uploadForm.modelName"
            maxlength="64"
            show-word-limit
            placeholder="填写简短名称，例如：房价线性回归"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="模型类型" prop="modelType">
              <el-input v-model="uploadForm.modelType" placeholder="例如 classification" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="版本号" prop="versionNo">
              <el-input v-model="uploadForm.versionNo" placeholder="1.0.0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="镜像来源" prop="sourceType">
          <el-radio-group v-model="uploadForm.sourceType" @change="handleSourceTypeChange">
            <el-radio-button label="ARCHIVE">上传压缩包</el-radio-button>
            <el-radio-button label="IMAGE_REF">镜像地址</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="uploadForm.sourceType === 'ARCHIVE'" label="镜像压缩包" prop="file">
          <el-upload
            ref="imageUpload"
            action="#"
            :auto-upload="false"
            :limit="1"
            accept=".tar,.tar.gz,.tgz"
            :file-list="fileList"
            :on-change="handleFile"
            :on-remove="handleFileRemove"
          >
            <el-button icon="el-icon-folder-opened">选择镜像文件</el-button>
            <div slot="tip" class="el-upload__tip">
              仅支持 docker save 生成的 .tar、.tar.gz 或 .tgz 文件。
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item v-else label="镜像地址" prop="imageRef">
          <el-input
            v-model.trim="uploadForm.imageRef"
            placeholder="例如：harbor.example.com/mining/prospecting-model:1.0.0"
          />
          <div class="el-upload__tip">
            填写 Docker 可拉取的镜像名，必须包含 tag，例如 traefik/whoami:v1.11.0。
          </div>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="容器内端口" prop="containerPort">
              <el-input-number v-model="uploadForm.containerPort" :min="1" :max="65535" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="健康检查" prop="healthCheckPath">
              <el-input v-model="uploadForm.healthCheckPath" placeholder="/health" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="推理路径" prop="predictPath">
              <el-input v-model="uploadForm.predictPath" placeholder="/predict" />
            </el-form-item>
          </el-col>
        </el-row>
        <div class="deploy-port-tip">
          这里填写镜像内部服务监听端口，不是浏览器访问端口；平台会自动映射宿主机端口。例如 traefik/whoami 使用 80，常见 FastAPI 模型服务使用 8000。
        </div>
        <el-alert
          v-if="uploadForm.sourceType === 'IMAGE_REF'"
          title="镜像地址本身不包含输入参数定义。若镜像服务未暴露 /schema 或 OpenAPI，请在下方手动填写输入 Schema，否则试验场会使用 JSON 输入框。"
          type="warning"
          :closable="false"
          show-icon
          class="schema-tip"
        />

        <el-collapse>
          <el-collapse-item title="试验场输入输出配置（可选）" name="schema">
            <el-form-item label="输入 Schema">
              <el-input v-model="uploadForm.inputSchema" type="textarea" :rows="6" placeholder="JSON Schema；为空时使用 JSON 输入框" />
            </el-form-item>
            <el-form-item label="输出 Schema">
              <el-input v-model="uploadForm.outputSchema" type="textarea" :rows="6" placeholder="JSON Schema；为空时自动解析返回 JSON" />
            </el-form-item>
          </el-collapse-item>
        </el-collapse>
      </el-form>

      <div slot="footer">
        <el-button @click="handleUploadCancel">{{ uploading ? '退出等待' : '取消' }}</el-button>
        <el-button type="primary" :loading="uploading" :disabled="uploading" @click="submitUpload">
          {{ uploading ? '正在处理并部署...' : '提交并自动部署' }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import MiningNav from '../components/MiningNav'
import {
  deleteModel,
  listModel,
  startModel,
  stopModel,
  uploadModel
} from '@/api/mining/model'

const emptyUploadForm = () => ({
  modelName: '',
  modelType: 'classification',
  versionNo: '1.0.0',
  containerPort: 8000,
  healthCheckPath: '/health',
  predictPath: '/predict',
  inputSchema: '',
  outputSchema: '',
  sourceType: 'ARCHIVE',
  imageRef: '',
  file: null
})

export default {
  name: 'MiningModel',
  components: { MiningNav },
  data() {
    return {
      loading: false,
      uploading: false,
      uploadDetached: false,
      uploadRequestId: 0,
      actionId: null,
      modelList: [],
      queryParams: { modelName: '' },
      uploadDialogVisible: false,
      uploadForm: emptyUploadForm(),
      fileList: [],
      rules: {
        modelName: [
          { required: true, message: '请输入模型名称', trigger: 'blur' },
          { validator: this.validateModelName, trigger: 'blur' }
        ],
        modelType: [{ required: true, message: '请输入模型类型', trigger: 'blur' }],
        versionNo: [{ required: true, message: '请输入版本号', trigger: 'blur' }],
        sourceType: [{ required: true, message: '请选择镜像来源', trigger: 'change' }],
        file: [{ validator: this.validateImageFile, trigger: 'change' }],
        imageRef: [{ validator: this.validateImageRef, trigger: 'blur' }],
        containerPort: [{ required: true, message: '请输入容器内端口', trigger: 'change' }],
        healthCheckPath: [{ required: true, message: '请输入健康检查路径', trigger: 'blur' }],
        predictPath: [{ required: true, message: '请输入推理路径', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    validateModelName(rule, value, callback) {
      const name = (value || '').trim()
      if (/^\[[^\]]+]\([^)]+\)$/.test(name) || /[\\/]/.test(name) || /\.(tar|tar\.gz|tgz)$/i.test(name)) {
        callback(new Error('模型名称不能填写文件路径、链接或压缩包名称'))
        return
      }
      callback()
    },
    validateImageFile(rule, value, callback) {
      if (this.uploadForm.sourceType === 'ARCHIVE' && !this.uploadForm.file) {
        callback(new Error('请选择镜像压缩包'))
        return
      }
      callback()
    },
    validateImageRef(rule, value, callback) {
      if (this.uploadForm.sourceType !== 'IMAGE_REF') {
        callback()
        return
      }
      const ref = (value || '').trim()
      if (!ref) {
        callback(new Error('请输入镜像地址'))
        return
      }
      if (ref.indexOf('://') > -1 || /[\s\\]/.test(ref)) {
        callback(new Error('镜像地址格式不正确'))
        return
      }
      const slash = ref.lastIndexOf('/')
      const colon = ref.lastIndexOf(':')
      if (colon <= slash) {
        callback(new Error('镜像地址必须包含 tag，例如 name:1.0.0'))
        return
      }
      callback()
    },
    getList() {
      this.loading = true
      listModel(this.queryParams).then(res => {
        this.modelList = res.rows || []
      }).finally(() => {
        this.loading = false
      })
    },
    resetQuery() {
      this.queryParams = { modelName: '' }
      this.getList()
    },
    openUploadDialog() {
      this.uploadDialogVisible = true
    },
    handleUploadCancel() {
      if (this.uploading) {
        this.exitUploadWaiting()
        return
      }
      this.uploadDialogVisible = false
    },
    handleUploadDialogClose(done) {
      if (this.uploading) {
        this.exitUploadWaiting(done)
        return
      }
      done()
    },
    exitUploadWaiting(done) {
      this.uploadDetached = true
      this.uploadRequestId += 1
      this.uploading = false
      this.$message.info('已退出当前等待，部署仍在后台继续，可稍后刷新列表查看状态')
      if (typeof done === 'function') {
        done()
      } else {
        this.uploadDialogVisible = false
      }
      this.getList()
    },
    handleSourceTypeChange() {
      if (this.uploadForm.sourceType === 'IMAGE_REF') {
        this.handleFileRemove()
      } else {
        this.uploadForm.imageRef = ''
      }
      this.$nextTick(() => {
        this.$refs.uploadForm && this.$refs.uploadForm.clearValidate(['file', 'imageRef'])
      })
    },
    handleFile(file, fileList) {
      const name = (file.name || '').toLowerCase()
      if (!(/\.(tar|tar\.gz|tgz)$/.test(name))) {
        this.$message.error('仅支持 .tar、.tar.gz 或 .tgz 镜像压缩包')
        this.handleFileRemove()
        return
      }
      this.uploadForm.file = file.raw
      this.fileList = fileList.slice(-1)
      if (!this.uploadForm.modelName) {
        this.uploadForm.modelName = (file.name || '')
          .replace(/\.(tar\.gz|tar|tgz)$/i, '')
          .replace(/-model$/i, '')
      }
      this.$refs.uploadForm && this.$refs.uploadForm.clearValidate('file')
    },
    handleFileRemove() {
      this.uploadForm.file = null
      this.fileList = []
      this.$refs.imageUpload && this.$refs.imageUpload.clearFiles()
    },
    submitUpload() {
      this.$refs.uploadForm.validate(valid => {
        if (!valid) return
        const data = new FormData()
        Object.keys(this.uploadForm).forEach(key => {
          if (key !== 'file' && this.uploadForm[key] !== '') data.append(key, this.uploadForm[key])
        })
        if (this.uploadForm.sourceType === 'ARCHIVE') {
          data.append('file', this.uploadForm.file)
        }
        const requestId = ++this.uploadRequestId
        this.uploadDetached = false
        this.uploading = true
        uploadModel(data, { hideErrorMessage: true }).then(() => {
          if (this.uploadDetached || requestId !== this.uploadRequestId) return
          this.$message.success('镜像已导入并部署成功')
          this.uploadDialogVisible = false
          this.getList()
        }).catch(error => {
          if (this.uploadDetached || requestId !== this.uploadRequestId) return
          this.$message.error((error && error.message) || '镜像部署失败')
        }).finally(() => {
          if (this.uploadDetached || requestId !== this.uploadRequestId) return
          this.uploading = false
        })
      })
    },
    handleStop(row) {
      this.$confirm('停止后模型将暂时无法在试验场调用，是否继续？', '停止模型', {
        type: 'warning'
      }).then(() => {
        this.actionId = row.id
        return stopModel(row.id)
      }).then(() => {
        this.$message.success('模型已停止')
        this.getList()
      }).finally(() => {
        this.actionId = null
      })
    },
    handleStart(row) {
      this.actionId = row.id
      startModel(row.id).then(() => {
        this.$message.success('模型已启动')
        this.getList()
      }).finally(() => {
        this.actionId = null
      })
    },
    handleDelete(row) {
      this.$confirm('确认删除模型“' + (row.modelName || row.id) + '”吗？', '删除模型', {
        type: 'warning'
      }).then(() => deleteModel(row.id)).then(() => {
        this.$message.success('删除成功')
        this.getList()
      }).catch(() => {})
    },
    openTest(row) {
      this.$router.push({ path: '/mining/model-test', query: { modelId: row.id } })
    },
    resetUploadForm() {
      this.uploadForm = emptyUploadForm()
      this.fileList = []
      this.$nextTick(() => {
        this.$refs.uploadForm && this.$refs.uploadForm.clearValidate()
        this.$refs.imageUpload && this.$refs.imageUpload.clearFiles()
      })
    },
    statusText(status) {
      const map = {
        UPLOADED: '已上传',
        IMPORTING: '导入中',
        IMAGE_READY: '镜像就绪',
        DEPLOYING: '部署中',
        RUNNING: '运行中',
        STOPPED: '已停止',
        DEPLOY_FAILED: '部署失败',
        IMPORT_FAILED: '导入失败'
      }
      return map[status] || status || '未知'
    },
    statusType(status) {
      if (status === 'RUNNING') return 'success'
      if (status === 'STOPPED') return 'info'
      if (/FAILED/.test(status || '')) return 'danger'
      return 'warning'
    }
  }
}
</script>

<style scoped>
.model-page { background: #f5f7fb; min-height: calc(100vh - 84px); }
.page-toolbar { display: flex; align-items: flex-start; justify-content: space-between; gap: 16px; }
.query-form { margin-bottom: 0; }
.flow-tip { margin: 4px 0 16px; }
.schema-tip { margin: 0 0 14px 120px; }
.upload-steps { margin-bottom: 22px; }
.el-upload__tip { color: #8a93a5; line-height: 1.6; }
.deploy-port-tip {
  margin: -8px 0 14px 120px;
  color: #8a93a5;
  font-size: 12px;
  line-height: 1.6;
}
.model-name {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
