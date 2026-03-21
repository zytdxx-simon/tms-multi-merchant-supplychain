import request from '@/utils/request'

export function get(params) {
  return request({
    url: 'api/goodsInfo',
    method: 'get',
    params
  })
}

export function add(data) {
  return request({
    url: 'api/goodsInfo',
    method: 'post',
    data
  })
}

export function del(ids) {
  return request({
    url: 'api/goodsInfo/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/goodsInfo',
    method: 'put',
    data
  })
}

export function detail(params) {
  return request({
    url: 'api/goodsInfo/detail',
    method: 'get',
    params
  })
}

export default { add, edit, del, detail, get }
