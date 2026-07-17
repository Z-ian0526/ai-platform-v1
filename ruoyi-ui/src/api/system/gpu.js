import request from '@/utils/request'

export function listGpu(query) {
  return request({
    url: '/system/gpu/list',
    method: 'get',
    params: query
  })
}

export function listEnabledGpu() {
  return request({
    url: '/system/gpu/enabled',
    method: 'get'
  })
}

export function detectGpu() {
  return request({
    url: '/system/gpu/detect',
    method: 'post'
  })
}

export function getGpu(id) {
  return request({
    url: '/system/gpu/' + id,
    method: 'get'
  })
}

export function addGpu(data) {
  return request({
    url: '/system/gpu',
    method: 'post',
    data: data
  })
}

export function updateGpu(data) {
  return request({
    url: '/system/gpu',
    method: 'put',
    data: data
  })
}

export function delGpu(id) {
  return request({
    url: '/system/gpu/' + id,
    method: 'delete'
  })
}
