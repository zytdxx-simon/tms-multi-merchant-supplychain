<template>
	<view class="page-view">
		<view class="header-fixed">
			<view :style="{ height: `${settingInfo.statusBarHeight}px`}"></view>
			<view class="content-wrap base-flex-between" :style="{height: `${settingInfo.mainHeight}px`}">
				<view class="head-item left-item">
					<view class="left-action flex-center" :style="{height: `${settingInfo.mainHeight}px`}">
						<!-- <image src="/static/images/common/loadMore.png" class="icon"></image> -->
					</view>
				</view>
				<view class="head-item center-item">个人中心</view>
				<view class="head-item"></view>
			</view>
			<view class="action-wrap base-flex-between">
				<view class="left-box flex-center">
					<image :src="storeInfo.shopImage" mode="aspectFill" class="avatar"></image>
					<view>
						<view class="text1">{{ storeInfo.storeName }}</view>
						<view class="text2">{{ dataDesensitization(userInfo.phone) }}</view>
					</view>
				</view>
				<view class="right-box base-flex-between" @click="handlerInfo">
					<text class="text3">门店资料</text>
					<image class="icon1" src="/static/images/common/arrow.png" mode=""></image>
				</view>
			</view>
		</view>
		<view class="section-wrap">
			<view class="group-one-wrap">
				<view class="title-wrap flex-center">
					<view class="line"></view>
					<text class="text1">我的订单</text>
					<view class="line1"></view>
				</view>
				<view class="list-wrap base-flex-between">
					<view class="item-box" @click="handleOrder(0)">
						<image class="icon1" src="/static/images/common/ordericon1.png" mode=""></image>
						<text class="text1">全部订单</text>
					</view>
					<view class="item-box" style="position: relative;" @click="handleOrder(1)">
						<view
							v-if="forShipping && forShipping > 0"
							class="red-dot"
							style="position: absolute;
							background-color: red;
							border-radius: 12rpx;
							min-width: 8rpx;
							padding: 0 8rpx;
							color: #fff;
							right: -8rpx;
							top: -8rpx;
							line-height: 24rpx;
							font-size: 18rpx;"
						>
							{{ forShipping }}
						</view>
						<image class="icon1" src="/static/images/common/ordericon2.png" mode=""></image>
						<text class="text1">待配送</text>
					</view>
					<view class="item-box" style="position: relative;" @click="handleOrder(2)">
						<view
							v-if="toBeServed && toBeServed > 0"
							class="red-dot"
							style="position: absolute;
							background-color: red;
							border-radius: 12rpx;
							min-width: 8rpx;
							padding: 0 8rpx;
							color: #fff;
							right: -8rpx;
							top: -8rpx;
							line-height: 24rpx;
							font-size: 18rpx;"
						>
							{{ toBeServed }}
						</view>
						<image class="icon1" src="/static/images/common/ordericon3.png" mode=""></image>
						<text class="text1">待收货</text>
					</view>
					<view class="item-box" @click="handleOrder(3)">
						<image class="icon1" src="/static/images/common/ordericon4.png" mode=""></image>
						<text class="text1">已完成</text>
					</view>
				</view>
			</view>
			<!-- <view class="group-one-wrap group-two-wrap base-flex-between" style="margin-top: 30rpx;">
				<view class="title-wrap base-flex-between" @click="handlerReceive">
					<view class="flex-center">
						<view class="line"></view>
						<text class="text1">收货单</text>
					</view>
					<view class="right-box1">
						<view class="flex-center">
							<view class="circle" v-for="(item,i) in 3" :key="i"></view>
							<image src="/static/images/common/rightGray.png" class="icon1"></image>
						</view>
					</view>
					
				</view>
				
			</view> -->
			<view class="group-one-wrap" style="margin-top: 30rpx;">
				<!-- <view class="title-wrap flex-center">
					<view class="line"></view>
					<text class="text1">收货单</text>
					<view class="line1"></view>
				</view> -->
				<view class="list-wrap base-flex-between">
					<view class="item-box item-box1" @click="handle('address')">
						<view class="box1 flex-item-center">
							<image class="icon-a1" src="/static/images/common/action1.png" mode=""></image>
						</view>
						
						<text class="text1 text2">收货地址</text>
					</view>
					<!-- <view class="item-box item-box1" @click="freightTag = true">
						<view class="box1 flex-item-center">
							<image class="icon-a2" src="/static/images/common/action2.png" mode=""></image>
						</view>
						<text class="text1 text2">运费说明</text>
					</view> -->
					<view class="item-box item-box1" @click="openCustomerServiceChat">
						<view class="box1 flex-item-center">
							<image class="icon-a3" src="/static/images/common/action3.png" mode=""></image>
						</view>
						<text class="text1 text2">联系客服</text>
					</view>
					<view class="item-box item-box1" @click="handlerSetting">
						<view class="box1 flex-item-center">
							<image class="icon-a4" src="/static/images/common/action4.png" mode=""></image>
						</view>
						<text class="text1 text2">系统设置</text>
					</view>
				</view> 
			</view>
		</view>
		<!-- <u-popup v-model="freightTag" :mode="'bottom'" :closeable="true" :border-radius="'40'">
			<view class="pop">
				<view
					class="title"
					style="font-size: 32rpx;font-weight: 500;text-align: center;margin-bottom: 52rpx;"
				>
					说明
				</view>
				<view class="line4">① 当日截单前下单，预计最快次日12点送达</view>
				<view class="line4">
					② 单店当日累计订单金额满足条件时，原已支付的运费
					<text style="color: #FF822E;">将在订单完成后原路退还</text>
				</view>
				<view class="table" style="margin-top:48rpx ;">
					<view class="tr ee d-flex">
						<view class="td d-flex d-c-c">当日累计订单金额(元)</view>
						<view class="td d-flex d-c-c">运费(元)</view>
					</view>
					<view v-for="(item, index) in freightTemplate" :key="index" class="tr d-flex">
						<view class="td d-flex d-c-c">
							<block
								v-if="
									item.accruingAmountsFloor == 0 ||
										item.accruingAmountsCeiling == -1
								"
							>
								{{ item.freight == 0 ? '≥' : item.ceilingCondition }}
							</block>
							<block v-if="item.accruingAmountsFloor > 0">
								{{ `${item.accruingAmountsFloor}` }}
							</block>
							<block
								v-if="
									item.accruingAmountsFloor !== 0 &&
										item.accruingAmountsCeiling !== -1
								"
							>
								-
							</block>
							<block v-if="item.accruingAmountsCeiling > 0">
								{{ `${item.accruingAmountsCeiling}` }}
							</block>
						</view>
						<view class="td d-flex d-c-c">
							{{ item.freight == 0 ? '免运费' : item.freight }}
						</view>
					</view>
				</view>
			</view>
		</u-popup> -->
	</view>
