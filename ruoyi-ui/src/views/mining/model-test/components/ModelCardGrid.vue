<template>
  <section class="model-gallery">
    <div class="gallery-toolbar">
      <div>
        <h3>选择模型</h3>
        <p>卡片信息来自模型管理，运行中的模型可直接进入试验。</p>
      </div>
      <div class="filters">
        <el-input
          v-model="keyword"
          size="small"
          clearable
          prefix-icon="el-icon-search"
          placeholder="搜索模型名称"
        />
        <el-select v-model="modelType" size="small" clearable placeholder="全部类型">
          <el-option v-for="type in modelTypes" :key="type" :label="type" :value="type" />
        </el-select>
      </div>
    </div>

    <div v-loading="loading" class="card-grid">
      <article
        v-for="(model, index) in filteredModels"
        :key="model.id"
        class="model-card"
        :class="{ disabled: effectiveStatus(model) !== 'RUNNING' }"
        @click="$emit('select', model)"
      >
        <span class="card-index">{{ padIndex(index + 1) }}</span>
        <div class="model-icon" :class="typeClass(model.modelType)" v-html="modelIcon(model.modelType)" />
        <h4>{{ model.modelName }}</h4>
        <p class="description">{{ model.description || '暂无模型简介' }}</p>
        <div class="tag-row">
          <el-tag size="mini" effect="plain">{{ model.modelType || '通用模型' }}</el-tag>
          <el-tag
            size="mini"
            :type="statusType(effectiveStatus(model))"
          >
            {{ statusText(effectiveStatus(model)) }}
          </el-tag>
        </div>
        <p v-if="statusReason(model)" class="fail-reason">{{ statusReason(model) }}</p>
        <div class="card-meta">
          <span><i class="el-icon-user" /> {{ model.owner || model.createBy || '平台模型' }}</span>
          <span><i class="el-icon-collection-tag" /> {{ model.versionNo || 'v1.0.0' }}</span>
        </div>
      </article>

      <el-empty
        v-if="!loading && !filteredModels.length"
        description="没有符合条件的模型"
        class="empty-models"
      />
    </div>
  </section>
</template>

