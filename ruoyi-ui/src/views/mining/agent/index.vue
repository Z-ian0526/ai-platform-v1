<template>
  <div class="agent-cluster-page">
    <MiningNav />

    <!-- 数据加载中 -->
    <div v-loading="loading" class="page-body">

      <!-- 4.1 Hero区 -->
      <HeroSection
        :summary="overview"
        :loading="loading"
      />

      <!-- 4.4 三大场景卡片 -->
      <SceneCardsRow
        :scenes="scenes"
        :loading="loading"
        @enter-dashboard="handleEnterDashboard"
      />
    </div>
  </div>
</template>

<script>
import MiningNav from '../components/MiningNav'
import HeroSection from './components/HeroSection'
import SceneCardsRow from './components/SceneCardsRow'

import {
  getAgentOverview,
  mockAgentOverview, mockKpis
} from '@/api/mining/agent'
import { listSceneCards } from '@/api/mining/scenario'

export default {
  name: 'MiningAgentCluster',
  components: {
    MiningNav,
    HeroSection,
    SceneCardsRow
  },
  data() {
    return {
      loading: true,
      overview: null,
      scenes: []
    }
  },
  created() {
    this.loadAllData()
  },
  methods: {
    async loadAllData() {
      this.loading = true
      const tasks = [
        this.loadOverview(),
        this.loadScenes()
      ]
      await Promise.allSettled(tasks)
      this.loading = false
    },

    async loadOverview() {
      try {
        const res = await getAgentOverview()
        const data = res.data || res
        this.overview = data
      } catch {
        this.overview = mockAgentOverview()
      }
    },

    async loadScenes() {
      try {
        const res = await listSceneCards()
        const rows = res.rows || res.data || []
        this.scenes = rows.map((s, i) => ({ ...s, sort: s.sort || i + 1 }))
      } catch {
        this.scenes = [
          { sceneCode: 'AI_PROSPECTING', sceneName: 'AI 找矿', description: '找矿线索、成矿概率和图斑识别结果', sort: 1, status: 'running', alertCount: 2, metricValue: '127', metricLabel: '找矿线索' },
          { sceneCode: 'MINING_MONITOR', sceneName: '采矿监测', description: '矿区变化、开采活动和遥感监测结果', sort: 2, status: 'running', alertCount: 2, metricValue: '8', metricLabel: '监测矿区' },
          { sceneCode: 'SHALE_GAS_WARNING', sceneName: '页岩气预警', description: '页岩气风险、地震事件和预警等级', sort: 3, status: 'warning', alertCount: 1, metricValue: '3', metricLabel: '24h微震' }
        ]
      }
    },

    handleEnterDashboard(scene) {
      this.$router.push({
        path: '/mining/scenario/dashboard',
        query: { sceneCode: scene.sceneCode }
      })
    }
  }
}
</script>

<style scoped>
.agent-cluster-page {
  min-height: calc(100vh - 84px);
  padding: 0 24px 24px;
  background: #f4f7fb;
  box-sizing: border-box;
}

.page-body {
  min-height: 400px;
}

@media (max-width: 760px) {
  .agent-cluster-page {
    padding: 0 12px 12px;
  }
}
</style>
