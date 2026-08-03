<template>
  <div class="model-test-page">
    <template v-if="!selectedModel">
      <section class="page-head">
        <div>
          <h2>&#x6A21;&#x578B;&#x8BD5;&#x9A8C;&#x573A;</h2>
          <p>&#x6A21;&#x578B;&#x8BD5;&#x9A8C;&#x573A;&#x662F;&#x5E73;&#x53F0;&#x7684;&#x6A21;&#x578B;&#x9A8C;&#x8BC1;&#x5165;&#x53E3;&#xFF0C;&#x7528;&#x4E8E;&#x9009;&#x62E9;&#x5DF2;&#x90E8;&#x7F72;&#x6A21;&#x578B;&#x53D1;&#x8D77;&#x63A8;&#x7406;&#x8BD5;&#x9A8C;&#xFF0C;&#x5E76;&#x96C6;&#x4E2D;&#x67E5;&#x770B;&#x53EF;&#x8BD5;&#x9A8C;&#x72B6;&#x6001;&#x3001;&#x7248;&#x672C;&#x4FE1;&#x606F;&#x548C;&#x6D4B;&#x8BD5;&#x5165;&#x53E3;&#x3002;</p>
        </div>
        <div class="status-quick-filter" aria-label="&#x8FD0;&#x884C;&#x72B6;&#x6001;&#x7B5B;&#x9009;">
          <button
            v-for="item in statusFilters"
            :key="item.value"
            class="status-chip"
            :class="{ active: queryParams.status === item.value }"
            type="button"
            @click="setFilter('status', item.value)"
          >
            <span>{{ item.label }}</span>
            <em>{{ item.count }}</em>
          </button>
        </div>
      </section>

      <section class="model-market-card">
        <div class="notice-strip">
          &#x9009;&#x62E9;&#x5DF2;&#x90E8;&#x7F72;&#x6A21;&#x578B;&#x8FDB;&#x5165;&#x8BD5;&#x9A8C;&#xFF1B;&#x672A;&#x8FD0;&#x884C;&#x6A21;&#x578B;&#x4FDD;&#x7559;&#x72B6;&#x6001;&#x548C;&#x539F;&#x56E0;&#xFF0C;&#x4FBF;&#x4E8E;&#x6392;&#x67E5;&#x90E8;&#x7F72;&#x94FE;&#x8DEF;&#x3002;
        </div>
        <div class="model-market-layout">
          <aside class="filter-rail">
            <div class="filter-section">
              <div class="filter-title-row">
                <strong>&#x4E13;&#x4E1A;</strong>
                <el-button type="text" icon="el-icon-refresh-left" @click="resetQuery">&#x91CD;&#x7F6E;</el-button>
              </div>
              <button
                v-for="item in specialtyFilters"
                :key="item.value"
                class="filter-chip"
                :class="{ active: queryParams.specialty === item.value }"
                type="button"
                @click="setFilter('specialty', item.value)"
              >
                <span>{{ item.label }}</span>
                <em>{{ item.count }}</em>
              </button>
            </div>

            <div class="filter-section">
              <div class="filter-title-row"><strong>&#x573A;&#x666F;</strong></div>
              <button
                v-for="item in taskSceneFilters"
                :key="item.value"
                class="filter-chip"
                :class="{ active: queryParams.taskScene === item.value }"
                type="button"
                @click="setFilter('taskScene', item.value)"
              >
                <span>{{ item.label }}</span>
                <em>{{ item.count }}</em>
              </button>
            </div>

            <div class="filter-section">
              <div class="filter-title-row"><strong>&#x7C7B;&#x522B;</strong></div>
              <button
                v-for="item in categoryFilters"
                :key="item.value"
                class="filter-chip"
                :class="{ active: queryParams.modelType === item.value }"
                type="button"
                @click="setFilter('modelType', item.value)"
              >
                <span>{{ item.label }}</span>
                <em>{{ item.count }}</em>
              </button>
            </div>

          </aside>

          <main class="model-market-main">
            <div class="gallery-toolbar">
              <div>
                <h3>&#x6A21;&#x578B; <span>{{ filteredModels.length }}</span></h3>
                <p>&#x8FD0;&#x884C;&#x4E2D;&#x7684;&#x6A21;&#x578B;&#x53EF;&#x76F4;&#x63A5;&#x8FDB;&#x5165;&#x8BD5;&#x9A8C;&#xFF0C;&#x5361;&#x7247;&#x5C55;&#x793A;&#x6765;&#x81EA;&#x6A21;&#x578B;&#x7BA1;&#x7406;&#x7684;&#x90E8;&#x7F72;&#x548C;&#x7248;&#x672C;&#x4FE1;&#x606F;&#x3002;</p>
              </div>
              <div class="toolbar-controls">
                <el-input
                  v-model="queryParams.keyword"
                  clearable
                  size="small"
                  prefix-icon="el-icon-search"
                  placeholder="&#x8BF7;&#x8F93;&#x5165;&#x6A21;&#x578B;&#x540D;&#x79F0;&#x6216;&#x8BF4;&#x660E;"
                  @keyup.enter.native="applyQuery"
                  @clear="applyQuery"
                />
                <el-select v-model="queryParams.sortBy" size="small" placeholder="&#x9ED8;&#x8BA4;&#x6392;&#x5E8F;" @change="applyQuery">
                  <el-option v-for="item in sortOptions" :key="item.value" :label="item.label" :value="item.value" />
                </el-select>
                <el-button size="small" type="primary" icon="el-icon-search" @click="applyQuery">&#x67E5;&#x8BE2;</el-button>
              </div>
            </div>

            <model-card-grid
              :models="filteredModels"
              :loading="loading"
              :category-options="categoryOptions"
              :task-scene-options="taskSceneOptions"
              @select="openModel"
            />
          </main>
        </div>
      </section>
    </template>

    <model-test-workspace
      v-else
      :key="selectedModel.id"
      :model="selectedModel"
      @back="backToModels"
    />
  </div>
