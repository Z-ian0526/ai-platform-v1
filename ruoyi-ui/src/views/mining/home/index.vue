<template>
  <div class="home-container">
    <MiningNav />

    <section class="hero-section">
      <div class="hero-main">
        <div class="eyebrow">AI+ 矿产监管平台</div>

        <h1>面向复杂山区矿产开采全生命周期监管</h1>

        <p>
          统一管理矿产数据集、模型包与场景应用，支撑 AI 找矿、采矿监测、页岩气预警等业务场景。
        </p>

        <div class="hero-actions">
          <el-button
            type="primary"
            icon="el-icon-video-play"
            @click="navigateTo('/mining/model-test')"
          >
            进入模型试验场
          </el-button>

          <el-button
            icon="el-icon-folder-opened"
            @click="navigateTo('/mining/dataset')"
          >
            查看数据集
          </el-button>

          <el-button
            @click="navigateTo('/mining/model')"
          >
            <svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" style="width:14px;height:14px;vertical-align:middle;margin-right:4px"><rect x="1" y="3" width="14" height="9" rx="1.5"/><path d="M5 7l2 2 4-4"/></svg>
            查看模型库
          </el-button>
        </div>
      </div>

      <div class="hero-side">
        <div class="hero-side-header">
          <div>
            <div class="hero-side-title">平台资源概览</div>
            <div class="hero-side-desc">
              数据、模型统一接入，形成可追溯的监管资源底座。
            </div>
          </div>
        </div>

        <!-- 资源指标静态双行 -->
        <div class="resource-rows">
          <div class="resource-row">
            <div class="resource-icon dataset">
              <i class="el-icon-folder-opened"></i>
            </div>
            <div class="resource-info">
              <div class="resource-value">{{ summary.datasetCount || 0 }}</div>
              <div class="resource-label">数据集总数</div>
            </div>
          </div>

          <div class="resource-divider"></div>

          <div class="resource-row">
            <div class="resource-icon model">
              <span v-html="modelIconSvg"></span>
            </div>
            <div class="resource-info">
              <div class="resource-value">{{ summary.modelCount || 0 }}</div>
              <div class="resource-label">模型包总数</div>
            </div>
          </div>
        </div>

        <!-- 模型试验场快捷入口 -->
        <div class="hero-side-cta" @click="navigateTo('/mining/model-test')">
          <span class="cta-text">进入模型试验场</span>
          <i class="el-icon-arrow-right cta-arrow"></i>
        </div>
      </div>
    </section>

    <section class="content-grid">
      <div class="content-panel agent-panel">
        <div class="panel-head">
          <div>
            <h2>核心智能体</h2>
            <p>围绕矿产监管全流程，提供找矿、采矿监测、页岩气预警等智能体能力。</p>
          </div>
        </div>

        <div class="scene-list">
          <div
            v-for="card in summary.sceneCards"
            :key="card.sceneCode"
            class="scene-card"
            @click="openScene(card)"
          >
            <div class="scene-icon" :class="sceneClass(card.sceneCode)" v-html="sceneIcon(card.sceneCode)"></div>

            <div class="scene-info">
              <div class="scene-title-row">
                <div class="scene-title">{{ agentName(card) }}</div>
                <span class="scene-badge">智能体</span>
              </div>
              <div class="scene-desc">{{ card.description }}</div>
            </div>

            <i class="el-icon-arrow-right scene-arrow"></i>
          </div>

          <el-empty
            v-if="!summary.sceneCards || !summary.sceneCards.length"
            description="暂无智能体数据"
            :image-size="90"
          />
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import MiningNav from '../components/MiningNav'
import { getHomeSummary } from '@/api/mining/home'

