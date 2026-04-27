<template>
	<view class="warp">
		<view class="header">
			<view class="store-name" style="margin-bottom: 20rpx;">{{ storeInfo.storeName }}</view>
			<view class="store-add" style="margin-bottom: 16rpx;">{{ storeInfo.address }}</view>
			<view class="store-info">
				{{ `${storeInfo.contactName}  ${storeInfo.contactPhone}` }}
			</view>
			<!-- <image :src="userInfo.avatar" mode=""></image> -->
			<image src="../../static/images/common/address_line.png" mode=""></image>
		</view>

		<view class="goods-list">
			<view v-for="(item, index) in effective" :key="index" class="goods d-flex d-c">
				<image :src="item.goodsImg" mode="" style="margin-right: 20rpx;"></image>
				<view class="goods-info d-flex f-d">
					<view class="t">{{ item.goodsName }}</view>
					<view class="d">
						规格：{{ item.specification }} 数量：{{ item.goodsNum + item.sellUnit }}
					</view>
					<view class="a">
						<text style="color:#FF822E">￥{{ item.salePrice.toFixed(2) }}</text>
						/{{ item.priceUnit }}
						<text style="color:#FF822E">
							￥{{ (item.salePrice * item.forecastWeight).toFixed(2) }}
						</text>
						/{{ item.sellUnit }}
					</view>
				</view>
				<view class="total">
					小计：￥{{ Number(item.forecastRealPayAmount).toFixed(2) }}
				</view>
			</view>
			<view class="line"></view>
			<view class="u-mask d-flex d-c-b">
				<view class="label">备注</view>
				<input type="text" placeholder="填写备注" :value="remark" @input="remarkIn" />
			</view>
		</view>

		<view v-if="dataInfo.orderForecastTotalAmount" class="order-info">
			<view class="line1 d-flex d-c-b">
				<view class="label">商品总计</view>
				<view class="price">￥{{ dataInfo.orderForecastTotalAmount.toFixed(2) }}</view>
			</view>
			<view
				v-if="
					dataInfo.orderForecastDiscountAmount && dataInfo.orderForecastDiscountAmount > 0
				"
				class="line1 d-flex d-c-b"
			>
				<view class="label">活动优惠</view>
				<view class="price" style="color: #FF822E;">
					-￥{{
						dataInfo.orderForecastDiscountAmount
							? dataInfo.orderForecastDiscountAmount.toFixed(2)
							: 0
					}}
				</view>
			</view>
			<view class="line" style="margin-bottom:22rpx ;"></view>
			<view class="line1 d-flex d-c-b">
				<view class="label" style="font-size: 26rpx;font-weight: 500;color: #333333;">
					商品应付合计
				</view>
				<view
					class="price"
					style="color: #FF822E;
font-weight: 600;"
				>
					￥{{ Number(dataInfo.orderForecastRealPayAmount).toFixed(2) }}
				</view>
				<!--  + Number(dataInfo.freightAmount) -->
			</view>
			<view class="line" style="margin-bottom:22rpx ;"></view>
			<view class="line1 d-flex d-c-b" style="margin-bottom: 0;">
				<view class="label">运费</view>
				<view class="price">￥{{ dataInfo.freightAmount.toFixed(2) }}</view>
			</view>
		</view>

		<view class="payway d-flex d-c-b">
			<view class="label">支付方式</view>
			<!-- <view class="">货到付款</view> -->
		</view>
		<!-- 需要支付 -->
		<view v-if="dataInfo.freightAmount > 0" class="last-btn d-flex ">
			<view class="text">
				<view class="t">
					运费
					<text style="color: #FF6500;">￥</text>
					<text style="font-size: 44rpx;font-weight: 500;color: #FF6500;">
						{{ dataInfo.freightAmount }}
					</text>
				</view>
				<view class="tt">
					剩余
					<text>￥{{ dataInfo.orderForecastRealPayAmount }}</text>
					待送达后支付
				</view>
			</view>
			<view class="_btn d-flex d-c-c" @click="payFreight">支付</view>
		</view>
		<!-- 免运费 首次满500才展示-->
		<view
			v-if="
				dataInfo.freightAmount == 0 &&
					dataInfo.needRefundFreight == 0 &&
					dataInfo.totalOrderAmount == dataInfo.orderForecastRealPayAmount
			"
			class="last-btn d-flex "
		>
			<view class="text">
				<!-- <view class="t"><text style="color: #FF6500;">免运费</text></view> -->
				<view class="tt">
					剩余
					<text>￥{{ dataInfo.orderForecastRealPayAmount }}</text>
					待送达后支付
				</view>
			</view>
			<view class="_btn d-flex d-c-c" @click="payFreight">确认提交</view>
		</view>
		<!-- 要退钱 --> 
		<view
			v-if="dataInfo.totalOrderAmount && dataInfo.needRefundFreight"
			class="last-btn d-flex "
		>
			<view class="text">
				<view class="t">
					<text>当日订单金额已满¥{{ dataInfo.totalOrderAmount }}</text>
				</view>
				<view class="tt">
					平台截单后将自动原路退还
					<text style="color: #FF5148;">￥{{ dataInfo.needRefundFreight }}</text>
					运费
				</view>
			</view>
			<view class="_btn d-flex d-c-c" @click="payFreight">确认提交</view>
		</view>
		<!-- 满额 -->
		<view
			v-if="dataInfo.totalOrderAmount > dataInfo.orderForecastRealPayAmount && dataInfo.needRefundFreight == 0"
			class="last-btn d-flex "
		>
			<view class="text">
				<view class="t">当日订单金额已满¥{{ dataInfo.totalOrderAmount }}</view>
			</view>
			<view class="_btn d-flex d-c-c" @click="payFreight">确认提交</view>
		</view>
	</view>
