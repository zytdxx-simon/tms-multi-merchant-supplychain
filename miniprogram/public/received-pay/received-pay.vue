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
					console.log('========================================');
					console.log('[B2B支付] 准备调用wx.requestCommonPayment');
					console.log('[B2B支付] 响应数据:', JSON.stringify(res));
					console.log('[B2B支付] signData类型:', typeof res.signData);
					console.log('[B2B支付] signData:', res.signData);
					console.log('[B2B支付] signature:', res.signature);
					console.log('[B2B支付] paySig:', res.paySig);
					console.log('[B2B支付] isB2bOrder:', res.isB2bOrder);
								
					// 确保signData是字符串类型（如果是对象则转为JSON字符串）
					let signDataStr = res.signData;
					if (typeof signDataStr !== 'string') {
						signDataStr = JSON.stringify(signDataStr);
						console.log('[B2B支付] signData已转为字符串:', signDataStr);
					}
					
					// 验证必要参数
					if (!res.signature || !res.paySig) {
						console.error('[B2B支付] ❌ 缺少必要参数！');
						console.error('[B2B支付] signature:', res.signature);
						console.error('[B2B支付] paySig:', res.paySig);
						uni.showModal({
							title: '支付错误',
							content: '支付参数不完整，请联系客服',
							showCancel: false
						});
						return;
					}
								
					console.log('[B2B支付] ✅ 参数验证通过，开始调用支付...');
					console.log('========================================');
								
					wx.requestCommonPayment({
						mode: 'retail_pay_goods',  // B2B支付固定值（根据官方文档）
						signData: signDataStr,  // 使用后端返回的signData（确保是字符串）
						paySig: res.paySig,  // 支付签名（根据官方文档必需）
						signature: res.signature,  // 用户态签名（根据官方文档必需）
						success: function(res) {
							console.log('========================================');
							console.log('[B2B支付] ✅ 支付成功:', JSON.stringify(res));
							console.log('========================================');
							that.step = 2;
							uni.showToast({
								title: '支付成功',
								icon: 'success',
								duration: 3000
							});
						},
						fail: function(err) {
							console.log('========================================');
							console.log('[B2B支付] ❌ 支付失败:', JSON.stringify(err));
							console.log('[B2B支付] errCode:', err.errCode);
							console.log('[B2B支付] errMsg:', err.errMsg);
							console.log('========================================');
							uni.showToast({
								title: '取消支付',
								icon: 'success',
								duration: 3000
							});
						},
						complete: function(res) {
							console.log('[B2B支付] 回调完成:', JSON.stringify(res));
						}
					});
					
					console.log('[B2B支付] wx.requestCommonPayment已调用，等待结果...');
				}
			}).catch(err => {
				console.error('[B2B支付] 获取支付参数失败:', err);
				wx.hideLoading();
				uni.showModal({
					title: '支付错误',
					content: '获取支付参数失败，请重试',
					showCancel: false
				});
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
