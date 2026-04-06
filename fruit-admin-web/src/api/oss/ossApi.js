import request from '@/utils/request'
import md5 from 'js-md5'
import dayjs from 'dayjs'
import axios from "axios";

const imgBaseUrl = /* process.env.VUE_APP_BASE_IMAGE_PREFIX */'https://xianqinrong.oss-cn-beijing.aliyuncs.com'
const ossRootPath = 'fruit-admin'
const separator = '/'

export function uploadSign(data) {
  return request({
    url: 'api/oss/uploadSign',
    method: 'get',
    data
  })
}

export function deleteObj(fullname) {
  return request({
    url: 'api/oss/deleteObject?fullname='+fullname,
    method: 'get',
  })
}

export function uploadOSS(formData, url, onUploadProgress) {
  const config = {
    headers: { 'Content-Type': 'multipart/form-data;boundary=' + new Date().getTime() },
    onUploadProgress
  }
  return request.post(
    url,
    formData,
    config
  )
}

/**
 * 上传图片到本地服务器（fruit-admin-web/public/imgs 目录）
 * @param {File} file - 原始文件对象
 * @returns {Promise<string>} 图片可访问 URL
 */
export function uploadImageToLocal(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: 'api/upload/image',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  }).then(res => res.url)
}

/**
 *
 * @param vue
 * @param file
 * @param progress
 * @param uploadSuccess
 * @param uploadFail
 * @param custPath 如goodsInfo
 */
export function upload(vue, { res, file }, progress, custPath) {
  return new Promise((resolve, reject) => {
    uploadSign()
      .then(res => {
        return res
      }).catch(error => {
        vue.$message.fail('获取上传')
        console.log('uploadSign', error)
      })
      .then(res => {
        // key就代表文件层级和阿里云上的文件名
        const date = new Date()
        let pathCustTemp = ''
        if (custPath !== undefined) {
          if (custPath.charAt(custPath.length - 1) !== separator) {
            pathCustTemp = custPath + '/'
          }
        }
        const path = `${ossRootPath}${separator}${pathCustTemp}${dayjs(date).format('YYYYMMDD')}${separator}`
        const imgType = file.type.split('/')[1]
        const filename = file.name + file.size // md5对图片名称进行加密
        const keyValue = path + md5(date + filename) + '.' + imgType
        // 组装formdata
        const formdata = new FormData()
        formdata.append('name', file.name)
        formdata.append('key', keyValue)
        formdata.append('policy', res.policy)
        formdata.append('OSSAccessKeyId', res.ossAccessKeyId)
        formdata.append('success_action_status', 200)
        formdata.append('signature', res.signature)
        formdata.append('file', file)

        return uploadOSS(formdata, res.host, progress)
          .then(res => {
            console.log('uploadSuccess', res)
            vue.$message.success('上传成功')
            res = imgBaseUrl + separator + keyValue
            resolve(res)
          }).catch(error => {
            console.log('uploadOSS', error)
            vue.$message.fail('上传失败')
            reject('上传失败')
          })
      })
  })
}
export async function deleteObject (fullname) {
  try {
    // 填写Object完整路径。Object完整路径中不能包含Bucket名称。
    await deleteObj(fullname).then(res => {
      // 删除成功，resolve 访问地址
      if (res.status === 200) {
        console.log("success")
      }
    }).catch(err => {
      console.log("error")
    })
  } catch (error) {
    console.log(error);
  }
}

export default { uploadSign, uploadOSS, upload, deleteObject}
