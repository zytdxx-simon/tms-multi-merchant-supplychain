import request from '@/utils/request'

export function add(data) {
  return request({
    url: 'api/merchantInfo',
    method: 'post',
    data
  })
}

export function del(ids) {
  return request({
    url: 'api/merchantInfo/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/merchantInfo',
    method: 'put',
    data
  })
}

export function detail(params) {
  return request({
    url: 'api/merchantInfo/detail',
    method: 'get',
    params
  })
}

export default { add, edit, del, detail }
