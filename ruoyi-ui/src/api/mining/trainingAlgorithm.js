import request from '@/utils/request'

export function listAlgorithm(query) {
  return request({ url: '/mining/training/algorithm/list', method: 'get', params: query })
}

export function getAlgorithm(id) {
  return request({ url: '/mining/training/algorithm/' + id, method: 'get' })
}

export function uploadAlgorithm(data) {
  return request({
    url: '/mining/training/algorithm/upload',
    method: 'post',
    data,
    hideErrorMessage: true,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function updateAlgorithm(data) {
  return request({ url: '/mining/training/algorithm', method: 'put', data })
}

export function deleteAlgorithm(id) {
  return request({ url: '/mining/training/algorithm/' + id, method: 'delete' })
}

export function changeAlgorithmStatus(id, status) {
  return request({
    url: '/mining/training/algorithm/' + id + '/status',
    method: 'put',
    params: { status }
  })
}

export function listTrainingJobs(query) {
  return request({ url: '/mining/training/job/list', method: 'get', params: query })
}

export function getTrainingJob(id) {
  return request({ url: '/mining/training/job/' + id, method: 'get' })
}

export function submitTrainingJob(data) {
  return request({ url: '/mining/training/job', method: 'post', data })
}

export function restartTrainingJob(id) {
  return request({ url: '/mining/training/job/' + id + '/restart', method: 'post' })
}

export function cancelTrainingJob(id) {
  return request({ url: '/mining/training/job/' + id + '/cancel', method: 'post' })
}

export function getTrainingJobResources(id) {
  return request({ url: '/mining/training/job/' + id + '/resources', method: 'get' })
}

export function getTrainingJobContainerFiles(id, path = '/') {
  return request({
    url: '/mining/training/job/' + id + '/container/files',
    method: 'get',
    params: { path }
  })
}

export function uploadTrainingArtifact(id, force = false) {
  return request({
    url: '/mining/training/job/' + id + '/artifact/upload',
    method: 'post',
    params: { force },
    timeout: 600000
  })
}

export function cleanupTrainingJob(id) {
  return request({ url: '/mining/training/job/' + id + '/cleanup', method: 'post' })
}

export function deleteTrainingJob(id) {
  return request({ url: '/mining/training/job/' + id, method: 'delete' })
}

export function listTrainingLogs(id) {
  return request({ url: '/mining/training/job/' + id + '/logs', method: 'get' })
}

