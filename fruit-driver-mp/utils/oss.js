import {
    isEmpty,
    deepClone,
    createUniqueString
} from "../utils/index.js";

import {getOssKey} from '../request/ossApi.js'
import md5 from '../utils/MD5.js'
const intelDate = t => {
    if (new Date().valueOf() / t * 1 > 10) {
        return new Date(t * 1000);
    } else {
        return new Date(t * 1);
    }
}

class OssUploadModel {
    constructor() {
        this.initOssSign()
    }

    /** oss签名对象*/
    ossSign = {
        //#region 服务器给的oss配置
        // access_key_id: "",
        // dir: "",
        // expire: "",
        // host: "",
        // policy: "",
        // signature: ""
        //#endregion
    }

    /** 初始化oss设置*/
    async initOssSign() {
      const timestamp = +new Date()
      const data = {
        timestamp,
        sign: md5.hex_md5('key' + timestamp + 'key')
      }
      const ossSignRes = await getOssKey(data);
      wx.setStorageSync("OSS_SIGN", JSON.stringify(ossSignRes.payload));
      this.ossSign = JSON.parse(wx.getStorageSync("OSS_SIGN")) || ossSign;
        // let ossSign = (!isEmpty(this.ossSign) && this.ossSign) || JSON.parse(localStorage.getItem("OSS_SIGN"));
        // if (isEmpty(ossSign) || new Date(ossSign.expire).valueOf() - new Date().valueOf() < 1000*60*30) {
        //   //  获取上传oss的验证数据
        //   const ossSignRes = await getOssKey();
        //   localStorage.setItem("OSS_SIGN", JSON.stringify(ossSignRes))
        // }
        // // const ossSignRes = await getOssKey();
        // // localStorage.setItem("OSS_SIGN", JSON.stringify(ossSignRes))
        // this.ossSign = ossSign || JSON.parse(localStorage.getItem("OSS_SIGN"));
    }

    /** 上传图片*/
    uploadImage(file) {
      if (!this.ossSign) {
        this.initOssSign()
      }
        return new Promise(async (resolve, reject) => {
            let fileName = createUniqueString();
            let fmtSignConfig = this._fmtOssSignConfig(deepClone(this.ossSign));
            let isPass = this.checkImage(file)
            if (isPass) {
                let fmtFileName = `${fileName}.png`;
                // let formDataObj = new FormData();
                // formDataObj.append('key', fmtSignConfig.key + fmtFileName)
                // formDataObj.append('name', file.file.name)
                // formDataObj.append('policy', fmtSignConfig.policy)
                // formDataObj.append('OSSAccessKeyId', fmtSignConfig.OSSAccessKeyId)
                // formDataObj.append('success_action_status', fmtSignConfig.successActionStatus)
                // formDataObj.append('signature', fmtSignConfig.signature)
                // formDataObj.append('Filename', fmtSignConfig.key + file.file.name)
                // formDataObj.append('file', file.file, file.name);
                wx.uploadFile({
                    url: fmtSignConfig.host, // 填写存储空间的访问域名，例如https://test.oss-cn-zhangjiakou.aliyuncs.com
                    filePath: file.url ,//待上传的本地资源路径（wx.chooseMedia获取到的临时路径）
                    name: 'file', // 必须填file。
                    formData: {
                        key: fmtSignConfig.key + fmtFileName,//存放图片命名格式 ,自定义不重复就行
                        policy: fmtSignConfig.policy,//包含失效时间和文件上传大小限制等信息
                        OSSAccessKeyId: fmtSignConfig.OSSAccessKeyId, //AccessKey ID用于标识用户（后台接口提供）
                        signature: fmtSignConfig.signature,//accessKeySecret加密秘钥(后台接口提供)
                        // 'x-oss-security-token': securityToken // 使用STS签名时必传(后台接口提供)
                    },
                    success: (res) => {
                        if (res.statusCode === 204) {
                            let resFileName = `${fmtSignConfig.host}/${fmtSignConfig.key}${fmtFileName}`;
                            resolve(resFileName)
                        }
                    },
                    fail: err => {
                        console.log(err);
                    }
                    });
            } else {
                // TODO: 图片上传前校验不通过操作
                resolve(undefined)
            }
        })
    }

