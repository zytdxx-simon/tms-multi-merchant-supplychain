import request from '@/utils/request'

export function add(data) {
  return request({
    url: 'api/driverInfo',
    method: 'post',
    data
  })
}

// 获取司机列表
export function getDriverList(params) {
  return request({
    url: 'api/driverInfo',
    method: 'get',
    params
  })
}

export function del(ids) {
  return request({
    url: 'api/driverInfo/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/driverInfo',
    method: 'put',
    data
  })
}

// 查询司机详情
export function getDriverInfoDetail(params) {
  return request({
    url: 'api/driverInfo/detail',
    method: 'get',
    params
  })
}

export default {
  add,
  edit,
  del,
  getDriverInfoDetail,
  getDriverList
}
