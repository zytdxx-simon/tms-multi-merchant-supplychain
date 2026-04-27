<template>
	<view v-if="!loading" class="wrap">
		<view class="line-box">
			<view class="title">联系人</view>
			<input
				type="text"
				:value="form.contactName"
				@input="intvalue('contactName', $event.detail.value)"
				placeholder="请输入联系人的名字"
				placeholder-style="color:#d6d6d6"
			/>
		</view>

		<view class="line-box">
			<view class="title">手机号码</view>
			<input
				type="number"
				:value="form.contactPhone"
				@input="intvalue('contactPhone', $event.detail.value)"
				placeholder="请输入方便联系的手机号"
				placeholder-style="color:#d6d6d6"
			/>
		</view>

		<view class="line-box">
			<view class="title">门店名称</view>
			<input
				type="text"
				:value="form.storeName"
				@input="intvalue('storeName', $event.detail.value)"
				placeholder="请输入门店名称"
				placeholder-style="color:#d6d6d6"
			/>
		</view>

		<view class="line-box">
			<view class="title"><text style="color:#ff4444;">*</text>门店地址</view>
			<view
				v-if="!form || (form && form.province == '')"
				class="tips-gray"
				@click="addressShow = true"
			>
				点击选择省/市/区/街道
				<i
					class="iconfont icon-youjiantou"
					style="color: #333;font-size: 48rpx;padding-left: 20rpx;"
				></i>
			</view>
			<view v-else style="color: #333333;" @click="addressShow = true">
				{{ `${form.province}  ${form.city}  ${form.region}` }}
			</view>
		</view>

		<view class="line-box">
			<view class="title">详细地址</view>
			<view
				v-if="!form || (form && form.address == '')"
				class="tips-gray"
				@click="choseMap()"
			>
				请输入小区楼栋/路牌号
				<i
					class="iconfont icon-dizhi"
					style="color: #333;font-size: 48rpx;padding-left: 20rpx;"
				></i>
			</view>
			<view v-else style="color: #333333;" @click="choseMap()">{{ form.address }}</view>
		</view>

		<view class="line-box">
			<view class="title">门头照片</view>
			<view class="right-box">
				<!-- <image src="" mode=""></image> -->
				<view v-if="form.shopImage" class="uploadimg-box">
					<image class="uploadimg" :src="form.shopImage" mode="aspectFill" @click="previewImg(form.shopImage)"></image>
					<view class="mark d-flex d-c-c" @click="form.shopImage = ''">
						<i class="iconfont icon-shanchu" style="color: #fff;font-size: 48rpx;"></i>
					</view>
				</view>

				<izUploaderImg v-else ref="izUploaderImg" :upload_count="1" @change="change" />
				<view class="tips">
					限1张，
					<text style="color: #299FFF;" @click="show = true">查看示例</text>
				</view>
			</view>
		</view>

		<view class="line-box">
			<view class="title">备注</view>
			<input
				type="text"
				:value="form.remark"
				@input="intvalue('remark', $event.detail.value)"
				placeholder="选填"
				placeholder-style="color:#d6d6d6"
			/>
		</view>

		<view class="btn" :class="true ? 'unlock-btn' : 'lock-btn'" @click="applySubmit">
			提交申请
		</view>
		<view class="agree-group d-flex d-c-c ">
			<text style="display: inline-block;line-height: 28rpx;">申请即视为您已同意</text>
			<text
				style="display: inline-block;color:#299FFF;line-height: 28rpx;"
				@click="handlerWebView"
			>
				《福中旺合作协议》
			</text>
		</view>
		<!-- 三级联动组件 -->
		<pickerAddress v-model="addressShow" @confirm="addresspick" />

		<u-popup v-model="show" mode="bottom" border-radius="20">
			<view class="pop-box">
				<view
					style="
font-size: 32rpx;font-weight:500;text-align: center;color: #333;margin-bottom: 4rpx;"
				>
					门店照片示例图
				</view>
				<view
					style="
				font-size: 24rpx;text-align: center;color: #333;margin-bottom: 50rpx;"
				>
					门店照片示例图
				</view>
				<image src="../../static/images/common/exm.png" mode=""></image>
			</view>
		</u-popup>
		<!-- <u-popup v-model="show"><view>出淤泥而不染，濯清涟而不妖</view></u-popup> -->
	</view>
