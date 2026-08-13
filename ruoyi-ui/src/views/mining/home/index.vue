<template>
  <div class="home-container">
    <section class="hero-section">
      <div class="hero-main">
        <h1>面向复杂山区矿产开采全生命周期监管</h1>

        <p>
          统一管理矿产数据集、模型包与场景应用，支撑 AI 找矿、采矿监测、页岩气预警等业务场景。
        </p>
      </div>

      <div class="metric-grid">
        <div
          v-for="metric in metricCards"
          :key="metric.key"
          class="metric-card"
          :style="{ '--metric-color': metric.color }"
        >
          <div class="metric-card-top">
            <div class="metric-icon">
              <i :class="metric.icon"></i>
            </div>
            <span class="metric-badge">{{ metric.badge }}</span>
          </div>
          <div class="metric-label">{{ metric.label }}</div>
          <div class="metric-value">
            {{ metric.value }}
            <span>{{ metric.unit }}</span>
          </div>
          <div class="metric-foot">
            <span>{{ metric.foot }}</span>
            <strong>{{ metric.coverage }}</strong>
          </div>
        </div>
      </div>
    </section>

    <section class="insight-section">
      <div class="section-head">
        <div>
          <h2>专业能力指标对比</h2>
          <p>围绕智能体、数据集、推理模型、训练算法，实时观察各专业能力建设差异。</p>
        </div>
        <div class="refresh-state">
          <i class="el-icon-refresh"></i>
          <span>每 10 秒刷新</span>
        </div>
      </div>

      <div class="chart-layout">
        <div class="chart-card chart-card-main">
          <div class="chart-card-head">
            <div>
              <div class="chart-card-title">专业资源分布</div>
              <div class="chart-card-desc">分组柱状图对比各专业四类能力资产。</div>
            </div>
          </div>
          <div ref="barChart" class="chart-area chart-area-large"></div>
        </div>

        <div class="chart-card">
          <div class="chart-card-head">
            <div>
              <div class="chart-card-title">资源规模趋势</div>
              <div class="chart-card-desc">折线图跟踪平台能力资产的近期增长。</div>
            </div>
          </div>
          <div ref="lineChart" class="chart-area chart-area-large"></div>
        </div>

        <div class="chart-card">
          <div class="chart-card-head">
            <div>
              <div class="chart-card-title">综合能力画像</div>
              <div class="chart-card-desc">雷达图展示各专业在四类指标上的均衡度。</div>
            </div>
          </div>
          <div ref="radarChart" class="chart-area chart-area-large"></div>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getHomeSummary } from '@/api/mining/home'

const RESOURCE_SERIES = [
  { key: 'agentCount', name: '智能体', color: '#7c3aed' },
  { key: 'datasetCount', name: '高质量数据集', color: '#2f80ed' },
  { key: 'modelCount', name: '推理模型', color: '#42b883' },
  { key: 'algorithmCount', name: '训练算法', color: '#d08b2c' }
]

const FALLBACK_SPECIALTIES = ['地质', '矿产', '遥感', '测绘', '安全', '环境']

