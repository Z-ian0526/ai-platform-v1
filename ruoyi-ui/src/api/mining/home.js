import request from '@/utils/request'

// 查询平台首页总览
export function getHomeSummary() {
  return request({
    url: '/mining/home/summary',
    method: 'get'
  })
}
