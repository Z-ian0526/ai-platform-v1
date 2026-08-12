<template>
  <div class="result-renderer">
    <section v-if="showDetectionVisual" class="visual-card">
      <div class="visual-head">
        <div>
          <strong>检测结果图</strong>
          <span>{{ detections.length }} 个目标</span>
        </div>
        <el-tag v-if="topDetection" size="mini" type="success">
          {{ detectionLabel(topDetection) }} {{ scoreText(detectionScore(topDetection)) }}
        </el-tag>
      </div>
      <div class="detection-stage">
        <div class="detection-frame">
          <img :src="sourceImage" alt="input image" @load="setImageSize">
          <span
            v-for="(item, index) in detections"
            :key="index"
            class="bbox"
            :style="boxStyle(item)"
          >
            <em>{{ detectionLabel(item) }}</em>
          </span>
        </div>
      </div>
    </section>

    <section v-if="showClassificationVisual" class="visual-card classification-card">
      <div class="visual-head">
        <div>
          <strong>分类结果</strong>
          <span>{{ classificationItems.length }} 个候选类别</span>
        </div>
      </div>
      <div class="classification-layout">
        <img v-if="sourceImage" :src="sourceImage" alt="input image">
        <div class="class-list">
          <div
            v-for="(item, index) in classificationItems"
            :key="index"
            class="class-row"
          >
            <div>
              <strong>{{ item.label || item.class || item.name || '-' }}</strong>
              <span>{{ scoreText(item.score || item.confidence || item.probability) }}</span>
            </div>
            <el-progress
              :percentage="probability(item.score || item.confidence || item.probability)"
              :show-text="false"
              :stroke-width="8"
            />
          </div>
        </div>
      </div>
    </section>

    <section v-if="showSegmentationVisual" class="visual-card">
      <div class="visual-head">
        <div>
          <strong>分割结果</strong>
          <span>原图与 mask 叠加预览</span>
        </div>
      </div>
      <div class="segmentation-stage">
        <img :src="sourceImage" alt="input image">
        <img :src="maskImage" alt="mask image" class="mask-layer">
      </div>
    </section>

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
    schema: { type: Object, default: () => ({}) },
    requestBody: { type: [Object, String], default: null }
  },
  data() {
    return {
      imageSize: { width: 0, height: 0 }
    }
  },
  computed: {
    entries() {
      return this.objectEntries(this.result)
    },
    requestObject() {
      if (!this.requestBody) return {}
      if (typeof this.requestBody === 'object') return this.requestBody
      try {
        return JSON.parse(this.requestBody)
      } catch (e) {
        return {}
      }
    },
    taskType() {
      return this.schema['x-task-type'] || this.schema.taskType || this.inferTaskType()
    },
    sourceImage() {
      return this.findImage(this.requestObject)
    },
    maskImage() {
      if (!this.isObject(this.result)) return ''
      return this.findImage(this.result, ['mask', 'mask_image', 'segmentation', 'overlay'])
    },
    detections() {
      const value = this.firstArray(this.result, ['detections', 'objects', 'predictions', 'boxes', 'results'])
      return value.filter(item => this.isObject(item) && this.detectionBox(item).length >= 4)
    },
    topDetection() {
      return this.detections
        .slice()
        .sort((a, b) => this.detectionScore(b) - this.detectionScore(a))[0]
    },
    classificationItems() {
      if (!this.isObject(this.result)) return []
      const values = this.firstArray(this.result, ['classes', 'predictions', 'labels', 'topk', 'results'])
      if (values.length) {
        return values
          .filter(item => this.isObject(item))
          .map(item => ({
            label: item.label || item.class || item.name || item.category,
            score: item.score || item.confidence || item.probability || item.prob
          }))
      }
      const label = this.result.label || this.result.class || this.result.name || this.result.category
      if (!label) return []
      return [{
        label,
        score: this.result.score || this.result.confidence || this.result.probability || this.result.prob
      }]
    },
    showDetectionVisual() {
      return this.sourceImage && this.detections.length > 0 &&
        (this.taskType === 'object_detection' || this.schema['x-visualization'] === 'image_overlay')
    },
    showClassificationVisual() {
      return this.classificationItems.length > 0 &&
        (this.taskType === 'image_classification' || this.schema['x-visualization'] === 'classification')
    },
    showSegmentationVisual() {
      return this.sourceImage && this.maskImage &&
        (this.taskType === 'image_segmentation' || this.schema['x-visualization'] === 'mask_overlay')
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
      const number = Number(value)
      if (!Number.isFinite(number)) return 0
      return Math.max(0, Math.min(100, Math.round(number * 100)))
    },
    isImage(key, value) {
      return typeof value === 'string' &&
        (/image|img|preview|mask/i.test(key) || /^data:image\//.test(value)) &&
        (/^https?:\/\//.test(value) || /^data:image\//.test(value) || value.length > 100)
    },
    imageSource(value) {
      if (/^https?:\/\//.test(value) || /^data:image\//.test(value)) return value
      return 'data:image/png;base64,' + value
    },
    findImage(value, preferredKeys) {
      const keys = preferredKeys || ['image', 'imageBase64', 'img', 'input_image', 'image_base64', 'picture', 'photo']
      if (!value) return ''
      if (typeof value === 'string') return this.looksLikeImage(value) ? this.imageSource(value) : ''
      if (Array.isArray(value)) {
        for (const item of value) {
          const found = this.findImage(item, preferredKeys)
          if (found) return found
        }
        return ''
      }
      if (!this.isObject(value)) return ''
      for (const key of keys) {
        const item = value[key]
        if (typeof item === 'string' && this.looksLikeImage(item)) return this.imageSource(item)
      }
      for (const key of Object.keys(value)) {
        const item = value[key]
        if (typeof item === 'string' && /image|img|mask|photo|picture/i.test(key) && this.looksLikeImage(item)) {
          return this.imageSource(item)
        }
      }
      return ''
    },
    looksLikeImage(value) {
      return /^https?:\/\//.test(value) || /^data:image\//.test(value) || value.length > 100
    },
    firstArray(value, keys) {
      if (Array.isArray(value)) return value
      if (!this.isObject(value)) return []
      for (const key of keys) {
        if (Array.isArray(value[key])) return value[key]
      }
      return []
    },
    inferTaskType() {
      if (this.detections.length) return 'object_detection'
      if (this.classificationItems.length) return 'image_classification'
      if (this.maskImage) return 'image_segmentation'
      return ''
    },
    setImageSize(event) {
      this.imageSize = {
        width: event.target.naturalWidth || 0,
        height: event.target.naturalHeight || 0
      }
    },
    detectionBox(item) {
      const box = item.bbox || item.box || item.rect || item.rectangle || item.xyxy || item.xywh
      return Array.isArray(box) ? box.map(Number) : []
    },
    detectionLabel(item) {
      return item.label || item.class || item.name || item.category || 'object'
    },
    detectionScore(item) {
      return Number(item.score || item.confidence || item.probability || item.prob || 0)
    },
    scoreText(value) {
      const number = Number(value)
      if (!Number.isFinite(number) || number <= 0) return ''
      return Math.round(number * 1000) / 10 + '%'
    },
    bboxFormat(item) {
      if (item.xywh && !item.xyxy) return 'xywh'
      if (item.xyxy && !item.xywh) return 'xyxy'
      return item.format || item.bbox_format || item.box_format || this.schema['x-bbox-format'] || 'xyxy'
    },
    boxStyle(item) {
      const box = this.detectionBox(item)
      if (box.length < 4) return {}
      const format = this.bboxFormat(item)
      const normalized = box.every(value => value >= 0 && value <= 1)
      let x = box[0]
      let y = box[1]
      let w = format === 'xywh' ? box[2] : box[2] - box[0]
      let h = format === 'xywh' ? box[3] : box[3] - box[1]
      if (!normalized && this.imageSize.width && this.imageSize.height) {
        x = x / this.imageSize.width
        y = y / this.imageSize.height
        w = w / this.imageSize.width
        h = h / this.imageSize.height
      }
      const clamp = value => Math.max(0, Math.min(1, value))
      return {
        left: clamp(x) * 100 + '%',
        top: clamp(y) * 100 + '%',
        width: clamp(w) * 100 + '%',
        height: clamp(h) * 100 + '%'
      }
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
.visual-card {
  padding: 14px;
  border: 1px solid #dfe7ef;
  border-radius: 10px;
  background: #fbfdff;
}
.visual-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}
.visual-head strong { display: block; color: #172033; font-size: 15px; }
.visual-head span { display: block; margin-top: 3px; color: #7b8496; font-size: 12px; }
.detection-stage,
.segmentation-stage {
  position: relative;
  width: 100%;
  overflow: hidden;
  border-radius: 9px;
  background: #101828;
  text-align: center;
}
.detection-frame {
  position: relative;
  display: inline-block;
  max-width: 100%;
  vertical-align: top;
}
.detection-frame img,
.segmentation-stage img {
  display: block;
  max-width: 100%;
  max-height: 560px;
  width: auto;
  height: auto;
  object-fit: contain;
}
.bbox {
  position: absolute;
  box-sizing: border-box;
  border: 2px solid #32d583;
  border-radius: 4px;
  box-shadow: 0 0 0 1px rgba(16,24,40,.35);
}
.bbox em {
  position: absolute;
  left: -2px;
  top: -24px;
  max-width: 180px;
  padding: 3px 6px;
  overflow: hidden;
  color: #fff;
  border-radius: 4px;
  background: #039855;
  font-size: 11px;
  font-style: normal;
  line-height: 1.2;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.classification-layout {
  display: grid;
  grid-template-columns: 120px minmax(0, 1fr);
  gap: 14px;
  align-items: start;
}
.classification-layout img {
  width: 120px;
  height: 120px;
  border-radius: 10px;
  object-fit: cover;
  background: #f2f4f7;
}
.class-list { display: flex; flex-direction: column; gap: 10px; }
.class-row {
  padding: 10px 12px;
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: #fff;
}
.class-row > div {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 7px;
  color: #1f2a44;
  font-size: 13px;
}
.class-row span { color: #7b8496; }
.mask-layer {
  position: absolute;
  inset: 0;
  opacity: .48;
  mix-blend-mode: screen;
}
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
@media (max-width: 640px) {
  .classification-layout { grid-template-columns: 1fr; }
  .classification-layout img { width: 100%; height: 180px; }
}
</style>