<script>
export default {
  name: 'ModelCardGrid',
  props: {
    models: { type: Array, default: () => [] },
    loading: { type: Boolean, default: false }
  },
  data() {
    return {
      keyword: '',
      modelType: ''
    }
  },
  computed: {
    modelTypes() {
      return [...new Set(this.models.map(model => model.modelType).filter(Boolean))]
    },
    filteredModels() {
      const keyword = this.keyword.trim().toLowerCase()
      return this.models.filter(model => {
        const matchesName = !keyword || (model.modelName || '').toLowerCase().includes(keyword)
        const matchesType = !this.modelType || model.modelType === this.modelType
        return matchesName && matchesType
      })
    }
  },
  methods: {
    padIndex(index) {
      return String(index).padStart(2, '0')
    },
    typeClass(type) {
      const value = (type || '').toLowerCase()
      if (/image|vision|onnx|detect/.test(value)) return 'type-vision'
      if (/classif|predict/.test(value)) return 'type-classify'
      if (/text|nlp|language/.test(value)) return 'type-text'
      if (/time|forecast/.test(value)) return 'type-time'
      return 'type-general'
    },
    modelIcon(type) {
      const value = (type || '').toLowerCase()
      // 矿产地质主题 SVG 图标，16x16 viewBox，细线矿物感
      if (/image|vision|onnx|detect/.test(value)) {
        return '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="3" cy="6" r="2"/><circle cx="8" cy="4" r="1.5"/><circle cx="10" cy="9" r="2"/><circle cx="5" cy="11" r="1.5"/><path d="M3 6l5-2 2 5-5 3L2 9z"/></svg>'
      }
      if (/classif|predict/.test(value)) {
        return '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M1 15V8l3.5-6 3.5 3 3.5-4L15 8v7"/><path d="M5 11l2.5-1.5L10 11"/></svg>'
      }
      if (/text|nlp|language/.test(value)) {
        return '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M14 4v8l-3 2V6L8 3 5 4.5V2L8 0z"/><path d="M2 10l1.5-2L5 10"/><line x1="3" y1="9" x2="4.5" y2="9"/></svg>'
      }
      if (/time|forecast/.test(value)) {
        return '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 14V8l5-7 5 7v6"/><line x1="1" y1="8" x2="15" y2="8"/></svg>'
      }
      return '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="1" y="1" width="6" height="6" rx="1"/><rect x="9" y="1" width="6" height="6" rx="1"/><rect x="1" y="9" width="6" height="6" rx="1"/><polygon points="11,9 15,9 13,15 9,15"/></svg>'
    },
    effectiveStatus(model) {
      const primaryStatuses = ['IMPORTING', 'IMPORT_FAILED', 'IMAGE_BUILDING', 'BUILDING', 'PUSHING', 'PUSHED', 'IMAGE_READY', 'BUILD_FAILED']
      if (primaryStatuses.includes(model.status)) return model.status
      return model.deployStatus || model.status || model.imageStatus
    },
    statusText(status) {
      const map = {
        RUNNING: '运行中',
        IMAGE_BUILDING: '构建中',
        BUILDING: '构建中',
        PUSHING: '推送中',
        IMAGE_READY: '待部署',
        STOPPED: '已停止',
        BUILD_FAILED: '构建失败',
        DEPLOY_FAILED: '部署失败'
      }
      return map[status] || '未部署'
    },
    statusType(status) {
      if (status === 'RUNNING') return 'success'
      if (/FAILED/.test(status || '')) return 'danger'
      if (status === 'IMAGE_BUILDING' || status === 'BUILDING' || status === 'PUSHING') return 'warning'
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
  margin-top: 16px;
  padding: 22px;
  border: 1px solid #e7eaf3;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35,43,74,.05);
}
.gallery-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 20px;
}
.gallery-toolbar h3 { margin: 0; color: #1f2a44; font-size: 18px; }
.gallery-toolbar p { margin: 6px 0 0; color: #7b8496; font-size: 12px; }
.filters { display: flex; gap: 10px; width: 420px; }
.filters .el-input { flex: 1; }
.filters .el-select { width: 150px; }
.card-grid {
  min-height: 220px;
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 16px;
}
.model-card {
  position: relative;
  min-width: 0;
  min-height: 250px;
  padding: 26px 20px 18px;
  box-sizing: border-box;
  overflow: hidden;
  border: 1px solid #e7e5f5;
  border-radius: 14px;
  background: linear-gradient(180deg, #eeebff 0, #fff 46%);
  box-shadow: 0 8px 20px rgba(64,55,120,.08);
  cursor: pointer;
  transition: transform .2s ease, box-shadow .2s ease, border-color .2s ease;
}
.model-card:hover {
  transform: translateY(-4px);
  border-color: #b8afff;
  box-shadow: 0 14px 28px rgba(83,70,156,.15);
}
.model-card.disabled { cursor: not-allowed; filter: grayscale(.2); opacity: .72; }
.model-card.disabled:hover { transform: none; box-shadow: 0 8px 20px rgba(64,55,120,.08); }
.card-index {
  position: absolute;
  top: 0;
  left: 16px;
  padding: 5px 6px 9px;
  color: #6658d9;
  background: #fff;
  clip-path: polygon(0 0, 100% 0, 100% 78%, 50% 100%, 0 78%);
  font-size: 12px;
  font-weight: 700;
}
.model-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
  border-radius: 14px;
  color: #fff;
  box-shadow: 0 8px 16px rgba(60,70,60,.18);
}
.model-icon :deep(svg) {
  width: 28px;
  height: 28px;
}
.type-general { background: linear-gradient(135deg, #4a6b5d, #6b8f71); }
.type-vision { background: linear-gradient(135deg, #567568, #7a9a7e); }
.type-classify { background: linear-gradient(135deg, #8b7355, #a8916b); }
.type-text { background: linear-gradient(135deg, #5c6e7a, #7a8e9b); }
.type-time { background: linear-gradient(135deg, #7a5c4f, #9b7b6a); }
.model-card h4 {
  margin: 0 0 9px;
  overflow: hidden;
  color: #20283e;
  font-size: 16px;
  text-align: center;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.description {
  height: 42px;
  margin: 0 0 13px;
  overflow: hidden;
  color: #737b8e;
  font-size: 12px;
  line-height: 21px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.tag-row { display: flex; justify-content: center; gap: 6px; min-height: 24px; }
.fail-reason {
  display: -webkit-box;
  min-height: 18px;
  margin: 8px 0 0;
  overflow: hidden;
  color: #f56c6c;
  font-size: 12px;
  line-height: 18px;
  text-align: center;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}
.card-meta {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-top: 14px;
  padding-top: 13px;
  border-top: 1px solid #efedf7;
  color: #9aa1b1;
  font-size: 11px;
}
.card-meta span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.empty-models { grid-column: 1 / -1; }
@media (max-width: 1599px) {
  .card-grid { grid-template-columns: repeat(4, minmax(0, 1fr)); }
}
@media (max-width: 1199px) {
  .card-grid { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}
@media (max-width: 960px) {
  .card-grid { grid-template-columns: repeat(2, minmax(0, 1fr)); }
}
@media (max-width: 768px) {
  .gallery-toolbar { align-items: stretch; flex-direction: column; }
  .filters { width: 100%; }
  .card-grid { grid-template-columns: 1fr; }
}
</style>
