<script>
import * as $apis from '@/apis/index.js';
const amapFile = require('./static/libs/amap-wx.130.js'),
	markersData = {
		latitude: '', //纬度
		longitude: '', //经度
		key: 'aa7d40bc4f62409e147c722995f643d8' //申请的高德地图key
	};
export default {
	globalData: {
		homeCategoryId:1,
		navHeight: 0,
		dataInfo: null,
		formData: null, 
		cityCode: '710000',
		city: '',
		alyUploadUrl:'https://xianqinrong.oss-cn-beijing.aliyuncs.com/',
		cityName:'西安'
	},
	onError(err) {
		var fundebug = require('fundebug-wxjs');
		fundebug.notifyError(err);
	},
	onLaunch: async function(opition) { 
		const that = this;
		// var fundebug = require('fundebug-wxjs');
		// fundebug.test()
		console.log('App Launch---', opition);
		const data = await $apis.openCity();
		let cityCodeList = [];
		data &&
			data.forEach(e => {
				cityCodeList = cityCodeList.concat(e.children);
			});
		wx.getLocation({
			type: 'wgs84',
			success: function(res) {
				console.log('wx.getLocation--success', res);
				var myAmapFun = new amapFile.AMapWX({ key: markersData.key });
				console.log('当前位置：' + JSON.stringify(res));
				// res.latitude, res.longitude
				myAmapFun.getRegeo({
					location: '' + res.longitude + ',' + res.latitude + '',
					success: e => {
						console.log('myAmapFun.getRegeo-success', e);
						const city = e[0].regeocodeData.addressComponent.city;
						// console.log(city,'city')
						that.globalData.city = city;//+'市'
						cityCodeList.forEach(resp => {
							if (resp.name == city) { 
								that.globalData.cityCode = resp.code;
								console.log(resp.code,'resp.code')
								that.$isResolve();
								// uni.getSystemInfo({
								// 	success: res => {
								// 		console.log('uni.getSystemInfo-success', res);
								// 		//导航高度
								// 		that.globalData.navHeight = res.statusBarHeight;
								// 	},
								// 	fail: err => {
								// 		console.log('uni.getSystemInfo-fail', err);
								// 		//导航高度
								// 		that.globalData.navHeight = 46;
								// 		// that.$isResolve();
								// 	}
								// });
							}
						});
					},
					fail: info => {
						console.log('myAmapFun.getRegeo-fail', info);
						that.$isResolve();
						// uni.getSystemInfo({
						// 	success: res => {
						// 		console.log('uni.getSystemInfo-success', res);
						// 		//导航高度
						// 		that.globalData.navHeight = res.statusBarHeight;
						// 		that.$isResolve();
						// 	},
						// 	fail: err => {
						// 		console.log('uni.getSystemInfo-fail', err);
						// 		//导航高度
						// 		that.globalData.navHeight = 46;
						// 		that.$isResolve();
						// 	}
						// });
					}
				});
			},
			fail: err => {
				console.log('wx.getLocation--fail', err);
				that.globalData.cityCode = '710000';
				that.$isResolve();
				// uni.getSystemInfo({
				// 	success: res => {
				// 		//导航高度
				// 		that.globalData.navHeight = res.statusBarHeight;
				// 		that.$isResolve();
				// 	},
				// 	fail: res => {
				// 		//导航高度
				// 		that.globalData.navHeight = 46;
				// 		that.$isResolve();
				// 	}
				// });
			}
		});
		// console.log(cityCodeList);
		
	},
	onShow: async function(opition) {
		// console.log('App Show', opition);
		// const query = opition.query;
		// let parent_id = opition.query.uname || 0;
		// const that = this;
		// await uni.login({
		// 	provider: 'weixin',
		// 	scopes: 'auth_base',
		// 	success: async function(loginRes) {
		// 		let data = {
		// 			code: loginRes.code,
		// 			parent_id: 0,
		// 			useragent: 'wechat_mini_program/1.0.0'
		// 		};
		// 		let r = await that.$apis.login(data);
		// 		if (!that.$mUtils.isEmpty(r)) {
		// 			uni.setStorage({
		// 				key: 'token',
		// 				data: r.token,
		// 				success: () => {
		// 					if (parent_id != 0) {
		// 						let data = {
		// 							parent_id: parent_id
		// 						};
		// 						that.$apis.fansBind(data);
		// 					}
		// 					uni.getSystemInfo({
		// 						success: res => {
		// 							//导航高度
		// 							that.globalData.navHeight = res.statusBarHeight;
		// 							console.log(res, that.globalData.navHeight);
		// 							that.$isResolve();
		// 						},
		// 						fail(err) {
		// 							console.log(err);
		// 						}
		// 					});
		// 				}
		// 			});
		// 		}
		// 	}
		// });
	},
	onHide: function() {
		console.log('App Hide');
	}
};
</script>

<style lang="scss">
/* 注意要写在第一行，同时给style标签加入lang="scss"属性 */
@import 'uview-ui/index.scss';
/*每个页面公共css */
@import 'static/style/base.scss';
@import 'static/style/icon.css';
@import 'static/style/global.scss';

view,
text,
button {
	box-sizing: border-box;
}
// @import '@mypui/myp-ui/base.scss';
</style>
<style>
/* 	page {
		background-color: #F5F5F5;
	} */

/*每个页面公共css */
/* 	@import "static/colorui/main.css";
	@import "static/colorui/icon.css"; */
</style>
