<template>
  <div class="dashboard-container">
    <mining-nav />
    <section class="dashboard-hero">
      <div>
        <div class="eyebrow">场景仪表盘</div>
        <h2>{{ sceneName }}</h2>
        <p>{{ sceneIntro }}</p>
      </div>
      <!-- 已移除右上角"当前状态" status-box（无实际业务用途） -->
    </section>

    <section class="metrics-row">
      <div class="metric-card" v-for="m in metrics" :key="m.label">
        <div class="metric-icon" :style="{ background: m.bg }"><i :class="m.icon"></i></div>
        <div>
          <div class="metric-value" :style="{ color: m.color }">{{ m.value }}</div>
          <div class="metric-label">{{ m.label }}</div>
        </div>
      </div>
    </section>

    <section class="chart-grid">
      <div class="chart-panel">
        <div class="panel-head">
          <div>
            <h3>趋势分析</h3>
            <p>连接模型服务后展示实时数据趋势</p>
          </div>
          <i class="el-icon-s-data"></i>
        </div>
        <div class="chart-placeholder">
          <div class="fake-chart">
            <span v-for="n in 16" :key="n" :style="{ height: (32 + (n % 5) * 18) + 'px' }"></span>
          </div>
        </div>
      </div>

      <div class="chart-panel">
        <div class="panel-head">
          <div>
            <h3>结果分布</h3>
            <p>展示概率、风险或变化检测结果分布</p>
          </div>
          <i class="el-icon-pie-chart"></i>
        </div>
        <div class="distribution-box">
          <div v-for="item in distribution" :key="item.label" class="distribution-item">
            <div class="distribution-meta">
              <span>{{ item.label }}</span>
              <b>{{ item.value }}</b>
            </div>
            <el-progress :percentage="item.percent" :color="item.color" :show-text="false"></el-progress>
          </div>
        </div>
      </div>
    </section>

    <section class="recent-section">
      <div class="section-title">
        <div>
          <h3>最近活动</h3>
          <p>场景模型、数据解析和业务结果的近期动态</p>
        </div>
      </div>
      <el-timeline>
        <el-timeline-item v-for="(item, i) in activities" :key="i" :timestamp="item.time" placement="top">
          {{ item.text }}
        </el-timeline-item>
      </el-timeline>
    </section>
  </div>
</template>

<script>
import MiningNav from '../components/MiningNav'

const SCENE_META = {
  AI_PROSPECTING: {
    name: 'AI 找矿',
    intro: '聚合地质遥感数据、模型识别结果和找矿线索，辅助研判重点勘查区域。',
    metrics: [
      { label: '找矿线索', value: '127', color: '#5c7cfa', bg: 'linear-gradient(135deg, #5c7cfa, #7b61ff)', icon: 'el-icon-location-information' },
      { label: '成矿概率 > 80%', value: '23', color: '#18a058', bg: 'linear-gradient(135deg, #16b7d6, #18a058)', icon: 'el-icon-top-right' },
      { label: '已勘查区域', value: '15', color: '#ff9f43', bg: 'linear-gradient(135deg, #ffb020, #ff9f43)', icon: 'el-icon-map-location' }
    ],
    distribution: [
      { label: '高概率线索', value: '23处', percent: 82, color: '#5c7cfa' },
      { label: '中概率线索', value: '48处', percent: 58, color: '#16b7d6' },
      { label: '待复核线索', value: '56处', percent: 36, color: '#ff9f43' }
    ],
    activities: [
      { time: '2026-06-16 10:30', text: 'AI模型识别到南部区域新异常图斑' },
      { time: '2026-06-16 09:15', text: '区域扫描完成，生成3处高概率成矿带' },
      { time: '2026-06-15 18:00', text: '数据集 v3 解析完成，精度提升 12%' }
    ]
  },
  MINING_MONITOR: {
    name: '采矿监测',
    intro: '融合卫星遥感和巡检数据，跟踪矿区变化、开采活动和异常事件。',
    metrics: [
      { label: '监测矿区', value: '8', color: '#5c7cfa', bg: 'linear-gradient(135deg, #5c7cfa, #7b61ff)', icon: 'el-icon-office-building' },
      { label: '本月变化率', value: '1.8%', color: '#18a058', bg: 'linear-gradient(135deg, #16b7d6, #18a058)', icon: 'el-icon-data-line' },
      { label: '异常事件', value: '0', color: '#ff9f43', bg: 'linear-gradient(135deg, #ffb020, #ff9f43)', icon: 'el-icon-warning-outline' }
    ],
    distribution: [
      { label: '正常作业', value: '8处', percent: 92, color: '#18a058' },
      { label: '轻微变化', value: '3处', percent: 34, color: '#16b7d6' },
      { label: '待核查', value: '0处', percent: 6, color: '#ff9f43' }
    ],
    activities: [
      { time: '2026-06-16 08:00', text: '卫星遥感影像更新，矿区对比分析完成' },
      { time: '2026-06-15 14:30', text: '无人机巡检完成，未发现违规开采' },
      { time: '2026-06-14 16:00', text: '月度监测报告已生成' }
    ]
  },
  SHALE_GAS_WARNING: {
    name: '页岩气预警',
    intro: '结合监测站点、微震事件和风险模型结果，展示页岩气风险预警状态。',
    metrics: [
      { label: '监测站点', value: '42', color: '#5c7cfa', bg: 'linear-gradient(135deg, #5c7cfa, #7b61ff)', icon: 'el-icon-place' },
      { label: '24h 微震事件', value: '3', color: '#ff9f43', bg: 'linear-gradient(135deg, #ffb020, #ff9f43)', icon: 'el-icon-warning' },
      { label: '预警等级', value: '绿色', color: '#18a058', bg: 'linear-gradient(135deg, #16b7d6, #18a058)', icon: 'el-icon-success' }
    ],
    distribution: [
      { label: '低风险站点', value: '38个', percent: 90, color: '#18a058' },
      { label: '关注站点', value: '4个', percent: 28, color: '#ff9f43' },
      { label: '高风险站点', value: '0个', percent: 4, color: '#ff6b6b' }
    ],
    activities: [
      { time: '2026-06-16 11:00', text: '3号站点检测到微震，震级 M1.2' },
      { time: '2026-06-16 07:45', text: '区域地层应力分析完成，结果正常' },
      { time: '2026-06-15 22:00', text: '24小时无异常地震活动报告' }
    ]
  }
}

