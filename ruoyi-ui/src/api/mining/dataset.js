import request from '@/utils/request'

// 查询数据集列表
export function listDataset(query) {
  return request({ url: '/mining/dataset/list', method: 'get', params: query })
}

// 查询数据集详情
export function getDataset(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId, method: 'get' })
}

// 新增数据集
export function addDataset(data) {
  return request({ url: '/mining/dataset', method: 'post', data: data })
}

// 修改数据集
export function updateDataset(data) {
  return request({ url: '/mining/dataset', method: 'put', data: data })
}

// 删除数据集
export function deleteDataset(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId, method: 'delete' })
}

// 修改数据集状态
export function changeDatasetStatus(datasetId, status) {
  return request({ url: '/mining/dataset/' + datasetId + '/status', method: 'put', params: { status } })
}

// 发起数据集解析任务
export function parseDataset(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/parse', method: 'post' })
}

// 数据集预览
export function getDatasetPreview(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/preview', method: 'get' })
}

// 查询数据集版本列表
export function listDatasetVersions(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/versions', method: 'get' })
}

export function uploadDatasetVersion(datasetId, data) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions',
    method: 'post',
    data,
    headers: { 'Content-Type': 'multipart/form-data' }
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

export function previewDatasetVersion(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/preview',
    method: 'get'
  })
}

// 查询数据集调用记录
export function listDatasetCallRecords(datasetId) {
  return request({ url: '/mining/dataset/' + datasetId + '/call-records', method: 'get' })
}

// ======== v2 新增接口 ========

// 数据集级预览（文件树 + 统计 + 样本）
export function previewDatasetV2(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/preview-v2',
    method: 'get'
  })
}

// 获取版本文件树
export function getVersionFileTree(datasetId, versionId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId + '/files',
    method: 'get'
  })
}

// 预览文件树中单个文件的内容
export function previewVersionFile(datasetId, versionId, fileTreeId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId
      + '/files/' + fileTreeId + '/preview',
    method: 'get'
  })
}

export function getVersionFileBlob(datasetId, versionId, fileTreeId) {
  return request({
    url: '/mining/dataset/' + datasetId + '/versions/' + versionId
      + '/files/' + fileTreeId + '/content',
    method: 'get',
    responseType: 'blob'
  })
}

// 获取版本 ZIP 包下载链接
export function getVersionDownloadUrl(datasetId, versionId) {
  return process.env.VUE_APP_BASE_API + '/mining/dataset/' + datasetId
    + '/versions/' + versionId + '/download'
}

// 获取文件树中单个文件的下载链接
export function getVersionFileDownloadUrl(datasetId, versionId, fileTreeId) {
  return process.env.VUE_APP_BASE_API + '/mining/dataset/' + datasetId
    + '/versions/' + versionId + '/files/' + fileTreeId + '/download'
}