</template>

<script>
import { listModel } from '@/api/mining/model'
import { listCategoryStandard } from '@/api/resource/categoryStandard'
import ModelCardGrid from './components/ModelCardGrid'
import ModelTestWorkspace from './components/ModelTestWorkspace'
import {
  CATEGORY_TYPE,
  MODEL_CATEGORY_OPTIONS,
  TASK_SCENE_OPTIONS,
  taskSceneName,
  toCategoryOptions,
  toSpecialtyOptions
} from '@/views/mining/common/classificationOptions'

export default {
  name: 'MiningModelTest',
  components: { ModelCardGrid, ModelTestWorkspace },
  data() {
    return {
      loading: false,
      modelList: [],
      specialtyOptions: [],
      categoryOptions: MODEL_CATEGORY_OPTIONS.slice(),
      taskSceneOptions: TASK_SCENE_OPTIONS.slice(),
      queryParams: {
        keyword: '',
        specialty: '',
        modelType: '',
        taskScene: '',
        status: '',
        sortBy: 'default'
      },
      activeQuery: {
        keyword: '',
        specialty: '',
        modelType: '',
        taskScene: '',
        status: '',
        sortBy: 'default'
      },
      statusOptions: [
        { label: '\u53ef\u8bd5\u9a8c', value: 'RUNNING' },
        { label: '\u6784\u5efa\u4e2d', value: 'BUILDING' },
        { label: '\u672a\u8fd0\u884c', value: 'STOPPED' },
        { label: '\u5931\u8d25', value: 'FAILED' }
      ],
      sortOptions: [
        { label: '\u9ed8\u8ba4\u6392\u5e8f', value: 'default' },
        { label: '\u72b6\u6001\u4f18\u5148', value: 'status' },
        { label: '\u540d\u79f0 A-Z', value: 'name' }
      ]
    }
  },
  computed: {
    selectedModelId() {
      return this.$route.query.modelId ? String(this.$route.query.modelId) : ''
    },
    selectedModel() {
      return this.modelList.find(model => String(model.id) === this.selectedModelId) || null
    },
    filteredModels() {
      const query = this.activeQuery
      const keyword = query.keyword.trim().toLowerCase()
      const rows = this.modelList.filter(model => {
        const text = [
          model.modelName,
          model.description,
          model.modelType,
          model.datasetSceneName,
          this.taskSceneLabel(model.taskScene)
        ].join(' ').toLowerCase()

        return (!keyword || text.includes(keyword)) &&
          (!query.specialty || this.specialtyValue(model) === query.specialty) &&
          (!query.modelType || model.modelType === query.modelType) &&
          (!query.taskScene || (model.taskScene || '') === query.taskScene) &&
          (!query.status || this.statusGroup(model) === query.status)
      })

      return rows.sort((a, b) => {
        if (query.sortBy === 'name') {
          return String(a.modelName || '').localeCompare(String(b.modelName || ''))
        }
        if (query.sortBy === 'status') {
          return this.statusRank(a) - this.statusRank(b)
        }
        return 0
      })
    },
    specialtyFilters() {
      const options = this.specialtyOptions.length
        ? this.specialtyOptions.map(item => ({ label: item.label, value: String(item.value) }))
        : this.uniqueOptions('datasetSceneName')
      return this.withCounts([{ label: '\u5168\u90e8\u4e13\u4e1a', value: '' }, ...options], model => this.specialtyValue(model), true)
    },
    categoryFilters() {
      const fallback = this.uniqueOptions('modelType')
      const options = this.categoryOptions.length ? this.categoryOptions : fallback
      return this.withCounts([{ label: '\u5168\u90e8\u80fd\u529b', value: '' }, ...options], model => model.modelType || '', true)
    },
    taskSceneFilters() {
      const options = this.taskSceneOptions.length ? this.taskSceneOptions : TASK_SCENE_OPTIONS
      return this.withCounts([{ label: '\u5168\u90e8\u573a\u666f', value: '' }, ...options], model => model.taskScene || '', true)
    },
    statusFilters() {
      return this.withCounts([{ label: '\u5168\u90e8\u72b6\u6001', value: '' }, ...this.statusOptions], model => this.statusGroup(model))
    },
    runningCount() {
      return this.modelList.filter(model => this.effectiveStatus(model) === 'RUNNING').length
    }
  },
  created() {
    this.loadCategoryStandards()
    this.loadModels()
  },
  methods: {
    loadModels() {
      this.loading = true
      listModel({}).then(res => {
        const rows = res.rows || res.data || []
        this.modelList = rows.filter(model => model.status !== 'DELETED')
        if (this.selectedModelId && !this.selectedModel) {
          this.$message.warning('\u6240\u9009\u6a21\u578b\u4e0d\u5b58\u5728\u6216\u5df2\u88ab\u5220\u9664')
          this.backToModels()
        }
      }).finally(() => {
        this.loading = false
      })
    },
    loadCategoryStandards() {
      Promise.all([
        listCategoryStandard({ categoryType: CATEGORY_TYPE.SPECIALTY }),
        listCategoryStandard({ categoryType: CATEGORY_TYPE.SCENE }),
        listCategoryStandard({ categoryType: CATEGORY_TYPE.CATEGORY })
      ]).then(([specialtyRes, sceneRes, categoryRes]) => {
        this.specialtyOptions = toSpecialtyOptions(specialtyRes.data || [])
        const scenes = toCategoryOptions(sceneRes.data || [])
        const categories = toCategoryOptions(categoryRes.data || [])
        this.taskSceneOptions = scenes.length ? scenes : TASK_SCENE_OPTIONS.slice()
        this.categoryOptions = categories.length ? categories : MODEL_CATEGORY_OPTIONS.slice()
      }).catch(() => {
        this.specialtyOptions = []
        this.taskSceneOptions = TASK_SCENE_OPTIONS.slice()
        this.categoryOptions = MODEL_CATEGORY_OPTIONS.slice()
      })
    },
    applyQuery() {
      this.activeQuery = { ...this.queryParams }
    },
    resetQuery() {
      this.queryParams = {
        keyword: '',
        specialty: '',
        modelType: '',
        taskScene: '',
        status: '',
        sortBy: 'default'
      }
      this.applyQuery()
    },
    setFilter(key, value) {
      this.queryParams[key] = value
      this.applyQuery()
    },
    openModel(model) {
      if (this.effectiveStatus(model) !== 'RUNNING') {
        const reason = this.statusReason(model)
        this.$message.warning(reason ? '\u8be5\u6a21\u578b\u5c1a\u672a\u8fd0\u884c\uff1a' + reason : '\u8be5\u6a21\u578b\u5c1a\u672a\u90e8\u7f72\u8fd0\u884c')
        return
      }
      this.$router.push({
        path: this.$route.path,
        query: { ...this.$route.query, modelId: model.id }
      })
    },
    effectiveStatus(model) {
      const primaryStatuses = ['IMPORTING', 'IMPORT_FAILED', 'IMAGE_BUILDING', 'BUILDING', 'PUSHING', 'PUSHED', 'IMAGE_READY', 'BUILD_FAILED']
      if (primaryStatuses.includes(model.status)) return model.status
      return model.deployStatus || model.status || model.imageStatus
    },
    statusGroup(model) {
      const status = this.effectiveStatus(model)
      if (status === 'RUNNING') return 'RUNNING'
      if (['IMAGE_BUILDING', 'BUILDING', 'PUSHING', 'IMPORTING'].includes(status)) return 'BUILDING'
      if (/FAILED/.test(status || '')) return 'FAILED'
      return 'STOPPED'
    },
    statusRank(model) {
      const rank = { RUNNING: 0, BUILDING: 1, STOPPED: 2, FAILED: 3 }
      return rank[this.statusGroup(model)] || 9
    },
    statusReason(model) {
      const status = this.effectiveStatus(model)
      if (status === 'BUILD_FAILED') return model.buildFailReason || model.imageFailReason || model.deployFailReason || ''
      if (status === 'DEPLOY_FAILED') return model.deployFailReason || model.buildFailReason || model.imageFailReason || ''
      return model.buildFailReason || model.imageFailReason || model.deployFailReason || ''
    },
    specialtyValue(model) {
      return model.datasetSceneId ? String(model.datasetSceneId) : (model.datasetSceneName || '')
    },
    taskSceneLabel(value) {
      return taskSceneName(value, this.taskSceneOptions)
    },
    uniqueOptions(field) {
      return [...new Set(this.modelList.map(model => model[field]).filter(Boolean))]
        .map(value => ({ label: value, value }))
    },
    withCounts(options, getter, keepZero = false) {
      const countMap = this.modelList.reduce((map, model) => {
        const value = getter(model) || ''
        map[value] = (map[value] || 0) + 1
        map[''] = (map[''] || 0) + 1
        return map
      }, {})
      return options
        .filter((item, index, list) => item.value === '' || list.findIndex(option => option.value === item.value) === index)
        .map(item => ({ ...item, count: countMap[item.value] || 0 }))
        .filter(item => keepZero || item.value === '' || item.count > 0)
    },
    backToModels() {
      const query = { ...this.$route.query }
      delete query.modelId
      this.$router.push({ path: this.$route.path, query })
    }
  }
}
</script>

