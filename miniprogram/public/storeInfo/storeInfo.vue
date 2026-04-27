<template>
	<view v-if="storeInfo">
		<view class="head d-flex d-c-b">
			<view class="d-flex d-c">
				<image class="image" :src="storeInfo.shopImage" mode="" />
				<text>{{ storeInfo.storeName }}</text>
			</view>

			<view class="btn d-flex d-c-c" @click="showStoreList = true">切换门店</view>
		</view>
		<view class="main">
			<view class="line d-flex d-c-b">
				<text>门店名称</text>
				<text>{{ storeInfo.storeName }}</text>
			</view>

			<view class="line d-flex d-c-b">
				<text>门店地址</text>
				<text @click="choseMap()">{{ storeInfo.address }}</text>
			</view>

			<view class="line d-flex d-c-b">
				<text>联系人</text>
				<text>{{ storeInfo.contactName }}</text>
			</view>

			<view class="line d-flex d-c-b">
				<text>手机号码</text>
				<text>{{ dataDesensitization(storeInfo.contactPhone) }}</text>
			</view>

			<view class="line1 d-flex d-c-b" @click="handlerAdd">
				<text>收货地址</text>
				<i class="iconfont icon-youjiantou" style="color: #333; font-size: 38rpx;"></i>
			</view>
		</view>
		<view class="bottom-btn" @click="handlerList">
			<view class="btn d-flex d-c-c">查看申请记录</view>
		</view>

		<u-popup v-model="showStoreList" mode="bottom" border-radius="14">
			<view class="pop-box">
				<view class="title">切换门店</view>
				<view
					v-for="(item, index) in storeList"
					:key="index"
					class="store d-flex"
					@click="changeStore(item.storeInfoCode)"
					:class="item.checked ? 'active' : ''"
				>
					<image class="img1" :src="item.shopImage" mode=""></image>
					<view class="store-info">
						<view class="h2">{{ item.storeName }}</view>
						<view class="h3">{{ item.address }}</view>
					</view>
					<view v-if="item.checked" class="checked d-flex d-c-c">
						<image src="../../static/images/common/checked_2.png" mode=""></image>
					</view>
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script>
// 删除lodash，使用原生方法替代，减小包体积（原lodash约500KB）
// import _ from 'loadsh';
const chooseLocation = requirePlugin('chooseLocation');
export default {
	computed: {
		userInfo() {
			return uni.getStorageSync('userInfo');
		}
		// storeInfo() {
		// 	return uni.getStorageSync('storeInfo');
		// },
		// storeList() {
		// 	return uni.getStorageSync('storeList');
		// }
	},
	onLoad() {
		this.switchList();
	},
	onShow() {
		if (!chooseLocation.getLocation()) {
			return false;
		} else {
			console.log('chooseLocation.getLocation()', chooseLocation.getLocation());
			if (chooseLocation.getLocation().province != this.storeInfo.province) {
				uni.showToast({
					title: `请先选择${this.storeInfo.province}内区域`,
					icon: 'none',
					duration: 3000
				});
				return false;
			}
			if (chooseLocation.getLocation().city != this.storeInfo.city) {
				uni.showToast({
					title: `请先选择${this.storeInfo.province + this.storeInfo.city}内区域`,
					icon: 'none',
					duration: 3000
				});
				return false;
			}
			if (chooseLocation.getLocation().district != this.storeInfo.region) {
				uni.showToast({
					title: `请先选择${this.storeInfo.province +
						this.storeInfo.city +
						this.storeInfo.region}内区域`,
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
			this.modifyAddress();
		}

		console.log('location', chooseLocation.getLocation());
	},
	data() {
		return {
			showStoreList: false,
			storeInfo: null,
			storeList: [],
			form: {}
		};
	},
	methods: {
		modifyAddress() {
			const data = {
				storeInfoCode: this.storeInfo.storeInfoCode,
				address: this.form.address,
				lon: this.form.lon,
				lat: this.form.lat
			};
			this.$apis.modifyAddress(data).then(res => {
				this.switchList();
			});
		},
		switchList() {
			this.$apis.switchList().then(res => {
				if (res) {
					this.storeList = res.rows;
					if (
						!uni.getStorageSync('storeList') ||
						(uni.getStorageSync('storeList') &&
							uni.getStorageSync('storeList').length == 0)
					) {
						this.storeList.forEach((e, i) => {
							if (i == 0) {
								// e.checked = true;
								this.$set(e, 'checked', true);
								// this.storeInfo = e;
								this.getStroeDetail(e.storeInfoCode);
							} else {
								// e.checked = false;
								this.$set(e, 'checked', false);
							}
						});
					} else {
						const oldList = uni.getStorageSync('storeList');
						let checkedId = '';
						oldList.forEach(e => {
							if (e.checked) {
								checkedId = e.storeInfoCode;
							}
						});
						this.storeList.forEach(res => {
							if (res.storeInfoCode == checkedId) {
								this.$set(res, 'checked', true);
								// this.storeInfo = res;
								this.getStroeDetail(res.storeInfoCode);
							} else {
								this.$set(res, 'checked', false);
							}
						});
					}
					uni.setStorageSync('storeList', this.storeList);
				}
			});
		},
		getStroeDetail(code) {
			const data = {
				storeInfoCode: code || this.dataInfo.storeInfo.storeInfoCode
			};
			this.$apis.stroeDetail(data).then(res => {
				if (res) {
					this.storeInfo = res;
					uni.setStorageSync('storeInfo', this.storeInfo);
				}
			});
		},
		choseMap() {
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
				}
			});
		},

		dataDesensitization(num) {
			var len = num.length;
			if (len && len > 4) {
				return num.substring(0, 3) + '****' + num.substring(len - 4, len);
			}
		},
		handlerAdd() {
			uni.navigateTo({
				url: '/public/address/address'
			});
		},
		handlerList() {
			uni.navigateTo({
				url: '/public/applyList/applyList'
			});
		},
		changeStore(id) {
			const that = this;
			if (this.storeList.length == 1) {
				this.showStoreList = false;
				return false;
			}
			if (id == this.storeInfoCode) {
				this.showStoreList = false;
			} else {
				wx.showModal({
					title: '提示',
					content: '切换后，购物车与订单也将更新到当前所选门店的状态，是否切换?',
					showCancel: true,
					confirmText: '确认切换',
					cancelText: '我再想想',
					success(res) {
						if (res.confirm) {
							console.log('用户点击确定');
							that.storeList.forEach(e => {
								if (id == e.storeInfoCode) {
									e.checked = true;
									that.storeInfo = e;
								} else {
									e.checked = false;
								}
							});
							uni.setStorageSync('storeList', that.storeList);
							uni.setStorageSync('storeInfo', that.storeInfo);
							that.showStoreList = false;
						} else if (res.cancel) {
							console.log('用户点击取消');
						}
					}
				});
			}
		}
	}
};
</script>