export default {
  name: 'MiningHome',
  data() {
    return {
      charts: {},
      refreshTimer: null,
      summary: {
        datasetCount: 0,
        modelCount: 0,
        trainingAlgorithmCount: 0,
        resourceTrend: {
          dates: [],
          datasetCounts: [],
          modelCounts: [],
          trainingAlgorithmCounts: []
        },
        resourceSpecialtyStats: {
          specialtyIds: [],
          specialtyNames: [],
          datasetCounts: [],
          modelCounts: [],
          trainingAlgorithmCounts: []
        }
      }
    }
  },
  computed: {
    specialties() {
      const stats = this.summary.resourceSpecialtyStats || {}
      const names = (stats.specialtyNames || []).filter(Boolean)
      return names.length ? names : FALLBACK_SPECIALTIES
    },
    specialtyRows() {
      const stats = this.summary.resourceSpecialtyStats || {}
      return this.specialties.map((name, index) => {
        const datasetCount = this.countAt(stats.datasetCounts, index)
        const modelCount = this.countAt(stats.modelCounts, index)
        const algorithmCount = this.countAt(stats.trainingAlgorithmCounts, index)
        const agentCount = this.mockAgentCount(name, index, datasetCount, modelCount, algorithmCount)
        return {
          name,
          agentCount,
          datasetCount,
          modelCount,
          algorithmCount
        }
      })
    },
    metricCards() {
      const agentTotal = this.sumCounts(this.specialtyRows.map(item => item.agentCount))
      const datasetTotal = this.summary.datasetCount || this.sumCounts(this.specialtyRows.map(item => item.datasetCount))
      const modelTotal = this.summary.modelCount || this.sumCounts(this.specialtyRows.map(item => item.modelCount))
      const algorithmTotal = this.summary.trainingAlgorithmCount || this.sumCounts(this.specialtyRows.map(item => item.algorithmCount))
      const coverageText = this.specialties.length + ' 个专业'
      return [
        {
          key: 'agent',
          label: '智能体数量',
          value: agentTotal,
          unit: '个',
          color: '#7c3aed',
          icon: 'el-icon-s-grid',
          badge: '模拟数据',
          foot: '专业覆盖',
          coverage: coverageText
        },
        {
          key: 'dataset',
          label: '高质量数据集数量',
          value: datasetTotal,
          unit: '套',
          color: '#2f80ed',
          icon: 'el-icon-coin',
          badge: '实时汇总',
          foot: '专业覆盖',
          coverage: this.coverageText('datasetCount')
        },
        {
          key: 'model',
          label: '推理模型数量',
          value: modelTotal,
          unit: '个',
          color: '#42b883',
          icon: 'el-icon-cpu',
          badge: '部署资产',
          foot: '专业覆盖',
          coverage: this.coverageText('modelCount')
        },
        {
          key: 'algorithm',
          label: '算法数量',
          value: algorithmTotal,
          unit: '个',
          color: '#d08b2c',
          icon: 'el-icon-s-operation',
          badge: '训练能力',
          foot: '专业覆盖',
          coverage: this.coverageText('algorithmCount')
        }
      ]
    }
  },
  mounted() {
    this.$nextTick(this.initCharts)
    this.loadSummary()
    this.refreshTimer = setInterval(this.loadSummary, 10000)
    window.addEventListener('resize', this.resizeChart)
  },
  beforeDestroy() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
      this.refreshTimer = null
    }
    window.removeEventListener('resize', this.resizeChart)
    Object.keys(this.charts).forEach(key => {
      if (this.charts[key]) {
        this.charts[key].dispose()
      }
    })
    this.charts = {}
  },
  methods: {
    loadSummary() {
      return getHomeSummary().then(res => {
        const d = res.data || {}
        this.summary = {
          datasetCount: d.datasetCount || 0,
          modelCount: d.modelCount || 0,
          trainingAlgorithmCount: d.trainingAlgorithmCount || 0,
          resourceTrend: d.resourceTrend || {},
          resourceSpecialtyStats: d.resourceSpecialtyStats || {}
        }
        this.$nextTick(this.renderCharts)
      })
    },
    initCharts() {
      const refs = {
        bar: this.$refs.barChart,
        line: this.$refs.lineChart,
        radar: this.$refs.radarChart
      }
      Object.keys(refs).forEach(key => {
        if (refs[key] && !this.charts[key]) {
          this.charts[key] = echarts.init(refs[key])
        }
      })
      this.renderCharts()
    },
    resizeChart() {
      Object.keys(this.charts).forEach(key => {
        if (this.charts[key]) {
          this.charts[key].resize()
        }
      })
    },
    renderCharts() {
      if (this.charts.bar) {
        this.renderBarChart()
      }
      if (this.charts.line) {
        this.renderLineChart()
      }
      if (this.charts.radar) {
        this.renderRadarChart()
      }
    },
    renderBarChart() {
      const names = this.specialtyRows.map(item => item.name)
      const rotate = names.length > 4 ? 28 : 0
      this.charts.bar.setOption({
        color: RESOURCE_SERIES.map(item => item.color),
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        legend: {
          top: 0,
          right: 4,
          itemWidth: 10,
          itemHeight: 10,
          textStyle: { color: '#667085', fontSize: 11 }
        },
        grid: {
          top: 44,
          left: 30,
          right: 8,
          bottom: rotate ? 56 : 28,
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: names,
          axisTick: { show: false },
          axisLine: { lineStyle: { color: '#d7dee9' } },
          axisLabel: {
            interval: 0,
            rotate,
            color: '#5f6b7a',
            fontSize: 11,
            width: 76,
            overflow: 'break'
          }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: { lineStyle: { color: '#edf1f6' } },
          axisLabel: { color: '#7b8496', fontSize: 11 }
        },
        series: RESOURCE_SERIES.map(item => ({
          name: item.name,
          type: 'bar',
          barMaxWidth: 20,
          data: this.specialtyRows.map(row => row[item.key]),
          label: {
            show: true,
            position: 'top',
            color: item.color,
            fontSize: 10,
            fontWeight: 700,
            formatter: '{c}'
          },
          itemStyle: {
            borderRadius: [5, 5, 0, 0]
          }
        }))
      }, true)
      this.$nextTick(() => this.charts.bar.resize())
    },
    renderLineChart() {
      const trend = this.summary.resourceTrend || {}
      const dates = (trend.dates || []).length ? trend.dates : ['D-6', 'D-5', 'D-4', 'D-3', 'D-2', 'D-1', '今日']
      const agentSeries = this.mockTrendSeries(this.sumCounts(this.specialtyRows.map(item => item.agentCount)), dates.length)
      this.charts.line.setOption({
        color: RESOURCE_SERIES.map(item => item.color),
        tooltip: { trigger: 'axis' },
        legend: {
          top: 0,
          right: 4,
          itemWidth: 10,
          itemHeight: 10,
          textStyle: { color: '#667085', fontSize: 11 }
        },
        grid: {
          top: 44,
          left: 30,
          right: 10,
          bottom: 30,
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates,
          axisTick: { show: false },
          axisLine: { lineStyle: { color: '#d7dee9' } },
          axisLabel: { color: '#7b8496', fontSize: 10 }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          splitLine: { lineStyle: { color: '#edf1f6' } },
          axisLabel: { color: '#7b8496', fontSize: 10 },
          max: value => Math.max(Math.ceil(value.max * 1.15), value.max + 1)
        },
        series: [
          this.lineSeries('智能体', agentSeries),
          this.lineSeries('高质量数据集', this.normalizeTrend(trend.datasetCounts, this.summary.datasetCount, dates.length)),
          this.lineSeries('推理模型', this.normalizeTrend(trend.modelCounts, this.summary.modelCount, dates.length)),
          this.lineSeries('训练算法', this.normalizeTrend(trend.trainingAlgorithmCounts, this.summary.trainingAlgorithmCount, dates.length))
        ]
      }, true)
      this.$nextTick(() => this.charts.line.resize())
    },
    renderRadarChart() {
      const maxMap = RESOURCE_SERIES.reduce((map, item) => {
        map[item.key] = Math.max.apply(null, this.specialtyRows.map(row => row[item.key]).concat([1]))
        return map
      }, {})
      const rows = this.topSpecialtyRows(3)
      this.charts.radar.setOption({
        color: ['#0f766e', '#2f80ed', '#7c3aed', '#d08b2c', '#ef4444'],
        tooltip: {},
        legend: {
          orient: 'vertical',
          top: 'middle',
          right: 4,
          itemWidth: 10,
          itemHeight: 10,
          textStyle: { color: '#667085', fontSize: 11 }
        },
        radar: {
          radius: '60%',
          center: ['42%', '54%'],
          splitNumber: 4,
          axisName: { color: '#5f6b7a', fontSize: 11 },
          splitLine: { lineStyle: { color: '#e8edf5' } },
          splitArea: {
            areaStyle: {
              color: ['rgba(15,118,110,.04)', 'rgba(47,128,237,.03)']
            }
          },
          axisLine: { lineStyle: { color: '#d8e0eb' } },
          indicator: RESOURCE_SERIES.map(item => ({
            name: item.name,
            max: Math.max(maxMap[item.key], 5)
          }))
        },
        series: [
          {
            type: 'radar',
            symbol: 'circle',
            symbolSize: 4,
            lineStyle: { width: 2 },
            areaStyle: { opacity: 0.08 },
            emphasis: { focus: 'series' },
            data: rows.map(row => ({
              name: row.name,
              value: RESOURCE_SERIES.map(item => row[item.key])
            }))
          }
        ]
      }, true)
      this.$nextTick(() => this.charts.radar.resize())
    },
    lineSeries(name, data) {
      return {
        name,
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 5,
        data,
        lineStyle: { width: 3 },
        areaStyle: { opacity: 0.08 },
        emphasis: { focus: 'series' }
      }
    },
    topSpecialtyRows(limit) {
      return this.specialtyRows
        .slice()
        .sort((a, b) => {
          const aTotal = RESOURCE_SERIES.reduce((total, item) => total + Number(a[item.key] || 0), 0)
          const bTotal = RESOURCE_SERIES.reduce((total, item) => total + Number(b[item.key] || 0), 0)
          return bTotal - aTotal
        })
        .slice(0, limit)
    },
    normalizeTrend(values, total, length) {
      const currentTotal = Number(total || 0)
      if (values && values.length) {
        const list = values.slice(-length).map(item => Number(item || 0))
        if (list.length) {
          list[list.length - 1] = currentTotal
        }
        return list
      }
      return this.mockTrendSeries(currentTotal, length)
    },
    mockTrendSeries(total, length) {
      const value = Number(total || 0)
      const steps = [6, 5, 4, 3, 2, 1, 0]
      return Array.from({ length }, (_, index) => Math.max(value - (steps[index] || 0), 0))
    },
    mockAgentCount(name, index, datasetCount, modelCount, algorithmCount) {
      const seed = String(name || '').split('').reduce((total, char) => total + char.charCodeAt(0), 0)
      const base = (seed + index * 3) % 4
      return Math.max(2, base + Number(datasetCount > 0) + Number(modelCount > 0) + Number(algorithmCount > 0) + 2)
    },
    coverageText(key) {
      const count = this.specialtyRows.filter(item => Number(item[key] || 0) > 0).length
      return count + '/' + this.specialties.length + ' 个专业'
    },
    countAt(values, index) {
      return Number((values || [])[index] || 0)
    },
    sumCounts(values) {
      return (values || []).reduce((total, value) => total + Number(value || 0), 0)
    }
  }
}
</script>