</template>

<script>
// 删除lodash，使用原生方法替代，减小包体积（原lodash约500KB）
// import _ from 'loadsh';
import pickerAddress from '../liudx-pickerAddress/index.vue';
import izUploaderImg from '../iz-aloss-uploader-img/iz-aloss-uploader-img.vue';
// import amap from '../../static/libs/amap-wx.130.js';
const chooseLocation = requirePlugin('chooseLocation');
export default {
	components: {
		pickerAddress,
		izUploaderImg
	},
	data() {
		return {
			addressShow: false,
			form: {
				// applyCode: '',
				storeName: '',
				province: '',
				city: '',
				region: '',
				address: '',
				contactPhone: '',
				contactName: '',
				shopImage: '',
				lon: '',
				lat: '',
				remark: ''
			},
			// 获取位置
			amapPlugin: null,
			// 高德开放平台上申请的key
			map_key: 'aa7d40bc4f62409e147c722995f643d8',
			show: false,
			ableSubmit: false,
			jumpTag: true,
			loading: true,
			new: 0
		};
	},
	computed: {
		userInfo() {
			return uni.getStorageSync('userInfo');
		}
	},
	watch: {
		form: {
			handler(newName, oldName) {
				let obj = JSON.parse(JSON.stringify(this.form));
				delete obj.remark;
				let arr = Object.values(obj).filter(item => {
					return item == '';
				});
				this.ableSubmit = arr.length > 0 ? false : true;
				console.log('arrarrarr', arr);
			},
			immediate: true,
			deep: true
		}
	},

	onLoad(options) {
		console.log('app-options', options);
		this.applyList();
		if (options && options.new) {
			this.new = 1;
		}
		if (options && options.jumpTag) {
			this.jumpTag = false;
		}
		if (this.userInfo) {
			this.form.contactPhone = this.userInfo.phone;
		}
		if (getApp().globalData.formData) {
			this.form = JSON.parse(JSON.stringify(getApp().globalData.formData)) || {
				storeName: '',
				province: '',
				city: '',
				region: '',
				address: '',
				contactPhone: '',
				contactName: '',
				shopImage: '',
				lon: '',
				lat: '',
				remark: ''
			};
			getApp().globalData.formData = null;
			this.loading = false;
		}

		// this.get_location();
	},
	onShow() {
		// this.form = {
		// 	// applyCode: '',
		// 	storeName: '',
		// 	province: '',
		// 	city: '',
		// 	region: '',
		// 	address: '',
		// 	contactPhone: '',
		// 	contactName: '',
		// 	shopImage: '',
		// 	lon: '',
		// 	lat: '',
		// 	remark: ''
		// };
		// this.getUserInfo()
		if (!chooseLocation.getLocation()) {
			return false;
		} else {
			if (!this.form.province) {
				uni.showToast({
					title: '请先选择省市区',
					icon: 'none',
					duration: 3000
				});
				return false;
			} else {
				if (chooseLocation.getLocation().province != this.form.province) {
					uni.showToast({
						title: `请先选择${this.form.province}内区域`,
						icon: 'none',
						duration: 3000
					});
					return false;
				}
				if (chooseLocation.getLocation().city != this.form.city) {
					uni.showToast({
						title: `请先选择${this.form.city}内区域`,
						icon: 'none',
						duration: 3000
					});
					return false;
				}
				if (chooseLocation.getLocation().district != this.form.region) {
					uni.showToast({
						title: `请先选择${this.form.region}内区域`,
						icon: 'none',
						duration: 3000
					});
					return false;
				}
				this.form.address = chooseLocation.getLocation()
					? chooseLocation.getLocation().name
					: ''; // 如果点击确认选点按钮，则返回选点结果对象，否则返回null
				this.form.lat = chooseLocation.getLocation()
					? chooseLocation.getLocation().latitude
					: '';
				this.form.lon = chooseLocation.getLocation()
					? chooseLocation.getLocation().longitude
					: '';
			}
		}
		console.log('location', chooseLocation.getLocation());
	},
	onUnload() {
		// 页面卸载时设置插件选点数据为null，防止再次进入页面，geLocation返回的是上次选点结果
		chooseLocation.setLocation(null);
	},
	methods: {
		previewImg(url) {
			wx.previewImage({
				current: url, // 当前显示图片的http链接
				urls: [url] // 需要预览的图片http链接列表
			});
		},
		handlerWebView() {
			uni.navigateTo({
				url: '/public/webView/webView?type=2'
			});
		},
		getUserInfo() {
			this.$apis.getInfo().then(res => {
				if (res) {
					this.userInfo = res;
					uni.setStorageSync('userInfo', res);
				}
			});
		},
		applyList() {
			console.log('his.form.contactName', this.form.contactName);
			if (this.form.contactName != '') {
				console.log('?!');
				this.loading = false;
				return false;
			}
			if (!this.jumpTag) {
				console.log('?!!');
				this.loading = false;
				return false;
			}
			console.log('his.form.contactName11');
			this.$apis.applyList().then(res => {
				// console.log('res', res);
				if (res) {
					const arr = res.rows;
					const haveLoading = arr.some(el => {
						return el.auditStatus == 1;
					});
					const haveError = arr.some(el => {
						return el.auditStatus == 3;
					});
					console.log('haveLoading', haveLoading, 'haveError', haveError);
					if (haveLoading) {
						console.log('haveLoading');
						let applyCode = null;
						arr.forEach(e => {
							if (e.auditStatus == 1) {
								applyCode = e.applyCode;
							}
						});
						console.log('haveLoading', applyCode);
						if (this.new == 1 || !this.jumpTag) {
							this.loading = false;
							return;
						}
						uni.redirectTo({
							url:
								'/public/application-loading/application-loading?applyCode=' +
								applyCode +
								'&type=loading'
						});
						return;
					}
					if (haveError) {
						console.log('haveError');
						let applyCode = null;
						arr.forEach(e => {
							if (e.auditStatus == 3) {
								applyCode = e.applyCode;
							}
						});
						if (this.new == 1 || !this.jumpTag) {
							this.loading = false;
							return;
						}
						console.log('haveLoading', applyCode);
						uni.redirectTo({
							url:
								'/public/application-loading/application-loading?applyCode=' +
								applyCode +
								'&type =err'
						});
						return;
					}
					this.loading = false;
				}
			});
		},
		applySubmit() {
			console.log(this.form);
			// if (
			// 	!this.form.storeName ||
			// 	!this.form.province ||
			// 	!this.form.city ||
			// 	!this.form.address ||
			// 	!this.form.contactPhone ||
			// 	!this.form.contactName ||
			// 	!this.form.shopImage ||
			// 	!this.form.lon ||
			// 	!this.form.lat
			// ) {
			// 	uni.showToast({
			// 		title: '请将申请单完整填写',
			// 		icon: 'none',
			// 		duration: 2000
			// 	});
			// 	return false;
			// }
			if (!this.form.contactName) {
				uni.showToast({ title: '请填写联系人', icon: 'none', duration: 2000 });
				return false;
			}
			if (!this.form.contactPhone) {
				uni.showToast({ title: '请填写手机号码', icon: 'none', duration: 2000 });
				return false;
			}
			if (!this.form.storeName) {
				uni.showToast({ title: '请填写门店名称', icon: 'none', duration: 2000 });
				return false;
			}
			if (!this.form.province) {
				uni.showToast({ title: '请选择门店地址', icon: 'none', duration: 2000 });
				return false;
			}
			this.$apis.applySubmit(this.form).then(res => {
				if (res) {
					uni.redirectTo({
						url:
							'/public/application-result/application-result?applyCode=' +
							res.applyCode
					});
				}
			});
		},
		intvalue(type, e) {
			switch (type) {
				case 'remark':
					this.form.remark = e;
					break;
				case 'storeName':
					this.form.storeName = e;
					break;
				case 'contactPhone':
					this.form.contactPhone = e;
					break;
				case 'contactName':
					this.form.contactName = e;
					break;
			}
		},
		open() {
			this.$refs.popup.open('top');
		},
		change(res) {
			console.log('change', res);
			if (res && res.details && res.details.length > 0) {
				this.form.shopImage = '' + res.details[0].url;
			}
		},
		choseMap() {
			if (!this.form.province) {
				uni.showToast({
					title: '请先选择省市区',
					icon: 'none',
					duration: 3000
				});
				return false;
			}
			//console.log(111111111)
			uni.getLocation({
				type: 'gcj02',
				success: function(res) {
					const key = 'XJYBZ-HA7Y6-GGZSS-EIGOB-X5EP6-R2FIA'; //使用在腾讯位置服务申请的key
					const referer = '福中旺'; //调用插件的app的名称
					const location = JSON.stringify({
						latitude: res.latitude,
						longitude: res.longitude
					});
					const category = '';
					console.log(location,'location')
					wx.navigateTo({
						url:
							'plugin://chooseLocation/index?key=' +
							key +
							'&referer=' +
							referer +
							'&location=' +
							location +
							'&category=' +
							category
					});
				},
				fail:fail=>{
					console.log(fail,'fail')
				}
			});
		},
		addresspick(obj) {
			this.form.province = obj.province ? obj.province.AreaName : '';
			this.form.city = obj.city ? obj.city.AreaName : '';
			this.form.region = obj.area ? obj.area.AreaName : '';
			this.form.cityCode = obj.area ? obj.city.AreaId : '';
			this.form.provinceCode = obj.area ? obj.province.AreaId : '';
			this.form.regionCode = obj.area ? obj.area.AreaId : '';
			// let arr = ['province', 'city', 'area'];
			// let place = '';
			// arr.map(key => {
			// 	this.form[key] = obj[key].AreaId;
			// 	place += obj[key].AreaName;
			// });
			// this.form.area = place;
		},
		get_location() {
			uni.showLoading({
				title: '获取信息中'
			});
			this.amapPlugin = new amap.AMapWX({
				key: this.map_key
			});
			this.amapPlugin.getRegeo({
				success: data => {
					if (data) {
						this.Location_status = 1;
					}

					var address_name = data[0].name;
					this.addr = address_name.substring(0, 2);

					uni.hideLoading();
					this.location_show = false;

					uni.showToast({
						title: '您当前位置为' + this.addr,
						icon: 'none',
						position: 'bottom'
					});
				}
			});
		}
	}
};
</script>