</template>

<script>
import _ from 'loadsh';
export default {
	async onLoad(options) {
		//async/await,当执行完APP生命周期中的onlaunch，再执行页面中的业务逻辑
		await this.$onLaunched;
		const that = this;
		console.log('after', getApp().globalData.dataInfo);
		that.dataInfo = _.cloneDeep(getApp().globalData.dataInfo);
		getApp().globalData.dataInfo = null;

		// that.dataInfo = getApp().globalData.dataInfo
		that.effective = that.dataInfo.orderGoodsList;
		// this.getStroeDetail();
	},
	computed: {
		// userInfo() {
		// 	return uni.getStorageSync('userInfo');
		// },
		storeInfo() {
			return uni.getStorageSync('storeInfo');
		},
		storeList() {
			return uni.getStorageSync('storeList');
		}
	},
	onShow() {
		let payRatio=uni.getStorageSync('payRatio');
		if(payRatio){
			this.payRatio=Number(payRatio)
		}
		this.getUserInfo();
	},
	data() {
		return {
			dataInfo: {},
			storeDetail: null,
			userInfo: {},
			effective: [],
			payRatio:1
		};
	},
	methods: {
		getUserInfo() {
			// if (!this.isLogin) return false;
			this.$apis.getInfo().then(res => {
				if (res) {
					this.userInfo = res;
					uni.setStorageSync('userInfo', res);
				}
			});
		},
		getStroeDetail() {
			const data = {
				storeInfoCode: this.dataInfo.storeInfo.storeInfoCode
			};
			this.$apis.stroeDetail(data).then(res => {
				if (res) {
					this.storeDetail = res;
				}
			});
		},
		remarkIn(e) {
			console.log(e.target.value);
			this.remark = e.target.value;
		},
		payFreight(orderNo) {
			wx.showLoading();
			let shoppingCartGoodsList = [];
			this.dataInfo.orderGoodsList.forEach(e => {
				// if (e.isSelect) {
				const obj = {
					goodsType: e.goodsType,
					goodsInfoCode: e.goodsInfoCode,
					goodsNum: e.goodsNum
				};
				shoppingCartGoodsList.push(obj);
				// }
			});
			const dataInfo = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				shoppingCartGoodsList,
				remark: this.remark
			};
			this.$apis.create(dataInfo).then(resp => {
				if (resp) {
					if (resp.dialogList.length == 0) {
						const data = {
							orderNo: resp.orderNo
						};
						if (resp.status == 2) {
							wx.hideLoading();
							// 无需支付
							uni.showToast({
								title: '提交成功',
								icon: 'success',
								duration: 3000,
								success: () => {
									setTimeout(() => {
										// uni.switchTab({
										// 	url: '/pages/tabbar/home'
										// });
										uni.redirectTo({
											url:
												'/public/order-detail/order-detail?id=' +
												resp.orderNo
										});
									}, 3000);
								}
							});
						} else {
							this.$apis.payFreight(data).then(res => {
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
												uni.showToast({
													title: '支付成功',
													icon: 'success',
													duration: 3000,
													success: () => {
														setTimeout(() => {
															uni.redirectTo({
																url: '/public/order-detail/order-detail?id=' + resp.orderNo
															});
														}, 3000);
													}
												});
											},
											fail: function(err) {
												console.log('[B2B支付] 支付失败:', JSON.stringify(err));
												uni.showToast({
													title: '取消支付',
													icon: 'success',
													duration: 3000,
													success: () => {
														setTimeout(() => {
															uni.redirectTo({
																url: '/public/order-detail/order-detail?id=' + resp.orderNo
															});
														}, 3000);
													}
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
												console.log('success:' + JSON.stringify(res));
												uni.showToast({
													title: '支付成功',
													icon: 'success',
													duration: 3000,
													success: () => {
														setTimeout(() => {
															uni.redirectTo({
																url: '/public/order-detail/order-detail?id=' + resp.orderNo
															});
														}, 3000);
													}
												});
											},
											fail: function(err) {
												console.log('fail:' + JSON.stringify(err));
												uni.showToast({
													title: '取消支付',
													icon: 'success',
													duration: 3000,
													success: () => {
														setTimeout(() => {
															uni.redirectTo({
																url: '/public/order-detail/order-detail?id=' + resp.orderNo
															});
														}, 3000);
													}
												});
											}
										});
									}
								}
							});
						}
					} else {
						wx.hideLoading();
						const errorList = resp.dialogList;
						const errMsg = errorList.split(',');
						wx.showModal({
							title: '提交失败',
							content: errMsg,
							confirmText: '好的，我知道了',
							success(res) {
								if (res.confirm) {
									console.log('用户点击确定');
								} else if (res.cancel) {
									console.log('用户点击取消');
								}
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
.warp {
	width: 100vw;
	min-height: 100vh;
	background: #f6f6f6;
	padding-bottom: 200rpx;
	.header {
		position: relative;
		width: 100%;
		// height: 196rpx;
		background: #ffffff;
		padding: 40rpx 24rpx;
		margin-bottom: 20rpx;
		.store-name {
			font-size: 32rpx;
			font-weight: 500;
			color: #333333;
			line-height: 32rpx;
		}
		.store-add {
			font-size: 28rpx;
			font-weight: 400;
			color: #333333;
			line-height: 32rpx;
		}
		.store-info {
			font-size: 28rpx;
			font-weight: 400;
			color: #666666;
		}
		image {
			position: absolute;
			bottom: 0;
			left: 0;
			width: 100%;
			height: 8rpx;
		}
	}
	.goods-list {
		width: 100%;
		padding: 24rpx;
		background: #fff;
		margin-bottom: 20rpx;
		.goods {
			margin-bottom: 24rpx;
			position: relative;
			image {
				width: 160rpx;
				height: 160rpx;
				border-radius: 10rpx;
			}
			.goods-info {
				height: 160rpx;
				.t {
					color: #666666;
					font-size: 26rpx;
					line-height: 36rpx;
					margin-bottom: 16rpx;
				}
				.tt {
					font-size: 26rpx;
					line-height: 36rpx;
					color: #333333;
				}
				.d {
					font-size: 24rpx;
					color: #999999;
					line-height: 24rpx;
					margin-bottom: 16rpx;
				}
				.a {
					font-size: 24rpx;
					font-weight: 600;
					color: #666666;
					line-height: 32rpx;
				}
			}
			.total {
				position: absolute;
				right: 0;
				bottom: 40rpx;
			}
		}

		.u-mask {
			width: 100%;
			padding-top: 22rpx;
			input {
				width: 40%;
				text-align: right;
			}
		}
	}
	.order-info {
		width: 100%;
		padding: 24rpx;
		background: #fff;
		margin-bottom: 20rpx;
		.line1 {
			font-size: 26rpx;
			font-weight: 400;
			color: #333333;
			line-height: 36rpx;
			margin-bottom: 24rpx;
		}
	}
	.payway {
		width: 100%;
		padding: 24rpx;
		background: #fff;
		margin-bottom: 20rpx;
	}
	.last-btn {
		position: fixed;
		bottom: 0;
		left: 0;
		width: 750rpx;
		height: calc(20rpx + env(safe-area-inset-bottom) / 2+100rpx);
		background: #ffffff;
		border-top: 2rpx solid #eee;
		align-items: center;
		justify-content: flex-end;
		padding-bottom: calc(20rpx + env(safe-area-inset-bottom) / 2);
		.text {
			text-align: right;
			margin-right: 20rpx;
			.t {
				text-align: right;
				font-size: 24rpx;
				color: #666666;
			}
			.tt {
				text-align: right;
				font-size: 24rpx;
				font-family: PingFangSC-Regular, PingFang SC;
				font-weight: 400;
				color: #333333;
			}
		}
		._btn {
			width: 240rpx;
			height: 100rpx;
			background: #ff822e;
			color: #ffffff;
		}
	}
}
.line {
	width: 100%;
	height: 2rpx;
	background: #dddddd;
}
</style>
