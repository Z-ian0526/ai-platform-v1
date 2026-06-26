<template>
  <el-form ref="form" :model="localValue" :rules="rules" label-position="top" class="schema-form">
    <template v-for="field in fields">
      <el-form-item :key="field.key" :label="field.label" :prop="field.key">
        <div v-if="field.description" class="field-description">
          {{ field.description }}
        </div>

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

        <el-input-number
          v-else-if="field.schema.type === 'number' || field.schema.type === 'integer'"
          :value="localValue[field.key]"
          :min="field.schema.minimum"
          :max="field.schema.maximum"
          :step="field.schema.type === 'integer' ? 1 : (field.schema.multipleOf || 0.1)"
          controls-position="right"
          @input="setField(field.key, $event)"
        />

        <el-upload
          v-else-if="isFileField(field.schema)"
          action="#"
          :auto-upload="false"
          :limit="1"
          :show-file-list="true"
          :on-change="file => readFile(field.key, file)"
          :on-remove="() => setField(field.key, '')"
        >
          <el-button size="small" icon="el-icon-upload2">选择文件</el-button>
          <div slot="tip" class="el-upload__tip">文件将转为 Base64 后提交给模型。</div>
        </el-upload>

        <div
          v-else-if="isNumericArray(field.schema)"
          class="numeric-array"
        >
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
      arrayText: {}
    }
  },
  computed: {
    fields() {
      const properties = this.schema.properties || {}
      return Object.keys(properties).map(key => ({
        key,
        schema: properties[key] || {},
        label: this.safeText(properties[key].title, key),
        description: this.safeText(properties[key].description, ''),
        placeholder: this.safeText(properties[key].placeholder, '请输入' + this.safeText(properties[key].title, key))
      }))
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
        if (field.schema.type === 'object' && !result[field.key]) {
          result[field.key] = {}
        }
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
    validate() {
      return new Promise(resolve => {
        this.$refs.form.validate(valid => resolve(valid))
      })
    },
    isFileField(schema) {
      return schema.format === 'byte' || schema.format === 'binary' || schema.contentEncoding === 'base64'
    },
    isLongText(schema) {
      return schema.format === 'textarea' || schema.maxLength > 120
    },
    readFile(key, file) {
      const reader = new FileReader()
      reader.onload = event => {
        const dataUrl = event.target.result || ''
        this.setField(key, dataUrl.indexOf(',') >= 0 ? dataUrl.split(',')[1] : dataUrl)
      }
      reader.readAsDataURL(file.raw)
    }
  }
}
</script>

<style scoped>
.schema-form { width: 100%; }
.schema-form >>> .el-form-item { margin-bottom: 16px; }
.schema-form >>> .el-form-item__label {
  padding-bottom: 5px;
  color: #344054;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.4;
}
.schema-form >>> .el-select,
.schema-form >>> .el-input-number { width: 100%; }
.schema-form >>> .el-input__inner,
.schema-form >>> .el-textarea__inner { border-radius: 7px; background: #fafbfc; }
.field-description { margin: -2px 0 7px; color: #8a93a5; font-size: 11px; line-height: 1.5; }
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
  padding: 14px 14px 1px;
  border: 1px solid #e8ebf2;
  border-radius: 8px;
  background: #fafbfe;
}
@media (max-width: 640px) {
  .numeric-array { grid-template-columns: 1fr; }
}
</style>
