import request from '@/utils/request'
import qs from 'qs'

export function add(data) {
  return request({
    url: 'api/orderInfo',
    method: 'post',
    data
  })
}

export function del(ids) {
  return request({
    url: 'api/orderInfo/',
    method: 'delete',
    data: ids
  })
}

export function edit(data) {
  return request({
    url: 'api/orderInfo',
    method: 'put',
    data
  })
}

// 订单备注
export function putOrderRemark(data) {
  return request({
    url: 'api/orderInfo',
    method: 'put',
    data
  })
}
// 订单详情
export function getOrderDetail(params) {
  return request({
    url: '/api/orderInfo/detail',
    method: 'get',
    params
  })
}

// 售后退款
export function activeRefund(data) {
  return request({
    url: '/api/orderInfo/accordRefund',
    method: 'put',
    data
  })
}

// 采购单导出
export function exportPurchaseOrder(params) {
  return request({
    url: '/api/tallySheet/purchaseOrderDownload' + '?' + qs.stringify(params, { indices: false }),
    method: 'get',
    responseType: 'blob'
  })
}

// 结算单导出
export function exportJiSuanPurchaseOrder(params) {
  return request({
    url: '/api/tallySheet/jiSuanPurchaseOrder' + '?' + qs.stringify(params, { indices: false }),
    method: 'get',
    responseType: 'blob'
  })
}

// 装车单导出
export function exportZhuangcheOrder(params) {
  return request({
    url: '/api/tallySheet/exportZhuangcheOrder' + '?' + qs.stringify(params, { indices: false }),
    method: 'get',
    responseType: 'blob'
  })
}

// 供应商清单导出
export function exportSupplierSheet(params) {
  return request({
    url: '/api/tallySheet/exportSupplierSheet' + '?' + qs.stringify(params, { indices: false }),
    method: 'get',
    responseType: 'blob'
  })
}

// 门店采购清单导出
export function exportShopSheet(params) {
  return request({
    url: '/api/tallySheet/exportShopSheet' + '?' + qs.stringify(params, { indices: false }),
    method: 'get',
    responseType: 'blob'
  })
}

// 查询订单详情通过code
export function getDetailByCode(params) {
  return request({
    url: '/api/orderInfo/detailByCode',
    method: 'get',
    params
  })
}
export default { add, edit, del, putOrderRemark, getOrderDetail, activeRefund, exportPurchaseOrder,exportJiSuanPurchaseOrder,exportZhuangcheOrder,exportSupplierSheet,exportShopSheet,getDetailByCode }
