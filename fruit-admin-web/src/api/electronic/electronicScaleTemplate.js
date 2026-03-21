import request from '@/utils/request'

export function add(data) {
  return request({
    url: 'api/electronicScaleTemplate',
    method: 'post',
    data
  })
}

export function del(ids) {
  return request({
    url: 'api/electronicScaleTemplate/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/electronicScaleTemplate',
    method: 'put',
    data
  })
}


// 查询电子秤模板详情
export function getElectronicScaleTemplateDetail(params) {
  return request({
    url: '/api/electronicScaleTemplate/detail',
    method: 'get',
    params
  })
}
export default {
  add,
  edit,
  del,
  getElectronicScaleTemplateDetail
}