</template>

<script>
	export default {
		data() {
			return {
				fixedWidth: null,
				settingInfo: {},
				scrollHeight: null,
				navStyle: '',
				fontColor: '',
				navOpacity: 0,
				navInpWid: '',
				navRemain: '',
				widRemain: '',
				scrollTop: 0,
				imgOpacity: 1,
				logo_block_width: 0,
				userInfo: {},
				loading: true,
				freightTemplate: [],
				freightTag: false,
				oa: true,
				bindTag: false,
				storeInfo: {},
				settingInfo: {},
				forShipping: 0,
				toBeServed: 0,
				tabbarHeight: 0,
				dataList: [],
				active: 'me',
				carNum4: 0
			};
		},
		computed: {
			isLogin() {
				return !this.$_.isEmpty(uni.getStorageSync('token'));
			}
		},
		//onLoad 生命周期函数前，加async/await,用此方法同步执行顺序
		async onLoad() {
			await this.$onLaunched;

			if (!this.isLogin) {
				uni.redirectTo({
					url: '/pages/login/login'
				});
			}
			this.getFreightTemplate();
			this.nav();
		},
		onReady() {

		},
		onShow() {
			this.getUserInfo();
			this.getRedDot();
			this.storeInfo = uni.getStorageSync('storeInfo');
			this.refresh();
		},
		onPullDownRefresh() {},
		onUnload() {},
		onReachBottom() {},
		methods: {
			refresh() {
				if (!uni.getStorageSync('storeInfo')) return;
				const data = {
					storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode
				};
				this.$apis.refresh(data).then(res => {
					if (res && res.effective.length > 0) {
						// this.dataList = res;
						let carNum1 = 0;
						res.effective.forEach(e => {
							carNum1 += e.goodsNum;
						});
						carNum1 = carNum1 > 999 ? 999 : carNum1;
						uni.setTabBarBadge({
							index: 2,
							text: carNum1.toString()
						});
					} else {
						wx.hideTabBarRedDot({
							index: 2
						});
					}
				});
			},
			getRedDot() {
				this.$apis.redDot().then(res => {
					if (res) {
						this.forShipping = res.forShipping;
						this.toBeServed = res.toBeServed;
					}
				});
			},

			getFreightTemplate() {
				this.$apis.freightTemplate().then(res => {
					if (res) {
						this.freightTemplate = res.reverse();
					}
				});
			},
			handlerSetting() {
				uni.navigateTo({
					url: '/public/setting/setting'
				});
			},
			handlerInfo() {
				uni.navigateTo({
					url: '/public/storeInfo/storeInfo'
				});
			},
			openCustomerServiceChat() {
				wx.openCustomerServiceChat({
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
				});
			},
			getUserInfo() {
				this.$apis.getInfo().then(res => {
					if (res) {
						this.loading = false;
						this.userInfo = res;
						uni.setStorageSync('userInfo', res);
						if (res.rolePermission != 3) {
							uni.redirectTo({
								url: '/public/application/application'
							});
						}
					}
				});
			},
			dataDesensitization(num) {
				var len = num.length;
				if (len && len > 4) {
					return num.substring(0, 3) + '****' + num.substring(len - 4, len);
				}
			},
			handlerReceive() {
				uni.navigateTo({
					url: '/public/receiving/receiving'
				});
			},
			nav() {
				let info = uni.getSystemInfoSync();
				let menuButtonInfo = uni.getMenuButtonBoundingClientRect();
				this.fixedWidth = menuButtonInfo.left + 'px';
				// 获取系统信息
				const systemInfo = uni.getSystemInfoSync();
				// 状态栏
				const statusBarHeight = systemInfo.statusBarHeight;
				// 胶囊高度
				const mainHeight =
					(menuButtonInfo.top - systemInfo.statusBarHeight) * 2 + menuButtonInfo.height;
				// 导航栏高度 = 状态栏到胶囊的间距（ 胶囊距上距离 - 状态栏高度 ）*2  +  胶囊高度  +  状态栏高度
				let navBarHeight =
					(menuButtonInfo.top - systemInfo.statusBarHeight) * 2 +
					menuButtonInfo.height +
					systemInfo.statusBarHeight;
				this.settingInfo = {
					statusBarHeight,
					mainHeight,
					navBarHeight
				};
				this.scrollHeight = info.screenHeight - statusBarHeight - mainHeight + 'px';
			},
			handle(t) {
				uni.navigateTo({
					url: `/public/${t}/${t}`
				});
			},
			handleOrder(index) {
				uni.navigateTo({
					url: `/public/order/order?status=${index}`
				});
			}
		}
	};
