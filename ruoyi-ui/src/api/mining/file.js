import request from '@/utils/request'

// 上传矿业业务文件
export function uploadMiningFile(data) {
  return request({
    url: '/mining/file/upload',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 查询文件详情
export function getMiningFile(fileId) {
  return request({
    url: '/mining/file/' + fileId,
    method: 'get'
  })
}

// 获取文件下载地址
export function getMiningFileUrl(fileId) {
  return request({
    url: '/mining/file/' + fileId + '/url',
    method: 'get'
  })
}

// 下载文件 Blob
export function downloadMiningFile(fileId) {
  return request({
    url: '/mining/file/' + fileId + '/download',
    method: 'get',
    responseType: 'blob'
  })
}

// 删除文件
export function deleteMiningFile(fileId) {
  return request({
    url: '/mining/file/' + fileId + '/delete',
    method: 'post'
  })
}
