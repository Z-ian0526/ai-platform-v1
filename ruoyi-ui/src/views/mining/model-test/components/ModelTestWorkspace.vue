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
      <el-tag type="success" effect="dark" size="small">运行中</el-tag>
    </div>

    <div class="workspace-grid">
      <div class="panel input-panel">
        <div class="panel-head">
          <div>
            <h3>推理请求</h3>
            <p>{{ hasSchema ? '输入项由模型模板自动生成。' : '该模型暂无输入模板，请填写 JSON 请求体。' }}</p>
          </div>
          <div class="template-actions">
            <el-button
              size="mini"
              plain
              icon="el-icon-setting"
              @click="openTemplateDialog"
            >
              配置输入输出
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
            <p>结果会按照模型输出结构自动分区展示。</p>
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
          <el-empty description="暂无试验结果">
            <span>填写模型输入后，点击“运行模型”开始试验。</span>
          </el-empty>
        </div>

        <div v-else class="result-content">
          <div class="result-status">
            <el-tag :type="lastResult.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
              {{ lastResult.status === 'SUCCESS' ? '调用成功' : '调用失败' }}
            </el-tag>
            <span v-if="lastResult.statusCode">HTTP {{ lastResult.statusCode }}</span>
            <span v-if="lastResult.durationMs !== undefined">耗时 {{ lastResult.durationMs }} ms</span>
            <span>Request ID：{{ lastResult.requestId || '-' }}</span>
          </div>

          <dynamic-result-renderer
            v-if="lastResult.status === 'SUCCESS'"
            :result="parsedResult"
            :schema="outputSchema"
          />

          <div v-else class="error-result">
            <i class="el-icon-warning-outline" />
            <div>
              <strong>模型调用失败</strong>
              <p>{{ lastResult.errorMessage || parsedResult || '未知错误' }}</p>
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
import { apiTestModel, detectIoTemplate, getApiConfig, getIoTemplate, saveIoTemplate } from '@/api/mining/model'
import DynamicSchemaForm from './DynamicSchemaForm'
import DynamicResultRenderer from './DynamicResultRenderer'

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
      templateForm: {
        inputSchema: '{}',
        outputSchema: '{}',
        exampleRequest: '{}',
        exampleResponse: '{}'
      },
      lastResult: null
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
    hasObjectSchema() {
      return this.hasSchema &&
        this.inputSchema.type === 'object' &&
        Object.keys(this.inputSchema.properties || {}).length > 0
    },
    parsedResult() {
      if (!this.lastResult) return null
      const value = this.lastResult.responseBody
      if (value === null || value === undefined || value === '') return {}
      if (typeof value !== 'string') return value
      try {
        return JSON.parse(value)
      } catch (e) {
        return value
      }
    }
  },
  created() {
    this.loadModelConfig()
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
      this.templateDialogVisible = true
    },
    saveTemplate() {
      let payload
      try {
        payload = {
          inputSchema: this.normalizeJsonText(this.templateForm.inputSchema, '输入 Schema'),
          outputSchema: this.normalizeJsonText(this.templateForm.outputSchema, '输出 Schema'),
          exampleRequest: this.normalizeJsonText(this.templateForm.exampleRequest, '示例请求'),
          exampleResponse: this.normalizeJsonText(this.templateForm.exampleResponse, '示例响应')
        }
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
      const inputJson = JSON.stringify(requestBody)
      apiTestModel({ modelId: this.model.id, input: inputJson }).then(res => {
        const data = res.data || {}
        this.lastResult = {
          ...data,
          apiUrl: data.apiUrl || this.apiUrl,
          requestBody: data.requestBody || inputJson
        }
        if (data.status === 'SUCCESS') this.$message.success('模型运行完成')
        else this.$message.warning('模型返回异常')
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
    clearInput() {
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
    }
  }
}
</script>

<style scoped>
.workspace { margin-top: 16px; }
.model-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
  padding: 13px 18px;
  border: 1px solid #e7eaf3;
  border-radius: 10px;
  background: #fff;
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
.panel-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 14px; margin-bottom: 16px; }
.panel-head h3 { margin: 0; color: #1f2a44; font-size: 17px; }
.panel-head p { margin: 6px 0 0; color: #7b8496; font-size: 12px; }
.template-actions { display: flex; align-items: center; gap: 8px; }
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
}
</style>