<style scoped>
.home-container {
  height: calc(100vh - 84px);
  min-height: 760px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 12px 16px;
  box-sizing: border-box;
  background: #f4f7f9;
  overflow: hidden;
}

.hero-section {
  flex: 0 0 auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 0 18px 16px;
  border: 1px solid #e4ebef;
  border-radius: 12px;
  background: linear-gradient(135deg, #ffffff 0%, #f7fbfb 58%, #eef7f4 100%);
  box-shadow: 0 12px 28px rgba(31, 42, 68, .06);
}

.home-container .eyebrow {
  display: none !important;
}

.hero-main {
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
}

.hero-main h1 {
  margin: 0 0 5px;
  padding-top: 12px;
  color: #132a2d;
  font-size: 24px;
  line-height: 1.26;
  font-weight: 800;
}

.hero-main p {
  max-width: 800px;
  margin: 0;
  color: #667085;
  font-size: 13px;
  line-height: 1.45;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
}

.metric-card {
  min-width: 0;
  padding: 12px 14px 11px;
  border: 1px solid rgba(15, 118, 110, .1);
  border-radius: 8px;
  background:
    linear-gradient(180deg, rgba(255, 255, 255, .9), rgba(255, 255, 255, .78)),
    linear-gradient(135deg, rgba(15, 118, 110, .08), rgba(47, 128, 237, .04));
  box-shadow: 0 8px 18px rgba(31, 42, 68, .05);
  position: relative;
  overflow: hidden;
}

.metric-card::before {
  content: "";
  position: absolute;
  left: 0;
  top: 0;
  width: 4px;
  height: 100%;
  background: var(--metric-color);
}

.metric-card-top,
.metric-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.metric-icon {
  width: 30px;
  height: 30px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: var(--metric-color);
  background: rgba(255, 255, 255, .9);
  box-shadow: inset 0 0 0 1px rgba(15, 118, 110, .08);
  font-size: 16px;
}

.metric-badge {
  padding: 3px 7px;
  border-radius: 999px;
  background: rgba(15, 118, 110, .08);
  color: #476064;
  font-size: 10px;
  font-weight: 700;
  white-space: nowrap;
}

.metric-label {
  margin-top: 9px;
  color: #43535a;
  font-size: 12px;
  font-weight: 700;
}

.metric-value {
  margin-top: 5px;
  color: #14272b;
  font-size: 30px;
  line-height: 1;
  font-weight: 800;
  font-family: Arial, "Helvetica Neue", sans-serif;
}

.metric-value span {
  margin-left: 4px;
  color: #667085;
  font-size: 12px;
  font-weight: 700;
}

.metric-foot {
  margin-top: 8px;
  padding-top: 0;
  border-top: 0;
  color: #7b8496;
  font-size: 11px;
}

.metric-foot strong {
  color: var(--metric-color);
  font-weight: 800;
}

.insight-section {
  flex: 1 1 auto;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 7px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}

.section-head h2 {
  margin: 0;
  color: #14272b;
  font-size: 17px;
  line-height: 1.25;
  font-weight: 800;
}

.section-head p {
  margin: 2px 0 0;
  color: #667085;
  font-size: 12px;
}

.refresh-state {
  flex: 0 0 auto;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 9px;
  border: 1px solid #dfe7ee;
  border-radius: 999px;
  color: #60727a;
  background: #fff;
  font-size: 11px;
}

.chart-layout {
  flex: 1 1 auto;
  min-height: 0;
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 1.05fr) minmax(300px, .9fr);
  gap: 12px;
}