<style lang="scss" scoped>
.head {
	width: 750rpx;
	height: 104rpx;
	background: #f6f6f6;
	padding: 0 34rpx;
	.image {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		border: 2rpx solid #ffffff;
		margin-right: 20rpx;
	}
	text {
		font-size: 32rpx;
		color: #333333;
	}
	.btn {
		width: 160rpx;
		height: 56rpx;
		background: #0099ff;
		border-radius: 8rpx;
		font-size: 24rpx;
		color: #ffffff;
	}
}
.main {
	.line {
		width: 100%;
		padding: 42rpx 20rpx;
		background: #ffffff;
		border-bottom: 2rpx solid #f6f6f6;
		text {
			font-size: 28rpx;
			font-weight: 400;
			color: #333333;
			line-height: 32rpx;
		}
	}
	.line1 {
		border-top: 20rpx solid #f6f6f6;
		width: 100%;
		padding: 42rpx 20rpx;
		background: #ffffff;
		// border-bottom: 2rpx solid #f6f6f6;
		text {
			font-size: 28rpx;
			font-weight: 400;
			color: #333333;
			line-height: 32rpx;
		}
	}
}
.bottom-btn {
	position: fixed;
	bottom: 0;
	width: 100%;
	border-top: 2rpx solid #f6f6f6;
	padding-bottom: 40rpx;
	.btn {
		font-size: 32rpx;
		height: 100rpx;
	}
}
.pop-box {
	width: 100%;
	padding: 40rpx 24rpx 60rpx 24rpx;
	.title {
		text-align: center;
		font-size: 32rpx;
		font-family: PingFangSC-Medium, PingFang SC;
		font-weight: 500;
		color: #333333;
		margin-bottom: 60rpx;
	}
	.store {
		width: 710rpx;
		height: 152rpx;
		border-radius: 8rpx;
		border: 2rpx solid #dddddd;
		padding: 16rpx;
		margin-bottom: 20rpx;
		position: relative;
		.img1 {
			width: 164rpx;
			height: 120rpx;
			border: 2rpx solid #ffffff;
			margin-right: 16rpx;
		}
		.h2 {
			font-size: 30rpx;
			font-family: PingFangSC-Medium, PingFang SC;
			font-weight: 500;
			color: #333333;
			margin-bottom: 8rpx;
			line-height: 42rpx;
		}
		.h3 {
			font-size: 24rpx;
			font-family: PingFangSC-Regular, PingFang SC;
			font-weight: 400;
			color: #999999;
		}
		.checked {
			position: absolute;
			right: 0;
			top: 0;
			width: 52rpx;
			height: 52rpx;
			background: #0099ff;
			border-radius: 0rpx 8rpx 0rpx 8rpx;
			image {
				width: 24rpx;
				height: 24rpx;
			}
		}
	}

	.active {
		border-color: #0099ff !important;
	}
	.apply {
		font-size: 28rpx;
		font-family: PingFangSC-Medium, PingFang SC;
		font-weight: 500;
		color: #0099ff;
		image {
			width: 16rpx;
			height: 16rpx;
			margin-right: 8rpx;
		}
	}
}
</style>
