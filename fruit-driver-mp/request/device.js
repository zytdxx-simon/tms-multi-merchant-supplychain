import BASE_URL from '../config/index'
import request from './request'


// 设备信息列表
export function getDeviceList(data) {
  return request({
    url: BASE_URL + '/driver/deviceList',
    method: 'POST',
    needToken: true,
    data
  })
}

// 设备添加
export function getDeviceAdd(data) {
  return request({
    url: BASE_URL + '/driver/addDevice',
    method: 'POST',
    needToken: true,
    data
  })
}
// 设备解绑
export function getDeviceDelete(data) {
  return request({
    url: BASE_URL + '/driver/deleteDevice',
    method: 'POST',
    needToken: true,
    data
  })
}