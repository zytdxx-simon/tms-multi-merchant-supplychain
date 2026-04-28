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
					￥{{ Number(dataInfo.orderForecastRealPayAmount)*payRatio.toFixed(2) }}
				</view>
				<!--  + Number(dataInfo.freightAmount) -->
			</view>
			<view class="line" style="margin-bottom:22rpx ;"></view>
			<view class="line1 d-flex d-c-b" style="margin-bottom: 0;">
				<view class="label">运费</view>
				<view class="price">￥{{ dataInfo.freightAmount*payRatio.toFixed(2) }}</view>
			</view>
		</view>

		<view class="payway d-flex d-c-b">
			<view class="label">支付方式</view>
			<view class="" v-if="payRatio==0">付款</view>
			<view class="" v-else>在线支付</view>
		</view>
		<!-- 需要支付 -->
		<view v-if="payRatio==0" class="last-btn d-flex ">
			<view class="text">
				<view class="t">
					运费
					<text style="color: #FF6500;">￥</text>
					<text style="font-size: 34rpx;font-weight: 500;color: #FF6500;">
						待送达后支付{{ dataInfo.freightAmount }}
					</text>
				</view>
				<view class="tt">
					商品总计
					<text>￥{{ dataInfo.orderForecastRealPayAmount }}</text>
					待送达后支付
				</view>
			</view>
			<view class="_btn d-flex d-c-c" @click="payFreight">支付</view>
		</view>
		<!-- 免运费 首次满500才展示-->
		<view v-else
			class="last-btn d-flex "
		>
			<view class="text">
				<view class="t">
					运费
					<text >￥</text>
					<text >
						支付{{ dataInfo.freightAmount }}
					</text>
				</view>
				<view class="tt">
					商品总计
					<text style="color: #FF6500;">￥</text>
					<text style="font-size: 34rpx;font-weight: 500;color: #FF6500;">
					支付{{ dataInfo.orderForecastRealPayAmount }}
					</text>					
				</view>
			</view>
			<!-- 这里将来要修改为判断pre-pay<1的时候，显示 预先支付比例%，预先支付xx金额。-->
			<view class="_btn d-flex d-c-c" @click="payFreight">支付</view>
		</view>
		
	</view>
</template>

<script>
import _ from 'loadsh';
import { updateB2bPayStatus } from '../../apis/index.js';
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
			// 调用/order/create接口 
			// status=2无需微信支付
			// status!=2调用 /order/payFreight接口返回支付订单信息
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
																			
											// 支付成功后，调用后端接口更新订单状态为"已支付"
											console.log('[B2B支付] 调用后端更新订单状态, 订单号:', resp.orderNo);
											updateB2bPayStatus({orderNo: resp.orderNo}).then(updateRes => {
												console.log('[B2B支付] 订单状态更新成功:', updateRes);
																																											
												// 显示支付成功提示，3秒后跳转到"我的订单"页面
												uni.showToast({
													title: '支付成功',
													icon: 'success',
													duration: 3000
												});
												setTimeout(() => {
													// 跳转到"我的订单"页面
													uni.reLaunch({
														url: '/public/order/order'
													});
												}, 3000);
											}).catch(err => {
												console.error('[B2B支付] 订单状态更新失败:', err);
												// 即使更新失败，也跳转
												uni.showToast({
													title: '支付成功',
													icon: 'success',
													duration: 3000
												});
												setTimeout(() => {
													// 跳转到"我的订单"页面
													uni.reLaunch({
														url: '/public/order/order'
													});
												}, 3000);
											});
										},
										fail: function(err) {
											console.log('========================================');
											console.log('[B2B支付] ❌ 支付失败:', JSON.stringify(err));
											console.log('[B2B支付] errCode:', err.errCode);
											console.log('[B2B支付] errMsg:', err.errMsg);
											console.log('========================================');
											var errMsg = err.errMsg || '';
											var errCode = err.errCode || '';
											var title = (errCode === -2 || errMsg.indexOf('cancel') > -1)
												? '已取消支付'
												: ('支付失败[' + errCode + ']');
											uni.showModal({
												title: '支付提示',
												content: title + '\n' + errMsg,
												showCancel: false,
												success: () => {
													uni.redirectTo({
														url: '/public/order-detail/order-detail?id=' + resp.orderNo
													});
												}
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
