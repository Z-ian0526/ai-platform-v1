<template>
  <section class="workspace">
    <div class="model-summary">
      <div class="summary-main">
        <span class="model-mark"><svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" class="model-mark-svg"><rect x="1" y="1" width="6" height="6" rx="1"/><rect x="9" y="1" width="6" height="6" rx="1"/><rect x="1" y="9" width="6" height="6" rx="1"/><polygon points="11,9 15,9 13,15 9,15"/></svg></span>
        <div>
          <el-tooltip :content="model.modelName" placement="top" :disabled="(model.modelName || '').length <= 32">
            <strong>{{ model.modelName }}</strong>
          </el-tooltip>
          <span>{{ model.modelType || '通用模型' }} · {{ model.versionNo || 'v1.0.0' }}</span>
        </div>
      </div>
      <div class="summary-actions">
        <el-tag :type="statusType(model.deployStatus)" effect="dark" size="small">
          {{ statusText(model.deployStatus) }}
        </el-tag>
        <el-button size="small" icon="el-icon-back" @click="$emit('back')">
          返回模型列表
        </el-button>
      </div>
    </div>

    <div class="workspace-grid">
      <div class="panel input-panel">
        <div class="panel-head">
          <div>
            <h3>推理请求</h3>
            <p v-if="!hasSchema" class="panel-note">未配置模板，当前使用原始 JSON。</p>
          </div>
          <div class="template-actions">
            <el-tooltip
              :content="templateStatus.detail"
              placement="top"
              effect="light"
            >
              <el-tag
                size="mini"
                :type="templateStatus.type"
                effect="plain"
                class="template-status-tag"
              >
                {{ templateStatus.text }}
              </el-tag>
            </el-tooltip>
            <el-button
              size="mini"
              plain
              icon="el-icon-setting"
              @click="openTemplateDialog"
            >
              配置
            </el-button>
            <el-tag v-if="templateLoading" size="mini" type="info">读取模板中</el-tag>
          </div>
        </div>

        <div class="panel-content">
          <dynamic-schema-form
            v-if="hasObjectSchema"
            ref="schemaForm"
            v-model="formValue"
            :schema="inputSchema"
          />
          <el-input
            v-else-if="hasSchema && inputSchema.type === 'string'"
            v-model="schemaValue"
            :type="inputSchema.format === 'textarea' ? 'textarea' : 'text'"
            :rows="inputSchema.format === 'textarea' ? 8 : undefined"
            :placeholder="inputSchema.placeholder || inputSchema.description || '请输入模型文本'"
          />
          <el-input-number
            v-else-if="hasSchema && (inputSchema.type === 'number' || inputSchema.type === 'integer')"
            v-model="schemaValue"
            :min="inputSchema.minimum"
            :max="inputSchema.maximum"
            :step="inputSchema.type === 'integer' ? 1 : (inputSchema.multipleOf || 0.1)"
            controls-position="right"
            class="root-number-input"
          />
          <el-switch
            v-else-if="hasSchema && inputSchema.type === 'boolean'"
            v-model="schemaValue"
          />
          <el-input
            v-else-if="hasSchema && inputSchema.type === 'array'"
            v-model="schemaInputText"
            type="textarea"
            :rows="12"
            resize="vertical"
            placeholder="请输入 JSON 数组"
            class="raw-input"
          />
          <el-input
            v-else
            v-model="rawInput"
            type="textarea"
            :rows="12"
            resize="vertical"
            placeholder="请输入 JSON，例如：{ &quot;input&quot;: &quot;测试内容&quot; }"
            class="raw-input"
          />
        </div>

        <div class="action-bar">
          <el-button size="small" icon="el-icon-delete" @click="clearInput">清空</el-button>
          <el-button
            type="primary"
            size="small"
            icon="el-icon-video-play"
            :loading="sending"
            @click="sendRequest"
          >
            运行模型
          </el-button>
        </div>
      </div>

      <div class="panel result-panel">
        <div class="panel-head">
          <div>
            <h3>推理结果</h3>
            <p class="panel-note">运行后展示结构化结果。</p>
          </div>
          <el-button
            v-if="lastResult"
            size="mini"
            icon="el-icon-document-copy"
            @click="copyResult"
          >
            复制结果
          </el-button>
        </div>

        <div v-if="!lastResult" class="empty-result">
          <el-empty description="暂无结果">
            <span>填写输入后运行模型。</span>
          </el-empty>
        </div>

        <div v-else class="result-content">
          <div class="result-status">
            <el-tag :type="testStatusType(lastResult.status)" size="small">
              {{ testStatusText(lastResult.status) }}
            </el-tag>
            <span v-if="lastResult.statusCode">HTTP {{ lastResult.statusCode }}</span>
            <span v-if="lastResult.durationMs !== undefined">耗时 {{ lastResult.durationMs }} ms</span>
            <span>Record ID: {{ lastResult.id || '-' }}</span>
          </div>

          <dynamic-result-renderer
            v-if="lastResult.status === 'SUCCESS'"
            :result="parsedResult"
            :schema="outputSchema"
            :request-body="lastResult.requestBody"
          />

          <div v-else-if="!isFinishedStatus(lastResult.status)" class="empty-result">
            <span>模型试验正在排队或执行，请稍候。</span>
          </div>

          <div v-else class="error-result">
            <i class="el-icon-warning-outline" />
            <div>
              <strong>模型调用失败</strong>
              <p>{{ lastResult.errorMessage || lastResult.failReason || parsedResult || '未知错误' }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      title="输入输出配置"
      :visible.sync="templateDialogVisible"
      width="760px"
      append-to-body
      :close-on-click-modal="false"
    >
      <div class="template-preset-panel">
        <div>
          <div class="preset-title">任务类型</div>
          <div class="preset-desc">{{ selectedPreset.description || '选择预设后可继续微调高级 Schema。' }}</div>
        </div>
        <div class="preset-controls">
          <el-select v-model="selectedTaskType" size="small" style="width: 180px">
            <el-option
              v-for="item in taskOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
          <el-button size="small" plain @click="applySelectedPreset">应用预设</el-button>
          <el-button
            size="small"
            icon="el-icon-refresh"
            :loading="detectingTemplate"
            @click="detectTemplate"
          >
            自动识别
          </el-button>
        </div>
      </div>
      <el-alert
        :title="templateStatus.detail"
        :type="templateStatus.alertType"
        :closable="false"
        show-icon
        class="template-config-tip"
      />
      <el-alert
        title="输入 Schema 保存后，试验场会立即按配置生成自定义输入控件；镜像若提供 /schema 或 OpenAPI，也可以先尝试自动解析。"
        type="info"
        :closable="false"
        show-icon
        class="template-config-tip"
      />
      <el-tabs v-model="templateActiveTab">
        <el-tab-pane label="输入 Schema" name="input">
          <el-input
            v-model="templateForm.inputSchema"
            type="textarea"
            :rows="12"
            placeholder="填写 JSON Schema；为空则保存为 {}"
            class="template-editor"
          />
        </el-tab-pane>
        <el-tab-pane label="输出 Schema" name="output">
          <el-input
            v-model="templateForm.outputSchema"
            type="textarea"
            :rows="12"
            placeholder="填写 JSON Schema；为空则保存为 {}"
            class="template-editor"
          />
        </el-tab-pane>
        <el-tab-pane label="示例请求" name="request">
          <el-input
            v-model="templateForm.exampleRequest"
            type="textarea"
            :rows="12"
            placeholder="填写示例 JSON 请求；为空则保存为 {}"
            class="template-editor"
          />
        </el-tab-pane>
        <el-tab-pane label="示例响应" name="response">
          <el-input
            v-model="templateForm.exampleResponse"
            type="textarea"
            :rows="12"
            placeholder="填写示例 JSON 响应；为空则保存为 {}"
            class="template-editor"
          />
        </el-tab-pane>
      </el-tabs>
      <div slot="footer">
        <el-button
          icon="el-icon-refresh"
          :loading="detectingTemplate"
          @click="detectTemplate"
        >
          自动解析
        </el-button>
        <el-button @click="templateDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="savingTemplate"
          @click="saveTemplate"
        >
          保存配置
        </el-button>
      </div>
    </el-dialog>
  </section>
</template>

<script>
import { detectIoTemplate, getApiConfig, getIoTemplate, saveIoTemplate } from '@/api/mining/model'
import { getTestRecord, realtimeInfer } from '@/api/mining/modelTest'
import DynamicSchemaForm from './DynamicSchemaForm'
import DynamicResultRenderer from './DynamicResultRenderer'
import {
  MODEL_TASK_OPTIONS,
  clonePreset,
  schemaTaskType,
  schemaTemplateSource
} from '../presets'

export default {
  name: 'ModelTestWorkspace',
  components: { DynamicSchemaForm, DynamicResultRenderer },
  props: {
    model: { type: Object, required: true }
  },
  data() {
    return {
      templateLoading: false,
      inputSchema: {},
      outputSchema: {},
      formValue: {},
      schemaValue: null,
      schemaInputText: '[]',
      rawInput: '{}',
      apiUrl: '',
      sending: false,
      detectingTemplate: false,
      savingTemplate: false,
      templateDialogVisible: false,
      templateActiveTab: 'input',
      taskOptions: MODEL_TASK_OPTIONS,
      selectedTaskType: 'generic_json',
      templateForm: {
        inputSchema: '{}',
        outputSchema: '{}',
        exampleRequest: '{}',
        exampleResponse: '{}'
      },
      lastResult: null,
      pollingTimer: null
    }
  },
  computed: {
    hasSchema() {
      if (!this.inputSchema) return false
      if (this.inputSchema.type === 'object') {
        return Object.keys(this.inputSchema.properties || {}).length > 0
      }
      return ['array', 'string', 'number', 'integer', 'boolean'].includes(this.inputSchema.type)
    },
    hasOutputSchema() {
      if (!this.outputSchema) return false
      if (this.outputSchema.type === 'object') {
        return Object.keys(this.outputSchema.properties || {}).length > 0 ||
          !!this.outputSchema['x-task-type']
      }
      return !!this.outputSchema.type
    },
    hasObjectSchema() {
      return this.hasSchema &&
        this.inputSchema.type === 'object' &&
        Object.keys(this.inputSchema.properties || {}).length > 0
    },
    parsedResult() {
      if (!this.lastResult) return null
      const value = this.lastResult.responseBody !== undefined
        ? this.lastResult.responseBody
        : this.lastResult.resultJson
      if (value === null || value === undefined || value === '') return {}
      if (typeof value !== 'string') return value
      try {
        return JSON.parse(value)
      } catch (e) {
        return value
      }
    },
    selectedPreset() {
      return clonePreset(this.selectedTaskType)
    },
    templateStatus() {
      if (!this.hasSchema && !this.hasOutputSchema) {
        return {
          text: '未配置',
          detail: '当前模型还没有输入输出模板，可自动识别或选择一个任务类型预设。',
          type: 'warning',
          alertType: 'warning'
        }
      }
      const source = schemaTemplateSource(this.inputSchema) || schemaTemplateSource(this.outputSchema)
      const taskType = schemaTaskType(this.inputSchema) || schemaTaskType(this.outputSchema)
      const taskLabel = this.taskLabel(taskType)
      if (source === 'detected') {
        return {
          text: '已自动识别',
          detail: `已从模型服务识别到${taskLabel || '输入输出'}模板，可继续手动微调。`,
          type: 'success',
          alertType: 'success'
        }
      }
      if (source === 'preset') {
        return {
          text: '使用预设',
          detail: `当前使用${taskLabel || '任务'}预设，可在高级 Schema 中调整字段。`,
          type: '',
          alertType: 'info'
        }
      }
      if (source === 'manual') {
        return {
          text: '手动配置',
          detail: '当前模板由用户手动保存。',
          type: 'info',
          alertType: 'info'
        }
      }
      return {
        text: '已配置',
        detail: '当前模型已有输入输出模板。',
        type: 'info',
        alertType: 'info'
      }
    }
  },
  created() {
    this.loadModelConfig()
  },
  beforeDestroy() {
    this.clearPolling()
  },
  methods: {
    loadModelConfig() {
      this.templateLoading = true
      Promise.all([
        getIoTemplate(this.model.id).catch(() => ({ data: null })),
        getApiConfig(this.model.id).catch(() => ({ data: null }))
      ]).then(([templateRes, apiRes]) => {
        const template = templateRes.data || {}
        this.inputSchema = this.parseJson(template.inputSchema, {})
        this.outputSchema = this.parseJson(template.outputSchema, {})
        this.selectedTaskType = schemaTaskType(this.inputSchema) ||
          schemaTaskType(this.outputSchema) || 'generic_json'
        this.templateForm = {
          inputSchema: this.formatJsonText(template.inputSchema, '{}'),
          outputSchema: this.formatJsonText(template.outputSchema, '{}'),
          exampleRequest: this.formatJsonText(template.exampleRequest, '{}'),
          exampleResponse: this.formatJsonText(template.exampleResponse, '{}')
        }
        const example = this.parseJson(template.exampleRequest, {})
        if (this.hasObjectSchema) {
          this.formValue = this.buildInitialValue(this.inputSchema, example)
        } else if (this.hasSchema) {
          this.schemaValue = example !== null && example !== undefined && typeof example !== 'object'
            ? example
            : (this.inputSchema.default !== undefined ? this.inputSchema.default : this.defaultSchemaValue())
          this.schemaInputText = JSON.stringify(
            Array.isArray(example) ? example : (Array.isArray(this.inputSchema.default) ? this.inputSchema.default : []),
            null,
            2
          )
        }
        this.rawInput = example && typeof example === 'object' && Object.keys(example).length
          ? JSON.stringify(example, null, 2)
          : '{}'
        const apiConfig = apiRes.data || {}
        this.apiUrl = apiConfig.apiUrl || this.model.apiUrl || this.model.serviceUrl || ''
      }).finally(() => {
        this.templateLoading = false
      })
    },
    detectTemplate() {
      this.detectingTemplate = true
      detectIoTemplate(this.model.id).then(res => {
        const data = res.data || {}
        if (data.success || data.skipped) {
          this.$message.success(data.skipped ? '输入输出模板已存在' : '已解析输入输出模板')
          this.loadModelConfig()
          return
        }
        this.$message.warning(data.message || '未解析到输入输出模板，请确认镜像暴露 /schema 或 OpenAPI')
      }).catch(error => {
        this.$message.error((error && error.message) || '输入参数解析失败')
      }).finally(() => {
        this.detectingTemplate = false
      })
    },
    openTemplateDialog() {
      this.templateActiveTab = 'input'
      this.selectedTaskType = schemaTaskType(this.inputSchema) ||
        schemaTaskType(this.outputSchema) || this.selectedTaskType || 'generic_json'
      this.templateDialogVisible = true
    },
    taskLabel(value) {
      const option = this.taskOptions.find(item => item.value === value)
      return option ? option.label : ''
    },
    applySelectedPreset() {
      if (this.selectedTaskType === 'auto') {
        this.detectTemplate()
        return
      }
      const preset = clonePreset(this.selectedTaskType)
      this.templateForm.inputSchema = JSON.stringify(preset.inputSchema || {}, null, 2)
      this.templateForm.outputSchema = JSON.stringify(preset.outputSchema || {}, null, 2)
      this.templateForm.exampleRequest = JSON.stringify(preset.exampleRequest || {}, null, 2)
      this.templateForm.exampleResponse = JSON.stringify(preset.exampleResponse || {}, null, 2)
      this.templateActiveTab = 'input'
    },
    saveTemplate() {
      let payload
      try {
        const inputSchema = this.markTemplateSource(
          this.normalizeJsonText(this.templateForm.inputSchema, 'Input Schema'),
          'manual'
        )
        const outputSchema = this.markTemplateSource(
          this.normalizeJsonText(this.templateForm.outputSchema, 'Output Schema'),
          'manual'
        )
        payload = {
          inputSchema: this.normalizeJsonText(this.templateForm.inputSchema, '输入 Schema'),
          outputSchema: this.normalizeJsonText(this.templateForm.outputSchema, '输出 Schema'),
          exampleRequest: this.normalizeJsonText(this.templateForm.exampleRequest, '示例请求'),
          exampleResponse: this.normalizeJsonText(this.templateForm.exampleResponse, '示例响应')
        }
        payload.inputSchema = inputSchema
        payload.outputSchema = outputSchema
      } catch (e) {
        this.$message.warning(e.message)
        return
      }

      this.savingTemplate = true
      saveIoTemplate(this.model.id, payload).then(() => {
        this.$message.success('输入输出配置已保存')
        this.templateDialogVisible = false
        this.loadModelConfig()
      }).catch(error => {
        this.$message.error((error && error.message) || '输入输出配置保存失败')
      }).finally(() => {
        this.savingTemplate = false
      })
    },
    markTemplateSource(schemaText, source) {
      const data = this.parseJson(schemaText, {})
      if (!data || typeof data !== 'object' || Array.isArray(data) || !data.type) return schemaText
      data['x-template-source'] = source
      if (!data['x-task-type'] && this.selectedTaskType && this.selectedTaskType !== 'auto') {
        data['x-task-type'] = this.selectedTaskType
      }
      return JSON.stringify(data, null, 2)
    },
    parseJson(value, fallback) {
      if (!value) return fallback
      if (typeof value === 'object') return value
      try {
        return JSON.parse(value)
      } catch (e) {
        return fallback
      }
    },
    formatJsonText(value, fallback) {
      const data = this.parseJson(value, null)
      if (data === null || data === undefined || data === '') return fallback
      try {
        return JSON.stringify(data, null, 2)
      } catch (e) {
        return typeof value === 'string' && value.trim() ? value : fallback
      }
    },
    normalizeJsonText(value, label) {
      const text = (value || '').trim() || '{}'
      try {
        JSON.parse(text)
        return text
      } catch (e) {
        throw new Error(label + ' 不是合法 JSON')
      }
    },
    buildInitialValue(schema, example) {
      const result = { ...(example || {}) }
      Object.keys(schema.properties || {}).forEach(key => {
        const field = schema.properties[key] || {}
        if (result[key] === undefined && field.default !== undefined) result[key] = field.default
        if (result[key] === undefined && field.type === 'object') result[key] = {}
        if (result[key] === undefined && field.type === 'array') result[key] = []
        if (result[key] === undefined && field.type === 'boolean') result[key] = false
      })
      return result
    },
    async buildRequest() {
      if (this.hasObjectSchema) {
        const valid = await this.$refs.schemaForm.validate()
        if (!valid) throw new Error('请填写完整的模型输入参数')
        return this.formValue
      }
      if (this.hasSchema) {
        if (this.inputSchema.type === 'array') {
          try {
            const value = JSON.parse(this.schemaInputText || '[]')
            if (!Array.isArray(value)) throw new Error()
            return value
          } catch (e) {
            throw new Error('输入内容不是有效的 JSON 数组')
          }
        }
        return this.schemaValue
      }
      try {
        return JSON.parse(this.rawInput || '{}')
      } catch (e) {
        throw new Error('输入内容不是有效的 JSON')
      }
    },
    async sendRequest() {
      if (this.sending) return
      let requestBody
      try {
        requestBody = await this.buildRequest()
      } catch (e) {
        this.$message.warning(e.message)
        return
      }

      this.sending = true
      this.lastResult = null
      this.clearPolling()
      const inputJson = JSON.stringify(requestBody)
      realtimeInfer({ modelId: this.model.id, inputJson }).then(res => {
        const data = res.data || {}
        this.lastResult = {
          ...data,
          apiUrl: data.apiUrl || this.apiUrl,
          requestBody: data.requestBody || inputJson,
          status: data.status || 'PENDING'
        }
        this.$message.success('模型试验已提交')
        if (data.id) this.startPolling(data.id)
      }).catch(error => {
        this.lastResult = {
          status: 'FAILED',
          errorMessage: error.message || '网络请求失败',
          requestId: '-',
          durationMs: 0
        }
      }).finally(() => {
        this.sending = false
      })
    },
    startPolling(recordId) {
      this.clearPolling()
      this.pollingTimer = window.setInterval(() => {
        this.refreshRecord(recordId)
      }, 2000)
      this.refreshRecord(recordId)
    },
    refreshRecord(recordId) {
      getTestRecord(recordId).then(res => {
        const data = res.data || {}
        this.lastResult = {
          ...this.lastResult,
          ...data
        }
        if (this.isFinishedStatus(data.status)) {
          this.clearPolling()
          if (data.status === 'SUCCESS') this.$message.success('模型运行完成')
          else this.$message.warning('模型返回异常')
        }
      }).catch(() => {
        this.clearPolling()
      })
    },
    clearPolling() {
      if (this.pollingTimer) {
        window.clearInterval(this.pollingTimer)
        this.pollingTimer = null
      }
    },
    isFinishedStatus(status) {
      return ['SUCCESS', 'FAILED', 'ERROR', 'TIMEOUT', 'CANCELLED', 'CANCELED'].includes(status)
    },
    clearInput() {
      this.clearPolling()
      this.lastResult = null
      if (this.hasObjectSchema) {
        this.formValue = this.buildInitialValue(this.inputSchema, {})
      } else if (this.hasSchema) {
        this.schemaValue = this.inputSchema.default !== undefined
          ? this.inputSchema.default
          : this.defaultSchemaValue()
        this.schemaInputText = JSON.stringify(
          Array.isArray(this.inputSchema.default) ? this.inputSchema.default : [],
          null,
          2
        )
      } else {
        this.rawInput = '{}'
      }
    },
    defaultSchemaValue() {
      if (this.inputSchema.type === 'boolean') return false
      if (this.inputSchema.type === 'number' || this.inputSchema.type === 'integer') return 0
      if (this.inputSchema.type === 'string') return ''
      if (this.inputSchema.type === 'array') return []
      return {}
    },
    copyResult() {
      const text = typeof this.parsedResult === 'string'
        ? this.parsedResult
        : JSON.stringify(this.parsedResult, null, 2)
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(text).then(() => this.$message.success('结果已复制'))
        return
      }
      const input = document.createElement('textarea')
      input.value = text
      document.body.appendChild(input)
      input.select()
      document.execCommand('copy')
      document.body.removeChild(input)
      this.$message.success('结果已复制')
    },
    statusText(status) {
      const map = {
        RUNNING: '运行中',
        STOPPED: '已停止',
        IMAGE_BUILDING: '构建中',
        BUILDING: '构建中',
        PUSHING: '推送中',
        BUILD_FAILED: '构建失败',
        DEPLOYING: '部署中',
        DEPLOY_FAILED: '部署失败'
      }
      return map[status] || status || '未知'
    },
    statusType(status) {
      if (status === 'RUNNING') return 'success'
      if (status === 'STOPPED') return 'info'
      if (/FAILED/.test(status || '')) return 'danger'
      return 'warning'
    },
    testStatusText(status) {
      const map = {
        PENDING: '待处理',
        QUEUED: '排队中',
        RUNNING: '执行中',
        SUCCESS: '调用成功',
        FAILED: '调用失败',
        ERROR: '调用异常',
        TIMEOUT: '调用超时',
        CANCELLED: '已取消',
        CANCELED: '已取消'
      }
      return map[status] || status || '未知'
    },
    testStatusType(status) {
      if (status === 'SUCCESS') return 'success'
      if (status === 'FAILED' || status === 'ERROR' || status === 'TIMEOUT') return 'danger'
      if (status === 'RUNNING') return 'warning'
      return 'info'
    }
  }
}
</script>

