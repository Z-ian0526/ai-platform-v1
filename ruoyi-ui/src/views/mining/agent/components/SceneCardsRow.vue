<template>
  <section class="scene-cards-row" v-loading="loading">
    <div class="agent-grid">
      <div
        v-for="scene in displayScenes"
        :key="scene.sceneCode"
        class="agent-card"
        :class="{ 'has-alert': scene.alertCount > 0 }"
        @click="$emit('enter-dashboard', scene)"
      >
        <div
          class="card-cover"
          :style="{ backgroundImage: 'url(' + agentImage(scene.sceneCode) + ')' }"
        >
          <div class="cover-shade"></div>
          <div class="cover-top">
            <span class="agent-tag">{{ agentTag(scene.sceneCode) }}</span>
            <span class="agent-status" :class="'status-' + (scene.status || 'unknown')">
              {{ statusLabel(scene.status) }}
            </span>
            <span v-if="scene.alertCount > 0" class="alert-badge">
              {{ scene.alertCount }}
            </span>
          </div>

          <div class="cover-bottom">
            <div class="agent-icon" :class="agentClass(scene.sceneCode)" v-html="sceneIcon(scene.sceneCode)"></div>
            <div class="cover-title-wrap">
              <div class="cover-title">{{ agentName(scene) }}</div>
              <div class="cover-subtitle">{{ agentSubtitle(scene.sceneCode) }}</div>
            </div>
            <div v-if="scene.metricValue != null" class="cover-metric">
              <div class="cover-metric-value">{{ scene.metricValue }}</div>
              <div class="cover-metric-label">{{ scene.metricLabel || '实时指标' }}</div>
            </div>
          </div>
        </div>

        <div class="card-body">
          <div class="body-head">
            <div>
              <div class="card-title">{{ agentName(scene) }}</div>
              <div class="card-desc">{{ scene.description }}</div>
            </div>
          </div>

          <div class="capability-list">
            <span
              v-for="item in sceneCapabilities(scene.sceneCode)"
              :key="item"
            >
              {{ item }}
            </span>
          </div>

          <div class="card-footer">
            <div class="footer-note">查看模型结果、关键指标和业务活动</div>
            <el-button type="primary" size="small" plain>
              进入仪表盘
              <i class="el-icon-arrow-right el-icon--right"></i>
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script>
export default {
  name: 'SceneCardsRow',
  props: {
    scenes: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    displayScenes() {
      if (this.scenes && this.scenes.length >= 3) return this.scenes.slice(0, 3)
      // 回退默认三场景
      return [
        { sceneCode: 'AI_PROSPECTING', sceneName: 'AI 找矿', description: '找矿线索、成矿概率和图斑识别结果', sort: 1, status: 'unknown', alertCount: 0 },
        { sceneCode: 'MINING_MONITOR', sceneName: '采矿监测', description: '矿区变化、开采活动和遥感监测结果', sort: 2, status: 'unknown', alertCount: 0 },
        { sceneCode: 'SHALE_GAS_WARNING', sceneName: '页岩气预警', description: '页岩气风险、地震事件和预警等级', sort: 3, status: 'unknown', alertCount: 0 }
      ]
    }
  },
  methods: {
    statusLabel(status) {
      const map = {
        running: '运行中',
        warning: '异常',
        error: '故障',
        maintenance: '维护中',
        unknown: '未连接'
      }
      return map[status] || '未连接'
    },
    agentName(scene) {
      const map = {
        AI_PROSPECTING: 'AI 找矿智能体',
        MINING_MONITOR: '采矿监测智能体',
        SHALE_GAS_WARNING: '页岩气预警智能体'
      }
      return map[scene.sceneCode] || (scene.sceneName ? scene.sceneName + '智能体' : '矿产监管智能体')
    },
    agentImage(code) {
      const map = {
        AI_PROSPECTING: '/mining/scenes/ai-prospecting.jpg',
        MINING_MONITOR: '/mining/scenes/mining-monitor.jpg',
        SHALE_GAS_WARNING: '/mining/scenes/shale-gas-warning.jpg'
      }
      return map[code] || '/mining/scenes/ai-prospecting.jpg'
    },
    sceneIcon(code) {
      const map = {
        AI_PROSPECTING: '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M8 15V2"/><path d="M3 6l5-4 5 4"/><line x1="5" y1="10" x2="11" y2="10"/><line x1="5" y1="13" x2="11" y2="13"/></svg>',
        MINING_MONITOR: '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="8" cy="8" r="6"/><circle cx="8" cy="8" r="2"/><line x1="8" y1="2" x2="8" y2="5"/><line x1="8" y1="11" x2="8" y2="14"/></svg>',
        SHALE_GAS_WARNING: '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M8 1l7 13H1z"/><line x1="8" y1="6" x2="8" y2="9"/><circle cx="8" cy="12" r=".5" fill="currentColor" stroke="none"/></svg>'
      }
      return map[code] || '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="2" width="12" height="12" rx="2"/><path d="M6 8l2 2 4-4"/></svg>'
    },
    agentClass(code) {
      const map = {
        AI_PROSPECTING: 'prospecting',
        MINING_MONITOR: 'monitor',
        SHALE_GAS_WARNING: 'warning'
      }
      return map[code] || 'default'
    },
    agentTag(code) {
      const map = {
        AI_PROSPECTING: '地质勘查',
        MINING_MONITOR: '遥感监管',
        SHALE_GAS_WARNING: '风险预警'
      }
      return map[code] || '智能分析'
    },
    agentSubtitle(code) {
      const map = {
        AI_PROSPECTING: '山地矿产线索识别与成矿概率研判',
        MINING_MONITOR: '矿区变化监测与开采活动识别',
        SHALE_GAS_WARNING: '井场风险感知与预警等级研判'
      }
      return map[code] || '矿产监管业务智能研判'
    },
    sceneCapabilities(code) {
      const map = {
        AI_PROSPECTING: ['线索识别', '成矿概率', '图斑分析'],
        MINING_MONITOR: ['遥感对比', '活动监测', '异常识别'],
        SHALE_GAS_WARNING: ['风险等级', '微震事件', '预警研判']
      }
      return map[code] || ['指标查看', '结果分析', '智能问答']
    }
  }
}
</script>

