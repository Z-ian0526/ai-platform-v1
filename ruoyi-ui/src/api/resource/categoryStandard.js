import request from '@/utils/request'

export function listCategoryStandard(query) {
  return request({
    url: '/resource/category-standard/list',
    method: 'get',
    params: query
  })
}

export function getCategoryStandard(id) {
  return request({
    url: '/resource/category-standard/' + id,
    method: 'get'
  })
}

export function addCategoryStandard(data) {
  return request({
    url: '/resource/category-standard',
    method: 'post',
    data
  })
}

export function updateCategoryStandard(data) {
  return request({
    url: '/resource/category-standard',
    method: 'put',
    data
  })
}

export function delCategoryStandard(id, categoryType) {
  return request({
    url: '/resource/category-standard/' + id,
    method: 'delete',
    params: { categoryType }
  })
}
