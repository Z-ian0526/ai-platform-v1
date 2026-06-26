import request from '@/utils/request'

// 实时推理
export function realtimeInfer(data) {
  return request({ url: '/mining/model-test/realtime', method: 'post', data: data })
}

// 批量推理
export function batchInfer(data) {
  return request({ url: '/mining/model-test/batch', method: 'post', data: data })
}

// 查询测试记录列表
export function listTestRecords(query) {
  return request({ url: '/mining/model-test/records', method: 'get', params: query })
}

// 查询测试记录详情
export function getTestRecord(id) {
  return request({ url: '/mining/model-test/records/' + id, method: 'get' })
}
