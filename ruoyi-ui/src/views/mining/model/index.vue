<template>
  <div class="mining-page model-page">
    <section class="page-head">
      <div class="page-head-main">
        <div>
          <div class="eyebrow">模型库</div>
          <h2>推理模型管理</h2>
          <p>统一维护模型镜像、使用场景、运行状态、推理接口和试验场入口。</p>
        </div>
        <el-button type="primary" icon="el-icon-upload2" @click="openUploadDialog">
          上传镜像
        </el-button>
      </div>

      <div class="page-tools">
        <el-form :model="queryParams" inline size="small" class="query-form compact-query-form" @submit.native.prevent>
          <el-form-item label="关键词">
            <el-input
              v-model="queryParams.modelName"
              clearable
              prefix-icon="el-icon-search"
              placeholder="模型名称"
              @keyup.enter.native="getList"
            />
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
          <h3>模型列表</h3>
          <p>镜像上传后由平台统一导入并自动部署，运行成功后可在模型试验场中共享测试。</p>
        </div>
      </div>

      <el-table :data="modelList" v-loading="loading" border class="mining-table">
        <el-table-column label="模型名称" min-width="220" show-overflow-tooltip>
          <template slot-scope="scope">
            <span class="model-name">{{ scope.row.modelName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="datasetSceneName" label="使用场景" width="150">
          <template slot-scope="scope">{{ scope.row.datasetSceneName || '通用场景' }}</template>
        </el-table-column>
        <el-table-column prop="versionNo" label="版本" width="100">
          <template slot-scope="scope">{{ scope.row.versionNo || '1.0.0' }}</template>
        </el-table-column>
        <el-table-column label="运行状态" width="130">
          <template slot-scope="scope">
            <el-tooltip
              :content="statusReason(scope.row)"
              placement="top"
              :disabled="!statusReason(scope.row)"
            >
              <el-tag :type="statusType(effectiveStatus(scope.row))" size="small">
                {{ statusText(effectiveStatus(scope.row)) }}
              </el-tag>
            </el-tooltip>
          </template>
        </el-table-column>
        <el-table-column prop="apiUrl" label="推理接口" min-width="240" show-overflow-tooltip />
        <el-table-column label="操作" width="330" fixed="right">
          <template slot-scope="scope">
            <el-button
              v-if="effectiveStatus(scope.row) === 'RUNNING'"
              size="mini"
              type="primary"
              @click="openTest(scope.row)"
            >
              进入试验场
            </el-button>
            <el-button
              v-if="effectiveStatus(scope.row) === 'RUNNING'"
              size="mini"
              type="warning"
              :loading="actionId === scope.row.id"
              @click="handleStop(scope.row)"
            >
              停止
            </el-button>
            <el-button
              v-if="effectiveStatus(scope.row) === 'STOPPED'"
              size="mini"
              type="success"
              :loading="actionId === scope.row.id"
              @click="handleStart(scope.row)"
            >
              启动
            </el-button>
            <el-button
              v-if="effectiveStatus(scope.row) !== 'RUNNING'"
              size="mini"
              type="danger"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      title="上传 Docker 镜像"
      :visible.sync="uploadDialogVisible"
      width="860px"
      :close-on-click-modal="false"
      :before-close="handleUploadDialogClose"
      @closed="resetUploadForm"
    >
        <el-steps :active="uploading ? 1 : 0" simple finish-status="success" class="upload-steps">
          <el-step title="填写部署信息" icon="el-icon-edit" />
          <el-step title="校验并部署" icon="el-icon-cpu" />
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
        <el-form-item label="模型简介">
          <el-input
            v-model.trim="uploadForm.description"
            type="textarea"
            :rows="3"
            maxlength="300"
            show-word-limit
            placeholder="简要说明模型用途、适用数据或调用注意事项"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="使用场景" prop="datasetSceneId">
              <el-select
                v-model="uploadForm.datasetSceneId"
                placeholder="请选择模型使用场景"
                style="width: 100%"
              >
                <el-option
                  v-for="item in scenes"
                  :key="item.id"
                  :label="item.sceneName"
                  :value="item.id"
                />
              </el-select>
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
            <el-radio-button label="ARCHIVE">上传镜像包</el-radio-button>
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
            placeholder="例如：yolov8-40:1.0.0 或 registry/project/name:1.0.0"
          />
          <div class="el-upload__tip">
            支持本地镜像名或远程镜像地址，必须包含 tag；本地镜像需已 docker load。
          </div>
        </el-form-item>
        <el-collapse class="advanced-upload-config">
          <el-collapse-item title="高级部署配置" name="deploy">
        <el-row :gutter="18">
          <el-col :span="8">
            <el-form-item label="CPU 核数" prop="cpuLimit">
              <el-input-number
                class="full-input"
                v-model="uploadForm.cpuLimit"
                :min="0.1"
                :max="128"
                :step="0.5"
                :precision="1"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="内存大小" prop="memoryLimit">
              <el-select v-model="uploadForm.memoryLimit" class="full-input" allow-create filterable>
                <el-option label="2G" value="2g" />
                <el-option label="4G" value="4g" />
                <el-option label="8G" value="8g" />
                <el-option label="16G" value="16g" />
                <el-option label="32G" value="32g" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="容器内端口" prop="containerPort">
              <el-input-number class="full-input" v-model="uploadForm.containerPort" :min="1" :max="65535" controls-position="right" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="24">
            <el-form-item label="GPU 设备" prop="gpuDeviceIds">
              <div class="gpu-field-head">
                <span>选择模型容器可使用的 GPU</span>
                <el-button type="text" icon="el-icon-setting" @click="openGpuResourcePage">GPU 配置</el-button>
              </div>
              <el-checkbox-group v-model="uploadForm.gpuDeviceIds" @change="handleGpuSelectionChange">
                <el-checkbox
                  v-for="item in gpuResources"
                  :key="item.id"
                  :label="item.dockerDeviceId"
                  class="gpu-option"
                >
                  {{ gpuOptionLabel(item) }}
                </el-checkbox>
              </el-checkbox-group>
              <div v-if="!gpuResources.length" class="gpu-empty-tip">
                暂无启用 GPU。请先在系统管理的 GPU资源管理中检测并启用 GPU。
              </div>
              <div class="el-upload__tip">
                只展示已启用 GPU；提交后系统会自动绑定对应设备，未勾选则不启用 GPU。
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="12">
            <el-form-item label="健康检查" prop="healthCheckPath">
              <el-input v-model="uploadForm.healthCheckPath" placeholder="/health" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="推理路径" prop="predictPath">
              <el-input v-model.trim="uploadForm.predictPath" placeholder="/predict" />
              <div class="el-upload__tip">
                填写容器内 HTTP 服务的推理接口路径，例如 /predict；平台会结合容器内端口发起请求。
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="18">
          <el-col :span="8">
            <el-form-item label="请求方法" prop="predictMethod">
              <el-select v-model="uploadForm.predictMethod" style="width: 100%">
                <el-option label="POST" value="POST" />
                <el-option label="GET" value="GET" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <el-form-item label="请求头" prop="predictHeaders">
              <el-input
                v-model="uploadForm.predictHeaders"
                type="textarea"
                :rows="3"
                placeholder='JSON，例如 {"Content-Type":"application/json"}'
              />
            </el-form-item>
          </el-col>
        </el-row>
        <div class="deploy-port-tip">
          这里填写镜像内部服务监听端口，不是浏览器访问端口；平台会自动映射宿主机端口。例如 traefik/whoami 使用 80，常见 FastAPI 模型服务使用 8000。
        </div>
          </el-collapse-item>
          <el-collapse-item title="试验场输入输出配置（可选）" name="schema">
        <el-alert
          v-if="uploadForm.sourceType === 'IMAGE_REF'"
          title="镜像地址本身不包含输入参数定义。若镜像服务未暴露 /schema 或 OpenAPI，请在下方手动填写输入 Schema，否则试验场会使用 JSON 输入框。"
          type="warning"
          :closable="false"
          show-icon
          class="schema-tip"
        />
            <el-form-item label="输入输出模板" prop="taskType" class="schema-template-field">
              <el-select v-model="uploadForm.taskType" style="width: 100%" @change="handleTaskTypeChange">
                <el-option
                  v-for="item in taskOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                >
                  <span>{{ item.label }}</span>
                  <span class="task-option-desc">{{ item.description }}</span>
                </el-option>
              </el-select>
              <div class="el-upload__tip">
                平台会优先读取模型服务 /schema 或 /openapi.json；也可选择模板生成试验场输入输出。
              </div>
            </el-form-item>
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
        <el-button @click="handleUploadCancel">{{ uploading ? '关闭' : '取消' }}</el-button>
        <el-button type="primary" :loading="uploading" :disabled="uploading" @click="submitUpload">
          {{ uploading ? '正在提交...' : '提交并自动部署' }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  deleteModel,
  listModel,
  startModel,
  stopModel,
  uploadModel
} from '@/api/mining/model'
import { listDatasetScenes } from '@/api/mining/datasetScene'
import { listEnabledGpu } from '@/api/system/gpu'
import { MODEL_TASK_OPTIONS, clonePreset } from '@/views/mining/model-test/presets'

const emptyUploadForm = () => ({
  modelName: '',
  description: '',
  datasetSceneId: undefined,
  versionNo: '1.0.0',
  cpuLimit: 1,
  memoryLimit: '2g',
  gpuCount: 0,
  gpuDeviceIds: [],
  containerPort: 8000,
  healthCheckPath: '/health',
  predictPath: '/predict',
  predictMethod: 'POST',
  predictHeaders: '',
  taskType: 'auto',
  inputSchema: '',
  outputSchema: '',
  sourceType: 'ARCHIVE',
  imageRef: '',
  file: null
})

export default {
  name: 'MiningModel',
  data() {
    return {
      loading: false,
      uploading: false,
      uploadDetached: false,
      uploadRequestId: 0,
      actionId: null,
      modelList: [],
      scenes: [],
      gpuResources: [],
      taskOptions: MODEL_TASK_OPTIONS,
      queryParams: { modelName: '' },
      uploadDialogVisible: false,
      uploadForm: emptyUploadForm(),
      fileList: [],
      autoRefreshTimer: null,
      autoRefreshInterval: 3000,
      rules: {
        modelName: [
          { required: true, message: '请输入模型名称', trigger: 'blur' },
          { validator: this.validateModelName, trigger: 'blur' }
        ],
        datasetSceneId: [{ required: true, message: '请选择模型使用场景', trigger: 'change' }],
        versionNo: [{ required: true, message: '请输入版本号', trigger: 'blur' }],
        taskType: [{ required: true, message: '请选择输入输出模板', trigger: 'change' }],
        sourceType: [{ required: true, message: '请选择镜像来源', trigger: 'change' }],
        file: [{ validator: this.validateImageFile, trigger: 'change' }],
        cpuLimit: [{ required: true, message: '请选择CPU数量', trigger: 'change' }],
        memoryLimit: [
          { required: true, message: '请选择内存大小', trigger: 'change' },
          { validator: this.validateMemoryLimit, trigger: 'change' }
        ],
        imageRef: [
          { validator: this.validateImageRef, trigger: 'blur' }
        ],
        predictPath: [
          { required: true, message: '请输入推理路径', trigger: 'blur' },
          { validator: this.validatePredictPath, trigger: 'blur' }
        ],
        predictMethod: [{ required: true, message: '请选择请求方法', trigger: 'change' }]
      }
    }
  },
  created() {
    this.loadScenes()
    this.loadGpuResources()
    this.getList()
    this.openUploadFromRoute()
  },
  beforeDestroy() {
    this.stopAutoRefresh()
  },
  watch: {
    '$route.query.openUpload'() {
      this.openUploadFromRoute()
    }
  },
  methods: {
    loadScenes() {
      return listDatasetScenes().then(res => {
        this.scenes = res.data || []
        if (!this.uploadForm.datasetSceneId) {
          const general = this.scenes.find(item => item.sceneCode === 'GENERAL')
          this.uploadForm.datasetSceneId = general ? general.id : undefined
        }
      })
    },
    loadGpuResources() {
      return listEnabledGpu().then(res => {
        this.gpuResources = res.data || []
      }).catch(() => {
        this.gpuResources = []
      })
    },
    gpuOptionLabel(item) {
      const memory = item.gpuMemory ? ' ' + item.gpuMemory : ''
      return item.gpuNo + '号 GPU - ' + item.gpuModel + memory
    },
    handleGpuSelectionChange(value) {
      this.uploadForm.gpuCount = (value || []).length
    },
    openGpuResourcePage() {
      this.uploadDialogVisible = false
      this.$router.push({ path: '/system/gpu', query: { from: 'modelDeploy' } })
    },
    openUploadFromRoute() {
      if (this.$route.query.openUpload === '1') {
        this.$nextTick(() => {
          this.openUploadDialog()
          this.$router.replace({ path: this.$route.path, query: {} })
        })
      }
    },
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
        callback(new Error('镜像地址必须包含 tag，例如 yolov8-40:1.0.0'))
        return
      }
      callback()
    },
    validateMemoryLimit(rule, value, callback) {
      const memory = (value || '').trim().toLowerCase()
      if (!memory) {
        callback()
        return
      }
      if (!/^[1-9][0-9]*(m|g|mi|gi)$/.test(memory)) {
        callback(new Error('内存大小格式应为 512m、2g 或 4gi'))
        return
      }
      callback()
    },
    validatePredictPath(rule, value, callback) {
      const path = (value || '').trim()
      if (!path) {
        callback()
        return
      }
      if (path.indexOf('://') > -1 || !path.startsWith('/') || path.startsWith('//') || /\s/.test(path)) {
        callback(new Error('推理路径必须是以 / 开头的 HTTP 接口路径，例如 /predict'))
        return
      }
      callback()
    },
    getList(silent) {
      const silentRefresh = silent === true
      if (silentRefresh && this.loading) return Promise.resolve()
      if (!silentRefresh) {
        this.loading = true
      }
      return listModel(this.queryParams).then(res => {
        this.modelList = res.rows || []
        this.updateAutoRefresh()
      }).finally(() => {
        if (!silentRefresh) {
          this.loading = false
        }
      })
    },
    updateAutoRefresh() {
      if ((this.modelList || []).some(row => this.isAutoRefreshStatus(this.effectiveStatus(row)))) {
        this.startAutoRefresh()
      } else {
        this.stopAutoRefresh()
      }
    },
    isAutoRefreshStatus(status) {
      return ['UPLOADED', 'IMPORTING', 'IMAGE_BUILDING', 'BUILDING', 'PUSHING', 'PUSHED', 'IMAGE_READY', 'DEPLOYING'].includes(status)
    },
    startAutoRefresh() {
      if (this.autoRefreshTimer) return
      this.autoRefreshTimer = setInterval(() => {
        this.getList(true)
      }, this.autoRefreshInterval)
    },
    stopAutoRefresh() {
      if (!this.autoRefreshTimer) return
      clearInterval(this.autoRefreshTimer)
      this.autoRefreshTimer = null
    },
    resetQuery() {
      this.queryParams = { modelName: '' }
      this.getList()
    },
    openUploadDialog() {
      this.loadGpuResources()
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
    handleTaskTypeChange() {
      this.applyTaskPreset()
    },
    applyTaskPreset() {
      if (this.uploadForm.taskType === 'auto') {
        this.uploadForm.inputSchema = ''
        this.uploadForm.outputSchema = ''
        return
      }
      const preset = clonePreset(this.uploadForm.taskType)
      this.uploadForm.inputSchema = JSON.stringify(preset.inputSchema || {}, null, 2)
      this.uploadForm.outputSchema = JSON.stringify(preset.outputSchema || {}, null, 2)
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
        this.applyTaskPreset()
        this.uploadForm.gpuCount = (this.uploadForm.gpuDeviceIds || []).length
        const data = new FormData()
        Object.keys(this.uploadForm).forEach(key => {
          if (Array.isArray(this.uploadForm[key])) {
            if (this.uploadForm[key].length > 0) {
              data.append(key, this.uploadForm[key].join(','))
            }
            return
          }
          if (key !== 'file' && this.uploadForm[key] !== '' && this.uploadForm[key] !== undefined && this.uploadForm[key] !== null) {
            data.append(key, this.uploadForm[key])
          }
        })
        if (this.uploadForm.sourceType === 'ARCHIVE') {
          data.append('file', this.uploadForm.file)
        }
        const requestId = ++this.uploadRequestId
        this.uploadDetached = false
        this.uploading = true
        this.uploadDialogVisible = false
        this.$message.info('已提交后台部署任务，列表将自动刷新状态')
        this.getList(true)
        this.startAutoRefresh()
        uploadModel(data).then(() => {
          if (this.uploadDetached || requestId !== this.uploadRequestId) return
          this.$message.success('部署任务已受理')
          this.getList(true)
          this.startAutoRefresh()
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
      const general = this.scenes.find(item => item.sceneCode === 'GENERAL')
      this.uploadForm.datasetSceneId = general ? general.id : undefined
      this.$nextTick(() => {
        this.$refs.uploadForm && this.$refs.uploadForm.clearValidate()
        this.$refs.imageUpload && this.$refs.imageUpload.clearFiles()
      })
    },
    statusText(status) {
      const map = {
        UPLOADED: '已上传',
        IMPORTING: '导入中',
        IMAGE_BUILDING: '镜像构建中',
        BUILDING: '镜像构建中',
        PUSHING: '镜像推送中',
        PUSHED: '镜像已推送',
        IMAGE_READY: '镜像就绪',
        DEPLOYING: '部署中',
        RUNNING: '运行中',
        STOPPED: '已停止',
        BUILD_FAILED: '构建失败',
        DEPLOY_FAILED: '部署失败',
        IMPORT_FAILED: '导入失败'
      }
      return map[status] || status || '未知'
    },
    effectiveStatus(row) {
      if (!row) return ''
      const primaryStatuses = ['IMPORTING', 'IMPORT_FAILED', 'IMAGE_BUILDING', 'BUILDING', 'PUSHING', 'PUSHED', 'IMAGE_READY', 'BUILD_FAILED']
      if (primaryStatuses.includes(row.status)) return row.status
      return row.deployStatus || row.status || row.imageStatus
    },
    statusReason(row) {
      if (!row) return ''
      const status = this.effectiveStatus(row)
      if (status === 'BUILD_FAILED') return row.buildFailReason || row.imageFailReason || row.deployFailReason || ''
      if (status === 'DEPLOY_FAILED') return row.deployFailReason || row.buildFailReason || row.imageFailReason || ''
      return row.buildFailReason || row.imageFailReason || row.deployFailReason || ''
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
.table-head h3 {
  margin-top: 0;
  font-size: 16px;
}
.page-head p,
.table-head p {
  margin: 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.7;
}
.page-tools {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px solid #e7eaf3;
}
.query-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  margin-bottom: 0;
}
.compact-query-form {
  gap: 4px 8px;
}
.compact-query-form ::v-deep .el-form-item {
  margin-right: 0;
  margin-bottom: 0;
}
.compact-query-form ::v-deep .el-input {
  width: 220px;
}
.table-card {
  margin-top: 16px;
  padding: 18px;
}
.table-head {
  margin-bottom: 14px;
}
.mining-table {
  width: 100%;
}
.schema-tip { margin: 0 0 14px 120px; }
.schema-template-field {
  margin-bottom: 18px;
}
.upload-steps { margin-bottom: 22px; }
.full-input { width: 100%; }
.gpu-field-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
  color: #606266;
  font-size: 13px;
  line-height: 1.4;
}
.gpu-option {
  margin: 0 16px 10px 0;
}
.gpu-empty-tip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  color: #8a93a5;
  background: #fafafa;
}
.el-upload__tip { color: #8a93a5; line-height: 1.6; }
.deploy-port-tip {
  margin: -8px 0 14px 120px;
  color: #8a93a5;
  font-size: 12px;
  line-height: 1.6;
}
::v-deep .el-dialog__body { overflow-x: hidden; }
.model-name {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
@media (max-width: 760px) {
  .mining-page { padding: 16px; }
  .page-head-main,
  .page-tools { align-items: flex-start; flex-direction: column; }
  .gpu-field-head { align-items: flex-start; flex-direction: column; }
  .compact-query-form,
  .compact-query-form ::v-deep .el-form-item,
  .compact-query-form ::v-deep .el-input { width: 100%; }
}
</style>
