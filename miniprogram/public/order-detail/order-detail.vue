<template>
	<view class="warp">
		<view :class="payload.orderInfo.status == 6 ? 'headA' : 'headF'">
			<view v-if="payload.orderInfo.status == 1" class="d-flex d-c">
				<image src="../../static/images/common/waitpay.png" mode=""></image>
				<text>{{ endTime }}后将自动取消订单，请尽快支付</text>
			</view>
			<view v-if="payload.orderInfo.status == 2" class="d-flex d-c">
				<image src="../../static/images/common/finshed_icon.png" mode=""></image>
				<text>
					<!-- {{
						payload.orderInfo.freightAmount > 0
							? '您已支付，请耐心等待'
							: '购买满500元，已为您减免运费。'
					}} -->
					您已支付/确认订单，请耐心等待
				</text>
			</view>
			<view v-if="payload.orderInfo.status == 3" class="d-flex d-c">
				<image src="../../static/images/common/mine_66.png" mode=""></image>
				<text>平台已截单，正在为您整理商品</text>
			</view>
			<view v-if="payload.orderInfo.status == 4" class="d-flex d-c">
				<image src="../../static/images/common/mine_3.png" mode=""></image>
				<text>商品正在快马加鞭赶来，请保持收件人联系方式畅通</text>
			</view>
			<view v-if="payload.orderInfo.status == 5" class="d-flex d-c">
				<image src="../../static/images/common/mine_4.png" mode=""></image>
				<text>订单已完成，祝您生意兴隆</text>
			</view>
			<view v-if="payload.orderInfo.status == 6" class="d-flex d-c">
				<image src="../../static/images/common/closed.png" mode=""></image>
				<text>订单已关闭</text>
			</view>
		</view>
		<view class="header">
			<view class="store-name" style="margin-bottom: 20rpx;">{{ storeInfo.storeName }}</view>
			<view class="store-add" style="margin-bottom: 16rpx;">{{ storeInfo.address }}</view>
			<view class="store-info">
				{{ `${storeInfo.contactName}  ${storeInfo.contactPhone}` }}
			</view>
			<image src="../../static/images/common/address_line.png" mode=""></image>
		</view>

		<view class="goods-list">
			<view
				v-for="(item, index) in payload.orderGoodsList"
				:key="index"
				class="goods d-flex d-c"
			>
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
				<view class="total">小计：￥{{ item.forecastRealPayAmount }}</view>
			</view>
			<view class="line"></view>
		</view>

		<view class="order-info">
			<view class="line1 d-flex d-c-b">
				<view class="label">商品总计</view>
				<view class="price">￥{{ payload.orderInfo.orderAmount }}</view>
			</view>
			<view v-if="payload.orderInfo.discountAmount > 0" class="line1 d-flex d-c-b">
				<view class="label">活动优惠</view>
				<view class="price" style="color: #FF822E;">
					-￥{{ payload.orderInfo.discountAmount }}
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
					￥{{ payload.orderInfo.realPayAmount }}
				</view>
			</view>
			<view class="line" style="margin-bottom:22rpx ;"></view>
			<view class="line1 d-flex d-c-b">
				<view class="label">运费</view>
				<view class="price">￥{{ payload.orderInfo.freightAmount }}</view>
			</view>
		</view>

		<view class="payway ">
			<view class="d-flex d-c-b" style="margin-bottom: 24rpx;">
				<view class="label">订单编号</view>
				<view class="">
					{{ payload.orderInfo.orderNo }}
					<text
						@click="copy(payload.orderInfo.orderNo)"
						style="font-size: 24rpx;font-weight: 400;color: #299FFF;"
					>
						{{ `   复制` }}
					</text>
				</view>
			</view>
			<view class="d-flex d-c-b" style="margin-bottom: 24rpx;">
				<view class="label">创建时间</view>
				<view class="">{{ payload.orderInfo.createTime }}</view>
			</view>
			<view class="d-flex d-c-b" style="margin-bottom: 24rpx;">
				<view class="label">送达时间</view>
				<view class="">
					{{ payload.orderInfo.deliveryTime ? payload.orderInfo.deliveryTime : '-' }}
				</view>
			</view>
			<view class="d-flex d-c-b" style="margin-bottom: 24rpx;">
				<view class="label">完成时间</view>
				<view class="">
					{{ payload.orderInfo.completeTime ? payload.orderInfo.completeTime : '-' }}
				</view>
			</view>
			<!-- <view class="d-flex d-c-b" style="margin-bottom: 24rpx;">
				<view class="label">支付方式</view>
				<view class="">货到付款</view>
			</view> -->
			<view class="d-flex d-c-b" style="margin-bottom: 0rpx;">
				<view class="label">备注</view>
				<view class="">{{ payload.orderInfo.remark }}</view>
			</view>
		</view>
		<!-- 占位拉高 -->
		<view style="height: 300rpx;background-color: #fff;"></view>
		<view class="pos">
			<view
				v-if="payload.orderInfo.status == 5 || payload.orderInfo.status == 4"
				class="d-flex d-c d-end"
				style="padding-top:20rpx;"
			>
				<view class="b" @click="openCustomerServiceChat">联系客服</view>
				<!-- <view class="h" @click="handlerTsc(payload.orderInfo.tallySheetCode)">
					查看收货单
				</view> -->
			</view>
			<view
				v-if="payload.orderInfo.status == 2"
				class="d-flex d-c d-end"
				style="padding-top:20rpx;"
			>
				<view class="b" @click="cancel(payload.orderInfo.orderNo)">取消订单</view>
				<view class="b" @click="openCustomerServiceChat">联系客服</view>
			</view>
			<view
				v-if="payload.orderInfo.status == 1"
				style="padding-top:20rpx;"
				class="d-flex d-c d-end"
			>
				<view class="b" @click="cancel(payload.orderInfo.orderNo)">取消订单</view>
				<view class="h" @click="payFreight(payload.orderInfo.orderNo)">支付</view>
			</view>
			<view
				v-if="payload.orderInfo.status == 6 || payload.orderInfo.status == 3"
				style="padding-top:20rpx;"
				class="d-flex d-c d-end"
			>
				<view class="h" @click="openCustomerServiceChat">联系客服</view>
			</view>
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
		this.dataInfo = _.cloneDeep(getApp().globalData.dataInfo);
		getApp().globalData.dataInfo = null;
		// this.orderNo = '20220213558694680428546';
		this.orderNo = options && options.id;
		// this.getStroeDetail();
		this.getDetail();
	},
	data() {
		return {
			dataInfo: null,
			storeDetail: null,
			payload: {},
			endTime: '',
			temp: null
		};
	},
	computed: {
		storeInfo() {
			return uni.getStorageSync('storeInfo');
		}
	},
	methods: {
		pollDetail() {
			wx.showLoading();
			const data = {
				orderNo: this.orderNo
			};
			this.$apis.orderDetail(data).then(res => {
				if (res.orderInfo.status == 6) {
					this.payload = res;
					wx.hideLoading();
				} else {
					setTimeout(() => {
						this.pollDetail();
					}, 1500);
				}
			});
		},
		handlerTsc(id) {
			uni.navigateTo({
				url: '/public/receiving/receiving?id=' + id
			});
		},
		dateToTimestamp(dateStr) {
			if (!dateStr) {
				return '';
			}
			let newDataStr = dateStr.replace(/\.|\-/g, '/');
			let date = new Date(newDataStr);
			let timestamp = date.getTime() + 10 * 60 * 1000;
			return timestamp;
		},
		timer(time) {
			//页面多个定时器 //主要逻辑都在这页面更新
			let _that = this;
			this.temp = setInterval(() => {
				_that.countDownFun(_that.dateToTimestamp(time));
			}, 1000);
		},
		countDownFun(time) {
			time--;
			let nowTime = new Date().getTime(); //现在时间
			console.log(nowTime, time, nowTime < time);
			if (nowTime <= time) {
				//获取时间差
				let timediff = Math.round((time - nowTime) / 1000);
				//获取还剩多少天
				let day = parseInt(timediff / 3600 / 24);
				//获取还剩多少小时
				let hour = parseInt((timediff / 3600) % 24);
				//获取还剩多少分钟
				let minute =
					parseInt((timediff / 60) % 60) < 10
						? '0' + parseInt((timediff / 60) % 60)
						: parseInt((timediff / 60) % 60);
				//获取还剩多少秒
				let second = timediff % 60 < 10 ? '0' + (timediff % 60) : timediff % 60;
				// return day + '天' + hour + '小时' + minute + '分' + second + '秒';
				// return [minute, second];
				this.endTime = `${minute}:${second}`;
			} else {
				this.endTime = `${'00'}:${'00'}`;
				// return ['00', '00'];
			}
		},
		openCustomerServiceChat() {
			/* wx.openCustomerServiceChat({
				extInfo: {
					url: 'https://work.weixin.qq.com/kfid/kfc71cdb121ae7d978d'
				},
				corpId: 'ww7c5ac1ae46651fa4',
				success(res) {
					console.log('openCustomerServiceChat-suc', res);
				},
				fail(res) {
					console.log('openCustomerServiceChat-err', res);
				}
			}); */
			
			  wx.makePhoneCall({
				phoneNumber: "4001106670", //拨打400电话
				success: function () {
				  console.log("拨打电话成功！")
				},
				fail: function () {
				  console.log("拨打电话失败！")
				}
			  });			   
		},
		cancel(id) {
			const that = this;
			uni.showModal({
				title: '提示',
				content: '是否确认取消订单',
				success: function(res) {
					if (res.confirm) {
						const data = {
							orderNo: id
						};
						wx.showLoading();
						that.$apis.orderCancel(data).then(res => {
							that.pollDetail();
						});
					} else if (res.cancel) {
						console.log('用户点击取消');
					}
				}
			});
		},
		payFreight(orderNo) {
			wx.showLoading();
			const that = this;
			const data = {
				orderNo: orderNo
			};
			this.$apis.payFreight(data).then(res => {
				wx.hideLoading();
				if (res) {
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
							console.log('[B2B支付] 调用后端更新订单状态, 订单号:', orderNo);
							updateB2bPayStatus({orderNo: orderNo}).then(updateRes => {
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
								showCancel: false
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
		},
		getDetail() {
			const data = {
				orderNo: this.orderNo
			};
			this.$apis.orderDetail(data).then(res => {
				this.payload = res;
				if (this.payload.orderInfo.status == 1) {
					this.timer(res.orderInfo.createTime);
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
		},
		copy(data) {
			uni.setClipboardData({
				data,
				success: function() {
					uni.showToast({
						title: '复制成功',
						icon: 'none',
						duration: 3000
					});
				}
			});
		}
	}
};
</script>

<style lang="scss">
.warp {
	width: 100%;
	// height: 100vh;
	background: #f6f6f6;
	// padding-bottom: 300rpx;
	// margin-bottom: 300rpx;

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
					font-size: 26rpx;
					line-height: 36rpx;
					margin-bottom: 16rpx;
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
		// margin-bottom: 100rpx;
	}
	.pos {
		position: fixed;
		bottom: 0rpx;
		// padding-bottom: 40rpx;
		width: 100%;
		height: 140rpx;
		background: #ffffff;
		border-top: 2rpx solid #ddd;
		padding-right: 24rpx;
		padding-bottom: 50rpx;
		.b {
			width: 232rpx;
			height: 64rpx;
			border-radius: 42rpx;
			border: 2rpx solid #dddddd;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 32rpx;
			font-weight: 400;
			color: #666666;
			margin-right: 16rpx;
		}
		.h {
			width: 232rpx;
			height: 64rpx;
			background: #ff822e;
			border-radius: 42rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 32rpx;
			font-weight: 400;
			color: #ffffff;
		}
	}
	.top_ {
		width: 750rpx;
		height: 76rpx;
		padding: 18rpx 24rpx;
		text-align: right;
		background: rgba(255, 242, 234, 0.95);
	}
	.last-btn {
		height: calc(20rpx + env(safe-area-inset-bottom) / 2+100rpx);
		background: #ffffff;
		border-top: 2rpx solid #999;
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
.headF {
	width: 100%;
	height: 112rpx;
	background: linear-gradient(90deg, #ffb85b 0%, #ff822e 100%);
	padding: 30rpx 24rpx;
	image {
		width: 52rpx;
		height: 52rpx;
		margin-right: 20rpx;
	}
	text {
		font-size: 28rpx;
		font-weight: 500;
		color: #ffffff;
	}
}
.headA {
	width: 100%;
	height: 112rpx;
	background: linear-gradient(90deg, #e3e3e3 0%, #d7d7d7 100%);
	padding: 30rpx 24rpx;
	image {
		width: 52rpx;
		height: 52rpx;
		margin-right: 20rpx;
	}
	text {
		font-size: 28rpx;
		font-weight: 500;

		color: #333333;
	}
}
.d-end {
	justify-content: flex-end;
}
</style>
