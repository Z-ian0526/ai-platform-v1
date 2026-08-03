import request from '@/utils/request'

// 涓婁紶鐭夸笟涓氬姟鏂囦欢
export function uploadMiningFile(data) {
  return request({
    url: '/mining/file/upload',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 600000
  })
}

// 鏌ヨ鏂囦欢璇︽儏
export function getMiningFile(fileId) {
  return request({
    url: '/mining/file/' + fileId,
    method: 'get'
  })
}

// 鑾峰彇鏂囦欢涓嬭浇鍦板潃
export function getMiningFileUrl(fileId) {
  return request({
    url: '/mining/file/' + fileId + '/url',
    method: 'get'
  })
}

// 涓嬭浇鏂囦欢 Blob
export function downloadMiningFile(fileId) {
  return request({
    url: '/mining/file/' + fileId + '/download',
    method: 'get',
    responseType: 'blob'
  })
}

// 鍒犻櫎鏂囦欢
export function deleteMiningFile(fileId) {
  return request({
    url: '/mining/file/' + fileId + '/delete',
    method: 'post'
  })
}
