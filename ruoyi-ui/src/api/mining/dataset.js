import request from '@/utils/request'

export function listDataset(query) {
  return request({ url: '/mining/dataset/list', method: 'get', params: query })
}

export function getDataset(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId, method: 'get' })
}

export function addDataset(data) {
  return request({ url: '/mining/dataset', method: 'post', data: data, timeout: 600000 })
}

export function updateDataset(data) {
  return request({ url: '/mining/dataset', method: 'put', data: data })
}

export function deleteDataset(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId, method: 'delete' })
}

export function purgeDataset(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/purge', method: 'delete' })
}

export function changeDatasetStatus(datasetId, status) {
  return request({ url: '/mining/dataset/' + datasetId + '/status', method: 'put', params: { status } })
}

export function parseDataset(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/parse', method: 'post' })
}

export function getDatasetPreview(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/preview', method: 'get' })
}

export function listDatasetVersions(datasetId, includeDeleted) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions',
    method: 'get',
    params: { includeDeleted }
  })
}

export function getNextDatasetVersionNo(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/versions/next-no', method: 'get' })
}

export function uploadDatasetVersion(datasetId, data) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 600000
  })
}

export function setCurrentDatasetVersion(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/current-version/' + versionId,
    method: 'put'
  })
}

export function deleteDatasetVersion(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/delete',
    method: 'put'
  })
}

export function restoreDatasetVersion(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/restore',
    method: 'put'
  })
}

export function purgeDatasetVersion(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/purge',
    method: 'delete'
  })
}

export function previewDatasetVersion(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/preview',
    method: 'get'
  })
}

export function listDatasetCallRecords(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/call-records', method: 'get' })
}

export function previewDatasetV2(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/preview-v2',
    method: 'get'
  })
}

export function getVersionFileTree(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/files',
    method: 'get'
  })
}

export function rebuildDatasetPreview(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/rebuild-preview',
    method: 'put'
  })
}

export function previewVersionFile(datasetId, versionId, fileTreeId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/files/' + fileTreeId + '/preview',
    method: 'get'
  })
}

export function getVersionFileBlob(datasetId, versionId, fileTreeId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/files/' + fileTreeId + '/content',
    method: 'get',
    responseType: 'blob'
  })
}

export function getVersionDownloadUrl(datasetId, versionId) {
  return process.env.VUE_APP_BASE_API + '/mining/dataset/' + datasetId
    + '/versions/' + versionId + '/download'
}

export function getVersionFileDownloadUrl(datasetId, versionId, fileTreeId) {
  return process.env.VUE_APP_BASE_API + '/mining/dataset/' + datasetId
    + '/versions/' + versionId + '/files/' + fileTreeId + '/download'
}

export function downloadDatasetVersion(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/download',
    method: 'get',
    responseType: 'blob'
  })
}