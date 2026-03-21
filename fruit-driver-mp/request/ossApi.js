import BASE_URL from '../config/index'
import request from './request'


// 获得oss上传密钥
export function getOssKey(data) {
  return request({
    url: BASE_URL + '/oss/uploadSign',
    method: 'POST',
    needToken: true,
    data
  })
}

