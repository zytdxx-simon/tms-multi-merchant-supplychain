import request from "@/request";
import store from '@/common/store';
import config from '@/config/index.config.js';
import {
	isH5,
	Platform
} from '@/config/platform'
import * as $apis from '@/apis/index.js'
//可以new多个request来支持多个域名请求
let $http = new request({
	//接口请求地址
	baseUrl: config.baseUrl,
	//服务器本地上传文件地址
	fileUrl: config.baseUrl,
	// 服务器上传图片默认url
	defaultUploadUrl: "api/common/v1/upload_image",
	//设置请求头（如果使用报错跨域问题，可能是content-type请求类型和后台那边设置的不一致）
	header: {
		'Content-Type': 'application/json;charset=UTF-8',
		// 'project_token': config.projectToken, //项目token（可删除）
	}
});
// 添加获取七牛云token的方法
$http.getQnToken = function(callback) {
	//该地址需要开发者自行配置（每个后台的接口风格都不一样）
	$http.get("api/common/v1/qn_upload").then(data => {
		/*
		 *接口返回参数：
		 *visitPrefix:访问文件的域名
		 *token:七牛云上传token
		 *folderPath:上传的文件夹
		 *region: 地区 默认为：SCN
		 */
		callback({
			visitPrefix: data.visitPrefix,
			token: data.token,
			folderPath: data.folderPath
		});
	});
}
//请求开始拦截器
$http.requestStart = function(options) {
	// console.log("请求开始", options);
	if (options.load) {
		//打开加载动画
		// store.commit("setLoadingShow", true);
		wx.showLoading({
			title: 'Loading...',
			icon: 'none'
		})
	}
	// 图片上传大小限制
	if (options.method == "FILE" && options.maxSize) {
		// 文件最大字节: options.maxSize 可以在调用方法的时候加入参数
		let maxSize = options.maxSize;
		for (let item of options.files) {
			if (item.size > maxSize) {
				setTimeout(() => {
					uni.showToast({
						title: "图片过大，请重新上传",
						icon: "none"
					});
				}, 500);
				return false;
			}
		}
	}
	const mini = wx.getAccountInfoSync();
	const version = mini.miniProgram.version || '1.0.0';
	//	判断当前运行环境
	options.data.useragent = isH5 ? `wechat_public_account/${version}` : `wechat_mini_program/${version}`
	if (options.url) {
		//请求前加入token
		let url = options.url.substring(options.url.lastIndexOf('/') + 1);
		if (url != 'login') {
			let token = uni.getStorageSync('token');
			if (!token && !options.ignoreToken) {
				console.log('need token ---reLogin', options);
				store.dispatch('reLogin', '');
			} else {
				options.header['x-auth-token'] = uni.getStorageSync('token');
			}
		}
	}
	return options;
}
//请求结束
$http.requestEnd = function(options) {
	//判断当前接口是否需要加载动画
	if (options.load) {
		// 关闭加载动画
		// wx.hideLoading();
		// store.commit("setLoadingShow", false);
	}
}
//所有接口数据处理（此方法需要开发者根据各自的接口返回类型修改，以下只是模板）
$http.dataFactory = async function(res) {
	console.log("接口请求数据", {
		url: res.url,
		resolve: res.response,
		header: res.header,
		data: res.data,
		method: res.method,
	});
	let httpData = res.response.data;
	if (typeof(httpData) == "string") {
		httpData = JSON.parse(httpData);
	}
	// 全局缓存授权code
	if (res.url.indexOf('/user/login') !== -1) {
		uni.setStorageSync('code', res.data.code)
	}
	if (res.response.statusCode == 200) {
		/*********以下只是模板(及共参考)， 需要开发者根据各自的接口返回类型修改*********/
		// console.log('httpData', httpData);
		//判断数据是否请求成功
		// if (httpData.success || httpData.code == 200) {
		if (httpData.code == 0) {
			wx.hideLoading();
			if (res.url.indexOf('/user/getInfo') !== -1) {
				uni.setStorageSync('userInfo', httpData.payload)
			}
			if (res.url.indexOf('/capital/withdrawal') !== -1) {
				return Promise.resolve(httpData);
			}
			// 返回正确的结果(then接受数据)
			return Promise.resolve(httpData.payload);
		} else if (httpData.code == 409) {
			wx.hideLoading();
			// 频繁点击
			uni.showToast({
				title: httpData.info || httpData.msg,
				icon: "none",
				duration: 3000
			});
		} else if (httpData.code == "203") { // token失效
			console.log('httpData.code----203', httpData.code, !res.header['x-auth-token'], !uni.getStorageSync(
				'token'));
			wx.hideLoading();
			if (!res.header['x-auth-token'] || !uni.getStorageSync('token')) {
				uni.redirectTo({
					url: '/pages/login/login'
				})
				return false
			} else {
				console.log('刷新token在重新请求');
				// 	// 刷新token在重新请求（最多重新请求2次）
				if (res.resend < 2) {
					const mini = wx.getAccountInfoSync();
					const version = mini.miniProgram.version || '1.0.0';
					let tokenResult = {}
					try {
						tokenResult = await $http.request({
							url: `${config.baseUrl}/user/refreshLogin`, // 获取token接口地址
							data: {
								"useragent": `wechat_mini_program/${version}`
							}, // 获取接口参数
							method: "post",
							load: false, //（默认 true 说明：本接口是否提示加载动画）
						});
					} catch (e) {
						uni.redirectTo({
							url: '/pages/login/login'
						})
						return false
					}
					uni.setStorageSync('token', tokenResult.token);
					res.header['x-auth-token'] = tokenResult.token;
					let result = await $http.request({
						url: res.url,
						data: res.data,
						method: res.method,
						header: res.header,
						ignoreToken: res.ignoreToken,
						isPrompt: res.isPrompt, //（默认 true 说明：本接口抛出的错误是否提示）
						load: res.load, //（默认 true 说明：本接口是否提示加载动画）
						isFactory: res
							.isFactory, //（默认 true 说明：本接口是否调用公共的数据处理方法，设置false后isPrompt参数将失去作用）
						resend: res.resend += 1 // 当前重发次数
					});
					return Promise.resolve(result);
				}
			}
			// 返回错误的结果(catch接受数据)
			return Promise.reject({
				// statusCode: 0,
				errMsg: "【request】" + (httpData.info || httpData.msg),
				data: res.data
			});
		} else { //其他错误提示   
			wx.hideLoading();
			if (res.isPrompt) {
				setTimeout(() => {
					uni.showToast({
						title: httpData.info || httpData.msg,
						icon: "none",
						duration: 3000
					});
				}, 200)

			}
			// 返回错误的结果(catch接受数据)
			return Promise.reject({
				statusCode: 0,
				errMsg: "【request】" + (httpData.info || httpData.msg),
				data: res.data
			});
		}
	} else { //其他错误提示   
		wx.hideLoading();
		if (res.isPrompt) {
			setTimeout(() => {
				uni.showToast({
					title: httpData.info || httpData.msg,
					icon: "none",
					duration: 3000
				});
			}, 200)
		}
		// 返回错误的结果(catch接受数据)
		return Promise.reject({
			statusCode: 0,
			errMsg: "【request】" + (httpData.info || httpData.msg),
			data: res.data
		});
	}

	/*********以上只是模板(及共参考)，需要开发者根据各自的接口返回类型修改*********/

};
// 错误回调
$http.requestError = function(e) {
	console.log('eeeeeeeeeee.code', e);
	wx.hideLoading();
	// e.statusCode === 0 是参数效验错误抛出的 
	if (e.statusCode === 0) {
		throw e;
	}
	// else if (e.statusCode == "203") {
	// 	uni.redirectTo({
	// 		url: '/pages/login/index'
	// 	})
	// 	return false
	// } else {
	// 	console.log(e);
	// 	uni.showToast({
	// 		title: e.msg,
	// 		icon: "none"
	// 	});
	// 	uni.navigateTo({
	// 		url: `public/pages/404?msg=${e.msg}`
	// 	});
	// }
}

function getCode() {
	return new Promise((resolve, reject) => {
		uni.login({
			provider: 'weixin',
			scopes: 'auth_base',
			success: (res => {
				resolve(res.code)
			})

		})
	})
}
export default $http;
