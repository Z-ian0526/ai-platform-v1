<template>
  <section class="model-gallery">
    <div v-loading="loading" class="card-grid">
      <article
        v-for="model in models"
        :key="model.id"
        class="model-card"
        :class="{ disabled: effectiveStatus(model) !== 'RUNNING' }"
        @click="$emit('select', model)"
      >
        <div class="card-top">
          <el-tag class="status-badge" size="mini" :type="statusType(effectiveStatus(model))">
            {{ statusText(effectiveStatus(model)) }}
          </el-tag>
          <div class="model-mark" :class="typeClass(model.modelType)" v-html="modelIcon(model.modelType)" />
          <div class="title-block">
            <h4 :title="model.modelName">{{ model.modelName }}</h4>
            <span>最新版本 {{ model.versionNo || 'v1.0.0' }}</span>
          </div>
        </div>

        <p class="description">{{ model.description || '暂无模型简介，建议在模型管理中补充用途、输入和输出说明。' }}</p>

        <div class="tag-row">
          <span>{{ specialtyName(model) }}</span>
          <span>{{ taskSceneLabel(model.taskScene) }}</span>
          <span>{{ categoryName(model.modelType) }}</span>
        </div>

        <div class="card-foot">
          <span><i class="el-icon-user" /> {{ model.owner || model.createBy || '平台模型' }}</span>
          <span v-if="statusReason(model)" class="fail-reason">{{ statusReason(model) }}</span>
          <span v-else>{{ effectiveStatus(model) === 'RUNNING' ? '点击进入试验' : '等待部署运行' }}</span>
        </div>
      </article>

      <el-empty
        v-if="!loading && !models.length"
        description="没有符合条件的模型"
        class="empty-models"
      />
    </div>
  </section>
</template>

<script>
import { MODEL_CATEGORY_OPTIONS, categoryName as standardCategoryName, taskSceneName } from '@/views/mining/common/classificationOptions'

export default {
  name: 'ModelCardGrid',
  props: {
    models: { type: Array, default: () => [] },
    loading: { type: Boolean, default: false },
    categoryOptions: { type: Array, default: () => [] },
    taskSceneOptions: { type: Array, default: () => [] }
  },
  methods: {
    specialtyName(model) {
      return model.datasetSceneName || '通用专业'
    },
    categoryName(type) {
      return standardCategoryName(type, this.categoryOptions.length ? this.categoryOptions : MODEL_CATEGORY_OPTIONS)
    },
    taskSceneLabel(value) {
      return taskSceneName(value, this.taskSceneOptions)
    },
    typeClass(type) {
      const value = (type || '').toLowerCase()
      if (/image|vision|onnx|detect|segment/.test(value)) return 'type-vision'
      if (/classif|predict/.test(value)) return 'type-classify'
      if (/text|nlp|language/.test(value)) return 'type-text'
      if (/audio|speech|voice/.test(value)) return 'type-audio'
      if (/time|forecast|regression/.test(value)) return 'type-time'
      return 'type-general'
    },
    modelIcon(type) {
      const value = (type || '').toLowerCase()
      if (/image|vision|onnx|detect|segment/.test(value)) {
        return '<svg viewBox="0 0 18 18" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12l3-5 4 3 2-4 3 6"/><rect x="2" y="3" width="14" height="12" rx="2"/><circle cx="6" cy="7" r="1.3"/></svg>'
      }
      if (/classif|predict/.test(value)) {
        return '<svg viewBox="0 0 18 18" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M3 15V8l4-5 4 4 4-3v11"/><path d="M6 12h6"/></svg>'
      }
      if (/text|nlp|language/.test(value)) {
        return '<svg viewBox="0 0 18 18" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 4h10"/><path d="M4 8h8"/><path d="M4 12h6"/><path d="M3 2h12v14H3z"/></svg>'
      }
      if (/audio|speech|voice/.test(value)) {
        return '<svg viewBox="0 0 18 18" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M4 11V7l3-2v8z"/><path d="M10 6c1 1.5 1 4.5 0 6"/><path d="M13 4c2 3 2 7 0 10"/></svg>'
      }
      return '<svg viewBox="0 0 18 18" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"><path d="M9 2l6 3.5v7L9 16l-6-3.5v-7z"/><path d="M9 9l6-3.5"/><path d="M9 9v7"/><path d="M9 9L3 5.5"/></svg>'
    },
    effectiveStatus(model) {
      const primaryStatuses = ['IMPORTING', 'IMPORT_FAILED', 'IMAGE_BUILDING', 'BUILDING', 'PUSHING', 'PUSHED', 'IMAGE_READY', 'BUILD_FAILED']
      if (primaryStatuses.includes(model.status)) return model.status
      return model.deployStatus || model.status || model.imageStatus
    },
    statusText(status) {
      const map = {
        RUNNING: '可试验',
        IMAGE_BUILDING: '构建中',
        BUILDING: '构建中',
        PUSHING: '推送中',
        IMAGE_READY: '待部署',
        STOPPED: '已停止',
        BUILD_FAILED: '构建失败',
        DEPLOY_FAILED: '部署失败'
      }
      return map[status] || '未运行'
    },
    statusType(status) {
      if (status === 'RUNNING') return 'success'
      if (/FAILED/.test(status || '')) return 'danger'
      if (['IMAGE_BUILDING', 'BUILDING', 'PUSHING'].includes(status)) return 'warning'
      return 'info'
    },
    statusReason(model) {
      const status = this.effectiveStatus(model)
      if (status === 'BUILD_FAILED') return model.buildFailReason || model.imageFailReason || model.deployFailReason || ''
      if (status === 'DEPLOY_FAILED') return model.deployFailReason || model.buildFailReason || model.imageFailReason || ''
      return model.buildFailReason || model.imageFailReason || model.deployFailReason || ''
    }
  }
}
</script>

