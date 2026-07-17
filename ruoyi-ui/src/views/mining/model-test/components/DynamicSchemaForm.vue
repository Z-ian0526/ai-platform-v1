<template>
  <el-form ref="form" :model="localValue" :rules="rules" label-position="top" class="schema-form">
    <template v-for="field in fields">
      <el-form-item :key="field.key" :prop="field.key" class="schema-field">
        <template slot="label">
          <span>{{ field.label }}</span>
          <el-tooltip v-if="field.description" :content="field.description" placement="top" effect="light">
            <i class="el-icon-question field-help" />
          </el-tooltip>
        </template>

        <dynamic-schema-form
          v-if="field.schema.type === 'object'"
          :value="localValue[field.key] || {}"
          :schema="field.schema"
          nested
          @input="setField(field.key, $event)"
        />

        <el-select
          v-else-if="field.schema.enum"
          :value="localValue[field.key]"
          clearable
          filterable
          :placeholder="'请选择' + field.label"
          @input="setField(field.key, $event)"
        >
          <el-option
            v-for="option in field.schema.enum"
            :key="String(option)"
            :label="String(option)"
            :value="option"
          />
        </el-select>

        <el-switch
          v-else-if="field.schema.type === 'boolean'"
          :value="localValue[field.key]"
          @input="setField(field.key, $event)"
        />

        <div v-else-if="isRatioNumber(field.schema)" class="ratio-control">
          <el-slider
            :value="numberValue(localValue[field.key], field.schema.default)"
            :min="field.schema.minimum"
            :max="field.schema.maximum"
            :step="field.schema.multipleOf || 0.01"
            @input="setField(field.key, $event)"
          />
          <el-input-number
            :value="numberValue(localValue[field.key], field.schema.default)"
            :min="field.schema.minimum"
            :max="field.schema.maximum"
            :step="field.schema.multipleOf || 0.01"
            :precision="2"
            controls-position="right"
            @input="setField(field.key, $event)"
          />
        </div>

        <el-input-number
          v-else-if="field.schema.type === 'number' || field.schema.type === 'integer'"
          :value="localValue[field.key]"
          :min="field.schema.minimum"
          :max="field.schema.maximum"
          :step="numericStep(field.schema)"
          controls-position="right"
          @input="setField(field.key, $event)"
        />

        <el-upload
          v-else-if="isFileField(field.schema)"
          :key="field.key + '-' + (uploadResetMap[field.key] || 0)"
          class="file-card-upload"
          action="#"
          :accept="fileAccept(field.schema)"
          :auto-upload="false"
          :limit="1"
          :show-file-list="false"
          :on-change="file => readFile(field.key, file)"
          :on-exceed="files => replaceFile(field.key, files[0])"
          :on-remove="() => removeFile(field.key)"
        >
          <div class="file-input-card">
            <div v-if="filePreviewMap[field.key] && isImageField(field.schema)" class="file-thumb">
              <img :src="filePreviewMap[field.key].url" :alt="filePreviewMap[field.key].name">
            </div>
            <div v-else class="file-thumb file-thumb-empty">
              <i :class="isImageField(field.schema) ? 'el-icon-picture-outline' : 'el-icon-document'" />
            </div>
            <div class="file-meta">
              <strong>{{ filePreviewMap[field.key] ? filePreviewMap[field.key].name : fileButtonText(field.schema) }}</strong>
              <span>{{ filePreviewMap[field.key] ? formatFileSize(filePreviewMap[field.key].size) : fileTipText(field.schema) }}</span>
            </div>
            <div class="file-actions">
              <el-button size="mini" plain>{{ filePreviewMap[field.key] ? '更换' : '上传' }}</el-button>
              <el-button
                v-if="filePreviewMap[field.key]"
                size="mini"
                type="text"
                @click.stop.prevent="removeFile(field.key)"
              >
                移除
              </el-button>
            </div>
          </div>
        </el-upload>

        <div v-else-if="isNumericArray(field.schema)" class="numeric-array">
          <div
            v-for="index in arrayLength(field.key, field.schema)"
            :key="field.key + '-' + index"
            class="numeric-array-item"
          >
            <span>{{ arrayItemLabel(field.schema, index - 1) }}</span>
            <div class="numeric-array-control">
              <el-input-number
                :value="(localValue[field.key] || [])[index - 1]"
                :min="field.schema.items && field.schema.items.minimum"
                :max="field.schema.items && field.schema.items.maximum"
                :step="numericStep(field.schema.items)"
                controls-position="right"
                @input="setArrayItem(field.key, index - 1, $event)"
              />
              <el-button
                v-if="canRemoveArrayItem(field.key, field.schema)"
                type="text"
                icon="el-icon-delete"
                @click="removeArrayItem(field.key, index - 1)"
              />
            </div>
          </div>
          <el-button
            v-if="canAddArrayItem(field.key, field.schema)"
            size="mini"
            plain
            icon="el-icon-plus"
            @click="addArrayItem(field.key, field.schema)"
          >
            添加参数
          </el-button>
        </div>

        <el-input
          v-else-if="field.schema.type === 'array'"
          :value="arrayText[field.key]"
          type="textarea"
          :rows="4"
          placeholder="请输入 JSON 数组"
          @input="setArrayText(field.key, $event)"
        />

        <el-input
          v-else
          :value="localValue[field.key]"
          :type="isLongText(field.schema) ? 'textarea' : 'text'"
          :rows="isLongText(field.schema) ? 4 : undefined"
          :placeholder="field.placeholder"
          @input="setField(field.key, $event)"
        />
      </el-form-item>
    </template>
  </el-form>
