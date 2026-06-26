import request from '@/utils/request'

export function listModel(query) {
  return request({ url: '/mining/model/list', method: 'get', params: query })
}

export function getModel(modelId) {
  return request({ url: '/mining/model/' + modelId, method: 'get' })
}

export function uploadModel(data, config = {}) {
  return request({
    url: '/mining/model/upload',
    method: 'post',
    data: data,
    timeout: 600000,
    headers: {
      'Content-Type': 'multipart/form-data',
      repeatSubmit: false
    },
    ...config
  })
}

export function updateModel(data) {
  return request({ url: '/mining/model', method: 'put', data: data })
}

export function deleteModel(modelId) {
  return request({ url: '/mining/model/' + modelId, method: 'delete' })
}

export function changeModelStatus(modelId, status) {
  return request({ url: '/mining/model/' + modelId + '/status', method: 'put', params: { status } })
}

export function parseModel(modelId) {
  return request({ url: '/mining/model/' + modelId + '/parse', method: 'post' })
}

export function registerImage(modelId, params) {
  return request({ url: '/mining/model/' + modelId + '/image', method: 'post', params })
}

export function listImages(modelId) {
  return request({ url: '/mining/model/' + modelId + '/images', method: 'get' })
}

export function getApiConfig(modelId) {
  return request({ url: '/mining/model/' + modelId + '/api-config', method: 'get' })
}

export function saveApiConfig(modelId, data) {
  return request({ url: '/mining/model/' + modelId + '/api-config', method: 'put', data: data })
}

export function getIoTemplate(modelId) {
  return request({ url: '/mining/model/' + modelId + '/io-template', method: 'get' })
}

export function saveIoTemplate(modelId, data) {
  return request({ url: '/mining/model/' + modelId + '/io-template', method: 'put', data: data })
}

export function detectIoTemplate(modelId) {
  return request({ url: '/mining/model/' + modelId + '/io-template/detect', method: 'post', timeout: 15000 })
}

export function deployModel(modelId) {
  return request({ url: '/mining/model/' + modelId + '/deploy', method: 'post', timeout: 90000 })
}

export function undeployModel(modelId) {
  return request({ url: '/mining/model/' + modelId + '/undeploy', method: 'post' })
}

export function redeployModel(modelId) {
  return request({ url: '/mining/model/' + modelId + '/redeploy', method: 'post', timeout: 90000 })
}

export function stopModel(modelId) {
  return request({ url: '/mining/model/' + modelId + '/stop', method: 'post', timeout: 90000 })
}

export function startModel(modelId) {
  return request({ url: '/mining/model/' + modelId + '/start', method: 'post', timeout: 90000 })
}

export function buildModel(modelId) {
  return request({ url: '/mining/model/' + modelId + '/build', method: 'post' })
}

export function getBuildTasks(modelId) {
  return request({ url: '/mining/model/build/list', method: 'get', params: { modelId } })
}

export function getDeployList(modelId) {
  return request({ url: '/mining/model/deploy/list', method: 'get', params: { modelId } })
}

export function apiTestModel(data) {
  return request({ url: '/mining/model/api/test', method: 'post', data: data })
}

export function getCallLogList(query) {
  return request({ url: '/mining/model/call-log/list', method: 'get', params: query })
}
