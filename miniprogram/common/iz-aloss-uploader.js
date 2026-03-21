let env = null;
import dayjs from 'dayjs'
import * as $apis from '@/apis/index.js'
import md5 from './MD5.js'
_getOssUploadSign().then(res => {
	env = res
})
async function _getOssUploadSign() {
	let config = null
	uni.removeStorageSync('oss')
	const oss = uni.getStorageSync('oss') || ''
	console.log('ossossossoss', oss);
	console.log(+new Date(),'+new Date()')
	if (oss) {
		console.log('ossossossoss------1');
		let expire = new Date(oss.expire.replace(/-/g,
			"/")).getTime()
		if (expire > +new Date()) {
			config = oss

		} else {
			const timestamp = +new Date()
			const p = {
				timestamp,
				sign: md5.hex_md5('key' + timestamp + 'key')
			}
			const data = await $apis.uploadSign(p)
			console.log('ossossossoss------1k', data);
			let config_oss = {
				uploadImageUrl: data.host, //上传域名
				OSSAccessKeyId: data.ossAccessKeyId, //KeyId
				policy: data.policy,
				signature: data.signature,
				expire: data.expire,
				timeout: 60 * 60 * 60,
				maxSize: 5 * 1024 * 1024 //上传文件的大小限制 mb
			};
			if (data.expire) {
				uni.setStorage({
					key: 'oss',
					data: config_oss,
				});
			}
			config = config_oss
		}
	} else {
		console.log('ossossossoss------2');
		const timestamp = +new Date()
		const p = {
			timestamp,
			sign: md5.hex_md5('key' + timestamp + 'key')
		}
		const data = await $apis.uploadSign(p)
		console.log('ossossossoss------2', data);
		let config_oss = {
			uploadImageUrl: data.host, //上传域名
			OSSAccessKeyId: data.ossAccessKeyId, //KeyId
			policy: data.policy,
			signature: data.signature,
			expire: data.expire,
			timeout: 60 * 60 * 60,
			maxSize: 5 * 1024 * 1024 //上传文件的大小限制 mb
		};
		if (data.expire) {
			uni.setStorage({
				key: 'oss',
				data: config_oss,
			});
		}
		config = config_oss
	}
	return config
}


/*
 *上传文件到阿里云oss
 *@param - filePath :文件的本地资源路径
  @param - path :上传oss哪个路径下
  postfix : 文件后缀
 *@param - successc:成功回调
 *@param - failc:失败回调
 */
const uploadFile = function(filePath, fix, successc, failc) {
	console.log('env', env);
	// let path = moment().format("YYYY-MM-DD")
	let path = dayjs().format("YYYY-MM-DD") + '/'
	fix = fix.replace('.', '')
	if (!filePath || filePath.length < 9) {
		wx.showModal({
			title: '文件错误',
			content: '请重试',
			showCancel: false,
		})
		return;
	}
	if (!fix) {
		fix = ''
	}
	//存放文件命名格式：自定义时间戳给文件名字(可以自己改)
	const aliyunFileKey = 'fruit/store/' + path + new Date().getTime() + parseInt(Math.random() * (9999 - 1000 +
			1) + 1000,
		10) + '.' + fix.replace('.', '');

	const aliyunServerURL = env.uploadImageUrl; //OSS地址，https
	const accessid = env.OSSAccessKeyId;
	let policyBase64 = env.policy;
	let signature = env.signature;
	let formData = {
		'key': aliyunFileKey,
		'policy': policyBase64,
		'OSSAccessKeyId': accessid,
		'signature': signature,
		'success_action_status': '200',
		aliyunServerURL
	}
	console.log('formData', formData, filePath);

	return uni.uploadFile({
		url: aliyunServerURL, //开发者服务器 url
		filePath: filePath, //要上传文件资源的路径
		name: 'file', //必须填file
		formData: {
			'key': aliyunFileKey,
			'policy': policyBase64,
			'OSSAccessKeyId': accessid,
			'signature': signature,
			'success_action_status': '200',
		},
		success: function(res) {
			if (res.statusCode != 200) {
				failc(new Error('上传错误:' + JSON.stringify(res)))
				return;
			}
			// successc(aliyunServerURL + '/' + aliyunFileKey);
			successc(getApp().globalData.alyUploadUrl + '/' + aliyunFileKey);
		},
		fail: function(err) {
			err.filePath = filePath
			err.wxaddinfo = aliyunServerURL;
			failc(err);
		},
	})
}


module.exports = uploadFile;