<style scoped>
.agent-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.agent-card {
  overflow: hidden;
  cursor: pointer;
  border: 1px solid #e4eaf3;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(31, 42, 68, .07);
  transition: transform .2s ease, box-shadow .2s ease, border-color .2s ease;
}

.agent-card:hover {
  transform: translateY(-4px);
  border-color: rgba(32, 104, 217, .28);
  box-shadow: 0 18px 36px rgba(31, 42, 68, .13);
}

.agent-card.has-alert {
  border-color: rgba(240, 160, 32, .3);
}

.card-cover {
  position: relative;
  height: 190px;
  padding: 16px;
  box-sizing: border-box;
  background-size: cover;
  background-position: center;
  overflow: hidden;
}

.cover-shade {
  position: absolute;
  inset: 0;
  background:
    linear-gradient(180deg, rgba(12, 22, 38, .2) 0%, rgba(12, 22, 38, .76) 100%),
    linear-gradient(90deg, rgba(12, 22, 38, .32), rgba(12, 22, 38, .04));
}

.cover-top,
.cover-bottom {
  position: relative;
  z-index: 1;
}

.cover-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.agent-tag,
.agent-status {
  display: inline-flex;
  align-items: center;
  height: 26px;
  padding: 0 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  backdrop-filter: blur(8px);
}

.agent-tag {
  border: 1px solid rgba(255, 255, 255, .34);
  background: rgba(255, 255, 255, .16);
  color: #fff;
}

.agent-status {
  border: 1px solid rgba(255, 255, 255, .3);
  margin-left: auto;
}

.agent-status.status-running {
  background: rgba(30, 180, 104, .85);
  color: #fff;
}

.agent-status.status-warning {
  background: rgba(240, 160, 32, .85);
  color: #fff;
}

.agent-status.status-error {
  background: rgba(232, 64, 64, .85);
  color: #fff;
}

.agent-status.status-maintenance {
  background: rgba(122, 133, 153, .85);
  color: #fff;
}

.agent-status.status-unknown {
  background: rgba(160, 170, 185, .6);
  color: rgba(255, 255, 255, .7);
}

.alert-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  border-radius: 999px;
  background: #e84040;
  color: #fff;
  font-size: 11px;
  font-weight: 800;
  box-shadow: 0 2px 8px rgba(232, 64, 64, .4);
}

.cover-bottom {
  position: absolute;
  left: 16px;
  right: 16px;
  bottom: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.agent-icon {
  width: 50px;
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: #fff;
  box-shadow: 0 12px 24px rgba(0, 0, 0, .22);
  flex-shrink: 0;
}

.agent-icon :deep(svg) {
  width: 22px;
  height: 22px;
}

.agent-icon.prospecting {
  background: linear-gradient(135deg, #527a5c, #6b9376);
}

.agent-icon.monitor {
  background: linear-gradient(135deg, #4a6b5d, #6b8f71);
}

.agent-icon.warning {
  background: linear-gradient(135deg, #8b5a4a, #a8735c);
}

.agent-icon.default {
  background: linear-gradient(135deg, #5c6e7a, #7a8e9b);
}

.cover-title-wrap {
  min-width: 0;
  flex: 1;
}

.cover-title {
  color: #fff;
  font-size: 18px;
  font-weight: 800;
  line-height: 1.25;
}

.cover-subtitle {
  margin-top: 5px;
  color: rgba(255, 255, 255, .84);
  font-size: 12px;
  line-height: 1.45;
}

.cover-metric {
  flex-shrink: 0;
  text-align: right;
}

.cover-metric-value {
  color: #fff;
  font-size: 22px;
  font-weight: 800;
  line-height: 1;
}

.cover-metric-label {
  margin-top: 3px;
  color: rgba(255, 255, 255, .7);
  font-size: 10px;
  line-height: 1.2;
}

.card-body {
  padding: 18px 20px 20px;
}

.body-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.card-title {
  color: #172033;
  font-size: 18px;
  font-weight: 800;
}

.card-desc {
  min-height: 44px;
  margin-top: 8px;
  color: #63708a;
  font-size: 13px;
  line-height: 1.7;
}

.capability-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
}

.capability-list span {
  padding: 5px 10px;
  border-radius: 999px;
  background: #f1f5f9;
  color: #53627c;
  font-size: 12px;
  font-weight: 600;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px solid #edf1f6;
}

.footer-note {
  color: #98a2b3;
  font-size: 12px;
  line-height: 1.5;
}

@media (max-width: 1200px) {
  .agent-grid {
    grid-template-columns: 1fr;
  }

  .card-cover {
    height: 220px;
  }
}

@media (max-width: 760px) {
  .card-cover {
    height: 190px;
  }

  .card-footer {
    align-items: flex-start;
    flex-direction: column;
  }

  .cover-metric {
    display: none;
  }
}
</style>
