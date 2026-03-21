import BASE_URL from '../config/index'
import request from './request'

// 用户登陆
export function getUerLogin(data) {
  return request({
    url: BASE_URL + '/user/login',
    method: 'POST',
    data,
  })
}

// 微信登陆获取openid
export function getWechatOpenId(data) {
  return request({
    url: BASE_URL + '/wechat/login',
    method: 'POST',
    data
  })
}

// 获取短信验证码
export function getSmsCode(data) {
  return request({
    url: BASE_URL + '/sms/send',
    method: 'POST',
    data
  })
}