import request from '@/utils/request'

// 查询场景入口卡片
export function listSceneCards() {
  return request({
    url: '/mining/scenario/cards',
    method: 'get'
  })
}
