<template>
	<view class="wrap">
		<view v-if="step == 1" class="wait-pay">
			<view class="head">
				<view class="t1">请核对付款金额</view>
				<view class="t2">应付货款</view>
				<view class="t3">¥{{ amount }}</view>
			</view>
			<view class="btn d-flex d-c-c" @click="payFreight">确认支付</view>
		</view>
		<view v-else class="success">
			<image src="../../static/images/common/pay_suc.png" mode=""></image>
			<view class="t1">支付成功</view>
			<view class="t2">¥{{ amount }}</view>
			<view class="btn d-flex d-c-c" @click="handlerReceive">查看详情</view>
			<view class="btn btn2 d-flex d-c-c" @click="handleIndex">返回首页</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			amount: null,
			order: null,
			step: 1
		};
	},
	computed: {
		isLogin() {
			return !this.$_.isEmpty(uni.getStorageSync('token'));
		}
		// storeInfo() {
		// 	return uni.getStorageSync('storeInfo');
		// }
	},
	//onLoad 生命周期函数前，加async/await,用此方法同步执行顺序
	async onLoad(options) {
		//async/await,当执行完APP生命周期中的onlaunch，再执行页面中的业务逻辑
		await this.$onLaunched;
		const that = this;
		console.log('options', options.amount, options.orderId);
		this.amount = options.amount;
		this.order = options.orderId;
		console.log('pay--------------');
	},
	onReady() {},
	onShow() {},
	onPullDownRefresh() {},
	onUnload() {},
	onReachBottom() {},
	methods: {
		handleIndex(e) {
			uni.switchTab({
				url: `/pages/tabbar/home`
			});
		},
		handlerReceive() {
			uni.navigateTo({
				url: '/public/receiving/receiving'
			});
		},
		payFreight() {
			const that = this;
			wx.showLoading();
			const data = {
				tallySheetCode: this.order
			};
			this.$apis.tallyPay(data).then(res => {
				if (res) {
					wx.hideLoading();
					const wxJsapiCustomSignature = res.wxJsapiCustomSignature;
					const isB2bOrder = res.isB2bOrder || false;
					
					console.log('[B2B支付] 是否为B2B订单:', isB2bOrder);
					
					// B2B订单使用 wx.requestCommonPayment
					if (isB2bOrder) {
						console.log('[B2B支付] 使用B2B专用支付接口');
						wx.requestCommonPayment({
							timeStamp: wxJsapiCustomSignature.timestamp.toString(),
							nonceStr: wxJsapiCustomSignature.nonceStr,
							package: wxJsapiCustomSignature.pkg,
							signType: wxJsapiCustomSignature.signType,
							paySign: wxJsapiCustomSignature.paySign,
							mode: 'retail_pay_indirect_goods',
							success: function(res) {
								console.log('[B2B支付] 支付成功:', res);
								that.step = 2;
								wx.showLoading();
								setTimeout(() => {
									wx.hideLoading();
									uni.showToast({
										title: '支付成功',
										icon: 'success',
										duration: 3000
									});
								}, 2000);
							},
							fail: function(err) {
								console.log('[B2B支付] 支付失败:', JSON.stringify(err));
								uni.showToast({
									title: '取消支付',
									icon: 'success',
									duration: 3000
								});
							}
						});
					} else {
						console.log('[B2B支付] 使用普通支付接口');
						uni.requestPayment({
							provider: 'wxpay',
							timeStamp: wxJsapiCustomSignature.timestamp.toString(),
							nonceStr: wxJsapiCustomSignature.nonceStr,
							package: wxJsapiCustomSignature.pkg,
							signType: wxJsapiCustomSignature.signType,
							paySign: wxJsapiCustomSignature.paySign,
							success: function(res) {
								that.step = 2;
								wx.showLoading();
								setTimeout(() => {
									wx.hideLoading();
									uni.showToast({
										title: '支付成功',
										icon: 'success',
										duration: 3000
									});
								}, 2000);
							},
							fail: function(err) {
								uni.showToast({
									title: '取消支付',
									icon: 'success',
									duration: 3000
								});
								console.log('fail:' + JSON.stringify(err));
							}
						});
					}
				}
			});
		}
	}
};
</script>

<style lang="scss">
.head {
	width: 100%;
	height: 314rpx;
	background: #ffebdd;
	padding: 60rpx;
	.t1 {
		text-align: center;
		font-size: 28rpx;
		font-family: PingFangSC-Medium, PingFang SC;
		font-weight: 500;
		color: #e02020;
	}
	.t2 {
		text-align: center;
		margin: 40rpx auto 24rpx;
		font-size: 24rpx;
		font-family: PingFangSC-Regular, PingFang SC;
		font-weight: 400;
		color: #fa6400;
	}
	.t3 {
		text-align: center;
		font-size: 56rpx;
		font-family: PingFangSC-Medium, PingFang SC;
		font-weight: 500;
		color: #fa6400;
	}
}
.success {
	image {
		display: block;
		margin: 160rpx auto 0;
		width: 128rpx;
		height: 128rpx;
	}
	.t1 {
		text-align: center;
		margin: 24rpx auto 40rpx;
		font-size: 32rpx;
		font-family: PingFangSC-Medium, PingFang SC;
		font-weight: 500;
		color: #333333;
	}
	.t2 {
		text-align: center;
		font-size: 56rpx;
		font-family: PingFangSC-Medium, PingFang SC;
		font-weight: 500;
		color: #333333;
	}
}
.btn {
	position: absolute;
	left: 50%;
	transform: translateX(-50%);
	font-size: 28rpx;
	font-family: PingFangSC-Medium, PingFang SC;
	font-weight: 500;
	color: #ffffff;
	bottom: 352rpx;
	width: 500rpx;
	height: 88rpx;
	background: #ff822e;
	border-radius: 44rpx;
}
.btn2 {
	bottom: 224rpx;
	background-color: #ffffff;
	border: 2rpx solid #979797;
	color: #333;
}
</style>
