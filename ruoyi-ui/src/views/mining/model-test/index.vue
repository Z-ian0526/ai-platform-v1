<template>
  <div class="model-test-page">
    <MiningNav />

    <section class="page-head">
      <div>
        <el-tooltip
          :content="selectedModel ? selectedModel.modelName : ''"
          placement="top"
          :disabled="!selectedModel || (selectedModel.modelName || '').length <= 32"
        >
          <h2>{{ selectedModel ? selectedModel.modelName : '模型试验场' }}</h2>
        </el-tooltip>
        <p>
          {{ selectedModel
            ? (selectedModel.description || '按照模型输入模板填写参数，运行后查看结构化结果。')
            : '选择已部署模型，进入对应的自定义输入和结果展示页面。' }}
        </p>
      </div>
      <el-button v-if="selectedModel" icon="el-icon-back" @click="backToModels">
        返回模型列表
      </el-button>
    </section>

    <model-card-grid
      v-if="!selectedModel"
      :models="modelList"
      :loading="loading"
      @select="openModel"
    />

    <model-test-workspace
      v-else
      :key="selectedModel.id"
      :model="selectedModel"
    />
  </div>
</template>

<script>
import MiningNav from '../components/MiningNav'
import { listModel } from '@/api/mining/model'
import ModelCardGrid from './components/ModelCardGrid'
import ModelTestWorkspace from './components/ModelTestWorkspace'

export default {
  name: 'MiningModelTest',
  components: { MiningNav, ModelCardGrid, ModelTestWorkspace },
  data() {
    return {
      loading: false,
      modelList: []
    }
  },
  computed: {
    selectedModelId() {
      return this.$route.query.modelId ? String(this.$route.query.modelId) : ''
    },
    selectedModel() {
      return this.modelList.find(model => String(model.id) === this.selectedModelId) || null
    }
  },
  created() {
    this.loadModels()
  },
  methods: {
    loadModels() {
      this.loading = true
      listModel({}).then(res => {
        const rows = res.rows || res.data || []
        this.modelList = rows.filter(model => model.status !== 'DELETED')
        if (this.selectedModelId && !this.selectedModel) {
          this.$message.warning('所选模型不存在或已被删除')
          this.backToModels()
        }
      }).finally(() => {
        this.loading = false
      })
    },
    openModel(model) {
      if (model.deployStatus !== 'RUNNING') {
        this.$message.warning('该模型尚未部署运行')
        return
      }
      this.$router.push({
        path: this.$route.path,
        query: { ...this.$route.query, modelId: model.id }
      })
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
  padding: 24px 26px;
  border: 1px solid #e7eaf3;
  border-radius: 12px;
  background: radial-gradient(circle at 88% 18%, rgba(124,106,255,.18), transparent 24%),
    linear-gradient(135deg, #fff 0%, #f5f2ff 60%, #eef8ff 100%);
  box-shadow: 0 10px 24px rgba(35,43,74,.06);
}
.page-head h2 {
  max-width: calc(100vw - 520px);
  overflow: hidden;
  margin: 0 0 6px;
  color: #1f2a44;
  font-size: 24px;
  line-height: 1.35;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.page-head p {
  margin: 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.7;
}
@media (max-width: 768px) {
  .model-test-page { padding: 16px; }
  .page-head { align-items: flex-start; flex-direction: column; }
}
</style>