<style lang="scss" scoped>
.pop-box {
	width: 750rpx;
	height: 722rpx;
	background: #ffffff;
	padding-top: 40rpx;
	border-radius: 40rpx 40rpx 0rpx 0rpx;
	image {
		display: block;
		width: 630rpx;
		height: 472rpx;
		margin: 0 auto;
	}
}
.uploadimg-box {
	position: relative;
	.uploadimg {
		width: 266rpx;
		height: 200rpx;
		border-radius: 8rpx;
	}
	.mark {
		width: 100%;
		height: 54rpx;
		position: absolute;
		bottom: 0;
		background: rgba($color: #000000, $alpha: 0.7);
	}
}

.wrap {
	width: 100vw;
	height: 100vh;
	.btn {
		display: flex;
		align-items: center;
		justify-content: center;
		width: 710rpx;
		height: 88rpx;
		border-radius: 4rpx;
		font-size: 32rpx;
		font-weight: 500;
		color: #ffffff;
		margin: 80rpx auto 38rpx;
	}
	.lock-btn {
		background: #dddddd;
	}
	.unlock-btn {
		background: #ff822e;
	}

	.line-box {
		width: 710rpx;
		min-height: 116rpx;
		background: #ffffff;
		padding: 42rpx 0rpx;
		margin: 0 20rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		font-size: 28rpx;
		color: #333;
		border-bottom: 2rpx solid #eeeeee;
		input {
			width: 50%;
			text-align: right;
		}
		.tips-gray {
			display: flex;
			align-items: center;
			color: #d6d6d6;
			line-height: 48rpx;
		}
	}
	.agree-group {
		width: 100vw;
		height: 28rpx;
		// position: absolute;
		// padding-left: 58rpx;
		// left: 50%;
		// transform: translateX(-50%);
		// bottom: 20%;
		// flex-wrap: wrap;
		margin-top: 30rpx;
		color: #666;
		font-size: 24rpx;
		image {
			flex-shrink: 0;
			width: 28rpx;
			height: 28rpx;
			margin-right: 8rpx;
		}
		text {
			display: inline-block;
			line-height: 28rpx;
			flex-shrink: 0;
		}
	}
}
</style>
