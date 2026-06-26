import request from '@/utils/request'

export function loginHarbor(data) {
  return request({
    url: '/mining/harbor/config',
    method: 'post',
    data
  })
}
