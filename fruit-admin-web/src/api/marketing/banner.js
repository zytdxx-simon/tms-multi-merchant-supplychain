import request from '@/utils/request'

export function add(data) {
  return request({
    url: 'api/banner',
    method: 'post',
    data
  })
}

export function del(ids) {
  return request({
    url: 'api/banner/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/banner',
    method: 'put',
    data
  })
}

//查询banner详情
export function getBannerDetail(params) {
  return request({
    url: '/api/banner/detail',
    method: 'get',
    params
  })
}

export default {
  add,
  edit,
  del,
  getBannerDetail
}
