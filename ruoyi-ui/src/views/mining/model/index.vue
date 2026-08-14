<template>
  <div class="mining-page model-page">
    <section class="page-head">
      <div class="page-head-main">
        <div>
          <h2>推理模型管理</h2>
          <p>推理模型管理是平台的模型资产库，用于统一维护可部署、可调用模型的来源镜像、专业类别、运行状态、推理接口和试验场入口。</p>
        </div>
        <el-button type="primary" icon="el-icon-upload2" @click="openUploadDialog">
          上传镜像
        </el-button>
      </div>

      <div class="page-tools">
        <el-form :model="queryParams" inline size="small" class="query-form compact-query-form" @submit.native.prevent>
          <el-form-item label="专业">
            <el-select v-model="queryParams.datasetSceneId" clearable placeholder="全部专业" @change="getList">
              <el-option
                v-for="item in professionalScenes"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="场景">
            <el-select v-model="queryParams.taskScene" clearable placeholder="全部场景" @change="getList">
              <el-option
                v-for="item in taskSceneOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="类别">
            <el-select v-model="queryParams.modelType" clearable placeholder="全部类别" @change="getList">
              <el-option
                v-for="item in modelCategories"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="名称">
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
        <el-table-column prop="containerName" label="容器名称" min-width="180" show-overflow-tooltip>
          <template slot-scope="scope">{{ scope.row.containerName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="datasetSceneName" label="专业" width="120">
          <template slot-scope="scope">{{ scope.row.datasetSceneName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="taskScene" label="场景" width="120">
          <template slot-scope="scope">{{ taskSceneLabel(scope.row.taskScene) }}</template>
        </el-table-column>
        <el-table-column prop="modelType" label="类别" width="110">
          <template slot-scope="scope">{{ categoryName(scope.row.modelType) }}</template>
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
        <el-table-column label="操作" width="420" fixed="right">
          <template slot-scope="scope">
            <template v-if="isLocalUploading(scope.row)">
              <el-button
                size="mini"
                type="warning"
                @click="handleCancelUpload(scope.row)"
              >
                取消上传
              </el-button>
              <el-button
                size="mini"
                type="danger"
                @click="handleRemoveUploadProcess(scope.row)"
              >
                删除进程
              </el-button>
            </template>
            <template v-else-if="isLocalUploadFailed(scope.row)">
              <el-tooltip :content="statusReason(scope.row)" placement="top" :disabled="!statusReason(scope.row)">
                <span class="operation-fail-reason">{{ statusReason(scope.row) || '上传失败' }}</span>
              </el-tooltip>
              <el-button
                size="mini"
                type="danger"
                @click="handleRemoveUploadProcess(scope.row)"
              >
                删除进程
              </el-button>
            </template>
            <template v-else>
            <el-button
              v-if="effectiveStatus(scope.row) === 'RUNNING'"
              size="mini"
              type="primary"
              @click="openTest(scope.row)"
            >
              进入试验场
            </el-button>
            <el-tooltip :content="containerFileTip(scope.row)" placement="top" :disabled="canViewContainerFiles(scope.row)">
              <span class="operation-button-wrap">
                <el-button
                  size="mini"
                  type="info"
                  icon="el-icon-folder-opened"
                  :disabled="!canViewContainerFiles(scope.row)"
                  @click="openContainerFiles(scope.row)"
                >
                  查看文件
                </el-button>
              </span>
            </el-tooltip>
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
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      title="容器文件"
      :visible.sync="containerFileOpen"
      width="760px"
      append-to-body
      @closed="resetContainerFiles"
    >
      <div class="container-file-panel" v-loading="containerFileLoading">
        <div class="container-file-summary">
          <div>
            <div class="container-file-label">容器名称</div>
            <div class="container-file-path">{{ containerFileRow && containerFileRow.containerName ? containerFileRow.containerName : '-' }}</div>
          </div>
          <el-button size="mini" icon="el-icon-refresh" :loading="containerFileLoading" @click="refreshContainerFiles">刷新</el-button>
        </div>
        <div class="container-file-current">
          当前目录：{{ containerFileCurrentPath || '/' }}
          <el-tag v-if="containerFileTruncated" size="mini" type="warning">仅展示前 500 项</el-tag>
        </div>
        <el-tree
          ref="containerFileTree"
          :key="containerFileTreeKey"
          class="container-file-tree"
          lazy
          node-key="path"
          :data="containerFileTree"
          :props="containerFileTreeProps"
          :load="loadContainerFileNode"
          :render-content="renderContainerFileNode"
        />
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="containerFileOpen = false">关闭</el-button>
      </div>
    </el-dialog>

    <el-dialog
      title="新增 / 部署模型"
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
            <el-form-item label="专业" prop="datasetSceneId">
              <el-select v-model="uploadForm.datasetSceneId" placeholder="请选择专业" style="width: 100%">
                <el-option
                  v-for="item in professionalScenes"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="场景" prop="taskScene">
              <el-select v-model="uploadForm.taskScene" placeholder="请选择场景" style="width: 100%" @change="handleTaskSceneChange">
                <el-option
                  v-for="item in taskSceneOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="类别" prop="modelType">
              <el-select v-model="uploadForm.modelType" placeholder="请选择类别" style="width: 100%">
                <el-option
                  v-for="item in modelCategories"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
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
          <el-radio-group v-model="uploadForm.sourceType" :disabled="imageArchiveValidating" @change="handleSourceTypeChange">
            <el-radio-button label="ARCHIVE">上传镜像包</el-radio-button>
            <el-radio-button label="IMAGE_REF">镜像地址</el-radio-button>
            <el-radio-button label="ALGORITHM_ARTIFACT">平台算法产物部署</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="uploadForm.sourceType === 'ARCHIVE'" label="镜像压缩包" prop="file">
          <el-upload
            ref="imageUpload"
            class="model-archive-uploader"
            drag
            action="#"
            :auto-upload="false"
            :limit="1"
            accept=".tar,.tar.gz,.tgz"
            :file-list="fileList"
            :on-change="handleFile"
            :on-remove="handleFileRemove"
            :disabled="imageArchiveValidating"
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              将镜像文件拖到这里，或 <em>点击选择</em>
            </div>
            <div class="upload-drop-hint">
              支持 docker save 生成的 .tar、.tar.gz 或 .tgz，单次上传 1 个文件。
            </div>
          </el-upload>
          <div v-if="imageArchiveValidating" class="archive-validation-tip validating">
            <i class="el-icon-loading"></i>
            模型镜像校验中，正在检查启动命令、服务端口和健康检查配置...
          </div>
          <div v-else-if="imageArchiveValidation && imageArchiveValidation.valid" class="archive-validation-tip success">
            <i class="el-icon-success"></i>
            镜像校验通过：{{ imageArchiveValidation.imageRef }}
          </div>
          <div v-else-if="imageArchiveValidation && !imageArchiveValidation.valid" class="archive-validation-tip danger">
            <i class="el-icon-warning"></i>
            {{ imageArchiveValidation.rejectReason || '镜像包不符合平台部署要求' }}
          </div>
        </el-form-item>
        <template v-else-if="uploadForm.sourceType === 'ALGORITHM_ARTIFACT'">
          <el-form-item label="训练算法" prop="algorithmId">
            <el-select v-model="uploadForm.algorithmId" filterable placeholder="Select enabled training algorithm" no-data-text="No enabled training algorithms" style="width: 100%" @change="handleAlgorithmArtifactAlgorithmChange">
              <el-option
                v-for="item in artifactAlgorithms"
                :key="item.id"
                :label="algorithmOptionLabel(item)"
                :value="item.id"
              />
            </el-select>
            <div class="el-upload__tip">可选择启用算法；训练基础镜像会在部署时自动构建或复用。</div>
          </el-form-item>
          <el-form-item label="训练记录" prop="trainingJobId">
            <el-select v-model="uploadForm.trainingJobId" filterable placeholder="Select successful uploaded training record" no-data-text="No successful uploaded training records" style="width: 100%" :disabled="!uploadForm.algorithmId">
              <el-option
                v-for="item in artifactTrainingJobs"
                :key="item.id"
                :label="trainingJobOptionLabel(item)"
                :value="item.id"
              />
            </el-select>
            <div class="el-upload__tip">训练记录需为成功状态，并已生成平台产物。</div>
          </el-form-item>
        </template>
        <el-form-item v-else label="镜像地址" prop="imageRef">
          <el-input
            v-model.trim="uploadForm.imageRef"
            placeholder="例如：yolov8-40:1.0.0 或 registry/project/name:1.0.0"
          />
          <div class="el-upload__tip">
            支持本地镜像名或远程镜像地址，必须包含 tag；本地镜像需已 docker load。
          </div>
        </el-form-item>        <el-collapse class="advanced-upload-config">
          <el-collapse-item title="高级部署配置" name="deploy">
        <el-form-item label="计算资源类型">
          <el-radio-group
            v-model="uploadForm.computeType"
            class="compute-type-switch"
            @change="handleComputeTypeChange"
          >
            <el-radio-button label="CPU">
              <i class="el-icon-cpu"></i>
              CPU 模式
            </el-radio-button>
            <el-radio-button label="GPU">
              <i class="el-icon-lightning"></i>
              GPU 模式
            </el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-row v-if="uploadForm.computeType === 'CPU'" :gutter="18">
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

        <template v-else>
          <el-form-item label="GPU 设备" prop="gpuDeviceId">
            <div class="gpu-field-head">
              <span>选择模型容器绑定的单张 GPU</span>
              <el-button type="text" icon="el-icon-setting" @click="openGpuResourcePage">GPU 配置</el-button>
            </div>
            <el-radio-group
              v-model="uploadForm.gpuDeviceId"
              class="gpu-card-group"
              @change="handleGpuSelectionChange"
            >
              <el-radio
                v-for="item in gpuResources"
                :key="item.id"
                :label="item.dockerDeviceId"
                class="gpu-option"
                border
              >
                <span class="gpu-option-title">{{ item.gpuNo }}号 GPU - {{ item.gpuModel }}</span>
                <span class="gpu-option-sub">{{ item.gpuMemory || '未识别显存' }}</span>
              </el-radio>
            </el-radio-group>
            <div v-if="!gpuResources.length" class="gpu-empty-tip">
              暂无启用 GPU。请先在系统管理的 GPU资源管理中检测并启用 GPU。
            </div>
            <div class="el-upload__tip">
              GPU 模式必须选择一张已启用 GPU；平台会自动分配最小 CPU 资源。
            </div>
          </el-form-item>
          <el-row :gutter="18">
            <el-col :span="12">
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
            <el-col :span="12">
              <el-form-item label="容器内端口" prop="containerPort">
                <el-input-number class="full-input" v-model="uploadForm.containerPort" :min="1" :max="65535" controls-position="right" />
              </el-form-item>
            </el-col>
          </el-row>
        </template>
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
        <el-button type="primary" :loading="uploading || imageArchiveValidating" :disabled="uploading || imageArchiveValidating || !canSubmitUpload" @click="submitUpload">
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
  uploadModel,
  validateModelImageArchive,
  getModelContainerFiles
} from '@/api/mining/model'

import { listEnabledGpu } from '@/api/system/gpu'
import { MODEL_TASK_OPTIONS, clonePreset } from '@/views/mining/model-test/presets'
import { listCategoryStandard } from '@/api/resource/categoryStandard'
import { listAlgorithm, listTrainingJobs } from '@/api/mining/trainingAlgorithm'
import {
  CATEGORY_TYPE,
  MODEL_CATEGORY_OPTIONS,
  TASK_SCENE_OPTIONS,
  categoryName as standardCategoryName,
  taskSceneName,
  toCategoryOptions,
  toSpecialtyOptions
} from '@/views/mining/common/classificationOptions'

const emptyUploadForm = () => ({
  modelName: '',
  description: '',
  datasetSceneId: undefined,
  modelType: '',
  taskScene: '',
  versionNo: '1.0.0',
  computeType: 'CPU',
  cpuLimit: 1,
  memoryLimit: '2g',
  gpuCount: 0,
  gpuDeviceId: '',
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
  algorithmId: null,
  trainingJobId: null,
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
      pendingUploads: [],
      uploadControllers: {},
      specialtyOptions: [],
      gpuResources: [],
      artifactAlgorithms: [],
      artifactTrainingJobs: [],
      taskOptions: MODEL_TASK_OPTIONS,
      modelCategories: MODEL_CATEGORY_OPTIONS.slice(),
      taskSceneOptions: TASK_SCENE_OPTIONS.slice(),
      queryParams: { modelName: '', datasetSceneId: undefined, modelType: undefined, taskScene: undefined },
      uploadDialogVisible: false,
      uploadForm: emptyUploadForm(),
      fileList: [],
      imageArchiveValidating: false,
      imageArchiveValidation: null,
      imageArchiveValidateRequestId: 0,
      autoRefreshTimer: null,
      autoRefreshInterval: 3000,
      containerFileOpen: false,
      containerFileLoading: false,
      containerFileRow: null,
      containerFileTree: [],
      containerFileTreeKey: 0,
      containerFileCurrentPath: '/',
      containerFileTruncated: false,
      containerFileTreeProps: { children: 'children', label: 'name', isLeaf: 'leaf' },
      rules: {
        modelName: [
          { required: true, message: '请输入模型名称', trigger: 'blur' },
          { validator: this.validateModelName, trigger: 'blur' }
        ],
        datasetSceneId: [{ required: true, message: '请选择专业', trigger: 'change' }],
        modelType: [{ required: true, message: '请选择类别', trigger: 'change' }],
        taskScene: [{ required: true, message: '请选择场景', trigger: 'change' }],
        versionNo: [{ required: true, message: '请输入版本号', trigger: 'blur' }],
        taskType: [{ required: true, message: '请选择输入输出模板', trigger: 'change' }],
        sourceType: [{ required: true, message: '请选择镜像来源', trigger: 'change' }],
        algorithmId: [{ validator: this.validateAlgorithmArtifactSelection, trigger: 'change' }],
        trainingJobId: [{ validator: this.validateAlgorithmArtifactSelection, trigger: 'change' }],
        file: [{ validator: this.validateImageFile, trigger: 'change' }],
        cpuLimit: [{ required: true, message: '请选择CPU数量', trigger: 'change' }],
        gpuDeviceId: [{ validator: this.validateGpuDevice, trigger: 'change' }],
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
        ]
      }
    }
  },
  computed: {
    professionalScenes() {
      return this.specialtyOptions
    },
    canSubmitUpload() {
      if (this.uploadForm.sourceType !== 'ARCHIVE') return true
      return !!(this.uploadForm.file && this.imageArchiveValidation && this.imageArchiveValidation.valid)
    }
  },
  created() {
    this.loadCategoryStandards()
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
        this.modelCategories = categories.length ? categories : MODEL_CATEGORY_OPTIONS.slice()
        if (!this.uploadForm.datasetSceneId) {
          const firstProfessional = this.professionalScenes[0]
          this.uploadForm.datasetSceneId = firstProfessional ? firstProfessional.value : undefined
        }
      }).catch(() => {
        this.taskSceneOptions = TASK_SCENE_OPTIONS.slice()
        this.modelCategories = MODEL_CATEGORY_OPTIONS.slice()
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
    loadArtifactAlgorithms() {
      return listAlgorithm({ pageNum: 1, pageSize: 200, status: 'ENABLED' }).then(res => {
        this.artifactAlgorithms = res.rows || []
      })
    },
    loadArtifactTrainingJobs(algorithmId) {
      if (!algorithmId) {
        this.artifactTrainingJobs = []
        return Promise.resolve()
      }
      return listTrainingJobs({ pageNum: 1, pageSize: 200, algorithmId, status: 'SUCCESS' }).then(res => {
        this.artifactTrainingJobs = (res.rows || []).filter(item => item.artifactFileId)
      })
    },
    handleAlgorithmArtifactAlgorithmChange(value) {
      this.uploadForm.trainingJobId = null
      this.loadArtifactTrainingJobs(value).then(() => {
        if (this.artifactTrainingJobs.length > 0) {
          this.uploadForm.trainingJobId = this.artifactTrainingJobs[0].id
        }
        this.$refs.uploadForm && this.$refs.uploadForm.clearValidate(['algorithmId', 'trainingJobId'])
      })
    },
    algorithmOptionLabel(item) {
      const version = item.versionNo ? ' / ' + item.versionNo : ''
      const image = item.imageStatus === 'READY' ? '镜像就绪' : this.trainingImageStatusText(item.imageStatus) + '（部署时处理）'
      return (item.algorithmName || ('算法 ' + item.id)) + version + ' / ' + image
    },
    trainingJobOptionLabel(item) {
      return (item.jobNo || ('训练记录 ' + item.id)) + ' / 产物ID ' + item.artifactFileId
    },
    trainingImageStatusText(status) {
      return {
        PENDING: '待构建',
        BUILDING: '构建中',
        READY: '镜像就绪',
        FAILED: '构建失败'
      }[status] || status || '未构建'
    },
    handleComputeTypeChange(value) {
      if (value === 'CPU') {
        this.uploadForm.gpuDeviceId = ''
        this.uploadForm.gpuDeviceIds = []
        this.uploadForm.gpuCount = 0
      } else {
        this.uploadForm.gpuCount = this.hasGpuDevice(this.uploadForm.gpuDeviceId) ? 1 : 0
      }
      this.$nextTick(() => {
        this.$refs.uploadForm && this.$refs.uploadForm.clearValidate(['cpuLimit', 'gpuDeviceId'])
      })
    },
    hasGpuDevice(value) {
      return value !== '' && value !== undefined && value !== null
    },
    handleGpuSelectionChange(value) {
      const selected = this.hasGpuDevice(value)
      this.uploadForm.gpuCount = selected ? 1 : 0
      this.uploadForm.gpuDeviceIds = selected ? [value] : []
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
      if (/^\[[^\]]+]\([^)]+\)$/.test(name) || /[\\/]/.test(name) || /\.(tar|tar\.gz|tgz|zip)$/i.test(name)) {
        callback(new Error('模型名称不能填写文件路径、链接或压缩包名称'))
        return
      }
      callback()
    },
    isValidId(value) {
      if (typeof value === 'number') {
        return Number.isFinite(value) && value > 0
      }
      if (typeof value === 'string') {
        return /^\d+$/.test(value.trim()) && Number(value) > 0
      }
      return false
    },
    validateAlgorithmArtifactSelection(rule, value, callback) {
      if (this.uploadForm.sourceType !== 'ALGORITHM_ARTIFACT') {
        callback()
        return
      }
      if (this.isValidId(value)) {
        callback()
        return
      }
      const message = rule.field === 'algorithmId'
        ? 'Please select a training algorithm'
        : 'Please select a successful training record with uploaded artifact'
      callback(new Error(message))
    },
    validateImageFile(rule, value, callback) {
      if (this.uploadForm.sourceType === 'ARCHIVE' && !this.uploadForm.file) {
        callback(new Error('请选择镜像压缩包'))
        return
      }
      if (this.uploadForm.sourceType === 'ARCHIVE') {
        if (this.imageArchiveValidating) {
          callback(new Error('模型镜像正在校验中，请稍候'))
          return
        }
        if (!this.imageArchiveValidation || !this.imageArchiveValidation.valid) {
          callback(new Error('请先上传并通过模型镜像校验'))
          return
        }
      }
      callback()
    },
    validateGpuDevice(rule, value, callback) {
      if (this.uploadForm.computeType === 'GPU' && !this.hasGpuDevice(value)) {
        callback(new Error('请选择 GPU 设备'))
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
        this.modelList = this.mergePendingUploads(res.rows || [])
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
      return ['UPLOADING', 'PENDING_PARSE', 'PENDING_IMPORT', 'UPLOADED', 'IMPORTING', 'IMAGE_BUILDING', 'BUILDING', 'PUSHING', 'PUSHED', 'IMAGE_READY', 'DEPLOYING'].includes(status)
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
      this.queryParams = { modelName: '', datasetSceneId: undefined, modelType: undefined, taskScene: undefined }
      this.getList()
    },
    openUploadDialog() {
      this.loadGpuResources()
      this.loadArtifactAlgorithms()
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
      this.handleFileRemove()
      this.resetImageArchiveValidation()
      if (this.uploadForm.sourceType !== 'IMAGE_REF') {
        this.uploadForm.imageRef = ''
      }
      if (this.uploadForm.sourceType === 'ALGORITHM_ARTIFACT') {
        this.loadArtifactAlgorithms()
      } else {
        this.uploadForm.algorithmId = null
        this.uploadForm.trainingJobId = null
        this.artifactTrainingJobs = []
      }
      this.$nextTick(() => {
        this.$refs.uploadForm && this.$refs.uploadForm.clearValidate(['file', 'imageRef', 'algorithmId', 'trainingJobId'])
      })
    },
    handleTaskSceneChange(value) {
      if (value && this.taskOptions.some(item => item.value === value)) {
        this.uploadForm.taskType = value
        this.applyTaskPreset()
      }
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
      const isModelPackage = this.uploadForm.sourceType === 'MODEL_PACKAGE'
      const valid = isModelPackage ? /\.zip$/.test(name) : /\.(tar|tar\.gz|tgz)$/.test(name)
      if (!valid) {
        this.$message.error(isModelPackage ? '仅支持 .zip 模型压缩包' : '仅支持 .tar、.tar.gz 或 .tgz 镜像压缩包')
        this.handleFileRemove()
        return
      }
      this.uploadForm.file = file.raw
      this.fileList = fileList.slice(-1)
      if (!this.uploadForm.modelName) {
        this.uploadForm.modelName = (file.name || '')
          .replace(/\.(tar\.gz|tar|tgz|zip)$/i, '')
          .replace(/-model$/i, '')
      }
      this.$refs.uploadForm && this.$refs.uploadForm.clearValidate('file')
      if (this.uploadForm.sourceType === 'ARCHIVE') {
        this.validateSelectedImageArchive(file.raw)
      } else {
        this.resetImageArchiveValidation()
      }
    },
    handleFileRemove() {
      this.uploadForm.file = null
      this.fileList = []
      this.resetImageArchiveValidation()
      this.$refs.imageUpload && this.$refs.imageUpload.clearFiles()
    },
    resetImageArchiveValidation() {
      this.imageArchiveValidateRequestId += 1
      this.imageArchiveValidating = false
      this.imageArchiveValidation = null
    },
    validateSelectedImageArchive(rawFile) {
      const requestId = ++this.imageArchiveValidateRequestId
      const data = new FormData()
      data.append('file', rawFile)
      data.append('containerPort', this.uploadForm.containerPort || 8000)
      this.imageArchiveValidation = null
      this.imageArchiveValidating = true
      validateModelImageArchive(data).then(res => {
        if (requestId !== this.imageArchiveValidateRequestId) return
        const result = res.data || {}
        this.imageArchiveValidation = result
        if (!result.valid) {
          this.$alert(result.rejectReason || '镜像包不符合平台部署要求', '镜像校验未通过', {
            type: 'warning',
            confirmButtonText: '重新选择',
            callback: () => this.handleFileRemove()
          })
          return
        }
        this.$message.success('镜像校验通过')
        this.$refs.uploadForm && this.$refs.uploadForm.clearValidate('file')
      }).catch(error => {
        if (requestId !== this.imageArchiveValidateRequestId) return
        const message = (error && error.message) || '镜像包校验失败'
        this.imageArchiveValidation = { valid: false, rejectReason: message }
        this.$alert(message, '镜像校验失败', {
          type: 'error',
          confirmButtonText: '重新选择',
          callback: () => this.handleFileRemove()
        })
      }).finally(() => {
        if (requestId === this.imageArchiveValidateRequestId) {
          this.imageArchiveValidating = false
        }
      })
    },
    normalizeUploadForm() {
      const form = { ...this.uploadForm }
      if (this.isValidId(form.datasetSceneId)) {
        form.datasetSceneId = Number(form.datasetSceneId)
      }
      if (form.sourceType === 'ALGORITHM_ARTIFACT') {
        form.algorithmId = Number(form.algorithmId)
        form.trainingJobId = Number(form.trainingJobId)
      } else {
        form.algorithmId = null
        form.trainingJobId = null
      }
      if (form.computeType === 'GPU') {
        form.cpuLimit = 0.5
        form.gpuCount = 1
        form.gpuDeviceIds = [form.gpuDeviceId]
      } else {
        form.gpuCount = 0
        form.gpuDeviceIds = []
      }
      return form
    },
    submitUpload() {
      if (this.uploadForm.sourceType === 'ARCHIVE' && !this.canSubmitUpload) {
        this.$message.warning(this.imageArchiveValidating ? '模型镜像正在校验中，请稍候' : '请先上传并通过模型镜像校验')
        return
      }
      this.$refs.uploadForm.validate(valid => {
        if (!valid) return
        this.applyTaskPreset()
        const submitForm = this.normalizeUploadForm()
        const data = new FormData()
        Object.keys(submitForm).forEach(key => {
          if (['computeType', 'gpuDeviceId'].includes(key)) return
          if (Array.isArray(submitForm[key])) {
            if (submitForm[key].length > 0) {
              data.append(key, submitForm[key].join(','))
            }
            return
          }
          if (key !== 'file' && submitForm[key] !== '' && submitForm[key] !== undefined && submitForm[key] !== null) {
            data.append(key, submitForm[key])
          }
        })
        if (this.uploadForm.sourceType === 'ARCHIVE') {
          data.append('file', this.uploadForm.file)
        }
        const requestId = ++this.uploadRequestId
        const uploadKey = 'upload-' + requestId + '-' + Date.now()
        const controller = typeof AbortController !== 'undefined' ? new AbortController() : null
        if (controller) {
          this.uploadControllers[uploadKey] = controller
        }
        this.addPendingUpload(uploadKey, submitForm)
        this.uploadDetached = false
        this.uploading = true
        this.uploadDialogVisible = false
        this.$message.info('已提交后台部署任务，列表将自动刷新状态')
        this.getList(true)
        this.startAutoRefresh()
        uploadModel(data, controller ? { signal: controller.signal } : undefined).then(() => {
          if (this.uploadDetached || requestId !== this.uploadRequestId) return
          this.removePendingUpload(uploadKey)
          this.$message.success('部署任务已受理')
          this.getList(true)
          this.startAutoRefresh()
        }).catch(error => {
          if (this.uploadDetached || requestId !== this.uploadRequestId) return
          if (this.isUploadCanceled(error)) {
            if (this.hasPendingUpload(uploadKey)) {
              this.markPendingUploadFailed(uploadKey, '已取消上传')
            }
            return
          }
          this.markPendingUploadFailed(uploadKey, (error && error.message) || '镜像部署失败')
          this.$message.error((error && error.message) || '镜像部署失败')
        }).finally(() => {
          delete this.uploadControllers[uploadKey]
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
    handleCancelUpload(row) {
      const controller = this.uploadControllers[row.uploadKey]
      if (controller) {
        controller.abort()
      }
      this.markPendingUploadFailed(row.uploadKey, '已取消上传')
    },
    handleRemoveUploadProcess(row) {
      const controller = this.uploadControllers[row.uploadKey]
      if (controller) {
        controller.abort()
      }
      this.removePendingUpload(row.uploadKey)
    },
    handleDelete(row) {
      this.$confirm('确认删除模型“' + (row.modelName || row.id) + '”吗？', '删除模型', {
        type: 'warning'
      }).then(() => deleteModel(row.id)).then(() => {
        this.$message.success('删除成功')
        this.getList()
      }).catch(() => {})
    },
    canViewContainerFiles(row) {
      return !!(row && row.containerName && this.effectiveStatus(row) === 'RUNNING' && !row.localPending)
    },
    containerFileTip(row) {
      if (!row || !row.containerName) return '暂无容器名称，无法查看文件'
      if (this.effectiveStatus(row) !== 'RUNNING') return '容器未运行，无法查看文件'
      return ''
    },
    openContainerFiles(row) {
      if (!this.canViewContainerFiles(row)) return
      this.containerFileRow = row
      this.containerFileCurrentPath = '/workspace'
      this.containerFileTruncated = false
      this.containerFileTree = []
      this.containerFileTreeKey += 1
      this.containerFileOpen = true
    },
    resetContainerFiles() {
      this.containerFileRow = null
      this.containerFileTree = []
      this.containerFileTreeKey += 1
      this.containerFileCurrentPath = '/workspace'
      this.containerFileTruncated = false
      this.containerFileLoading = false
    },
    refreshContainerFiles() {
      if (!this.containerFileRow) return
      this.containerFileTree = []
      this.containerFileTreeKey += 1
      this.containerFileCurrentPath = '/workspace'
      this.containerFileTruncated = false

    },
    loadContainerFileNode(node, resolve) {
      if (!this.containerFileRow) {
        resolve([])
        return
      }
      const targetPath = node.level === 0 ? '/workspace' : (node.data && node.data.path) || '/workspace'
      this.containerFileLoading = true
      getModelContainerFiles(this.containerFileRow.id, targetPath).then(res => {
        const data = res.data || {}
        this.containerFileCurrentPath = data.path || targetPath
        this.containerFileTruncated = !!data.truncated
        resolve(data.children || [])
      }).catch(error => {
        this.$message.error((error && error.message) || '容器文件读取失败')
        resolve([])
      }).finally(() => {
        this.containerFileLoading = false
      })
    },
    renderContainerFileNode(h, { node, data }) {
      const isDir = data.type === 'DIR'
      const meta = isDir ? '目录' : this.formatBytes(data.size)
      return h('span', { class: 'container-file-node' }, [
        h('i', { class: isDir ? 'el-icon-folder' : 'el-icon-document' }),
        h('span', { class: 'container-file-node-name' }, node.label || data.name),
        h('span', { class: 'container-file-node-meta' }, meta)
      ])
    },
    formatBytes(size) {
      const value = Number(size || 0)
      if (value < 1024) return value + ' B'
      if (value < 1024 * 1024) return (value / 1024).toFixed(1) + ' KB'
      if (value < 1024 * 1024 * 1024) return (value / 1024 / 1024).toFixed(1) + ' MB'
      return (value / 1024 / 1024 / 1024).toFixed(1) + ' GB'
    },
    openTest(row) {
      this.$router.push({ path: '/mining/model-test', query: { modelId: row.id } })
    },
    resetUploadForm() {
      this.uploadForm = emptyUploadForm()
      this.fileList = []
      const firstProfessional = this.professionalScenes[0]
      this.uploadForm.datasetSceneId = firstProfessional ? firstProfessional.value : undefined
      this.$nextTick(() => {
        this.$refs.uploadForm && this.$refs.uploadForm.clearValidate()
        this.$refs.imageUpload && this.$refs.imageUpload.clearFiles()
      })
    },
    statusText(status) {
      const map = {
        UPLOADING: '上传中',
        UPLOAD_FAILED: '上传失败',
        PENDING_PARSE: '待处理',
        PENDING_IMPORT: '待导入',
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
        CANCELLED: '已取消',
        BUILD_FAILED: '构建失败',
        DEPLOY_FAILED: '部署失败',
        IMPORT_FAILED: '导入失败'
      }
      return map[status] || status || '未知'
    },
    categoryName(type) {
      return standardCategoryName(type, this.modelCategories)
    },
    taskSceneLabel(value) {
      return taskSceneName(value, this.taskSceneOptions)
    },
    effectiveStatus(row) {
      if (!row) return ''
      if (row.localPending) return row.status
      if (row.deployStatus) return row.deployStatus
      const primaryStatuses = ['IMPORTING', 'IMPORT_FAILED', 'IMAGE_BUILDING', 'BUILDING', 'PUSHING', 'PUSHED', 'IMAGE_READY', 'BUILD_FAILED', 'CANCELLED']
      const imageStatuses = ['PENDING_IMPORT', 'IMPORTING', 'IMPORT_FAILED', 'IMAGE_BUILDING', 'BUILDING', 'IMAGE_READY', 'BUILD_FAILED']
      if (primaryStatuses.includes(row.status)) return row.status
      if (imageStatuses.includes(row.imageStatus)) return row.imageStatus
      return row.deployStatus || row.status || row.imageStatus
    },
    statusReason(row) {
      if (!row) return ''
      const status = this.effectiveStatus(row)
      if (status === 'BUILD_FAILED') return row.buildFailReason || row.imageFailReason || row.deployFailReason || ''
      if (status === 'DEPLOY_FAILED') return row.deployFailReason || row.buildFailReason || row.imageFailReason || ''
      if (status === 'UPLOAD_FAILED') return row.uploadFailReason || row.imageFailReason || ''
      return row.buildFailReason || row.imageFailReason || row.deployFailReason || ''
    },
    isLocalUploading(row) {
      return row && row.localPending && this.effectiveStatus(row) === 'UPLOADING'
    },
    isLocalUploadFailed(row) {
      return row && row.localPending && this.effectiveStatus(row) === 'UPLOAD_FAILED'
    },
    mergePendingUploads(rows) {
      const list = rows || []
      const pending = (this.pendingUploads || []).filter(item => {
        return !list.some(row => row.modelName === item.modelName && row.versionNo === item.versionNo)
      })
      return pending.concat(list)
    },
    addPendingUpload(uploadKey, form) {
      const scene = this.specialtyOptions.find(item => item.value === form.datasetSceneId)
      const row = {
        id: uploadKey,
        uploadKey,
        localPending: true,
        modelName: form.modelName,
        datasetSceneId: form.datasetSceneId,
        datasetSceneName: scene ? scene.label : '-',
        modelType: form.modelType,
        taskScene: form.taskScene,
        versionNo: form.versionNo || '1.0.0',
        status: 'UPLOADING',
        apiUrl: '',
        uploadFailReason: ''
      }
      this.pendingUploads = [row].concat(this.pendingUploads)
      this.modelList = this.mergePendingUploads(this.modelList)
    },
    removePendingUpload(uploadKey) {
      this.pendingUploads = this.pendingUploads.filter(item => item.uploadKey !== uploadKey)
      this.modelList = this.modelList.filter(item => item.uploadKey !== uploadKey)
    },
    hasPendingUpload(uploadKey) {
      return this.pendingUploads.some(item => item.uploadKey === uploadKey)
    },
    markPendingUploadFailed(uploadKey, reason) {
      this.pendingUploads = this.pendingUploads.map(item => {
        if (item.uploadKey !== uploadKey) return item
        return { ...item, status: 'UPLOAD_FAILED', uploadFailReason: reason || '上传失败' }
      })
      this.modelList = this.mergePendingUploads(this.modelList.filter(item => item.uploadKey !== uploadKey))
      this.updateAutoRefresh()
    },
    isUploadCanceled(error) {
      return error && (error.code === 'ERR_CANCELED' || error.message === 'canceled')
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
.page-head h2,
.table-head h3 {
  margin: 0 0 6px;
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
.compact-query-form ::v-deep .el-input,
.compact-query-form ::v-deep .el-select {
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
.model-archive-uploader {
  width: 100%;
  max-width: 560px;
}
.model-archive-uploader ::v-deep .el-upload {
  display: block;
  width: 100%;
}
.model-archive-uploader ::v-deep .el-upload-dragger {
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
.model-archive-uploader ::v-deep .el-upload-dragger:hover,
.model-archive-uploader ::v-deep .el-upload-dragger:focus {
  border-color: #0f766e;
  background: #f2fbf9;
  box-shadow: 0 8px 20px rgba(15, 118, 110, .08);
}
.model-archive-uploader ::v-deep .el-icon-upload {
  margin: 0 0 8px;
  color: #0f766e;
  font-size: 38px;
  line-height: 1;
}
.model-archive-uploader ::v-deep .el-upload__text {
  color: #1f2a44;
  font-size: 14px;
  line-height: 1.5;
}
.model-archive-uploader ::v-deep .el-upload__text em {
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
.model-archive-uploader ::v-deep .el-upload-list {
  max-width: 560px;
}
.archive-validation-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  max-width: 560px;
  margin-top: 10px;
  padding: 10px 12px;
  border-radius: 6px;
  font-size: 13px;
  line-height: 1.5;
}
.archive-validation-tip.validating {
  color: #0f766e;
  background: #f0fdfa;
  border: 1px solid #99f6e4;
}
.archive-validation-tip.success {
  color: #2f7d32;
  background: #f0f9eb;
  border: 1px solid #c2e7b0;
}
.archive-validation-tip.danger {
  color: #b42318;
  background: #fef3f2;
  border: 1px solid #fecdca;
}
.full-input { width: 100%; }
.compute-type-switch ::v-deep .el-radio-button__inner {
  min-width: 132px;
}
.compute-type-switch i {
  margin-right: 4px;
}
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
.gpu-card-group {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  width: 100%;
}
.gpu-option {
  display: flex;
  align-items: center;
  height: auto;
  min-height: 54px;
  margin: 0 !important;
  padding: 8px 12px;
  border-radius: 6px;
  white-space: normal;
}
.gpu-option ::v-deep .el-radio__label {
  display: block;
  min-width: 0;
  line-height: 1.4;
}
.gpu-option-title,
.gpu-option-sub {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.gpu-option-title {
  color: #1f2a44;
  font-weight: 600;
}
.gpu-option-sub {
  margin-top: 2px;
  color: #8a93a5;
  font-size: 12px;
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
.scene-delete { float: right; margin-top: 11px; color: #f56c6c; }
.scene-add-option { color: #409eff; font-weight: 600; border-top: 1px solid #ebeef5; }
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
.operation-fail-reason {
  display: inline-block;
  max-width: 180px;
  margin-right: 8px;
  color: #f56c6c;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: middle;
  white-space: nowrap;
}
.operation-button-wrap {
  display: inline-block;
  margin-right: 10px;
}
.container-file-panel {
  min-height: 360px;
}
.container-file-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  padding: 12px 14px;
  border: 1px solid #e7eaf3;
  border-radius: 6px;
  background: #f8fbff;
}
.container-file-label {
  margin-bottom: 4px;
  color: #8a93a5;
  font-size: 12px;
}
.container-file-path {
  max-width: 540px;
  color: #1f2a44;
  font-size: 13px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.container-file-current {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  color: #667085;
  font-size: 12px;
  line-height: 1.5;
}
.container-file-tree {
  max-height: 460px;
  overflow: auto;
  padding: 8px 0;
  border: 1px solid #e7eaf3;
  border-radius: 6px;
}
.container-file-node {
  display: inline-flex;
  align-items: center;
  min-width: 0;
  max-width: 100%;
  gap: 6px;
  color: #1f2a44;
}
.container-file-node i {
  flex: 0 0 auto;
  color: #0f766e;
}
.container-file-node-name {
  display: inline-block;
  max-width: 440px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.container-file-node-meta {
  flex: 0 0 auto;
  color: #8a93a5;
  font-size: 12px;
}@media (max-width: 760px) {
  .mining-page { padding: 16px; }
  .page-head-main,
  .page-tools { align-items: flex-start; flex-direction: column; }
  .gpu-field-head { align-items: flex-start; flex-direction: column; }
  .compute-type-switch,
  .compute-type-switch ::v-deep .el-radio-button,
  .compute-type-switch ::v-deep .el-radio-button__inner,
  .gpu-card-group,
  .gpu-option { width: 100%; }
  .gpu-card-group { grid-template-columns: 1fr; }
  .compact-query-form,
  .compact-query-form ::v-deep .el-form-item,
  .compact-query-form ::v-deep .el-input,
  .compact-query-form ::v-deep .el-select { width: 100%; }
}
</style>











