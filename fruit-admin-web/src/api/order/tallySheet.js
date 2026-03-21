import request from '@/utils/request'
import qs from 'qs'

export function add(data) {
  return request({
    url: 'api/tallySheet',
    method: 'post',
    data
  })
}

// 理货单列表
export function getTallySheetList(params) {
  return request({
    url: 'api/tallySheet',
    method: 'get',
    params
  })
}

export function del(ids) {
  return request({
    url: 'api/tallySheet/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/tallySheet',
    method: 'put',
    data
  })
}

// 退运费
export function refundFreight(tallySheetId) {
  return request({
    url: 'api/tallySheet/refundFreight',
    method: 'put',
    data: tallySheetId
  })
}

// 理货单详情（理货单id）
export function getTallySheetDetail(tallySheetId) {
  return request({
    url: '/api/tallySheet/detail',
    method: 'get',
    params: {
      tallySheetId
    }
  })
}
// 理货单详情(理货单编码)
export function getTallySheetDetailByCode(tallySheetCode) {
  return request({
    url: '/api/tallySheet/detailByCode',
    method: 'get',
    params: {
      tallySheetCode
    }
  })
}

// 完结订单/设置已发货/配送信息/备注
export function editTallySheet(data) {
  return request({
    url: '/api/tallySheet',
    method: 'put',
    data
  })
}

// 批量发货
export function batchDelivery(ids) {
  return request({
    url: '/api/tallySheet/batchDelivery',
    method: 'put',
    data: ids
  })
}

// 导出
export function tallySheetPackageExport(params) {
  return request({
    url: '/api/tallySheet/tallySheetPackageDownload' + '?' + qs.stringify(params, { indices: false }),
    method: 'get',
    responseType: 'blob'
  })
}

// 单个理货单导出数据
export function singleTallySheetExport(params) {
  return request({
    url: '/api/tallySheet/singleDownload',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 审查理货单[新增理货单商品]
export function addTallySheetGoods(data) {
  return request({
    url: '/api/tallySheet/goodsAdd',
    method: 'post',
    data
  })
}

// 审查理货单[修改理货单商品]
export function editTallySheetGoods(data) {
  return request({
    url: '/api/tallySheet/goodsEdit',
    method: 'put',
    data
  })
}

// 审查理货单[新增理货单商品]商品搜索
export function getGoodsSearch(params) {
  return request({
    url: '/api/tallySheet/goodsSearch',
    method: 'get',
    params
  })
}

// 提交审查完的理货单
export function reviewSubmit(data) {
  return request({
    url: '/api/tallySheet/reviewSubmit',
    method: 'put',
    data
  })
}

// 校核理货单[修改理货单商品]
export function goodsCheck(data) {
  return request({
    url: '/api/tallySheet/goodsCheck',
    method: 'put',
    data
  })
}

// 提交核验完的理货单
export function submitTallySheet(data) {
  return request({
    url: '/api/tallySheet/submit',
    method: 'put',
    data
  })
}

// 秒杀商品详情[理货单查询] activity
export function getActivityGoodsInfo(params) {
  return request({
    url: '/api/activityGoodsInfo/detailWithGoodsInfo',
    method: 'get',
    params
  })
}

// 区域商品详情[理货单查询] area
export function getAreaGoodsInfo(params) {
  return request({
    url: '/api/areaGoodsInfo/detailWithGoodsInfo',
    method: 'get',
    params
  })
}

// 查询理货单操作日志
export function getOperationRecord(params) {
  return request({
    url: '/api/tallySheetOperationLog'+ '?' + qs.stringify(params, { indices: false }),
    method: 'get',
  })
}

// 关闭理货单
export function getCloseAll(data) {
  return request({
    url: '/api/tallySheet/close',
    method: 'put',
    data
  })
}

// 返单[把理货单从待送达变成待校核]
export function getReturnOrder(data) {
  return request({
    url: '/api/tallySheet/reorder',
    method: 'put',
    data
  })
}

// 按件商品打印不干胶
export function getPrint(data) {
  return request({
    url: '/api/tallySheet/printLabel',
    method: 'put',
    data
  })
}
export default {
  refundFreight,
  getTallySheetDetail,
  getTallySheetDetailByCode,
  editTallySheet,
  batchDelivery,
  tallySheetPackageExport,
  getTallySheetList,
  singleTallySheetExport,
  addTallySheetGoods,
  editTallySheetGoods,
  submitTallySheet,
  getGoodsSearch,
  getActivityGoodsInfo,
  getAreaGoodsInfo,
  getOperationRecord,
  getCloseAll,
  getReturnOrder,
  reviewSubmit,
  goodsCheck,
  getPrint
}