export default {
  name: 'MiningScenarioDashboard',
  components: { MiningNav },
  data() {
    return {
      sceneCode: ''
    }
  },
  computed: {
    meta() { return SCENE_META[this.sceneCode] || SCENE_META.AI_PROSPECTING },
    sceneName() { return this.meta.name },
    sceneIntro() { return this.meta.intro },
    metrics() { return this.meta.metrics },
    distribution() { return this.meta.distribution },
    activities() { return this.meta.activities }
  },
  watch: {
    '$route.query.sceneCode': {
      immediate: true,
      handler(code) {
        this.sceneCode = code || 'AI_PROSPECTING'
      }
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  min-height: calc(100vh - 84px);
  padding: 24px;
  box-sizing: border-box;
  background: #f4f7fb;
}

.dashboard-hero {
  padding: 26px 28px;
  border: 1px solid rgba(123, 111, 246, .14);
  border-radius: 8px;
  background:
    radial-gradient(circle at 88% 18%, rgba(124, 106, 255, .2), transparent 24%),
    linear-gradient(135deg, #ffffff 0%, #f2f0ff 58%, #eef8ff 100%);
  box-shadow: 0 14px 34px rgba(35, 43, 74, .08);
}

.eyebrow {
  display: inline-flex;
  padding: 5px 10px;
  border-radius: 999px;
  background: rgba(104, 91, 238, .1);
  color: #6554e8;
  font-size: 12px;
  font-weight: 600;
}

.dashboard-hero h2 {
  margin: 14px 0 8px;
  color: #1f2a44;
  font-size: 26px;
  line-height: 1.35;
}

.dashboard-hero p {
  max-width: 760px;
  margin: 0;
  color: #667085;
  font-size: 14px;
  line-height: 1.8;
}

.metrics-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
  margin-top: 18px;
}

.metric-card {
  display: flex;
  align-items: center;
  gap: 14px;
  min-height: 104px;
  padding: 20px;
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35, 43, 74, .06);
}

.metric-icon {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border-radius: 8px;
  color: #fff;
  font-size: 24px;
}

.metric-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.metric-label {
  margin-top: 8px;
  color: #667085;
  font-size: 13px;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.chart-panel,
.recent-section {
  border: 1px solid #e7eaf3;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 24px rgba(35, 43, 74, .06);
}

.chart-panel {
  padding: 18px;
}

.panel-head,
.section-title {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.panel-head h3,
.section-title h3 {
  margin: 0;
  color: #1f2a44;
  font-size: 16px;
  font-weight: 700;
}

.panel-head p,
.section-title p {
  margin: 6px 0 0;
  color: #7b8496;
  font-size: 12px;
}

.panel-head i {
  color: #b8c0cc;
  font-size: 24px;
}

.chart-placeholder {
  height: 220px;
  margin-top: 18px;
  border-radius: 8px;
  background: linear-gradient(180deg, #fbfcff, #f5f7fb);
}

.fake-chart {
  height: 100%;
  display: flex;
  align-items: flex-end;
  gap: 10px;
  padding: 26px 22px;
  box-sizing: border-box;
}

.fake-chart span {
  flex: 1;
  min-width: 8px;
  border-radius: 6px 6px 0 0;
  background: linear-gradient(180deg, #7b61ff, #16b7d6);
  opacity: .78;
}

.distribution-box {
  display: flex;
  flex-direction: column;
  gap: 22px;
  height: 220px;
  justify-content: center;
  margin-top: 18px;
  padding: 22px;
  border-radius: 8px;
  background: linear-gradient(180deg, #fbfcff, #f5f7fb);
  box-sizing: border-box;
}

.distribution-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  color: #667085;
  font-size: 13px;
}

.distribution-meta b {
  color: #1f2a44;
}

.recent-section {
  margin-top: 16px;
  padding: 18px 18px 4px;
}

@media (max-width: 1000px) {
  .dashboard-hero {
    padding: 22px;
  }

  .metrics-row,
  .chart-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .dashboard-container {
    padding: 16px;
  }
}
</style>