<style scoped>
.model-test-page {
  min-height: calc(100vh - 84px);
  padding: 24px;
  box-sizing: border-box;
  background: #f4f7fb;
}
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 18px 22px 16px;
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: linear-gradient(135deg, #fff 0%, #f7fbff 100%);
  box-shadow: 0 10px 24px rgba(35,43,74,.06);
}
.page-head h2 {
  margin: 0 0 6px;
  color: #1f2a44;
  font-size: 22px;
  font-weight: 700;
}
.page-head p {
  margin: 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.7;
}
.status-quick-filter {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
  max-width: 520px;
}
.status-chip {
  display: inline-flex;
  align-items: center;
  justify-content: space-between;
  min-width: 92px;
  height: 32px;
  padding: 0 12px;
  border: 1px solid #d8e5e7;
  border-radius: 6px;
  background: #fff;
  color: #4d536f;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(41, 53, 96, .05);
}
.status-chip em {
  margin-left: 10px;
  color: #9ba2b6;
  font-style: normal;
  font-size: 11px;
  font-weight: 500;
}
.status-chip.active {
  border-color: #b8deda;
  background: #f1fbf9;
  color: #0f766e;
  box-shadow: 0 6px 16px rgba(15, 118, 110, .12);
}
.status-chip.active em {
  color: #0f766e;
}
.model-market-card {
  margin-top: 16px;
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35,43,74,.06);
}
.notice-strip {
  padding: 12px 26px;
  border-bottom: 1px solid #e7eaf3;
  color: #667085;
  font-size: 13px;
  line-height: 1.7;
}
.model-market-layout {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr);
  min-height: calc(100vh - 236px);
  background: #fff;
}
.filter-rail {
  padding: 22px 18px 24px 28px;
  border-right: 1px solid #e7eaf3;
  overflow-y: auto;
}
.filter-section + .filter-section {
  margin-top: 28px;
}
.filter-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  color: #1f2a44;
}
.filter-title-row strong {
  font-size: 15px;
}
.filter-chip {
  display: inline-flex;
  align-items: center;
  justify-content: space-between;
  width: calc(50% - 5px);
  min-width: 0;
  height: 34px;
  margin: 0 8px 9px 0;
  padding: 0 10px;
  border: 1px solid #e5e8f1;
  border-radius: 5px;
  background: #fff;
  color: #4d536f;
  cursor: pointer;
}
.filter-chip:nth-child(2n + 1) {
  margin-right: 0;
}
.filter-chip span {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.filter-chip em {
  margin-left: 8px;
  color: #a0a6b8;
  font-style: normal;
  font-size: 11px;
}
.filter-chip.active {
  border-color: #b8deda;
  background: #f1fbf9;
  color: #0f766e;
}
.model-market-main {
  min-width: 0;
  padding: 22px 26px 28px;
  overflow: hidden;
}
.gallery-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 18px;
}
.gallery-toolbar h3 {
  margin: 0;
  color: #1f2a44;
  font-size: 18px;
}
.gallery-toolbar h3 span {
  margin-left: 8px;
  color: #8a90a8;
  font-weight: 500;
}
.gallery-toolbar p {
  margin: 6px 0 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.7;
}
.toolbar-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}
.toolbar-controls .el-input {
  width: 320px;
}
.toolbar-controls .el-select {
  width: 138px;
}
@media (max-width: 1100px) {
  .model-market-layout { grid-template-columns: 1fr; }
  .filter-rail {
    display: flex;
    gap: 18px;
    padding: 18px 22px;
    border-right: 0;
    border-bottom: 1px solid #e8ebf3;
    overflow-x: auto;
  }
  .filter-section {
    min-width: 220px;
  }
  .filter-section + .filter-section { margin-top: 0; }
}
@media (max-width: 768px) {
  .page-head,
  .gallery-toolbar,
  .toolbar-controls {
    align-items: stretch;
    flex-direction: column;
  }
  .status-quick-filter {
    justify-content: flex-start;
    max-width: none;
  }
  .status-chip {
    flex: 1 1 calc(50% - 8px);
  }
  .page-head { padding: 18px; }
  .notice-strip { padding: 12px 18px; }
  .model-market-main { padding: 18px; }
  .toolbar-controls .el-input,
  .toolbar-controls .el-select { width: 100%; }
}
</style>