    /** 上传文件*/
    uploadFile(file) {
        return new Promise(async (resolve, reject) => {
            let fmtSignConfig = this._fmtOssSignConfig(deepClone(this.ossSign));
            let fmtFileName = file.name
            let formDataObj = new FormData();
            formDataObj.append('key', fmtSignConfig.key + fmtFileName)
            formDataObj.append('name', file.name)
            formDataObj.append('policy', fmtSignConfig.policy)
            formDataObj.append('OSSAccessKeyId', fmtSignConfig.OSSAccessKeyId)
            formDataObj.append('success_action_status', fmtSignConfig.successActionStatus)
            formDataObj.append('signature', fmtSignConfig.signature)
            formDataObj.append('Filename', fmtSignConfig.key + file.name)
            formDataObj.append('file', file.raw, file.name);
            await axios({
                url: fmtSignConfig.host,
                method: 'POST',
                data: formDataObj,
                headers: { 'Content-Type': 'multipart/form-data' }
            }).then(res => {
                if (res.status === 200) {
                    let resFileName = `${fmtSignConfig.host}/${fmtSignConfig.key}${fmtFileName}`;
                    resolve(resFileName)
                }
            }).catch(err => {
                resolve(undefined)
            })
        })
    }

    /** 上传表格*/
    uploadXlsx(file) {
        return new Promise(async (resolve, reject) => {
            // 替换名称
            const isFileType = file.name.endsWith('csv')
            if (!isFileType) {
                return this.$message.error('请上传格式为"cvs"格式文件 ')
            }

            // if (file.name.endsWith('xlsx')) {
            //     file.name = file.name.replace('.xlsx', '.csv');
            // } else if (file.name.endsWith('xls')) {
            //     file.name = file.name.replace('.xls', '.csv');
            // }

            let fmtSignConfig = this._fmtOssSignConfig(deepClone(this.ossSign))
            let fmtFileName = file.name
            let formDataObj = new FormData()
            formDataObj.append('key', fmtSignConfig.key + fmtFileName)
            formDataObj.append('name', file.name)
            formDataObj.append('policy', fmtSignConfig.policy)
            formDataObj.append('OSSAccessKeyId', fmtSignConfig.OSSAccessKeyId)
            formDataObj.append('success_action_status',
                fmtSignConfig.successActionStatus)
            formDataObj.append('signature', fmtSignConfig.signature)
            formDataObj.append('Filename', fmtSignConfig.key + file.name)
            formDataObj.append('file', file.raw, file.name)
            await axios({
                url: fmtSignConfig.host,
                method: 'POST',
                data: formDataObj,
                headers: {
                    'Content-Type': 'multipart/form-data',
                },
            }).then(res => {
                // 上传成功，resolve 访问地址
                if (res.status === 200) {
                    let resFileName = `${fmtSignConfig.host}/${fmtSignConfig.key}${fmtFileName}`
                    resolve(resFileName)
                }
            }).catch(err => {
                //  TODO：图片上传失败操作
                resolve(undefined)
            })
        })
    }

    putFile(filename, base64) {
        console.log({ base64 });
        return new Promise(async (resolve, reject) => {
            let arr = base64.split(','),
                mime = arr[0].match(/:(.*?);/)[1],
                bstr = atob(arr[1]),
                n = bstr.length,
                u8arr = new Uint8Array(n);
            while (n--) u8arr[n] = bstr.charCodeAt(n);
            let raw = new File([u8arr], filename, { type: mime });
            let fmtSignConfig = this._fmtOssSignConfig(deepClone(this.ossSign));
            let fmtFileName = filename
            let formDataObj = new FormData();
            formDataObj.append('key', fmtSignConfig.key + fmtFileName)
            formDataObj.append('name', filename)
            formDataObj.append('policy', fmtSignConfig.policy)
            formDataObj.append('OSSAccessKeyId', fmtSignConfig.OSSAccessKeyId)
            formDataObj.append('success_action_status', fmtSignConfig.successActionStatus)
            formDataObj.append('signature', fmtSignConfig.signature)
            formDataObj.append('Filename', fmtSignConfig.key + filename)
            formDataObj.append('file', raw, filename);
            await axios({ url: fmtSignConfig.host, method: 'POST', data: formDataObj, headers: { 'Content-Type': 'multipart/form-data' } }).then(res => {
                if (res.status === 200) {
                    let resFileName = `${fmtSignConfig.host}/${fmtSignConfig.key}${fmtFileName}`;
                    resolve(resFileName)
                }
            }).catch(err => {
                resolve(undefined)
            })
        })
    }

    /** 格式oss配置*/
    _fmtOssSignConfig(signConfig) {
        return {
            host: signConfig.host,
            key: signConfig.expire.split(' ')[0].replace(/\-/g, '/'),
            policy: signConfig.policy,
            OSSAccessKeyId: signConfig.ossAccessKeyId,
            signature: signConfig.signature,
            successActionStatus: '200',
        }
    }

    /** 图片上传前验证: 1.验证图片格式 2.验证图片大小*/
    checkImage(file) {
        //  验证格式
        // let fileChecked = file.raw.type.match('image.*');
        //  TODO:验证图片大小
        return true
    }

}

export default OssUploadModel