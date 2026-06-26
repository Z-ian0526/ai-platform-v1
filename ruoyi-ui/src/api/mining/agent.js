import request from '@/utils/request'

// ========== 总览数据 ==========
// 获取智能体集群页面总览（跨场景KPI + 场景卡片状态）
// 后端: GET /mining/agent/overview
export function getAgentOverview() {
  return request({ url: '/mining/agent/overview', method: 'get' })
}

// ============================================================
// Mock 数据（后端就绪前，组件内部 catch 分支使用）
// ============================================================

export function mockAgentOverview() {
  return {
    datasetCount: 1843,
    modelCount: 56,
    sceneStatuses: [
      { sceneCode: 'AI_PROSPECTING', status: 'running' },
      { sceneCode: 'MINING_MONITOR', status: 'running' },
      { sceneCode: 'SHALE_GAS_WARNING', status: 'warning' }
    ]
  }
}
