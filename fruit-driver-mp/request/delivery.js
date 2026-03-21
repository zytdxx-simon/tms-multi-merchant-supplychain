import BASE_URL from '../config/index'
import request from './request'

// 获取送货单列表
export function getDeliveryList(data) {
  return request({
    url: BASE_URL + '/deliverNote/list',
    method: 'POST',
    needToken: true,
    data
  })
}

// 批量配送
export function getBatchDelivery(data) {
  return request({
    url: BASE_URL + '/deliverNote/batchDelivery',
    method: 'POST',
    needToken: true,
    data
  })
}

// 送货单详情
export function getDeliveryDetail(data) {
  return request({
    url: BASE_URL + '/deliverNote/detail',
    method: 'POST',
    needToken: true,
    data
  })
}

// 采集送货单(订单)
export function getCollectDelivery(data) {
  return request({
    url: BASE_URL + '/deliverNote/collect',
    method: 'POST',
    needToken: true,
    data
  })
}

// 收货单单个商品详情
export function getSingleGoodsDetail(data) {
  return request({
    url: BASE_URL + '/deliverNote/singleGoodsDetail',
    method: 'POST',
    needToken: true,
    data
  })
}

// 商品校核
export function getGoodsCheck(data) {
  return request({
    url: BASE_URL + '/deliverNote/goodsCheck',
    method: 'POST',
    needToken: true,
    data
  })
}

// 商品扫码校核
export function getGoodsScanCheck(data) {
  return request({
    url: BASE_URL + '/deliverNote/goodsScanCheck',
    method: 'POST',
    needToken: true,
    data
  })
}
  

// 校核提交
export function getGoodsCheckSubmit(data) {
  return request({
    url: BASE_URL + '/deliverNote/submit',
    method: 'POST',
    needToken: true,
    data
  })
}

// 出示付款码
export function getShowPaymentCode(data) {
  return request({
    url: BASE_URL + '/deliverNote/showPaymentCode',
    method: 'POST',
    needToken: true,
    data
  })
}

// 收款核对备注修改
export function changeCheckRemark(data) {
  return request({
    url: BASE_URL + '/deliverNote/remark',
    method: 'POST',
    needToken: true,
    data
  })
}

// 收款核对备注修改
export function cfmd(data) {
  return request({
    url: BASE_URL + '/wechat/goodsNotify',
    method: 'POST',
    needToken: true,
    data
  })
}