export default {
  name: 'MiningHome',
  components: { MiningNav },
  data() {
    return {
      summary: {
        datasetCount: 0,
        modelCount: 0,
        sceneCards: []
      }
    }
  },
  computed: {
    modelIconSvg() {
      return '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="1" y="1" width="6" height="6" rx="1"/><rect x="9" y="1" width="6" height="6" rx="1"/><rect x="1" y="9" width="6" height="6" rx="1"/><polygon points="11,9 15,9 13,15 9,15"/></svg>'
    }
  },
  created() {
    this.loadSummary()
  },
  methods: {
    navigateTo(path) {
      const resolved = this.$router.resolve(path)
      if (!resolved.resolved.matched || resolved.resolved.matched.length === 0) {
        this.$message.warning('页面加载中，请稍后再试')
        return
      }
      this.$router.push(path)
    },
    loadSummary() {
      getHomeSummary().then(res => {
        const d = res.data || {}
        this.summary = {
          datasetCount: d.datasetCount || 0,
          modelCount: d.modelCount || 0,
          sceneCards: d.sceneCards || []
        }
      })
    },
    openScene(card) {
      if (card.path) {
        this.navigateTo(card.path)
        return
      }

      if (card.sceneCode) {
        this.navigateTo('/mining/scenario/dashboard?sceneCode=' + card.sceneCode)
      }
    },
    agentName(card) {
      const map = {
        AI_PROSPECTING: 'AI 找矿智能体',
        MINING_MONITOR: '采矿监测智能体',
        SHALE_GAS_WARNING: '页岩气预警智能体'
      }

      if (card.sceneCode && map[card.sceneCode]) {
        return map[card.sceneCode]
      }

      if (card.sceneName && card.sceneName.indexOf('智能体') === -1) {
        return card.sceneName + '智能体'
      }

      return card.sceneName || '场景智能体'
    },
    sceneIcon(code) {
      const map = {
        AI_PROSPECTING: '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M8 15V2"/><path d="M3 6l5-4 5 4"/><line x1="5" y1="10" x2="11" y2="10"/><line x1="5" y1="13" x2="11" y2="13"/></svg>',
        MINING_MONITOR: '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="8" cy="8" r="6"/><circle cx="8" cy="8" r="2"/><line x1="8" y1="2" x2="8" y2="5"/><line x1="8" y1="11" x2="8" y2="14"/></svg>',
        SHALE_GAS_WARNING: '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M8 1l7 13H1z"/><line x1="8" y1="6" x2="8" y2="9"/><circle cx="8" cy="12" r=".5" fill="currentColor" stroke="none"/></svg>'
      }
      return map[code] || '<svg viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="2" width="12" height="12" rx="2"/><path d="M6 8l2 2 4-4"/></svg>'
    },
    sceneClass(code) {
      const map = {
        AI_PROSPECTING: 'prospecting',
        MINING_MONITOR: 'monitor',
        SHALE_GAS_WARNING: 'warning'
      }
      return map[code] || 'default'
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  padding: 20px;
  box-sizing: border-box;
  background: #f5f7fb;
}

.hero-section {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  gap: 20px;
  padding: 28px;
  border: 1px solid #e6eaf2;
  border-radius: 12px;
  background:
    radial-gradient(circle at 82% 12%, rgba(101, 84, 232, .18), transparent 30%),
    linear-gradient(135deg, #ffffff 0%, #f5f7ff 55%, #eef8ff 100%);
  box-shadow: 0 12px 28px rgba(31, 42, 68, .06);
}

.hero-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.eyebrow {
  display: inline-flex;
  align-items: center;
  width: fit-content;
  padding: 5px 10px;
  border-radius: 999px;
  background: rgba(101, 84, 232, .1);
  color: #6554e8;
  font-size: 12px;
  font-weight: 600;
}

.hero-main h1 {
  margin: 16px 0 10px;
  color: #1f2a44;
  font-size: 28px;
  line-height: 1.35;
  font-weight: 700;
}

.hero-main p {
  max-width: 780px;
  margin: 0;
  color: #667085;
  font-size: 14px;
  line-height: 1.8;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 22px;
}

.hero-side {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-height: 0;
  padding: 24px;
  border: 1px solid rgba(101, 84, 232, .14);
  border-radius: 14px;
  background:
    radial-gradient(circle at 90% 8%, rgba(101, 84, 232, .16), transparent 34%),
    linear-gradient(145deg, rgba(255, 255, 255, .92), rgba(248, 250, 255, .82));
  box-shadow: 0 14px 30px rgba(31, 42, 68, .08);
  overflow: hidden;
}

.hero-side::before {
  content: "";
  position: absolute;
  right: -36px;
  bottom: -42px;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: rgba(101, 84, 232, .08);
}

.hero-side-header,
.resource-rows,
.hero-side-cta {
  position: relative;
  z-index: 1;
}

.hero-side-title {
  color: #1f2a44;
  font-size: 17px;
  font-weight: 700;
}

.hero-side-desc {
  margin-top: 9px;
  color: #667085;
  font-size: 13px;
  line-height: 1.7;
}

/* --- 资源指标静态双行 --- */
.resource-rows {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.resource-row {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(101, 84, 232, 0.08);
  transition: background .2s ease, border-color .2s ease;
}

.resource-row:hover {
  background: rgba(255, 255, 255, 0.94);
  border-color: rgba(101, 84, 232, .2);
}

.resource-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 22px;
  flex-shrink: 0;
  box-shadow: 0 6px 14px rgba(31, 42, 68, .12);
}

.resource-icon :deep(svg) {
  width: 21px;
  height: 21px;
}

.resource-icon.dataset {
  background: linear-gradient(135deg, #3b82f6, #6366f1);
}

.resource-icon.model {
  background: linear-gradient(135deg, #8b5cf6, #a78bfa);
}

.resource-info {
  min-width: 0;
}

.resource-value {
  color: #1f2a44;
  font-size: 32px;
  font-weight: 800;
  line-height: 1.1;
}

.resource-label {
  margin-top: 5px;
  color: #667085;
  font-size: 13px;
  font-weight: 600;
}

.resource-divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(101, 84, 232, .12), transparent);
}

/* --- 模型试验场 CTA --- */
.hero-side-cta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-radius: 10px;
  background: linear-gradient(135deg, rgba(101, 84, 232, .08), rgba(101, 84, 232, .03));
  border: 1px solid rgba(101, 84, 232, .12);
  cursor: pointer;
  transition: background .2s ease, border-color .2s ease;
}

.hero-side-cta:hover {
  background: linear-gradient(135deg, rgba(101, 84, 232, .15), rgba(101, 84, 232, .07));
  border-color: rgba(101, 84, 232, .28);
}

.hero-side-cta .cta-text {
  font-size: 13px;
  font-weight: 700;
  color: #6554e8;
}

.hero-side-cta .cta-arrow {
  color: #6554e8;
  font-size: 14px;
  transition: transform .2s ease;
}

.hero-side-cta:hover .cta-arrow {
  transform: translateX(4px);
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  gap: 18px;
  margin-top: 18px;
}

.content-panel {
  min-height: 320px;
  padding: 20px;
  border: 1px solid #e6eaf2;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 8px 20px rgba(31, 42, 68, .05);
  box-sizing: border-box;
}

.panel-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 16px;
}

.panel-head h2 {
  margin: 0;
  color: #1f2a44;
  font-size: 20px;
  font-weight: 800;
}

.panel-head p {
  margin: 8px 0 0;
  color: #7b8496;
  font-size: 13px;
  line-height: 1.7;
}

.scene-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
}

