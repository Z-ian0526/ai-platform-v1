<template>
  <div class="home-container">
    <section class="hero-section">
      <div class="hero-main">
        <div class="eyebrow">AI+ 矿产监管平台</div>

        <h1>面向复杂山区矿产开采全生命周期监管</h1>

        <p>
          统一管理矿产数据集、模型包与场景应用，支撑 AI 找矿、采矿监测、页岩气预警等业务场景。
        </p>
      </div>
    </section>

    <section class="resource-specialty-section">
      <div
        v-for="card in resourceChartCards"
        :key="card.key"
        class="resource-card"
      >
        <div class="resource-card-head">
          <div>
            <div class="resource-card-title">{{ card.title }}</div>
            <div class="resource-card-desc">{{ card.desc }}</div>
          </div>
          <div class="resource-card-total" :style="{ color: card.color }">{{ card.total }}</div>
        </div>
        <div
          :ref="card.ref"
          class="resource-chart"
          :style="{ minHeight: resourceChartHeight(card.names.length) + 'px' }"
        ></div>
      </div>
    </section>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getHomeSummary } from '@/api/mining/home'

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
    resourceChartCards() {
      const stats = this.summary.resourceSpecialtyStats || {}
      return [
        {
          key: 'dataset',
          ref: 'datasetChart',
          title: '高质量数据集',
          desc: '按专业统计当前可用数据集资产。',
          color: '#2f80ed',
          dataKey: 'datasetCounts',
          total: 0
        },
        {
          key: 'model',
          ref: 'modelChart',
          title: '推理模型部署',
          desc: '按专业统计当前推理模型资产。',
          color: '#42b883',
          dataKey: 'modelCounts',
          total: 0
        },
        {
          key: 'algorithm',
          ref: 'algorithmChart',
          title: '训练算法管理',
          desc: '按专业统计当前训练算法包。',
          color: '#d08b2c',
          dataKey: 'trainingAlgorithmCounts',
          total: 0
        }
      ].map(card => ({
        ...card,
        names: stats.specialtyNames || [],
        values: stats[card.dataKey] || [],
        total: this.sumCounts(stats[card.dataKey])
      }))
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
      this.resourceChartCards.forEach(card => {
        const el = this.chartRef(card.ref)
        if (el && !this.charts[card.key]) {
          this.charts[card.key] = echarts.init(el)
        }
      })
      this.renderCharts()
    },
    chartRef(ref) {
      const value = this.$refs[ref]
      return Array.isArray(value) ? value[0] : value
    },
    resizeChart() {
      Object.keys(this.charts).forEach(key => {
        if (this.charts[key]) {
          this.charts[key].resize()
        }
      })
    },
    renderCharts() {
      this.resourceChartCards.forEach(card => {
        if (this.charts[card.key]) {
          this.renderSpecialtyChart(this.charts[card.key], card)
        }
      })
    },
    renderSpecialtyChart(chart, card) {
      const rawNames = card.names || []
      const names = rawNames.length ? rawNames : ['暂无专业']
      const rawValues = card.values || []
      const values = rawNames.length ? names.map((_, index) => Number(rawValues[index] || 0)) : [0]
      const maxValue = Math.max.apply(null, values.concat([1]))
      const rotate = names.length > 3 ? 30 : 0
      chart.setOption({
        color: [card.color],
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter(params) {
            const item = params && params.length ? params[0] : null
            return item ? item.name + '<br/>' + card.title + '：' + (item.value || 0) : ''
          }
        },
        grid: {
          top: 26,
          left: 42,
          right: 18,
          bottom: rotate ? 72 : 42,
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: names,
          axisTick: { show: false },
          axisLine: { lineStyle: { color: '#d7dee9' } },
          axisLabel: {
            color: '#5f6b7a',
            fontSize: 11,
            interval: 0,
            rotate,
            hideOverlap: false,
            width: 76,
            overflow: 'break'
          }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          max: Math.max(Math.ceil(maxValue * 1.25), maxValue + 1),
          splitLine: { lineStyle: { color: '#edf1f6' } },
          axisLabel: { color: '#7b8496', fontSize: 11 }
        },
        series: [
          {
            name: card.title,
            type: 'bar',
            data: values,
            barMaxWidth: 30,
            barMinHeight: 2,
            label: {
              show: true,
              position: 'top',
              color: card.color,
              fontSize: 12,
              fontWeight: 700,
              formatter: '{c}'
            },
            itemStyle: {
              borderRadius: [5, 5, 0, 0],
              color: card.color,
              opacity: 0.9
            }
          }
        ]
      }, true)
      this.$nextTick(() => chart.resize())
    },
    resourceChartHeight(count) {
      if (count <= 2) {
        return 320
      }
      if (count <= 6) {
        return 340
      }
      return Math.min(460, 340 + (count - 6) * 18)
    },
    sumCounts(values) {
      return (values || []).reduce((total, value) => total + Number(value || 0), 0)
    }
  }
}
</script>

<style scoped>
.home-container {
  min-height: calc(100vh - 84px);
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 16px 20px 20px;
  box-sizing: border-box;
  background: #f5f7fb;
}

.hero-section {
  flex: 0 0 auto;
  display: block;
  padding: 22px 28px;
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
  margin: 14px 0 8px;
  color: #1f2a44;
  font-size: 27px;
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

.resource-specialty-section {
  flex: 1 1 auto;
  min-height: 0;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
}

.resource-card {
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 18px;
  border: 1px solid #e6eaf2;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 20px rgba(31, 42, 68, .05);
}

.resource-card-head {
  flex: 0 0 auto;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.resource-card-title {
  color: #1f2a44;
  font-size: 16px;
  font-weight: 700;
}

.resource-card-desc {
  margin-top: 6px;
  color: #667085;
  font-size: 12px;
  line-height: 1.6;
}

.resource-card-total {
  flex: 0 0 auto;
  font-size: 26px;
  line-height: 1;
  font-weight: 800;
}

.resource-chart {
  flex: 1 1 auto;
  min-height: 320px;
  width: 100%;
  border-radius: 10px;
  background: rgba(255, 255, 255, .68);
  border: 1px solid rgba(47, 128, 237, .08);
}

@media (max-width: 1200px) {
  .home-container {
    min-height: auto;
  }

  .resource-specialty-section {
    grid-template-columns: 1fr;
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

  .resource-chart {
    min-height: 300px;
  }
}
</style>
