<template>
  <div class="training-page">
    <section class="page-head">
      <div class="page-head-main">
        <div>
          <h2>训练算法管理</h2>
          <p>训练算法管理是平台的训练能力库，用于集中维护可复用训练代码包，并统一管理算法版本、训练任务、运行日志、指标和模型产物。</p>
        </div>
        <el-button
          type="primary"
          icon="el-icon-upload"
          v-hasPermi="['mining:training:algorithm:upload']"
          @click="openUpload"
        >上传算法包</el-button>
      </div>
    </section>

    <section class="table-card">
      <el-tabs v-model="activeTab" class="training-tabs" @tab-click="handleTabClick">
      <el-tab-pane label="算法包" name="algorithms">
        <div class="page-tools">
          <el-input v-model="algorithmQuery.algorithmName" placeholder="算法名称" clearable size="small" @keyup.enter.native="getAlgorithms" />
          <el-select v-model="algorithmQuery.datasetSceneId" placeholder="全部专业" clearable size="small" @change="getAlgorithms">
            <el-option v-for="item in specialtyOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-select v-model="algorithmQuery.algorithmType" placeholder="全部场景" clearable size="small" @change="getAlgorithms">
            <el-option v-for="item in taskSceneOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-select v-model="algorithmQuery.datasetType" placeholder="全部类别" clearable size="small" @change="getAlgorithms">
            <el-option v-for="item in dataTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-select v-model="algorithmQuery.status" placeholder="状态" clearable size="small">
            <el-option label="启用" value="ENABLED" />
            <el-option label="停用" value="DISABLED" />
          </el-select>
          <el-button type="primary" icon="el-icon-search" size="small" @click="getAlgorithms">查询</el-button>
          <el-button icon="el-icon-refresh" size="small" @click="resetAlgorithmQuery">重置</el-button>
        </div>

        <el-table v-loading="algorithmLoading" :data="algorithms" border class="mining-table">
          <el-table-column prop="algorithmName" label="算法名称" min-width="170" />
          <el-table-column prop="datasetSceneName" label="专业" width="120">
            <template slot-scope="scope">{{ scope.row.datasetSceneName || '-' }}</template>
          </el-table-column>
          <el-table-column prop="algorithmType" label="场景" width="130">
            <template slot-scope="scope">{{ taskSceneLabel(scope.row.algorithmType) }}</template>
          </el-table-column>
          <el-table-column prop="datasetType" label="类别" width="120">
            <template slot-scope="scope">{{ dataTypeLabel(scope.row.datasetType) }}</template>
          </el-table-column>
          <el-table-column prop="framework" label="框架" width="120" />
          <el-table-column prop="versionNo" label="版本" width="100" />
          <el-table-column label="状态" width="100">
            <template slot-scope="scope">
              <el-tag size="mini" :type="algorithmStatusType(scope.row.status)">{{ algorithmStatusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="训练镜像" width="120">
            <template slot-scope="scope">
              <el-tooltip :content="scope.row.imageFailReason || scope.row.trainingImageRef || ''" placement="top" :disabled="!scope.row.imageFailReason && !scope.row.trainingImageRef">
                <el-tag size="mini" :type="trainingImageStatusType(scope.row.imageStatus)">{{ trainingImageStatusText(scope.row.imageStatus) }}</el-tag>
              </el-tooltip>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" prop="createTime" width="160" />
          <el-table-column label="操作" width="260" fixed="right">
            <template slot-scope="scope">
              <el-button size="mini" type="text" icon="el-icon-video-play" :disabled="!canStartAlgorithm(scope.row)" @click="openTrain(scope.row)">发起训练</el-button>
              <el-button size="mini" type="text" icon="el-icon-edit" @click="openEdit(scope.row)">编辑</el-button>
              <el-button size="mini" type="text" @click="toggleAlgorithm(scope.row)">
                {{ scope.row.status === 'ENABLED' ? '停用' : '启用' }}
              </el-button>
              <el-button size="mini" type="text" class="danger-action" @click="removeAlgorithm(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="algorithmTotal > 0"
          :total="algorithmTotal"
          :page.sync="algorithmQuery.pageNum"
          :limit.sync="algorithmQuery.pageSize"
          @pagination="getAlgorithms"
        />
      </el-tab-pane>

      <el-tab-pane label="训练任务" name="jobs">
        <div class="page-tools">
          <el-input v-model="jobQuery.jobNo" placeholder="任务编号" clearable size="small" @keyup.enter.native="getJobs" />
          <el-select v-model="jobQuery.status" placeholder="任务状态" clearable size="small">
            <el-option label="排队中" value="QUEUED" />
            <el-option label="运行中" value="RUNNING" />
            <el-option label="成功" value="SUCCESS" />
            <el-option label="失败" value="FAILED" />
          </el-select>
          <el-button type="primary" icon="el-icon-search" size="small" @click="getJobs">查询</el-button>
          <el-button icon="el-icon-refresh" size="small" @click="resetJobQuery">重置</el-button>
        </div>

        <el-table v-loading="jobLoading" :data="jobs" border class="mining-table">
          <el-table-column prop="jobNo" label="任务编号" min-width="170" />
          <el-table-column prop="algorithmName" label="算法" min-width="160" />
          <el-table-column label="数据集名称" min-width="160" show-overflow-tooltip>
            <template slot-scope="scope">{{ scope.row.datasetName || scope.row.datasetId || '-' }}</template>
          </el-table-column>
          <el-table-column label="版本名称" min-width="120" show-overflow-tooltip>
            <template slot-scope="scope">{{ scope.row.datasetVersionNo || scope.row.datasetVersionId || '-' }}</template>
          </el-table-column>
          <el-table-column label="资源" min-width="140">
            <template slot-scope="scope">{{ trainingResourceText(scope.row) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template slot-scope="scope">
              <el-tag size="mini" :type="jobStatusType(scope.row.status)">{{ jobStatusText(scope.row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="阶段" min-width="160">
            <template slot-scope="scope">
              <span>{{ stageText(scope.row.stage) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="流程" width="160">
            <template slot-scope="scope">
              <el-progress :percentage="scope.row.progress || 0" :status="progressStatus(scope.row.status)" />
            </template>
          </el-table-column>
          <el-table-column label="训练详情" min-width="120">
            <template slot-scope="scope">
              <span>{{ trainingDetailText(scope.row) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="failReason" label="失败原因" min-width="180" show-overflow-tooltip />
          <el-table-column label="创建时间" prop="createTime" width="160" />
          <el-table-column label="操作" width="460" fixed="right">
            <template slot-scope="scope">
              <el-button size="mini" type="text" icon="el-icon-document" @click="openLogs(scope.row)">日志</el-button>
              <el-button size="mini" type="text" icon="el-icon-data-line" @click="openMetrics(scope.row)">指标</el-button>
              <el-button
                v-if="canCancelJob(scope.row)"
                size="mini"
                type="text"
                icon="el-icon-video-pause"
                class="danger-action"
                @click="cancelJob(scope.row)"
              >终止</el-button>
              <el-button
                v-if="canRestartJob(scope.row)"
                size="mini"
                type="text"
                icon="el-icon-refresh-right"
                @click="restartJob(scope.row)"
              >重启</el-button>
              <el-button
                v-if="canViewResources(scope.row)"
                size="mini"
                type="text"
                icon="el-icon-folder-opened"
                @click="openResources(scope.row)"
              >容器资源</el-button>
              <el-tag
                v-if="isCleanupChecked(scope.row)"
                size="mini"
                :type="cleanupTagType(scope.row)"
                class="cleanup-tag"
              >{{ cleanupStatusText(scope.row) }}</el-tag>
              <el-button
                v-if="canUploadArtifact(scope.row)"
                size="mini"
                type="text"
                icon="el-icon-upload2"
                :loading="artifactUploadingId === scope.row.id"
                title="Upload training output to MinIO for deployment"
                @click="uploadArtifact(scope.row, false)"
              >&#19978;&#20256;&#36164;&#28304;</el-button>
              <el-tag
                v-if="scope.row.artifactFileId"
                size="mini"
                type="success"
                class="artifact-tag"
              >&#24050;&#19978;&#20256;</el-tag>
              <el-button
                v-if="scope.row.artifactFileId"
                size="mini"
                type="text"
                icon="el-icon-download"
                title="Download uploaded training artifact"
                @click="downloadFile(scope.row.artifactFileId)"
              >&#19979;&#36733;</el-button>
              <el-button
                v-if="canReuploadArtifact(scope.row)"
                size="mini"
                type="text"
                icon="el-icon-upload"
                :loading="artifactUploadingId === scope.row.id"
                title="Repackage training output and replace artifact reference"
                @click="uploadArtifact(scope.row, true)"
              >&#37325;&#26032;&#19978;&#20256;</el-button>
              <el-button
                v-if="canDeleteJob(scope.row)"
                size="mini"
                type="text"
                icon="el-icon-delete"
                class="danger-action"
                @click="deleteJob(scope.row)"
              >删除记录</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="jobTotal > 0"
          :total="jobTotal"
          :page.sync="jobQuery.pageNum"
          :limit.sync="jobQuery.pageSize"
          @pagination="getJobs"
        />
      </el-tab-pane>
      </el-tabs>
    </section>

    <el-dialog :title="uploadForm.id ? '编辑算法' : '上传训练算法包'" :visible.sync="uploadOpen" width="620px" append-to-body :close-on-click-modal="false">
      <el-form ref="uploadForm" :model="uploadForm" :rules="uploadRules" label-width="110px">
        <el-form-item label="算法名称" prop="algorithmName">
          <el-input v-model="uploadForm.algorithmName" placeholder="例如 YOLO 矿车检测训练" />
        </el-form-item>
        <el-form-item label="专业" prop="datasetSceneId">
          <el-select v-model="uploadForm.datasetSceneId" placeholder="请选择专业" style="width: 100%">
            <el-option v-for="item in specialtyOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="场景" prop="algorithmType">
          <el-select v-model="uploadForm.algorithmType" placeholder="请选择场景" style="width: 100%">
            <el-option v-for="item in taskSceneOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="类别" prop="datasetType">
          <el-select v-model="uploadForm.datasetType" placeholder="请选择类别" style="width: 100%">
            <el-option v-for="item in dataTypes" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="训练框架">
          <el-select v-model="uploadForm.framework" placeholder="请选择" style="width: 100%">
            <el-option label="PyTorch" value="PyTorch" />
            <el-option label="TensorFlow" value="TensorFlow" />
            <el-option label="Python" value="Python" />
          </el-select>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="uploadForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item v-if="!uploadForm.id" label="算法包" prop="file">
          <div class="algorithm-validation-panel">
            <div class="validation-title">上传前请确认</div>
            <div class="validation-list">
              <span><i class="el-icon-check"></i> 入口脚本在 ZIP 中存在：python train.py 对应 train.py，python src/train.py 对应 src/train.py</span>
              <span><i class="el-icon-check"></i> ZIP 只放算法代码，不放训练数据和训练结果</span>
              <span><i class="el-icon-check"></i> 训练数据由平台挂载到 /workspace/data，产物必须写入 /workspace/output</span>
              <span><i class="el-icon-check"></i> 推荐根目录提供 algorithm.yaml；不提供时以表单入口命令为准</span>
            </div>
          </div>
          <el-upload
            ref="algorithmUpload"
            class="algorithm-archive-uploader"
            drag
            action="#"
            :auto-upload="false"
            :limit="1"
            :file-list="algorithmFileList"
            accept=".zip"
            :on-change="handleAlgorithmFile"
            :on-exceed="handleAlgorithmFileExceed"
            :on-remove="handleAlgorithmRemove"
            @drop.native="handleAlgorithmDrop"
          >
            <i class="el-icon-upload"></i>
            <div class="el-upload__text">
              将训练算法 ZIP 包拖到这里，或<em>点击选择</em>
            </div>
            <div class="upload-drop-hint">
              上传后会校验：ZIP 可读取、入口脚本存在、路径安全，且不能内置 data/ 或 output/ 文件。
            </div>
          </el-upload>
          <div v-if="uploadErrorMessage" class="algorithm-upload-error">
            <i class="el-icon-warning-outline"></i>
            <span>{{ uploadErrorMessage }}</span>
          </div>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="uploadOpen = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="submitUpload">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="发起训练任务" :visible.sync="trainOpen" width="620px" append-to-body :close-on-click-modal="false">
      <el-form ref="trainForm" :model="trainForm" :rules="trainRules" label-width="120px">
        <el-form-item label="训练算法">
          <el-input :value="selectedAlgorithm ? selectedAlgorithm.algorithmName : ''" disabled />
        </el-form-item>
        <el-form-item label="数据集" prop="datasetId">
          <el-select v-model="trainForm.datasetId" filterable placeholder="选择数据集" style="width: 100%" @change="handleDatasetChange">
            <el-option v-for="item in datasets" :key="item.id" :label="item.datasetName || item.name || ('数据集 ' + item.id)" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据版本" prop="datasetVersionId">
          <el-select v-model="trainForm.datasetVersionId" placeholder="选择版本" style="width: 100%">
            <el-option
              v-for="item in datasetVersions"
              :key="item.id"
              :label="datasetVersionLabel(item)"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="训练参数">
          <el-input v-model="trainForm.paramsJson" type="textarea" :rows="6" placeholder='{"epochs":20,"batch":4,"workers":0}' />
        </el-form-item>
        <el-collapse class="training-resource-config">
          <el-collapse-item title="高级训练资源配置" name="resource">
            <el-form-item label="计算模式">
              <el-radio-group v-model="trainForm.computeType" @change="handleTrainComputeTypeChange">
                <el-radio-button label="CPU">CPU 模式</el-radio-button>
                <el-radio-button label="GPU">GPU 模式</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-row class="resource-limit-row" :gutter="16">
              <el-col :span="12" class="resource-limit-col">
                <el-form-item label="CPU 核数" prop="cpuLimit">
                  <el-input-number
                    v-model="trainForm.cpuLimit"
                    class="full-input"
                    :min="0.1"
                    :max="128"
                    :step="0.5"
                    :precision="1"
                    controls-position="right"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12" class="resource-limit-col">
                <el-form-item label="内存上限" prop="memoryLimit">
                  <el-select v-model="trainForm.memoryLimit" class="full-input" allow-create filterable>
                    <el-option label="4G" value="4g" />
                    <el-option label="8G" value="8g" />
                    <el-option label="16G" value="16g" />
                    <el-option label="32G" value="32g" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12" class="resource-limit-col">
                <el-form-item label="最长运行" prop="timeoutMinutes">
                  <div class="resource-input-with-unit">
                    <el-input-number
                      v-model="trainForm.timeoutMinutes"
                      class="resource-unit-input"
                      :min="1"
                      :max="10080"
                      :step="60"
                      controls-position="right"
                    />
                    <span class="resource-input-unit">分钟</span>
                  </div>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item v-if="trainForm.computeType === 'GPU'" label="GPU 设备" prop="gpuDeviceId">
              <el-radio-group
                v-model="trainForm.gpuDeviceId"
                class="gpu-card-group train-gpu-group"
                @change="handleTrainGpuSelectionChange"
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
                暂无启用 GPU，请先在系统管理的 GPU 资源中检测并启用。
              </div>
            </el-form-item>
          </el-collapse-item>
        </el-collapse>
      </el-form>
      <div slot="footer">
        <el-button @click="trainOpen = false">取消</el-button>
        <el-button type="primary" :loading="submittingJob" @click="submitJob">开始训练</el-button>
      </div>
    </el-dialog>

    <el-drawer title="训练日志" :visible.sync="logOpen" size="50%">
      <div class="log-panel">
        <div class="log-source">日志来源：容器 stdout / stderr</div>
        <el-empty v-if="logs.length === 0" description="暂无日志" />
        <div v-for="item in logs" :key="item.id" class="log-line" :class="item.logLevel">
          <span class="log-time">{{ item.createdTime }}</span>
          <span class="log-level">{{ item.logLevel }}</span>
          <span class="log-msg">{{ item.message }}</span>
        </div>
      </div>
    </el-drawer>

    <el-dialog title="" :visible.sync="resourceOpen" width="760px" append-to-body>
      <div v-loading="resourceLoading" class="resource-panel">
        <div class="resource-summary">
          <div class="resource-summary-main">
            <div class="resource-summary-item">
              <div class="resource-label">&#23481;&#22120;&#21517;&#31216;</div>
              <div class="resource-path">{{ resourceInfo && resourceInfo.containerName ? resourceInfo.containerName : '-' }}</div>
            </div>
            <div class="resource-summary-item">
              <div class="resource-label">&#24037;&#20316;&#21306;&#30446;&#24405;</div>
              <div class="resource-path">{{ resourceInfo && (resourceInfo.workspacePath || resourceInfo.workDir) ? (resourceInfo.workspacePath || resourceInfo.workDir) : '-' }}</div>
            </div>
            <div class="resource-summary-item">
              <div class="resource-label">资源限制</div>
              <div class="resource-path">{{ trainingResourceText(resourceJob || {}) }}</div>
            </div>
          </div>
          <el-tag :type="resourceStatusType(resourceInfo && resourceInfo.status)">
            {{ resourceStatusText(resourceInfo && resourceInfo.status) }}
          </el-tag>
        </div>
        <div class="resource-stats">
          <span>Files: {{ resourceInfo ? resourceInfo.fileCount || 0 : 0 }}</span>
          <span>Size: {{ formatBytes(resourceInfo ? resourceInfo.totalSize : 0) }}</span>
          <span v-if="resourceInfo && resourceInfo.truncated">Only first 500 items shown</span>
        </div>
        <el-empty v-if="!resourceLoading && (!resourceInfo || !resourceInfo.exists)" description="No container resources available" />
        <el-tree
          v-else
          class="resource-tree"
          :data="resourceInfo ? resourceInfo.tree || [] : []"
          node-key="path"
          default-expand-all
          :render-content="renderResourceNode"
        />
      </div>
      <div slot="footer">
        <el-button @click="resourceOpen = false">关闭</el-button>
        <el-button icon="el-icon-refresh" :loading="resourceLoading" @click="refreshResources">刷新</el-button>
        <el-button
          type="danger"
          icon="el-icon-delete"
          :loading="resourceCleaning"
          :disabled="!canCleanupResource"
          @click="cleanupJob(resourceJob)"
        >清理资源</el-button>
      </div>
    </el-dialog>

    <el-dialog title="训练指标" :visible.sync="metricsOpen" width="640px" append-to-body>
      <pre class="metrics-json">{{ currentMetrics }}</pre>
    </el-dialog>


  </div>
</template>

<script>
import {
  listAlgorithm,
  uploadAlgorithm,
  updateAlgorithm,
  deleteAlgorithm,
  changeAlgorithmStatus,
  listTrainingJobs,
  submitTrainingJob,
  restartTrainingJob,
  cancelTrainingJob,
  getTrainingJobResources,
  uploadTrainingArtifact,
  cleanupTrainingJob,
  deleteTrainingJob,
  listTrainingLogs
} from '@/api/mining/trainingAlgorithm'
import { listDataset, listDatasetVersions } from '@/api/mining/dataset'
import { downloadMiningFile, getMiningFile } from '@/api/mining/file'
import { listEnabledGpu } from '@/api/system/gpu'
import { listCategoryStandard } from '@/api/resource/categoryStandard'
import {
  CATEGORY_TYPE,
  DATA_CATEGORY_OPTIONS,
  TASK_SCENE_OPTIONS,
  optionLabel,
  toCategoryOptions,
  toSpecialtyOptions
} from '@/views/mining/common/classificationOptions'

export default {
  name: 'MiningTrainingAlgorithm',
  data() {
    return {
      activeTab: 'algorithms',
      algorithmLoading: false,
      jobLoading: false,
      uploading: false,
      algorithmFileList: [],
      uploadErrorMessage: '',
      submittingJob: false,
      uploadOpen: false,
      trainOpen: false,
      logOpen: false,
      metricsOpen: false,
      resourceOpen: false,
      resourceLoading: false,
      resourceCleaning: false,
      artifactUploadingId: null,
      resourceJob: null,
      resourceInfo: null,
      algorithms: [],
      jobs: [],
      logs: [],
      datasets: [],
      datasetVersions: [],
      gpuResources: [],
      specialtyOptions: [],
      taskSceneOptions: TASK_SCENE_OPTIONS.slice(),
      dataTypes: DATA_CATEGORY_OPTIONS.slice(),
      selectedAlgorithm: null,
      currentMetrics: '{}',
      pollTimer: null,
      algorithmTotal: 0,
      jobTotal: 0,
      algorithmQuery: {
        pageNum: 1,
        pageSize: 10,
        algorithmName: '',
        datasetSceneId: undefined,
        algorithmType: '',
        datasetType: '',
        status: ''
      },
      jobQuery: {
        pageNum: 1,
        pageSize: 10,
        jobNo: '',
        status: ''
      },
      uploadForm: this.defaultUploadForm(),
      trainForm: this.defaultTrainForm(),
      uploadRules: {
        algorithmName: [{ required: true, message: '请输入算法名称', trigger: 'blur' }],
        datasetSceneId: [{ required: true, message: '请选择专业', trigger: 'change' }],
        algorithmType: [{ required: true, message: '请选择场景', trigger: 'change' }],
        datasetType: [{ required: true, message: '请选择类别', trigger: 'change' }],
        file: [{ required: true, message: '请选择算法 zip 包', trigger: 'change' }]
      },
      trainRules: {
        datasetId: [{ required: true, message: '请选择数据集', trigger: 'change' }],
        datasetVersionId: [{ required: true, message: '请选择数据版本', trigger: 'change' }],
        cpuLimit: [{ required: true, message: '请选择 CPU 核数', trigger: 'change' }],
        memoryLimit: [
          { required: true, message: '请选择内存上限', trigger: 'change' },
          { validator: this.validateTrainMemoryLimit, trigger: 'change' }
        ],
        timeoutMinutes: [{ required: true, message: '请输入最长运行时长', trigger: 'change' }],
        gpuDeviceId: [{ validator: this.validateTrainGpuDevice, trigger: 'change' }]
      }
    }
  },
  created() {
    this.loadCategoryStandards()
    this.getAlgorithms()
    this.getJobs()
    this.loadDatasets()
    this.loadGpuResources()
    this.startPolling()
  },
  beforeDestroy() {
    if (this.pollTimer) clearInterval(this.pollTimer)
  },
  computed: {
    canCleanupResource() {
      return !!(this.resourceJob && this.resourceInfo && this.resourceInfo.exists && this.canCleanupJob(this.resourceJob))
    }
  },
  methods: {
    defaultUploadForm() {
      const firstSpecialty = (this.specialtyOptions || [])[0]
      return {
        id: null,
        algorithmName: '',
        datasetSceneId: firstSpecialty ? firstSpecialty.value : undefined,
        algorithmType: '',
        datasetType: '',
        framework: 'PyTorch',
        description: '',
        file: null
      }
    },
    defaultTrainForm() {
      return {
        algorithmId: null,
        datasetId: null,
        datasetVersionId: null,
        paramsJson: '{"batch":4,"workers":0}',
        computeType: 'CPU',
        cpuLimit: 2,
        memoryLimit: '8g',
        gpuCount: 0,
        gpuDeviceId: '',
        gpuDeviceIds: [],
        timeoutMinutes: 720
      }
    },
    getAlgorithms() {
      this.algorithmLoading = true
      listAlgorithm(this.algorithmQuery).then(res => {
        this.algorithms = res.rows || []
        this.algorithmTotal = res.total || 0
      }).finally(() => {
        this.algorithmLoading = false
      })
    },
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
        if (!this.uploadForm.datasetSceneId) {
          const firstSpecialty = this.specialtyOptions[0]
          this.uploadForm.datasetSceneId = firstSpecialty ? firstSpecialty.value : undefined
        }
      }).catch(() => {
        this.specialtyOptions = []
        this.taskSceneOptions = TASK_SCENE_OPTIONS.slice()
        this.dataTypes = DATA_CATEGORY_OPTIONS.slice()
      })
    },
    getJobs(options = {}) {
      const silent = options.silent === true
      if (!silent) this.jobLoading = true
      return listTrainingJobs(this.jobQuery).then(res => {
        const rows = res.rows || []
        this.jobTotal = res.total || 0
        if (silent) {
          this.mergeJobs(rows)
        } else {
          this.jobs = rows
        }
      }).finally(() => {
        if (!silent) this.jobLoading = false
      })
    },
    mergeJobs(rows) {
      const rowIds = rows.map(item => item.id)
      rows.forEach(row => {
        const old = this.jobs.find(item => item.id === row.id)
        if (old) {
          Object.keys(row).forEach(key => {
            this.$set(old, key, row[key])
          })
        } else {
          this.jobs.unshift(row)
        }
      })
      this.jobs = this.jobs.filter(item => rowIds.includes(item.id))
    },
    loadDatasets() {
      listDataset({ pageNum: 1, pageSize: 100, status: 'AVAILABLE' }).then(res => {
        this.datasets = res.rows || []
      })
    },
    loadGpuResources() {
      return listEnabledGpu().then(res => {
        this.gpuResources = res.data || []
      }).catch(() => {
        this.gpuResources = []
      })
    },
    handleTabClick() {
      if (this.activeTab === 'jobs') this.getJobs()
    },
    resetAlgorithmQuery() {
      this.algorithmQuery = { pageNum: 1, pageSize: 10, algorithmName: '', datasetSceneId: undefined, algorithmType: '', datasetType: '', status: '' }
      this.getAlgorithms()
    },
    resetJobQuery() {
      this.jobQuery = { pageNum: 1, pageSize: 10, jobNo: '', status: '' }
      this.getJobs()
    },
    openUpload() {
      this.uploadForm = this.defaultUploadForm()
      this.algorithmFileList = []
      this.uploadErrorMessage = ''
      this.uploadOpen = true
      this.$nextTick(() => {
        if (this.$refs.algorithmUpload) this.$refs.algorithmUpload.clearFiles()
      })
    },
    openEdit(row) {
      this.algorithmFileList = []
      this.uploadErrorMessage = ''
      this.uploadForm = Object.assign(this.defaultUploadForm(), row, {
        framework: this.normalizeUploadFramework(row.framework),
        file: null
      })
      this.uploadOpen = true
    },
    normalizeUploadFramework(framework) {
      const frameworkMap = {
        ULTRALYTICS: 'PyTorch',
        PYTORCH: 'PyTorch',
        TENSORFLOW: 'TensorFlow',
        PYTHON: 'Python'
      }
      return frameworkMap[framework] || framework || 'PyTorch'
    },
    handleAlgorithmFile(file, fileList) {
      this.uploadErrorMessage = ''
      if (!this.isAlgorithmZipFile(file)) {
        this.showAlgorithmZipWarning()
        this.handleAlgorithmRemove()
        return
      }
      this.algorithmFileList = fileList.slice(-1)
      this.uploadForm.file = file.raw
      if (this.$refs.uploadForm) this.$refs.uploadForm.clearValidate('file')
    },
    handleAlgorithmRemove() {
      this.algorithmFileList = []
      this.uploadForm.file = null
      this.uploadErrorMessage = ''
      if (this.$refs.algorithmUpload) this.$refs.algorithmUpload.clearFiles()
    },
    handleAlgorithmDrop(event) {
      this.handleAlgorithmArchiveDrop(event)
    },
    handleAlgorithmFileExceed(files) {
      this.replaceWithLastAlgorithmZipFile(files)
    },
    handleAlgorithmArchiveDrop(event) {
      const files = Array.prototype.slice.call(
        event && event.dataTransfer && event.dataTransfer.files ? event.dataTransfer.files : []
      )
      if (!files.length) return
      const zipFile = this.pickLastAlgorithmZipFile(files)
      if (!zipFile) {
        this.showAlgorithmZipWarning()
        return
      }
      if (files.length > 1 && files.some(file => !this.isAlgorithmZipFile(file))) {
        this.showAlgorithmZipWarning(true)
      }
    },
    replaceWithLastAlgorithmZipFile(files) {
      const list = Array.prototype.slice.call(files || [])
      const zipFile = this.pickLastAlgorithmZipFile(list)
      if (!zipFile) {
        this.showAlgorithmZipWarning()
        return
      }
      if (list.length > 1 && list.some(file => !this.isAlgorithmZipFile(file))) {
        this.showAlgorithmZipWarning(true)
      }
      const uploader = this.$refs.algorithmUpload
      if (!uploader) return
      uploader.clearFiles()
      uploader.handleStart(zipFile)
    },
    isAlgorithmZipFile(file) {
      const name = (file && file.name ? file.name : '').toLowerCase()
      return /\.zip$/.test(name)
    },
    pickLastAlgorithmZipFile(files) {
      const list = Array.prototype.slice.call(files || [])
      for (let index = list.length - 1; index >= 0; index--) {
        if (this.isAlgorithmZipFile(list[index])) return list[index]
      }
      return null
    },
    showAlgorithmZipWarning(hasMixedFiles) {
      const message = hasMixedFiles ? '已忽略非 .zip 文件，仅保留 ZIP 算法包' : '仅支持 .zip 格式训练算法包'
      const now = Date.now()
      if (this.lastAlgorithmZipWarning === message && now - (this.lastAlgorithmZipWarningTime || 0) < 300) return
      this.lastAlgorithmZipWarning = message
      this.lastAlgorithmZipWarningTime = now
      this.$message.warning(message)
    },
    submitUpload() {
      this.$refs.uploadForm.validate(valid => {
        if (!valid) return
        this.uploadErrorMessage = ''
        this.uploading = true
        if (this.uploadForm.id) {
          updateAlgorithm(this.visibleAlgorithmPayload(this.uploadForm)).then(() => {
            this.$modal.msgSuccess('修改成功')
            this.uploadOpen = false
            this.getAlgorithms()
          }).finally(() => {
            this.uploading = false
          })
          return
        }
        const data = new FormData()
        const payload = this.visibleAlgorithmPayload(this.uploadForm)
        Object.keys(payload).forEach(key => {
          if (key !== 'id' && payload[key] !== null && payload[key] !== undefined && payload[key] !== '') {
            data.append(key, payload[key])
          }
        })
        if (this.uploadForm.file) {
          data.append('file', this.uploadForm.file)
        }
        uploadAlgorithm(data).then(() => {
          this.$modal.msgSuccess('上传成功，算法包校验通过，训练或部署时将按需构建镜像')
          this.uploadOpen = false
          this.getAlgorithms()
        }).catch(error => {
          this.uploadErrorMessage = '校验失败：' + this.extractUploadErrorMessage(error)
        }).finally(() => {
          this.uploading = false
        })
      })
    },
    visibleAlgorithmPayload(form) {
      return {
        id: form.id,
        algorithmName: form.algorithmName,
        datasetSceneId: form.datasetSceneId,
        algorithmType: form.algorithmType,
        datasetType: form.datasetType,
        framework: form.framework,
        description: form.description
      }
    },
    extractUploadErrorMessage(error) {
      if (!error) return '上传失败，请检查算法包后重试'
      if (error.response && error.response.data && error.response.data.msg) {
        return error.response.data.msg
      }
      if (error.message) return error.message
      if (typeof error === 'string') return error
      return '上传失败，请检查算法包后重试'
    },
    toggleAlgorithm(row) {
      const next = row.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'
      changeAlgorithmStatus(row.id, next).then(() => {
        this.$modal.msgSuccess('状态已更新')
        this.getAlgorithms()
      })
    },
    removeAlgorithm(row) {
      this.$modal.confirm('确认删除算法 "' + row.algorithmName + '" 吗？').then(() => {
        return deleteAlgorithm(row.id)
      }).then(() => {
        this.$modal.msgSuccess('删除成功')
        this.getAlgorithms()
      }).catch(() => {})
    },
    openTrain(row) {
      this.selectedAlgorithm = row
      this.trainForm = this.defaultTrainForm()
      this.trainForm.algorithmId = row.id
      this.trainForm.paramsJson = row.defaultParamsJson || '{}'
      this.datasetVersions = []
      this.trainOpen = true
    },
    handleDatasetChange(datasetId) {
      this.trainForm.datasetVersionId = null
      listDatasetVersions(datasetId).then(res => {
        this.datasetVersions = (res.data || []).filter(item => item.status === 'AVAILABLE' && (item.subsetType || 'TRAIN') === 'TRAIN')
        if (this.datasetVersions.length > 0) {
          this.trainForm.datasetVersionId = this.datasetVersions[0].id
        }
      })
    },
    handleTrainComputeTypeChange(value) {
      if (value === 'CPU') {
        this.trainForm.gpuDeviceId = ''
        this.trainForm.gpuDeviceIds = []
        this.trainForm.gpuCount = 0
      } else {
        this.trainForm.gpuCount = this.hasGpuDevice(this.trainForm.gpuDeviceId) ? 1 : 0
        this.trainForm.gpuDeviceIds = this.hasGpuDevice(this.trainForm.gpuDeviceId) ? [this.trainForm.gpuDeviceId] : []
      }
      this.$nextTick(() => {
        this.$refs.trainForm && this.$refs.trainForm.clearValidate(['cpuLimit', 'gpuDeviceId'])
      })
    },
    hasGpuDevice(value) {
      return value !== '' && value !== undefined && value !== null
    },
    handleTrainGpuSelectionChange(value) {
      const selected = this.hasGpuDevice(value)
      this.trainForm.gpuCount = selected ? 1 : 0
      this.trainForm.gpuDeviceIds = selected ? [value] : []
    },
    validateTrainMemoryLimit(rule, value, callback) {
      const memory = (value || '').trim().toLowerCase()
      if (!/^[1-9][0-9]*(m|g|mi|gi)$/.test(memory)) {
        callback(new Error('内存格式示例：512m、2g、16gi'))
        return
      }
      callback()
    },
    validateTrainGpuDevice(rule, value, callback) {
      if (this.trainForm.computeType === 'GPU' && !this.hasGpuDevice(value)) {
        callback(new Error('请选择 GPU 设备'))
        return
      }
      callback()
    },
    normalizeTrainPayload() {
      const form = Object.assign({}, this.trainForm)
      if (form.computeType === 'GPU') {
        form.gpuCount = 1
        form.gpuDeviceIds = [form.gpuDeviceId]
      } else {
        form.gpuCount = 0
        form.gpuDeviceIds = []
      }
      return {
        algorithmId: form.algorithmId,
        datasetId: form.datasetId,
        datasetVersionId: form.datasetVersionId,
        paramsJson: form.paramsJson,
        cpuLimit: form.cpuLimit,
        memoryLimit: form.memoryLimit,
        gpuCount: form.gpuCount,
        gpuDeviceIds: form.gpuDeviceIds.length ? form.gpuDeviceIds.join(',') : '',
        timeoutMinutes: form.timeoutMinutes
      }
    },
    submitJob() {
      this.$refs.trainForm.validate(valid => {
        if (!valid) return
        if (this.trainForm.paramsJson && !this.isJson(this.trainForm.paramsJson)) {
          this.$modal.msgError('训练参数必须是合法 JSON')
          return
        }
        this.submittingJob = true
        submitTrainingJob(this.normalizeTrainPayload()).then(() => {
          this.$modal.msgSuccess('训练任务已提交')
          this.trainOpen = false
          this.activeTab = 'jobs'
          this.getJobs()
        }).finally(() => {
          this.submittingJob = false
        })
      })
    },
    restartJob(row) {
      this.$modal.confirm('确认使用相同算法、数据集版本和参数重启任务 "' + row.jobNo + '" 吗？').then(() => {
        return restartTrainingJob(row.id)
      }).then(() => {
        this.$modal.msgSuccess('已创建新的训练任务')
        this.getJobs()
      }).catch(() => {})
    },
    cancelJob(row) {
      this.$modal.confirm('确认终止训练任务 "' + row.jobNo + '" 吗？').then(() => {
        return cancelTrainingJob(row.id)
      }).then(() => {
        this.$modal.msgSuccess('训练任务已终止')
        this.getJobs()
      }).catch(() => {})
    },
    openResources(row) {
      this.resourceJob = row
      this.resourceInfo = null
      this.resourceOpen = true
      this.loadResources()
    },
    loadResources() {
      if (!this.resourceJob) return
      this.resourceLoading = true
      getTrainingJobResources(this.resourceJob.id).then(res => {
        this.resourceInfo = res.data || {}
      }).finally(() => {
        this.resourceLoading = false
      })
    },
    refreshResources() {
      this.loadResources()
    },
    cleanupJob(row) {
      if (!row) return
      this.$modal.confirm('确认清理训练任务 "' + row.jobNo + '" 的训练工作区资源吗？已上传到 MinIO 的模型、日志和训练产物不会删除。').then(() => {
        this.resourceCleaning = true
        return cleanupTrainingJob(row.id)
      }).then(() => {
        this.$modal.msgSuccess('清理状态已更新')
        this.getJobs()
        if (this.resourceOpen) this.loadResources()
      }).finally(() => {
        this.resourceCleaning = false
      }).catch(() => {})
    },
    deleteJob(row) {
      this.$modal.confirm('确认删除训练任务记录 "' + row.jobNo + '" 吗？对应 Docker 训练容器会同步删除，已上传到 MinIO 的日志和文件不会删除。').then(() => {
        return deleteTrainingJob(row.id)
      }).then(() => {
        this.$modal.msgSuccess('训练任务记录已删除')
        this.getJobs()
      }).catch(() => {})
    },
    openLogs(row) {
      this.logOpen = true
      listTrainingLogs(row.id).then(res => {
        this.logs = res.data || []
      })
    },
    openMetrics(row) {
      this.currentMetrics = this.formatJson(row.metricsJson || '{}')
      this.metricsOpen = true
    },
    uploadArtifact(row, force) {
      const action = force ? 'Reupload artifact' : 'Upload artifact'
      const run = () => {
        this.artifactUploadingId = row.id
        return uploadTrainingArtifact(row.id, force).then(res => {
          const data = res.data || {}
          this.$modal.msgSuccess(action + ' success')
          if (data.artifactFileId) {
            this.$set(row, 'artifactFileId', data.artifactFileId)
          }
          return this.getJobs()
        }).finally(() => {
          this.artifactUploadingId = null
        })
      }
      if (force) {
        this.$modal.confirm('Reupload artifact for training job "' + row.jobNo + '"? The new MinIO artifact will replace this training record deployment reference.').then(run).catch(() => {})
        return
      }
      run()
    },
    canUploadArtifact(row) {
      return row && row.status === 'SUCCESS' && !row.artifactFileId
    },
    canReuploadArtifact(row) {
      return row && row.status === 'SUCCESS' && !!row.artifactFileId
    },    downloadFile(fileId) {
      Promise.all([getMiningFile(fileId), downloadMiningFile(fileId)]).then(([metaRes, res]) => {
        const meta = metaRes.data || {}
        const blob = new Blob([res], { type: meta.mimeType || 'application/octet-stream' })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = this.downloadName(meta, fileId)
        link.click()
        window.URL.revokeObjectURL(url)
      })
    },
    startPolling() {
      this.pollTimer = setInterval(() => {
        if (this.hasRunningJobs()) {
          this.getJobs({ silent: true })
        }
      }, 5000)
    },
    hasRunningJobs() {
      return this.jobs.some(job => ['PENDING', 'QUEUED', 'RUNNING', 'RETRYING'].includes(job.status))
    },
    canStartAlgorithm(row) {
      return row && row.status === 'ENABLED'
    },
    trainingImageStatusText(status) {
      return {
        PENDING: '待构建',
        BUILDING: '构建中',
        READY: '已就绪',
        FAILED: '构建失败'
      }[status] || '未构建'
    },
    trainingImageStatusType(status) {
      return {
        PENDING: 'info',
        BUILDING: 'warning',
        READY: 'success',
        FAILED: 'danger'
      }[status] || 'info'
    },    canCancelJob(row) {
      return ['PENDING', 'QUEUED', 'RUNNING', 'RETRYING'].includes(row.status)
    },
    canRestartJob(row) {
      return ['FAILED', 'TIMEOUT', 'CANCELLED', 'SUCCESS'].includes(row.status)
    },
    canViewResources(row) {
      return !!(row && row.id)
    },
    canCleanupJob(row) {
      return ['FAILED', 'TIMEOUT', 'CANCELLED', 'SUCCESS'].includes(row.status) && !this.isCleanupChecked(row)
    },
    canDeleteJob(row) {
      return ['FAILED', 'TIMEOUT', 'CANCELLED', 'SUCCESS'].includes(row.status)
    },
    trainingDetailText(row) {
      const metrics = this.parseJson(row.metricsJson)
      const epoch = metrics && metrics.epoch
      if (epoch && epoch.current && epoch.total) {
        return 'Epoch ' + epoch.current + '/' + epoch.total
      }
      return '-'
    },
    isCleanupChecked(row) {
      const cleanup = this.cleanupInfo(row)
      return !!(cleanup && cleanup.checked)
    },
    cleanupStatusText(row) {
      const cleanup = this.cleanupInfo(row)
      if (!cleanup) return ''
      return cleanup.cleaned ? '已清理' : '无训练工作区资源'
    },
    cleanupTagType(row) {
      const cleanup = this.cleanupInfo(row)
      return cleanup && cleanup.cleaned ? 'info' : 'warning'
    },
    cleanupInfo(row) {
      const summary = this.parseJson(row.outputSummary)
      return summary && summary.cleanup
    },
    downloadName(meta, fileId) {
      if (meta.originalName) return meta.originalName
      const ext = meta.fileExt ? '.' + meta.fileExt.replace(/^\./, '') : ''
      return 'training-file-' + fileId + ext
    },
    datasetVersionLabel(item) {
      const versionNo = item.versionNo || ('版本 ' + item.id)
      const subsetName = item.originalName || item.remark || ('子集 ' + item.id)
      return versionNo + ' / ' + subsetName
    },
    trainingResourceText(row) {
      const cpu = row.cpuLimit ? ('CPU ' + row.cpuLimit + '核') : 'CPU -'
      const memory = row.memoryLimit || '-'
      const gpu = row.gpuDeviceIds ? ('GPU ' + row.gpuDeviceIds) : ''
      return gpu ? (gpu + ' / ' + memory) : (cpu + ' / ' + memory)
    },
    renderResourceNode(h, { node, data }) {
      const isDir = data.directory || data.type === 'DIR'
      const icon = isDir ? 'el-icon-folder' : 'el-icon-document'
      const meta = isDir ? '' : ' ' + this.formatBytes(data.size)
      return h('span', { class: 'resource-node' }, [
        h('i', { class: icon }),
        h('span', { class: 'resource-node-name' }, node.label || data.name),
        meta ? h('span', { class: 'resource-node-size' }, meta) : null
      ])
    },
    resourceStatusText(status) {
      return {
        RUNNING: '容器运行中',
        AVAILABLE: '训练工作区可查看',
        MISSING: '训练工作区不存在',
        CLEANED: '已清理',
        UNKNOWN: '未记录容器工作区'
      }[status] || '-'
    },
    resourceStatusType(status) {
      return {
        RUNNING: 'warning',
        AVAILABLE: 'success',
        MISSING: 'info',
        CLEANED: 'info',
        UNKNOWN: 'warning'
      }[status] || 'info'
    },
    formatBytes(value) {
      const size = Number(value || 0)
      if (size < 1024) return size + ' B'
      if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
      if (size < 1024 * 1024 * 1024) return (size / 1024 / 1024).toFixed(1) + ' MB'
      return (size / 1024 / 1024 / 1024).toFixed(1) + ' GB'
    },    parseJson(value) {
      if (!value) return {}
      try {
        return typeof value === 'string' ? JSON.parse(value) : value
      } catch (e) {
        return {}
      }
    },
    isJson(value) {
      try {
        JSON.parse(value)
        return true
      } catch (e) {
        return false
      }
    },
    formatJson(value) {
      try {
        return JSON.stringify(typeof value === 'string' ? JSON.parse(value) : value, null, 2)
      } catch (e) {
        return value || '{}'
      }
    },
    algorithmStatusText(status) {
      return { ENABLED: '启用', DISABLED: '停用', DELETED: '已删除' }[status] || status
    },
    taskSceneLabel(value) {
      return optionLabel(this.taskSceneOptions, value)
    },
    dataTypeLabel(value) {
      return optionLabel(this.dataTypes, value)
    },
    algorithmStatusType(status) {
      return { ENABLED: 'success', DISABLED: 'info', DELETED: 'danger' }[status] || 'info'
    },
    jobStatusText(status) {
      return {
        PENDING: '待处理',
        QUEUED: '排队中',
        RUNNING: '容器运行中',
        SUCCESS: '成功',
        FAILED: '失败',
        RETRYING: '重试中',
        TIMEOUT: '超时',
        CANCELLED: '已终止'
      }[status] || status
    },
    jobStatusType(status) {
      return {
        PENDING: 'info',
        QUEUED: 'primary',
        RUNNING: 'warning',
        SUCCESS: 'success',
        FAILED: 'danger',
        RETRYING: 'warning',
        TIMEOUT: 'danger',
        CANCELLED: 'info'
      }[status] || 'info'
    },
    stageText(stage) {
      return {
        PENDING: '待处理',
        QUEUED: '排队中',
        PREPARE_WORKSPACE: '准备工作目录',
        PREPARE_ALGORITHM: '准备算法包',
        PREPARE_DATA: '准备数据',
        TRAINING: '训练中',
        COLLECT_ARTIFACTS: '收集产物',
        FINISHED: '训练完成',
        FAILED: '训练失败',
        RETRYING: '等待重试',
        TIMEOUT: '训练超时',
        CANCELLED: '已终止'
      }[stage] || stage || '-'
    },
    progressStatus(status) {
      if (status === 'SUCCESS') return 'success'
      if (status === 'FAILED' || status === 'TIMEOUT' || status === 'CANCELLED') return 'exception'
      return undefined
    }
  }
}
</script>

<style scoped>
.training-page {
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

.page-head h2 {
  margin: 0 0 6px;
  color: #1f2a44;
  font-size: 22px;
  line-height: 1.35;
}

.page-head p {
  margin: 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.7;
}

.table-card {
  margin-top: 16px;
  padding: 18px;
}

.training-tabs {
  background: #fff;
}

.page-tools {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 14px;
}

.page-tools .el-input,
.page-tools .el-select {
  width: 190px;
}

.mining-table {
  width: 100%;
}

.mining-table ::v-deep th {
  background: #eef4f1;
  color: #1f2a44;
}

@media (max-width: 760px) {
  .training-page {
    padding: 16px;
  }

  .page-head-main,
  .page-tools {
    align-items: flex-start;
    flex-direction: column;
  }

  .page-tools .el-input,
  .page-tools .el-select {
    width: 100%;
  }
}

.danger-action {
  color: #f56c6c;
}

.cleanup-tag {
  margin-left: 6px;
}

.publish-tag {
  margin-left: 6px;
}

.detail-note {
  margin-left: 8px;
  color: #606266;
}

.algorithm-validation-panel {
  margin-bottom: 10px;
  padding: 12px 14px;
  background: #f7fbfb;
  border: 1px solid #c8e3df;
  border-left: 4px solid #1f7a73;
  border-radius: 6px;
}

.validation-title {
  margin-bottom: 8px;
  color: #11635e;
  font-weight: 600;
}

.validation-list {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 6px 12px;
  color: #4b5563;
  font-size: 12px;
  line-height: 1.5;
}

.validation-list span {
  display: inline-flex;
  gap: 5px;
  min-width: 0;
  word-break: break-word;
}

.validation-list i {
  flex: 0 0 auto;
  margin-top: 2px;
  color: #1f7a73;
}

.algorithm-archive-uploader {
  width: 100%;
}

.algorithm-archive-uploader ::v-deep .el-upload {
  width: 100%;
}

.algorithm-archive-uploader ::v-deep .el-upload-dragger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 168px;
  border: 1px dashed #b9c9d6;
  border-radius: 6px;
  background: #fbfdff;
  transition: border-color .2s ease, background .2s ease;
}

.algorithm-archive-uploader ::v-deep .el-upload-dragger:hover,
.algorithm-archive-uploader ::v-deep .el-upload-dragger:focus {
  border-color: #1f7a73;
  background: #f4fbfa;
}

.algorithm-archive-uploader ::v-deep .el-icon-upload {
  margin: 0 0 8px;
  color: #1f7a73;
  font-size: 42px;
  line-height: 1;
}

.algorithm-archive-uploader ::v-deep .el-upload__text {
  color: #3f4a5a;
  font-size: 14px;
}

.algorithm-archive-uploader ::v-deep .el-upload__text em {
  color: #1f7a73;
  font-style: normal;
  font-weight: 600;
}

.upload-drop-hint {
  max-width: 440px;
  margin-top: 8px;
  color: #8a93a5;
  font-size: 12px;
  line-height: 1.5;
  text-align: center;
}

.algorithm-archive-uploader ::v-deep .el-upload-list {
  margin-top: 8px;
}

.algorithm-upload-error {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin-top: 8px;
  padding: 8px 10px;
  color: #c45656;
  background: #fef0f0;
  border: 1px solid #fde2e2;
  border-radius: 6px;
  font-size: 12px;
  line-height: 1.5;
}

.algorithm-upload-error i {
  flex: 0 0 auto;
  margin-top: 2px;
}

.publish-stepper {
  display: grid;
  grid-template-columns: repeat(7, minmax(72px, 1fr));
  align-items: start;
  width: 100%;
  overflow-x: auto;
}

.publish-step-node {
  position: relative;
  min-width: 72px;
  padding-right: 10px;
  color: #909399;
  font-size: 12px;
  line-height: 1.35;
}

.step-dot {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  margin-bottom: 6px;
  color: #909399;
  background: #f4f4f5;
  border: 1px solid #dcdfe6;
  border-radius: 50%;
  font-size: 12px;
  box-sizing: border-box;
}

.step-label {
  display: block;
  max-width: 86px;
}

.step-link {
  position: absolute;
  top: 10px;
  left: 26px;
  right: 10px;
  height: 2px;
  background: #dcdfe6;
}

.publish-step-node.done {
  color: #1f7a73;
}

.publish-step-node.done .step-dot,
.step-link.done {
  color: #fff;
  background: #1f7a73;
  border-color: #1f7a73;
}

.publish-step-node.active {
  color: #1f7a73;
  font-weight: 600;
}

.publish-step-node.active .step-dot {
  color: #fff;
  background: #1f7a73;
  border-color: #1f7a73;
  box-shadow: 0 0 0 4px rgba(31, 122, 115, .12);
  animation: publish-step-pulse 1.35s ease-in-out infinite;
  transform-origin: center;
}

.publish-step-node.active .step-label {
  color: #11635e;
}

@keyframes publish-step-pulse {
  0% {
    transform: scale(1);
    box-shadow: 0 0 0 4px rgba(31, 122, 115, .12);
  }
  50% {
    transform: scale(1.16);
    box-shadow: 0 0 0 8px rgba(31, 122, 115, .18);
  }
  100% {
    transform: scale(1);
    box-shadow: 0 0 0 4px rgba(31, 122, 115, .12);
  }
}

@media (prefers-reduced-motion: reduce) {
  .publish-step-node.active .step-dot {
    animation: none;
  }
}

.publish-step-node.failed {
  color: #f56c6c;
  font-weight: 600;
}

.publish-step-node.failed .step-dot {
  color: #fff;
  background: #f56c6c;
  border-color: #f56c6c;
}

.log-panel {
  height: calc(100vh - 120px);
  padding: 16px;
  overflow: auto;
  background: #111827;
  box-sizing: border-box;
}

.log-source {
  padding: 8px 0 12px;
  color: #9ca3af;
  font-family: Consolas, Monaco, monospace;
  font-size: 12px;
}

.log-line {
  display: grid;
  grid-template-columns: 150px 64px 1fr;
  gap: 10px;
  padding: 4px 0;
  color: #d1d5db;
  font-family: Consolas, Monaco, monospace;
  font-size: 12px;
  line-height: 1.5;
}

.log-line.ERROR {
  color: #fecaca;
}

.log-line.WARN {
  color: #fde68a;
}

.log-level {
  font-weight: 700;
}

.resource-panel {
  min-height: 320px;
}

.resource-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 14px;
  background: #f8fafc;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
}

.resource-summary-main {
  min-width: 0;
}

.resource-summary-item + .resource-summary-item {
  margin-top: 8px;
}
.resource-label {
  margin-bottom: 4px;
  color: #667085;
  font-size: 12px;
}

.resource-path {
  max-width: 600px;
  color: #1f2a44;
  font-family: Consolas, Monaco, monospace;
  font-size: 12px;
  line-height: 1.5;
  word-break: break-all;
}

.resource-stats {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin: 12px 0;
  color: #606266;
  font-size: 12px;
}

.resource-tree {
  max-height: 430px;
  overflow: auto;
  padding: 8px 0;
  border: 1px solid #edf0f5;
  border-radius: 6px;
}

.resource-node {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
  color: #303133;
  font-size: 13px;
}

.resource-node-name {
  max-width: 440px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resource-node-size {
  color: #909399;
  font-size: 12px;
}

.full-input {
  width: 100%;
}

.training-resource-config {
  margin-top: 4px;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
}

.training-resource-config ::v-deep .el-collapse-item__header {
  height: 42px;
  color: #0f766e;
  font-weight: 600;
}

.training-resource-config ::v-deep .el-collapse-item__content {
  padding-bottom: 4px;
}

.resource-limit-col {
  margin-bottom: 12px;
}

.resource-limit-col ::v-deep .el-form-item {
  margin-bottom: 0;
}

.resource-input-with-unit {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
}

.resource-unit-input {
  flex: 1;
  min-width: 0;
}

.resource-input-unit {
  flex: none;
  color: #606266;
  font-size: 13px;
}

.train-gpu-group {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 8px;
  width: 100%;
}

.gpu-option {
  height: auto;
  margin: 0 !important;
  padding: 10px 12px;
}

.gpu-option ::v-deep .el-radio__label {
  display: inline-flex;
  flex-direction: column;
  gap: 2px;
  line-height: 1.35;
}

.gpu-option-title {
  color: #303133;
  font-size: 13px;
}

.gpu-option-sub,
.gpu-empty-tip {
  color: #909399;
  font-size: 12px;
}
.metrics-json {
  max-height: 520px;
  margin: 0;
  padding: 14px;
  overflow: auto;
  color: #d1d5db;
  background: #111827;
  border-radius: 6px;
  font-family: Consolas, Monaco, monospace;
  font-size: 12px;
  line-height: 1.5;
}
</style>