<style scoped>
.workspace { margin-top: 0; }
.model-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
  padding: 18px 22px;
  border: 1px solid #e7eaf3;
  border-radius: 12px;
  background: linear-gradient(135deg, #fff 0%, #f7f5ff 62%, #eff7ff 100%);
  box-shadow: 0 10px 24px rgba(35,43,74,.06);
}
.summary-main { display: flex; align-items: center; gap: 11px; }
.model-mark {
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 9px;
  color: #fff;
  background: linear-gradient(135deg, #4a6b5d, #6b8f71);
}
.model-mark-svg {
  width: 20px;
  height: 20px;
}
.summary-main { min-width: 0; }
.summary-main > div { min-width: 0; }
.summary-main strong {
  display: block;
  max-width: 720px;
  overflow: hidden;
  color: #1f2a44;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.summary-main span { display: block; margin-top: 4px; color: #8a93a5; font-size: 11px; }
.summary-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}
.workspace-grid { display: grid; grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); gap: 16px; align-items: stretch; }
.panel {
  min-height: 520px;
  display: flex;
  flex-direction: column;
  padding: 20px;
  box-sizing: border-box;
  border: 1px solid #e7eaf3;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35,43,74,.06);
}
.panel-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 14px; margin-bottom: 14px; }
.panel-head h3 { margin: 0; color: #1f2a44; font-size: 17px; }
.panel-head p { margin: 5px 0 0; color: #7b8496; font-size: 12px; }
.panel-note { color: #8a93a5; }
.template-actions { display: flex; align-items: center; gap: 8px; }
.template-status-tag {
  max-width: 92px;
  overflow: hidden;
  border-radius: 5px;
  font-weight: 600;
  text-overflow: ellipsis;
}
.template-preset-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
  padding: 13px 14px;
  border: 1px solid #e4edf0;
  border-radius: 10px;
  background: #f8fbfb;
}
.preset-title {
  color: #1f2a44;
  font-size: 14px;
  font-weight: 700;
}
.preset-desc {
  margin-top: 4px;
  color: #7b8496;
  font-size: 12px;
  line-height: 1.5;
}
.preset-controls {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}
.template-config-tip { margin-bottom: 12px; }
.template-editor >>> textarea {
  font-family: Consolas, monospace;
  line-height: 1.6;
}
.panel-content, .result-content { flex: 1; min-height: 0; overflow-y: auto; }
.raw-input >>> textarea {
  color: #dbe7ff;
  border: none;
  border-radius: 8px;
  background: #111827;
  font-family: Consolas, monospace;
  line-height: 1.7;
}
.root-number-input { width: 100%; }
.action-bar { display: flex; justify-content: flex-end; gap: 8px; margin-top: 14px; padding-top: 14px; border-top: 1px solid #edf0f6; }
.empty-result { flex: 1; display: flex; align-items: center; justify-content: center; color: #8a93a5; font-size: 12px; }
.result-status { display: flex; align-items: center; flex-wrap: wrap; gap: 10px; margin-bottom: 14px; color: #8a93a5; font-size: 11px; }
.error-result { display: flex; gap: 12px; padding: 18px; color: #b42318; border-radius: 8px; background: #fff1f0; }
.error-result i { font-size: 22px; }
.error-result strong { font-size: 14px; }
.error-result p { margin: 6px 0 0; font-size: 12px; line-height: 1.6; }
@media (max-width: 960px) {
  .workspace-grid { grid-template-columns: 1fr; }
  .panel { min-height: 440px; }
  .model-summary { align-items: flex-start; flex-direction: column; }
  .summary-actions { width: 100%; justify-content: space-between; }
}
</style>

