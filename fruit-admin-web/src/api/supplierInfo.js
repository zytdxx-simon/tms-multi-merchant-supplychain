import request from '@/utils/request'

export function add(data) {
  return request({
    url: 'api/supplierInfo',
    method: 'post',
    data
  })
}

export function del(ids) {
  return request({
    url: 'api/supplierInfo/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/supplierInfo',
    method: 'put',
    data
  })
}

export function allList() {
  return request({
    url: '/api/supplierInfo?page=0&size=1000',
    method: 'get'
  })
}

export default { add, edit, del,allList }