</script>
<style lang="scss" scoped>
	.header-fixed {
		width: 100%;
		background-color: $themeColor;
		overflow-x: hidden;

		.content-wrap {
			.head-item {
				width: 33.33333%;
			}

			.left-item {
				.left-action {
					padding: 0 32rpx;

					.icon {
						width: 40rpx;
						height: 32rpx;
					}
				}
			}

			.center-item {
				text-align: center;
				font-size: 36rpx;
				color: #fff;
			}
		}

		.action-wrap {
			padding: 40rpx 0 120rpx 62rpx;

			.left-box {
				.avatar {
					width: 92rpx;
					height: 92rpx;
					border-radius: 50%;
					margin-right: 24rpx;
				}

				.text1 {
					font-size: 32rpx;
					color: #fff;
					margin-bottom: 4rpx;
				}

				.text2 {
					font-size: 24rpx;
					color: #fff;
				}
			}

			.right-box {
				width: 244rpx;
				height: 52rpx;
				background: url(@/static/images/common/mendianBg.png) no-repeat;
				background-size: 100% 100%;
				padding: 0 40rpx 0 58rpx;

				position: relative;
				right: -20rpx;

				.text3 {
					font-size: 30rpx;
					color: #fefefe;
				}

				.icon1 {
					width: 14rpx;
					height: 22rpx;
				}
			}
		}
	}
	.section-wrap{
		position: relative;
		z-index: 5;
		padding: 0 30rpx;
		margin-top: -70rpx; 
		.group-one-wrap{
			width: 100%;
			height: 234rpx;
			background: url(@/static/images/common/kuangBg.png) no-repeat;
			background-size: 100% 100%;
			.title-wrap{
				position: relative;
				padding: 24rpx 10rpx 11rpx;
				.line{
					width: 8rpx;
						height: 29rpx;
						background-color: #0099ff;
						margin-right: 12rpx;
						border-radius: 4rpx;
				}
				.text1{
					font-size: 30rpx;
					color: #b7b7b7;
				}
				.line1 {
					position: absolute;
					left: 15rpx;
					bottom: 0;
					width: 660rpx;
					height: 1px;
					background-color: #e5e5e5;
					transform: translateY(0.3);
				}
				
			}
			.list-wrap{
				.item-box{
					display: flex;
					flex-direction: column;
					align-items: center;
					width: 160rpx;
					padding: 14rpx 0;
					.icon1{
						width: 75rpx;
						height: 75rpx;
					}
					.text1{
						font-size: 28rpx;
						color: #666666;
						margin-top: 8rpx;
					}
					.box1{
						width: 48rpx;
						height: 48rpx;
						.icon-a1{
							width: 47rpx;
							height: 43rpx;
						}
						.icon-a2{
							width: 44rpx;
							height: 40rpx;
						}
						.icon-a3{
							width: 46rpx;
							height: 38rpx;
						}
						.icon-a4{
							width: 39rpx;
							height: 45rpx;
						}
					}
				}
				.item-box1{
					padding-top: 30rpx;
					.text2{
						margin-top: 10rpx;
					}
				}
			}
		}
		.group-two-wrap{
			height: 80rpx;
			padding: 0 20rpx 0 10rpx;
			.title-wrap{
				height: 80rpx;
				padding: 0 20rpx 0 0;
				width: 100%;
				.right-box1{
					.circle{
						width: 4rpx;
						height: 4rpx;
						border-radius: 50%;
						background-color: #999999;
						margin-left: 6rpx;
					}
					.icon1{
						width: 12rpx;
						height: 20rpx;
						margin-left: 6rpx;
					}
				}
			}
		}
	}
</style>
