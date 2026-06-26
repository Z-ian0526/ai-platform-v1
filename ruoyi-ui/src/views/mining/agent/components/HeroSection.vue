<template>
  <section class="hero-section" v-loading="loading">
    <div class="hero-copy">
      <div class="eyebrow">AI+ 综合监管能力</div>
      <h2>智能体集群</h2>
      <p>围绕复杂山区矿产开采全生命周期监管，汇聚 AI 找矿、采矿监测、页岩气预警三类智能体能力。</p>
    </div>

    <div class="hero-metrics">
      <div class="metric-item">
        <div class="metric-value">
          <span v-if="summary && summary.datasetCount != null">{{ summary.datasetCount.toLocaleString() }}</span>
          <span v-else class="metric-placeholder">--</span>
        </div>
        <div class="metric-label">数据集总数</div>
      </div>
      <div class="metric-item">
        <div class="metric-value">
          <span v-if="summary && summary.modelCount != null">{{ summary.modelCount.toLocaleString() }}</span>
          <span v-else class="metric-placeholder">--</span>
        </div>
        <div class="metric-label">模型包总数</div>
      </div>
      <div class="metric-item scene-statuses">
        <div class="status-dots">
          <span
            v-for="s in sceneStatuses"
            :key="s.sceneCode"
            class="status-dot"
            :class="statusClass(s.status)"
            :title="statusLabel(s)"
          ></span>
        </div>
        <div class="metric-label">三场景状态</div>
      </div>
    </div>

    <div class="hero-actions">
      <el-button
        type="primary"
        icon="el-icon-s-data"
        @click="$router.push('/mining/scenario/dashboard')"
      >
        查看默认仪表盘
      </el-button>
    </div>
  </section>
</template>

<script>
export default {
  name: 'HeroSection',
  props: {
    summary: {
      type: Object,
      default: null
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    sceneStatuses() {
      if (this.summary && this.summary.sceneStatuses && this.summary.sceneStatuses.length) {
        return this.summary.sceneStatuses
      }
      // 默认灰色未连接状态
      return [
        { sceneCode: 'AI_PROSPECTING', status: 'unknown' },
        { sceneCode: 'MINING_MONITOR', status: 'unknown' },
        { sceneCode: 'SHALE_GAS_WARNING', status: 'unknown' }
      ]
    }
  },
  methods: {
    statusClass(status) {
      const map = {
        running: 'running',
        warning: 'warning',
        error: 'error',
        maintenance: 'maintenance',
        unknown: 'unknown'
      }
      return map[status] || 'unknown'
    },
    statusLabel(s) {
      const nameMap = {
        AI_PROSPECTING: 'AI 找矿',
        MINING_MONITOR: '采矿监测',
        SHALE_GAS_WARNING: '页岩气预警'
      }
      const statusMap = {
        running: '运行中',
        warning: '异常',
        error: '故障',
        maintenance: '维护中',
        unknown: '未连接'
      }
      return (nameMap[s.sceneCode] || s.sceneCode) + '：' + (statusMap[s.status] || s.status)
    }
  }
}
</script>

<style scoped>
.hero-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 22px;
  margin-bottom: 20px;
  padding: 28px 32px;
  border: 1px solid #e1e7f2;
  border-radius: 10px;
  background:
    linear-gradient(90deg, rgba(255, 255, 255, .96) 0%, rgba(255, 255, 255, .9) 48%, rgba(239, 246, 255, .72) 100%),
    url('/mining/scenes/mining-monitor.jpg') center 46% / cover;
  box-shadow: 0 12px 28px rgba(31, 42, 68, .07);
  overflow: hidden;
}

.hero-copy {
  max-width: 560px;
  flex-shrink: 1;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  height: 26px;
  padding: 0 10px;
  border-radius: 999px;
  background: rgba(32, 104, 217, .1);
  color: #2068d9;
  font-size: 12px;
  font-weight: 700;
}

.hero-section h2 {
  margin: 14px 0 8px;
  color: #172033;
  font-size: 30px;
  line-height: 1.3;
  font-weight: 800;
}

.hero-section p {
  margin: 0;
  color: #4e5d78;
  font-size: 14px;
  line-height: 1.8;
}

.hero-metrics {
  display: flex;
  gap: 28px;
  flex-shrink: 0;
}

.metric-item {
  text-align: center;
  min-width: 80px;
}

.metric-value {
  font-size: 28px;
  font-weight: 800;
  color: #172033;
  line-height: 1.2;
}

.metric-placeholder {
  color: #c0c9d6;
}

.metric-label {
  margin-top: 6px;
  font-size: 12px;
  color: #7a8599;
  font-weight: 500;
}

.scene-statuses {
  min-width: 90px;
}

.status-dots {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.status-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  display: inline-block;
  cursor: default;
}

.status-dot.running {
  background: #1eb468;
  box-shadow: 0 0 8px rgba(30, 180, 104, .5);
}

.status-dot.warning {
  background: #f0a020;
  box-shadow: 0 0 8px rgba(240, 160, 32, .5);
}

.status-dot.error {
  background: #e84040;
  box-shadow: 0 0 8px rgba(232, 64, 64, .5);
}

.status-dot.maintenance {
  background: #7a8599;
  box-shadow: 0 0 8px rgba(122, 133, 153, .4);
}

.status-dot.unknown {
  background: #c0c9d6;
  box-shadow: none;
}

.hero-actions {
  flex-shrink: 0;
}

@media (max-width: 1200px) {
  .hero-section {
    flex-wrap: wrap;
    padding: 22px;
  }

  .hero-copy {
    max-width: 100%;
    flex: 1 1 100%;
  }

  .hero-metrics {
    flex: 1 0 auto;
    justify-content: flex-start;
  }
}

@media (max-width: 760px) {
  .hero-section {
    flex-direction: column;
    align-items: flex-start;
    padding: 18px;
  }

  .hero-metrics {
    width: 100%;
    justify-content: space-around;
  }

  .hero-actions,
  .hero-actions .el-button {
    width: 100%;
  }
}
</style>
