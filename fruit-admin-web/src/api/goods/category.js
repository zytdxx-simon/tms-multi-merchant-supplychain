import request from '@/utils/request'

export function add(data) {
  return request({
    url: 'api/category',
    method: 'post',
    data
  })
}

export function del(ids) {
  return request({
    url: 'api/category/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/category',
    method: 'put',
    data
  })
}

export function indexList() {
  return request({
    url: '/api/category/indexList',
    method: 'get'
  })
}

export function normalList() {
  return request({
    url: '/api/category/normalList',
    method: 'get'
  })
}

export default { add, edit, del, indexList, normalList }
