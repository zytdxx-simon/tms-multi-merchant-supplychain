import request from '@/utils/request'

export function add(data) {
  return request({
    url: 'api/orderAfterSale',
    method: 'post',
    data
  })
}

export function del(ids) {
  return request({
    url: 'api/orderAfterSale/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/orderAfterSale',
    method: 'put',
    data
  })
}

// 售后详情详情
export function getorderAfterSale(params) {
  return request({
    url: '/api/orderAfterSale/detail',
    method: 'get',
    params
  })
}
export default { add, edit, del, getorderAfterSale }
