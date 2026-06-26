import request from '@/utils/request'

export function listDatasetScenes() {
  return request({ url: '/mining/dataset/scene/list', method: 'get' })
}

export function addDatasetScene(data) {
  return request({ url: '/mining/dataset/scene', method: 'post', data })
}

export function deleteDatasetScene(sceneId) {
  return request({ url: '/mining/dataset/scene/' + sceneId, method: 'delete' })
}
