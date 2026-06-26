<template>
  <div class="result-renderer">
    <template v-if="isObject(result)">
      <section v-for="entry in entries" :key="entry.key" class="result-section">
        <div class="section-title">{{ fieldTitle(entry.key) }}</div>

        <div v-if="isImage(entry.key, entry.value)" class="image-result">
          <img :src="imageSource(entry.value)" :alt="entry.key">
        </div>

        <div v-else-if="isScalar(entry.value)" class="scalar-result">
          <strong>{{ formatScalar(entry.value) }}</strong>
          <el-progress
            v-if="isProbability(entry.key, entry.value)"
            :percentage="probability(entry.value)"
            :show-text="false"
            :stroke-width="8"
          />
        </div>

        <el-table
          v-else-if="isObjectArray(entry.value)"
          :data="entry.value"
          size="mini"
          border
          max-height="320"
        >
          <el-table-column
            v-for="column in tableColumns(entry.value)"
            :key="column"
            :prop="column"
            :label="fieldTitle(column)"
            show-overflow-tooltip
          />
        </el-table>

        <div v-else-if="Array.isArray(entry.value)" class="tag-list">
          <el-tag v-for="(item, index) in entry.value" :key="index" size="small">
            {{ formatScalar(item) }}
          </el-tag>
        </div>

        <div v-else class="object-grid">
          <div v-for="child in objectEntries(entry.value)" :key="child.key" class="object-item">
            <span>{{ fieldTitle(child.key) }}</span>
            <strong v-if="isScalar(child.value)">{{ formatScalar(child.value) }}</strong>
            <pre v-else>{{ pretty(child.value) }}</pre>
          </div>
        </div>
      </section>
    </template>

    <el-table
      v-else-if="isObjectArray(result)"
      :data="result"
      size="mini"
      border
      max-height="420"
    >
      <el-table-column
        v-for="column in tableColumns(result)"
        :key="column"
        :prop="column"
        :label="fieldTitle(column, schema.items)"
        show-overflow-tooltip
      />
    </el-table>

    <div v-else-if="isScalarArray(result)" class="tag-list">
      <el-tag v-for="(item, index) in result" :key="index" size="small">
        {{ formatScalar(item) }}
      </el-tag>
    </div>

    <pre v-else-if="Array.isArray(result)" class="complex-array">{{ pretty(result) }}</pre>

    <div v-else class="single-result">{{ formatScalar(result) }}</div>

    <el-collapse class="raw-result">
      <el-collapse-item title="查看原始 JSON" name="raw">
        <pre>{{ pretty(result) }}</pre>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<script>
export default {
  name: 'DynamicResultRenderer',
  props: {
    result: { type: [Object, Array, String, Number, Boolean], default: '' },
    schema: { type: Object, default: () => ({}) }
  },
  computed: {
    entries() {
      return this.objectEntries(this.result)
    }
  },
  methods: {
    isObject(value) {
      return value !== null && typeof value === 'object' && !Array.isArray(value)
    },
    isScalar(value) {
      return value === null || ['string', 'number', 'boolean'].includes(typeof value)
    },
    isObjectArray(value) {
      return Array.isArray(value) && value.length > 0 && value.every(item => this.isObject(item))
    },
    isScalarArray(value) {
      return Array.isArray(value) && value.every(item => this.isScalar(item))
    },
    objectEntries(value) {
      return this.isObject(value)
        ? Object.keys(value).map(key => ({ key, value: value[key] }))
        : []
    },
    fieldTitle(key, schema) {
      const currentSchema = schema || this.schema
      const property = (currentSchema.properties || {})[key]
      if (!property || typeof property.title !== 'string') return key
      const title = property.title.trim()
      return title && !/^\?+$/.test(title) ? title : key
    },
    tableColumns(rows) {
      return [...new Set(rows.reduce((keys, row) => keys.concat(Object.keys(row)), []))]
    },
    isProbability(key, value) {
      return typeof value === 'number' &&
        /confidence|probability|prob|score|rate/i.test(key) &&
        value >= 0 && value <= 1
    },
    probability(value) {
      return Math.round(value * 100)
    },
    isImage(key, value) {
      return typeof value === 'string' &&
        (/image|img|preview/i.test(key) || /^data:image\//.test(value)) &&
        (/^https?:\/\//.test(value) || /^data:image\//.test(value) || value.length > 100)
    },
    imageSource(value) {
      if (/^https?:\/\//.test(value) || /^data:image\//.test(value)) return value
      return 'data:image/png;base64,' + value
    },
    formatScalar(value) {
      if (value === null || value === undefined || value === '') return '-'
      if (typeof value === 'boolean') return value ? '是' : '否'
      if (typeof value === 'number') return Number.isInteger(value) ? String(value) : value.toFixed(4)
      if (typeof value === 'object') return this.pretty(value)
      return String(value)
    },
    pretty(value) {
      return typeof value === 'string' ? value : JSON.stringify(value, null, 2)
    }
  }
}
</script>

<style scoped>
.result-renderer { display: flex; flex-direction: column; gap: 12px; }
.result-section {
  padding: 14px;
  border: 1px solid #e8ebf2;
  border-radius: 9px;
  background: #fbfcfe;
}
.section-title {
  margin-bottom: 10px;
  color: #667085;
  font-size: 12px;
  font-weight: 700;
  text-transform: uppercase;
}
.scalar-result strong { display: block; color: #1f2a44; font-size: 22px; word-break: break-all; }
.scalar-result .el-progress { margin-top: 10px; }
.object-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 10px; }
.object-item { padding: 10px; border-radius: 7px; background: #fff; }
.object-item span { display: block; margin-bottom: 5px; color: #8b94a7; font-size: 11px; }
.object-item strong { color: #28334d; font-size: 15px; word-break: break-all; }
.object-item pre, .raw-result pre {
  margin: 0;
  overflow: auto;
  color: #dbe7ff;
  background: #111827;
  border-radius: 7px;
  padding: 10px;
  font-size: 11px;
  line-height: 1.6;
  white-space: pre-wrap;
}
.complex-array {
  margin: 0;
  overflow: auto;
  padding: 14px;
  color: #dbe7ff;
  border-radius: 7px;
  background: #111827;
  font-size: 11px;
  line-height: 1.6;
  white-space: pre-wrap;
}
.tag-list { display: flex; flex-wrap: wrap; gap: 7px; }
.image-result { text-align: center; }
.image-result img { max-width: 100%; max-height: 420px; border-radius: 8px; object-fit: contain; }
.single-result { padding: 18px; color: #1f2a44; background: #f8f9fc; border-radius: 8px; font-size: 16px; }
.raw-result { border: none; }
.raw-result >>> .el-collapse-item__header { height: 36px; border: none; color: #7b8496; font-size: 12px; }
.raw-result >>> .el-collapse-item__wrap { border: none; }
</style>