<style scoped>
.model-gallery {
  min-width: 0;
}
.card-grid {
  min-height: 260px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(310px, 1fr));
  align-items: start;
  gap: 12px;
}
.model-card {
  position: relative;
  min-width: 0;
  padding: 14px 15px 12px;
  box-sizing: border-box;
  overflow: hidden;
  border: 1px solid #e8ebf3;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: transform .16s ease, box-shadow .16s ease, border-color .16s ease;
}
.model-card:hover {
  transform: translateY(-2px);
  border-color: #b8deda;
  box-shadow: 0 10px 22px rgba(75, 86, 130, .12);
}
.model-card.disabled {
  cursor: not-allowed;
  background: #fff;
}
.model-card.disabled:hover {
  transform: none;
  box-shadow: none;
}
.card-top {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 4px 56px 0;
  text-align: center;
}
.status-badge {
  position: absolute;
  top: 14px;
  right: 15px;
}
.model-mark {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: #fff;
  background: #0f766e;
  box-shadow: 0 6px 12px rgba(15, 118, 110, .16);
}
.model-mark :deep(svg) {
  width: 24px;
  height: 24px;
}
.type-general,
.type-vision,
.type-classify,
.type-text,
.type-audio,
.type-time { background: #0f766e; }
.title-block {
  width: 100%;
  min-width: 0;
}
.title-block h4 {
  margin: 0 0 4px;
  overflow: hidden;
  color: #252a44;
  font-size: 16px;
  line-height: 1.25;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.title-block span {
  display: block;
  overflow: hidden;
  color: #667085;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.description {
  height: 42px;
  margin: 10px 0 10px;
  overflow: hidden;
  color: #667085;
  font-size: 13px;
  line-height: 21px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.tag-row {
  display: flex;
  gap: 6px;
  min-height: 24px;
  overflow: hidden;
}
.tag-row span {
  max-width: 34%;
  padding: 3px 7px;
  overflow: hidden;
  border-radius: 5px;
  background: #f8fafc;
  color: #667085;
  font-size: 12px;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.card-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-top: 9px;
  padding-top: 9px;
  border-top: 1px solid #eef0f6;
  color: #667085;
  font-size: 12px;
}
.card-foot span {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.fail-reason {
  color: #f56c6c;
}
.empty-models {
  grid-column: 1 / -1;
}
@media (max-width: 768px) {
  .card-grid { grid-template-columns: 1fr; }
}
</style>