.scene-card {
  display: grid;
  grid-template-columns: 52px minmax(0, 1fr) 24px;
  align-items: center;
  gap: 14px;
  min-height: 92px;
  padding: 16px;
  cursor: pointer;
  border: 1px solid #edf0f6;
  border-radius: 10px;
  background: #fafbff;
  transition: transform .2s ease, box-shadow .2s ease, border-color .2s ease;
}

.scene-card:hover {
  transform: translateY(-2px);
  border-color: rgba(101, 84, 232, .24);
  box-shadow: 0 10px 24px rgba(31, 42, 68, .08);
}

.scene-icon {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.scene-icon :deep(svg) {
  width: 24px;
  height: 24px;
}

.scene-icon.prospecting {
  background: linear-gradient(135deg, #4a6b5d, #6b8f71);
}

.scene-icon.monitor {
  background: linear-gradient(135deg, #5c6e7a, #7a8e9b);
}

.scene-icon.warning {
  background: linear-gradient(135deg, #8b5a4a, #a8735c);
}

.scene-icon.default {
  background: linear-gradient(135deg, #567568, #7a9a7e);
}

.scene-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.scene-title {
  color: #1f2a44;
  font-size: 16px;
  font-weight: 700;
}

.scene-badge {
  display: inline-flex;
  align-items: center;
  height: 20px;
  padding: 0 8px;
  border-radius: 999px;
  background: rgba(101, 84, 232, .1);
  color: #6554e8;
  font-size: 12px;
  font-weight: 600;
}

.scene-desc {
  margin-top: 6px;
  color: #667085;
  font-size: 13px;
  line-height: 1.6;
}

.scene-arrow {
  color: #98a2b3;
  font-size: 18px;
}

@media (max-width: 1200px) {
  .hero-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .home-container {
    padding: 14px;
  }

  .hero-section {
    padding: 22px;
  }

  .hero-main h1 {
    font-size: 23px;
  }

  .hero-side {
    padding: 20px;
  }

  .resource-value {
    font-size: 28px;
  }

  .scene-card {
    grid-template-columns: 46px minmax(0, 1fr) 20px;
  }

  .scene-icon {
    width: 46px;
    height: 46px;
    font-size: 21px;
  }

  .scene-title-row {
    align-items: flex-start;
    flex-direction: column;
    gap: 5px;
  }
}
</style>