</template>

<script>
export default {
  name: 'DynamicSchemaForm',
  props: {
    value: { type: Object, default: () => ({}) },
    schema: { type: Object, default: () => ({}) },
    nested: { type: Boolean, default: false }
  },
  data() {
    return {
      localValue: {},
      arrayText: {},
      filePreviewMap: {},
      uploadResetMap: {}
    }
  },
  computed: {
    fields() {
      const properties = this.schema.properties || {}
      return Object.keys(properties).map(key => {
        const field = properties[key] || {}
        return {
          key,
          schema: field,
          label: this.safeText(field.title, key),
          description: this.safeText(field.description, ''),
          placeholder: this.safeText(field.placeholder, '请输入' + this.safeText(field.title, key))
        }
      })
    },
    rules() {
      const required = this.schema.required || []
      return required.reduce((rules, key) => {
        rules[key] = [{ required: true, message: '请填写该字段', trigger: 'blur' }]
        return rules
      }, {})
    }
  },
  watch: {
    value: {
      immediate: true,
      deep: true,
      handler(value) {
        this.localValue = this.buildValue(value || {})
        this.fields.forEach(field => {
          if (field.schema.type === 'array') {
            this.$set(this.arrayText, field.key, JSON.stringify(this.localValue[field.key] || [], null, 2))
          }
        })
      }
    }
  },
  methods: {
    buildValue(value) {
      const result = { ...value }
      this.fields.forEach(field => {
        if (result[field.key] === undefined && field.schema.default !== undefined) {
          result[field.key] = field.schema.default
        }
        if (field.schema.type === 'object' && !result[field.key]) result[field.key] = {}
        if (field.schema.type === 'array') {
          const values = Array.isArray(result[field.key]) ? [...result[field.key]] : []
          while (values.length < (field.schema.minItems || 0)) {
            values.push(field.schema.items && field.schema.items.default !== undefined
              ? field.schema.items.default
              : null)
          }
          result[field.key] = values
        }
      })
      return result
    },
    setField(key, value) {
      this.$set(this.localValue, key, value)
      this.$emit('input', { ...this.localValue })
    },
    setArrayText(key, text) {
      this.$set(this.arrayText, key, text)
      try {
        const value = JSON.parse(text)
        if (Array.isArray(value)) this.setField(key, value)
      } catch (e) {
        // Keep editing text until it becomes valid JSON.
      }
    },
    setArrayItem(key, index, value) {
      const result = Array.isArray(this.localValue[key]) ? [...this.localValue[key]] : []
      result[index] = value
      this.setField(key, result)
    },
    addArrayItem(key, schema) {
      const result = Array.isArray(this.localValue[key]) ? [...this.localValue[key]] : []
      if (!this.canAddArrayItem(key, schema)) return
      result.push(schema.items && schema.items.default !== undefined ? schema.items.default : null)
      this.setField(key, result)
    },
    removeArrayItem(key, index) {
      const result = Array.isArray(this.localValue[key]) ? [...this.localValue[key]] : []
      result.splice(index, 1)
      this.setField(key, result)
    },
    isNumericArray(schema) {
      const itemType = this.arrayItemType(schema)
      return schema.type === 'array' && (itemType === 'number' || itemType === 'integer')
    },
    arrayItemType(schema) {
      if (schema.items && schema.items.type) return schema.items.type
      const sample = Array.isArray(schema.default) ? schema.default.find(item => item !== null && item !== undefined) : undefined
      if (typeof sample === 'number') return Number.isInteger(sample) ? 'integer' : 'number'
      if (typeof sample === 'string') return 'string'
      if (typeof sample === 'boolean') return 'boolean'
      if (sample && typeof sample === 'object') return 'object'
      return ''
    },
    arrayLength(key, schema) {
      const value = this.localValue[key]
      return (Array.isArray(value) ? value.length : 0) ||
        (Array.isArray(schema.default) ? schema.default.length : 0) ||
        schema.minItems || 1
    },
    canAddArrayItem(key, schema) {
      const length = Array.isArray(this.localValue[key]) ? this.localValue[key].length : 0
      return !schema.maxItems || length < schema.maxItems
    },
    canRemoveArrayItem(key, schema) {
      const length = Array.isArray(this.localValue[key]) ? this.localValue[key].length : 0
      return length > (schema.minItems || 0)
    },
    arrayItemLabel(schema, index) {
      const labels = schema['x-item-labels']
      return Array.isArray(labels)
        ? this.safeText(labels[index], `参数 ${index + 1}`)
        : `参数 ${index + 1}`
    },
    safeText(value, fallback) {
      if (typeof value !== 'string') return fallback
      const text = value.trim()
      return text && !/^\?+$/.test(text) ? text : fallback
    },
    numericStep(schema) {
      if (!schema) return 0.1
      return schema.type === 'integer' ? 1 : (schema.multipleOf || 0.1)
    },
    numberValue(value, fallback) {
      if (typeof value === 'number') return value
      if (typeof fallback === 'number') return fallback
      return 0
    },
    isRatioNumber(schema) {
      return (schema.type === 'number' || schema.type === 'integer') &&
        schema.minimum === 0 && schema.maximum === 1
    },
    validate() {
      return new Promise(resolve => {
        this.$refs.form.validate(valid => resolve(valid))
      })
    },
    isFileField(schema) {
      const format = this.schemaText(schema.format)
      const encoding = this.schemaText(schema.contentEncoding)
      const mediaType = this.schemaText(schema.contentMediaType)
      return format === 'byte' ||
        format === 'binary' ||
        format === 'base64' ||
        encoding === 'base64' ||
        mediaType.startsWith('image/')
    },
    fileAccept(schema) {
      const mediaType = this.schemaText(schema.contentMediaType)
      if (mediaType && mediaType !== 'application/octet-stream' && mediaType !== 'image/*') return mediaType
      return this.isImageField(schema) ? 'image/*' : undefined
    },
    isImageField(schema) {
      const mediaType = this.schemaText(schema.contentMediaType)
      const format = this.schemaText(schema.format)
      const title = this.schemaText(schema.title)
      const description = this.schemaText(schema.description)
      return mediaType.startsWith('image/') ||
        format === 'image' ||
        /image|img|图像|图片/.test(title + description)
    },
    fileButtonText(schema) {
      return this.isImageField(schema) ? '选择图片' : '选择文件'
    },
    fileTipText(schema) {
      if (this.isImageField(schema)) return 'JPG / PNG'
      const mediaType = this.schemaText(schema.contentMediaType)
      return mediaType && mediaType !== 'application/octet-stream' ? mediaType : '文件'
    },
    schemaText(value) {
      return typeof value === 'string' ? value.trim().toLowerCase() : ''
    },
    isLongText(schema) {
      return schema.format === 'textarea' || schema.maxLength > 120
    },
    readFile(key, file) {
      const rawFile = file && file.raw ? file.raw : file
      if (!rawFile) return
      const reader = new FileReader()
      reader.onload = event => {
        const dataUrl = event.target.result || ''
        this.$set(this.filePreviewMap, key, {
          name: file.name || rawFile.name || 'file',
          size: file.size || rawFile.size || 0,
          url: dataUrl
        })
        this.setField(key, dataUrl.indexOf(',') >= 0 ? dataUrl.split(',')[1] : dataUrl)
      }
      reader.readAsDataURL(rawFile)
    },
    replaceFile(key, rawFile) {
      this.resetUpload(key)
      this.$nextTick(() => {
        this.readFile(key, rawFile)
        this.resetUpload(key)
      })
    },
    removeFile(key) {
      this.$delete(this.filePreviewMap, key)
      this.setField(key, '')
      this.resetUpload(key)
    },
    resetUpload(key) {
      this.$set(this.uploadResetMap, key, (this.uploadResetMap[key] || 0) + 1)
    },
    formatFileSize(size) {
      if (!size) return '已选择'
      if (size < 1024) return size + ' B'
      if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
      return (size / 1024 / 1024).toFixed(1) + ' MB'
    }
  }
}
</script>

