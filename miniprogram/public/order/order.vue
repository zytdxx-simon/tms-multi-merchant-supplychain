<template>
	<view class="warp">
		<view class="tab-box">
			<u-tabs
				:list="firstList"
				:active-color="'#FFA525'"
				:current="currentTab"
				:item-width="'176'"
				@change="change"
			></u-tabs>
		</view>
		<view class="line"></view>
		<view v-if="rows && rows.length > 0" class="list">
			<view
				v-for="(item, index) in rows"
				:key="index"
				class="group"
				@click="handlerDetail(item.orderNo)"
			>
				<view class="status">
					<!-- 1待支付 2已支付运费 3已截单 4待送达 5已完成 6已取消 -->
					{{
						item.status == 1
							? '待支付'
							: item.status == 2
							? '已支付'
							: item.status == 3
							? '待配送'
							: item.status == 4
							? '待收货'
							: item.status == 5
							? '已完成'
							: item.status == 6
							? '已取消'
							: item.status == 7
							? '已校核'
							: ''
					}}
				</view>
				<view class="line1" style="margin-bottom: 24rpx;">
					订单编号：
					<text style="font-size: 24rpx;">
						{{
							item.orderNo.substring(0, 4) +
								'***' +
								item.orderNo.substring(16, item.orderNo.length)
						}}
					</text>
					<text
						@click.stop="copy(item.orderNo)"
						style="font-size: 24rpx;font-weight: 400;color: #299FFF;"
					>
						{{ `   复制` }}
					</text>
				</view>
				<view class="line2" style="margin-bottom: 24rpx;">
					<view class="good-list d-flex d-c-b">
						<view class="d-flex d-c">
							<view
								class="d-flex d-c"
								v-for="(it, ind) in item.orderGoodsSimpleDTO.goodsImgList"
								:key="ind"
							>
								<image :src="it" mode=""></image>
								<view
									v-if="item.orderGoodsSimpleDTO.goodsImgList.length == 1"
									class="good-info d-flex f-d "
								>
									<view class="name">
										{{ item.orderGoodsSimpleDTO.goodsName }}
									</view>
									<view class="sku">
										规格：{{ item.orderGoodsSimpleDTO.specification }} 数量：{{
											item.orderGoodsSimpleDTO.goodsNum +
												item.orderGoodsSimpleDTO.sellUnit
										}}
									</view>
									<view class="price">
										{{
											`￥${item.orderGoodsSimpleDTO.salePrice}/${
												item.orderGoodsSimpleDTO.sellUnit
											}`
										}}
									</view>
								</view>
							</view>
						</view>
						<view class="icon d-flex d-c">
							<view class="tips" style="color: #999999;">
								<view class="">
									{{
										item.orderGoodsSimpleDTO.goodsStatusCopy
											? item.orderGoodsSimpleDTO.goodsStatusCopy
											: ''
									}}
								</view>
								<view class="">
									{{
										item.orderGoodsSimpleDTO.goodsCount > 1
											? `共${item.orderGoodsSimpleDTO.goodsCount +
													item.orderGoodsSimpleDTO.sellUnit}件`
											: ''
									}}
								</view>
							</view>
							<u-icon
								name="arrow-right"
								color="rgba(0, 0, 0, 0.9);"
								size="34"
							></u-icon>
						</view>
					</view>
				</view>

				<view
					class="line3"
					style="width: 100%; height: 2rpx;background-color: rgba(0,0,0,0.1);margin-bottom: 16rpx;"
				></view>

				<view class="" style="text-align: right;">
					<text style="font-size: 24rpx;color: #999999;margin-right: 10rpx;">
						
					</text>
					<text>
						<text style="font-size: 24rpx;color: #666;">实付款:</text>
						<text
							style="font-size: 28rpx;