.chart-card {
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 12px 12px 10px;
  border: 1px solid #e3e9ef;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 20px rgba(31, 42, 68, .05);
}

.chart-card-head {
  flex: 0 0 auto;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 2px;
}

.chart-card-title {
  color: #1f2a44;
  font-size: 14px;
  font-weight: 800;
}

.chart-card-desc {
  margin-top: 3px;
  color: #667085;
  font-size: 11px;
  line-height: 1.25;
}

.chart-area {
  flex: 1 1 auto;
  min-height: 0;
  width: 100%;
  border-radius: 8px;
  background: linear-gradient(180deg, #fff, #fbfdff);
}

.chart-area-large {
  min-height: 0;
}

@media (max-width: 1280px) {
  .home-container {
    height: auto;
    min-height: calc(100vh - 84px);
    overflow: visible;
  }

  .hero-section {
    display: flex;
    flex-direction: column;
  }

  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-layout {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-area-large {
    min-height: 380px;
  }
}

@media (max-width: 768px) {
  .home-container {
    padding: 14px;
    gap: 14px;
  }

  .hero-section {
    padding: 20px;
  }

  .hero-main h1 {
    font-size: 23px;
  }

  .metric-grid,
  .chart-layout {
    grid-template-columns: 1fr;
  }

  .section-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .chart-area,
  .chart-area-large {
    min-height: 300px;
  }
}
</style>