<style scoped>
.schema-form { width: 100%; }
.schema-form >>> .el-form-item { margin-bottom: 16px; }
.schema-form >>> .el-form-item__label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding-bottom: 6px;
  color: #2f3a4c;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.35;
}
.schema-form >>> .el-select,
.schema-form >>> .el-input-number { width: 100%; }
.schema-form >>> .el-input__inner,
.schema-form >>> .el-textarea__inner {
  border-color: #e3e8ef;
  border-radius: 7px;
  background: #fbfcfe;
}
.field-help {
  color: #98a2b3;
  font-size: 13px;
  cursor: help;
}
.ratio-control {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 112px;
  gap: 14px;
  align-items: center;
}
.ratio-control >>> .el-slider__runway { margin: 14px 0; }
.file-card-upload { width: 100%; }
.file-card-upload >>> .el-upload {
  width: 100%;
  text-align: left;
}
.file-input-card {
  display: grid;
  grid-template-columns: 48px minmax(0, 1fr) auto;
  align-items: center;
  gap: 11px;
  width: 100%;
  min-height: 64px;
  padding: 8px 10px;
  box-sizing: border-box;
  border: 1px solid #e3e8ef;
  border-radius: 9px;
  background: #fbfcfe;
  cursor: pointer;
  transition: border-color .15s ease, box-shadow .15s ease, background .15s ease;
}
.file-input-card:hover {
  border-color: #129080;
  background: #f7fffd;
  box-shadow: 0 8px 18px rgba(15, 118, 110, .07);
}
.file-thumb {
  width: 48px;
  height: 48px;
  overflow: hidden;
  border-radius: 8px;
  background: #f2f4f7;
}
.file-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.file-thumb-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #98a2b3;
  font-size: 20px;
}
.file-meta { min-width: 0; }
.file-meta strong {
  display: block;
  overflow: hidden;
  color: #1f2a44;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.file-meta span {
  display: block;
  margin-top: 4px;
  color: #8a93a5;
  font-size: 12px;
}
.file-actions {
  display: flex;
  align-items: center;
  gap: 7px;
}
.numeric-array {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}
.numeric-array-item span {
  display: block;
  margin-bottom: 5px;
  color: #667085;
  font-size: 12px;
}
.numeric-array-control { display: flex; align-items: center; gap: 6px; }
.numeric-array-control >>> .el-input-number { flex: 1; width: 100%; }
.schema-form .schema-form {
  padding: 13px 13px 1px;
  border: 1px solid #e8ebf2;
  border-radius: 8px;
  background: #fafbfe;
}
@media (max-width: 640px) {
  .numeric-array,
  .ratio-control { grid-template-columns: 1fr; }
  .file-input-card { grid-template-columns: 48px minmax(0, 1fr); }
  .file-actions { grid-column: 2; }
}
</style>