font-family: PingFangSC-Semibold, PingFang SC;
font-weight: 600;
color: #FF822E;"
						>
							￥{{ item.realPayAmount }}
						</text>
					</text>
				</view>

				<view
					v-if="item.status != 6 && item.status != 1 && item.tallySheetCode"
					class="btn-box d-flex "
					style="width: 100%;justify-content: flex-end;"
				>
					<!-- <view class="btn1 d-flex d-c-c" @click.stop="handlerTsc(item.tallySheetCode)">
						查看收货单
					</view> -->
				</view>

				<view
					v-else-if="item.status == 1 || item.status == 2"
					class="btn-box d-flex "
					style="width: 100%;justify-content: flex-end;"
				>
					<view
						v-if="item.status == 1"
						class="d-flex d-c-c"
						style="width: 304rpx;height: 52rpx;background: #F6F6F6;color: #666666;margin-right: 34rpx;border-radius: 10rpx;font-size: 24rpx;"
					>
						{{ item.dayTime[0] + ':' + item.dayTime[1] }} 后将自动取消订单
					</view>
					<view
						class="btn1  d-flex d-c-c"
						style="padding:10rpx 32rpx ;border: 2rpx solid #DDDDDD;color: #666666;;background-color: #FFFFFF;flex-shrink: 0;"
						@click.stop="cancel(item.orderNo, item.page)"
					>
						取消订单
					</view>
					<view
						v-if="item.status == 1"
						class="btn1  d-flex d-c-c"
						style="margin-left: 12rpx;padding:10rpx 32rpx ;flex-shrink: 0;"
						@click.stop="payFreight(item.orderNo)"
					>
						支付订单
					</view>
				</view>
			</view>
		</view>

		<view v-else class="empty d-flex f-d d-c-c">
			<image
				src="../../static/images/common/f_empty.png"
				mode=""
				style="width: 212rpx;height: 182rpx;margin-top: 400rpx;"
			></image>
			<text style="margin-top: 40rpx;">未发现当前门店的订单</text>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			currentTab: 0,
			pageNo: 1,
			firstList: [
				{
					id: '',
					name: '全部'
				},
				{
					id: 4,
					name: '待配送'
				},
				{
					id: 4,
					name: '待收货'
				},
				{
					id: 5,
					name: '已完成'
				}
			],
			rows: []
		};
	},
	onLoad(options) {
		console.log(options);
		if (options) {
			this.currentTab = options.status * 1 || 0;
		} else {
			this.currentTab = 0;
		}
	},
	onShow() {
		this.getOrderList();
	},
	onPullDownRefresh() {
		this.pageNo = 1;
		this.rows = [];
		this.getOrderList();
	},
	onReachBottom() {
		this.getOrderList();
	},
	onHide() {
		clearInterval(this.temp);
	},
	methods: {
		pollDetail(id, page) {
			wx.showLoading();
			let status = 0;
			switch (this.currentTab) {
				case 0:
					status = '';
					break;
				case 1:
					status = 3;
					break;
				case 2:
					status = 4;
					break;
				case 3:
					status = 5;
					break;
			}
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				status,
				pageNo: page,
				pageSize: 10
			};
			this.$apis.orderList(data).then(res => {
				const list = res.rows;
				list.forEach(temp => {
					if (temp.orderNo == id) {
						if (temp.status == 6) {
							const el = temp;
							this.rows.forEach(e => {
								if (e.orderNo == id) {
									e.status = 6;
								}
							});
							wx.hideLoading();
						} else {
							setTimeout(() => {
								this.pollDetail(id, page);
							}, 1500);
						}
					}
				});
				// if (res.orderInfo.status == 6) {
				// 	// this.payload = res;
				// 	const el = 1;
				// 	this.rows.forEach(e => {
				// 		if (e.orderNo == id) {
				// 			e = el;
				// 		}
				// 	});
				// 	wx.hideLoading();
				// } else {
				// 	setTimeout(() => {
				// 		this.pollDetail(id);
				// 	}, 1500);
				// }
			});
		},
		handlerDetail(id) {
			uni.navigateTo({
				url: '/public/order-detail/order-detail?id=' + id
			});
		},
		handlerTsc(id) {
			uni.navigateTo({
				url: '/public/receiving/receiving?id=' + id
			});
		},
		cancel(id, page) {
			const that = this;
			uni.showModal({
				title: '提示',
				content: '是否确认取消订单',
				success: function(res) {
					if (res.confirm) {
						const data = {
							orderNo: id
						};
						wx.showLoading({
							title: '加载中'
						});
						that.$apis.orderCancel(data).then(res => {
							that.pollDetail(id, page);
						});
					} else if (res.cancel) {
						console.log('用户点击取消');
					}
				}
			});
		},
		payFreight(orderNo) {
			const that = this;
			wx.showLoading();
			const data = {
				orderNo: orderNo
			};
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
							uni.showToast({
								title: '支付成功',
								icon: 'success',
								duration: 3000
							});
							setTimeout(() => {
								that.pageNo = 1;
								that.rows = [];
								that.getOrderList();
							}, 2000);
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
		dateToTimestamp(dateStr) {
			if (!dateStr) {
				return '';
			}
			let newDataStr = dateStr.replace(/\.|\-/g, '/');
			let date = new Date(newDataStr);
			let timestamp = date.getTime() + 10 * 60 * 1000;
			return timestamp;
		},
		timer(list) {
			//页面多个定时器 //主要逻辑都在这页面更新
			let _that = this;
			this.temp = setInterval(() => {
				list.forEach((item, index) => {
					if (item.status == 1) {
						item.dayTime = _that.countDownFun(_that.dateToTimestamp(item.createTime));
						// this.$set(
						// 	item,
						// 	'dayTime',
						// 	_that.countDownFun(_that.dateToTimestamp(item.createTime))
						// );
					}
					// item.dayTime = countDownFun(item.endAt);
					// console.log(this.temp, '6');
				});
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
				return [minute, second];
			} else {
				return ['00', '00'];
			}
		},
		getOrderList() {
			if (!uni.getStorageSync('storeInfo')) return;
			let status = 0;
			switch (this.currentTab) {
				case 0:
					status = '';
					break;
				case 1:
					status = 3;
					break;
				case 2:
					status = 4;
					break;
				case 3:
					status = 5;
					break;
			}
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				status,
				pageNo: this.pageNo,
				pageSize: 10
			};
			this.$apis
				.orderList(data)
				.then(res => {
					uni.stopPullDownRefresh();
					if (res) {
						let rows = res.rows;
						if (res.rows.length > 0) {
							rows.forEach(e => {
								this.$set(e, 'page', this.pageNo);
							});
							this.pageNo++;
							rows = this.rows.concat(rows);
							this.rows = rows;
						}
						let totalCount = 0;
						this.rows.forEach(e => {
							this.$set(e, 'dayTime', ['00', '00']);
							// e.orderGoodsSimpleDTO.forEach(res => {
							// 	totalCount += res.goodsNum;
							// });
						});
						// this.$set(e, 'totalCount', totalCount);
						// res.rows[0].status = 1;
						this.timer(res.rows);
					}
				})
				.catch(err => {
					uni.stopPullDownRefresh();
				});
		},
		change(index) {
			this.currentTab = index;
			this.pageNo = 1;
			this.rows = [];
			this.getOrderList();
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
	width: 100vw;
	height: 100vh;
	.tab-box {
		// height: 100rpx;
		padding: 10rpx 24rpx;
	}
	.line {
		width: 100vw;
		height: 2rpx;
		background: rgba($color: #000000, $alpha: 0.1);
	}
	.list {
		padding: 24rpx;
		.group {
			padding: 16rpx;
			width: 702rpx;
			height: auto;
			background: #ffffff;
			border-radius: 8rpx;
			box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
			position: relative;
			margin-bottom: 20rpx;
			.status {
				position: absolute;
				right: 20rpx;
				top: 20rpx;
			}
			.btn {
				position: absolute;
				right: 20rpx;
				bottom: 20rpx;
				// width: 160rpx;
				line-height: 32rpx;
				font-size: 24rpx;
				padding: 10rpx 20rpx;
				height: 52rpx;
				background: #ff822e;
				border-radius: 42rpx;
				color: #fff;
			}
			.btn-box {
				margin-top: 20rpx;
				margin-bottom: 20rpx;
				// position: absolute;
				// // right: 20rpx;
				// bottom: 20rpx;
			}
			.btn1 {
				line-height: 32rpx;
				font-size: 24rpx;
				padding: 10rpx 20rpx;
				height: 52rpx;
				background: #ff822e;
				border-radius: 42rpx;
				color: #fff;
			}
			.good-list {
				image {
					width: 160rpx;
					height: 160rpx;
					border-radius: 10rpx;
					margin-right: 16rpx;
				}
				.good-info {
					.name {
						font-size: 26rpx;
						font-weight: 400;
						color: #333333;
						line-height: 36rpx;
						margin-bottom: 16rpx;
					}
					.sku {
						font-size: 24rpx;
						font-weight: 400;
						color: #999999;
						line-height: 24rpx;
						margin-bottom: 16rpx;
					}
					.price {
						font-size: 24rpx;
						font-weight: 400;
						color: #333333;
						line-height: 32rpx;
					}
				}
				.icon {
				}
			}
		}
	}
}
</style>
