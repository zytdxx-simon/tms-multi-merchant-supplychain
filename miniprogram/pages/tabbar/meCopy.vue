<template>
	<view v-if="!loading" class="page">
		<view class="head-bg"></view>
		<view class="wrap1">
			<view class="outer1">
				<view class="block1">
					<view class="layer1">
						<view
							class="main1"
							:style="{ paddingTop: `${settingInfo.statusBarHeight}px` }"
						></view>
						<view class="main2" :style="'height:' + settingInfo.mainHeight + 'px;'">
							<text lines="1" class="word3">我的</text>
						</view>
					</view>
					<view class="layer2">
						<view class="section4">
							<image :src="storeInfo.shopImage" class="pic1"></image>
						</view>
						<view class="section5">
							<text lines="1" class="word4">{{ storeInfo.storeName }}</text>
							<view class="block2 d-flex d-c">
								<i
									class="iconfont icon-shouji"
									style="color: #fff; font-size: 40rpx; margin-right: 10rpx"
								></i>

								<text lines="1" class="info2">
									{{ dataDesensitization(userInfo.phone) }}
								</text>
							</view>
						</view>
						<view lines="1" class="info3 d-flex d-c" @click="handlerInfo">
							门店资料
							<i
								class="iconfont icon-youjiantou"
								style="color: #fff; font-size: 34rpx;"
							></i>
						</view>
					</view>
					<view
						:style="{ display: bindTag && userInfo.isAttention == 0 ? '' : 'none' }"
						class="layer3"
					>
						<view class="box1">
							<view class="outer2">
								<image
									src="../../static/images/common/logo.png"
									class="icon1"
								></image>
							</view>
							<view class="outer3">
								<text lines="1" class="txt2">福中旺</text>
								<text lines="1" class="info4">
									优惠价格抢鲜知，同行老板都已关注
								</text>
							</view>
							<button bindtap="onClick" class="outer4">
								<text lines="1" class="word5">立即关注</text>
							</button>
						</view>
						<official-account
							class="oa"
							@load="bindload"
							@error="binderror"
						></official-account>
					</view>
				</view>
			</view>
			<view :style="{ marginTop: bindTag ? '' : '40rpx' }" class="outer10">
				<text lines="1" class="word9">我的订单</text>
				<view class="bd4">
					<view class="wrap4-0">
						<view class="block3-0" @click="handleOrder(0)">
							<image
								class="main3-0"
								src="../../static/images/common/mine_1.png"
								mode=""
							></image>
							<text lines="1" class="word10-0">全部</text>
						</view>
					</view>
					<view class="wrap4-1">
						<view class="block3-1" style="position: relative;" @click="handleOrder(1)">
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
							<image
								class="main3-0"
								src="../../static/images/common/mine_2.png"
								mode=""
							></image>
							<text lines="1" class="word10-1">待配送</text>
						</view>
					</view>
					<view class="wrap4-2">
						<view class="block3-2" style="position: relative;" @click="handleOrder(2)">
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
							<image
								class="main3-0"
								src="../../static/images/common/mine_3.png"
								mode=""
							></image>
							<text lines="1" class="word10-2">待收货</text>
						</view>
					</view>
					<view class="wrap4-3">
						<view class="block3-3" @click="handleOrder(3)">
							<image
								class="main3-0"
								src="../../static/images/common/mine_4.png"
								mode=""
							></image>
							<text lines="1" class="word10-3">已完成</text>
						</view>
					</view>
				</view>
			</view>
			<view class="outer5">
				<view class="section7" @click="handlerReceive">
					<text lines="1" class="word6">收货单</text>
					<image
						style="width: 10rpx;
								height: 20rpx;"
						src="../../static/images/common/arrow2.png"
					></image>
				</view>
			</view>
			<view class="outer6">
				<view class="wrap2">
					<view class="bd2-0">
						<view class="outer7-0" @click="handle('address')">
							<image
								src="../../static/images/common/mine_5.png"
								class="label3-0"
								style="width: 40rpx;height: 40rpx;"
							></image>
							<text lines="1" class="word7-0">收货地址</text>
						</view>
					</view>
					<view class="bd2-1" @click="freightTag = true">
						<view class="outer7-1">
							<image
								src="../../static/images/common/mine_6.png"
								class="label3-1"
								style="width: 40rpx;height: 40rpx;"
							></image>
							<text lines="1" class="word7-1">运费说明</text>
						</view>
					</view>
					<view class="bd2-2" @click="openCustomerServiceChat">
						<view class="outer7-2">
							<image
								src="../../static/images/common/mine_7.png"
								class="label3-2"
								style="width: 40rpx;height: 40rpx;"
							></image>
							<text lines="1" class="word7-2">联系客服</text>
						</view>
					</view>
					<view class="bd2-3" @click="handlerSetting">
						<view class="outer7-3">
							<image
								src="../../static/images/common/mine_8.png"
								class="label3-3"
								style="width: 40rpx;height: 40rpx;"
							></image>
							<text lines="1" class="word7-3">设置</text>
						</view>
					</view>
				</view>
			</view>
		</view>
		<u-popup v-model="freightTag" :mode="'bottom'" :closeable="true" :border-radius="'40'">
			<view class="pop">
				<view
					class="title"
					style="font-size: 32rpx;font-weight: 500;text-align: center;margin-bottom: 52rpx;"
				>
					运费说明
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
		</u-popup>
		<!-- <lb-tabbar
			v-model="active"
			:active-color="'#FF822E'"
			@change="handleChange"
			@getTabbarHeight="getTabbarHeight"
		>
			<lb-tabbar-item
				v-for="item in tabbars"
				:key="item.name"
				:name="item.name"
				:icon="item.icon"
				:info="item.name == 'buycar' && carNum4 > 0 ? carNum4 : ''"
				icon-prefix="icon"
			>
				{{ item.text }}
			</lb-tabbar-item>
		</lb-tabbar> -->
	</view>
</template>

<script>
export default {
	data() {
		return {
			navH: 0,
			showIndexTip: true,
			// topbar
			totalHeight: '', // 总高度
			statusBarHeight: '', // 状态栏高度
			navBarHeight: 45, // 导航栏高度
			windowWidth: 375,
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
			tabbars: [
				{
					name: 'home',
					text: '首页',
					icon: 'shouye'
				},
				{
					name: 'shopping',
					text: '分类',
					icon: 'fenlei'
				},
				{
					name: 'buycar',
					text: '购物车',
					icon: 'gouwuche'
				},
				{
					name: 'me',
					text: '我的',
					icon: 'wode'
				}
			],
			carNum4: 0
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
	async onLoad() {
		await this.$onLaunched;

		if (!this.isLogin) {
			uni.redirectTo({
				url: '/pages/login/login'
			});
		}
		this.getFreightTemplate();
	},
	onReady() {
		this.nav();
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
		getTabbarHeight(e) {
			console.log('eeeeeeeee', e);
			this.tabbarHeight = e;
		},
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
		handleChange(e) {
			// if (e.name == this.active) return false;
			console.log('change::', e);
			// this.active = e.name;
			uni.switchTab({
				url: `/pages/tabbar/${e.name}`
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
		bindload(e) {
			console.log('bindload', e, 111);
			let status = e.detail.status;
			this.oa = status == 0 ? true : false;
			this.bindTag = true;
		},
		binderror(e) {
			console.log('binderror', e, 222);
			this.bindTag = false;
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
			console.log(info);
			// let menuButtonInfo = uni.getMenuButtonBoundingClientRect();
			// console.log(menuButtonInfo);
			this.statusBarHeight = info.statusBarHeight;
			this.navH = getApp().globalData.navHeight;
			// this.windowWidth = info.windowWidth;
			// this.navBarHeight =
			// 	menuButtonInfo.bottom -
			// 	info.statusBarHeight +
			// 	(menuButtonInfo.top - info.statusBarHeight) +
			// 	4;
			// this.windowWidth = menuButtonInfo.left;
			// this.widRemain = (info.windowWidth / 375) * 70;
			// this.navInpWid = menuButtonInfo.left - 70;
			// this.navRemain = this.windowWidth - this.widRemain;
			// this.totalHeight = this.statusBarHeight + this.navBarHeight;
			// this.logo_block_width = this.windowWidth - this.navInpWid - 10;
			// 获取系统信息
			const systemInfo = uni.getSystemInfoSync();
			// 获取胶囊按钮的位置
			const menuButtonInfo = uni.getMenuButtonBoundingClientRect();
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
.page {
	z-index: 1;
	position: relative;
	width: 750rpx;
	// height: 1334rpx;
	height: 100vh;
	background-color: rgba(255, 255, 255, 1);
	overflow: hidden;
	display: flex;
	flex-direction: column;
}
.wrap1 {
	z-index: auto;
	width: 750rpx;
	// height: 1334rpx;
	height: 100vh;
	display: flex;
	flex-direction: column;
}
.outer1 {
	z-index: 2;
	// height: 684rpx;
	// background: linear-gradient(180deg, #ff6c0a 0%, #ffa847 80%, rgba(255, 175, 78, 0) 100%);
	width: 750rpx;
	justify-content: flex-start;
	display: flex;
	flex-direction: column;
}

.head-bg {
	height: 684rpx;
	background: linear-gradient(180deg, #ff6c0a 0%, #ffa847 80%, rgba(255, 175, 78, 0) 100%);
	width: 750rpx;
	position: fixed;
	top: 0;
	left: 0;
	z-index: -1;
}
.block1 {
	z-index: auto;
	width: 750rpx;
	// height: 472rpx;
	display: flex;
	flex-direction: column;
}
.layer1 {
	z-index: 10;
	// height: 128rpx;
	width: 750rpx;
	display: flex;
	flex-direction: column;
}
.main1 {
	z-index: auto;
	width: 728rpx;
	// height: 28rpx;
	flex-direction: row;
	display: flex;
	// margin: 8rpx 0 0 12rpx;
}
.section1 {
	z-index: 28;
	width: 34rpx;
	height: 20rpx;
	margin-top: 2rpx;
	display: flex;
	flex-direction: column;
}
.word1 {
	z-index: 27;
	width: 80rpx;
	height: 28rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(3, 3, 3, 1);
	font-size: 24rpx;
	font-family: Helvetica;
	white-space: nowrap;
	line-height: 28rpx;
	margin-left: 6rpx;
}
.txt1 {
	z-index: 24;
	width: 98rpx;
	height: 28rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(3, 3, 3, 1);
	font-size: 24rpx;
	font-family: Helvetica;
	white-space: nowrap;
	line-height: 28rpx;
	text-align: center;
	margin-left: 152rpx;
}
.info1 {
	z-index: 22;
	width: 66rpx;
	height: 28rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(3, 3, 3, 1);
	font-size: 24rpx;
	font-family: Helvetica;
	white-space: nowrap;
	line-height: 28rpx;
	text-align: right;
	margin-left: 4rpx;
}
.label1 {
	z-index: 16;
	width: 54rpx;
	height: 24rpx;
	margin: 2rpx 0 0 6rpx;
}
.main2 {
	z-index: auto;
	width: 100%;
	height: 64rpx;
	flex-direction: row;
	display: flex;
	align-items: center;
	justify-content: center;
	// margin: 16rpx 0 0 94rpx;
}
.word3 {
	z-index: 49;
	width: 74rpx;
	height: 48rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(255, 255, 255, 1);
	font-size: 34rpx;
	letter-spacing: 3rpx;
	font-family: PingFangSC-Semibold;
	white-space: nowrap;
	line-height: 48rpx;
}
.img1 {
	z-index: 37;
	width: 174rpx;
	height: 64rpx;
	margin-left: 150rpx;
}
.layer2 {
	z-index: auto;
	width: 668rpx;
	height: 136rpx;
	flex-direction: row;
	display: flex;
	margin: 40rpx 0 0 44rpx;
}
.section4 {
	z-index: 91;
	position: relative;
	width: 144rpx;
	height: 144rpx;
	border: 4rpx solid rgba(255, 255, 255, 1);
	border-radius: 50%;
	overflow: hidden;
	// background: url(https://lanhu.oss-cn-beijing.aliyuncs.com/SketchPng6de85832b77d7766166f4db910a4dea072376d2e23626321c428365586d60812) -4rpx -4rpx
	// 	no-repeat;
	// background-size: 144rpx 144rpx;
	flex-shrink: 0;
	// display: flex;
	// flex-direction: column;
	margin: -4rpx 0 0 -4rpx;
}
.pic1 {
	z-index: 92;
	position: absolute;
	left: 0rpx;
	top: 0rpx;
	width: 136rpx;
	height: 136rpx;
}
.section5 {
	z-index: auto;
	width: 182rpx;
	height: 84rpx;
	display: flex;
	flex-direction: column;
	margin: 26rpx 0 0 28rpx;
}
.word4 {
	z-index: 7;
	width: 182rpx;
	height: 44rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(255, 255, 255, 1);
	font-size: 32rpx;
	font-family: PingFangSC-Semibold;
	white-space: nowrap;
	line-height: 44rpx;
	text-align: left;
}
.block2 {
	z-index: auto;
	width: 178rpx;
	height: 32rpx;
	margin-top: 8rpx;
	flex-direction: row;
	display: flex;
	justify-content: space-between;
}
.label2 {
	z-index: 3;
	width: 20rpx;
	height: 24rpx;
	margin-top: 4rpx;
}
.info2 {
	z-index: 8;
	width: 150rpx;
	height: 32rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(255, 255, 255, 0.8);
	font-size: 24rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 32rpx;
	text-align: right;
}
.info3 {
	z-index: 93;
	// width: 96rpx;
	height: 32rpx;
	display: flex;
	overflow-wrap: break-word;
	color: rgba(255, 255, 255, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 32rpx;
	text-align: right;
	margin: 78rpx 0 0 198rpx;
}
.section6 {
	z-index: 94;
	width: 12rpx;
	height: 22rpx;
	background-position: 0rpx -2rpx;
	background-size: 12rpx 24rpx;
	display: flex;
	flex-direction: column;
	margin: 84rpx 0 0 12rpx;
}
.layer3 {
	z-index: 101;
	height: 128rpx;
	border-radius: 12rpx;
	background-color: rgba(255, 255, 255, 1);
	box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
	align-self: center;
	margin-top: 40rpx;
	width: 702rpx;
	justify-content: center;
	align-items: flex-start;
	padding-left: 24rpx;
	display: flex;
	flex-direction: column;
	margin-bottom: 20rpx;
	position: relative;
	.oa {
		width: 100%;
		height: 128rpx;
		z-index: 111;
		position: absolute;
		top: -29rpx;
		left: -23rpx;
		opacity: 0;
	}
}
.box1 {
	z-index: auto;
	width: 638rpx;
	height: 80rpx;
	flex-direction: row;
	display: flex;
}
.outer2 {
	z-index: 109;
	position: relative;
	width: 80rpx;
	height: 80rpx;
	border-radius: 16rpx;
	overflow: hidden;
	// background: url(https://lanhu.oss-cn-beijing.aliyuncs.com/SketchPngd246294e514b5da5f49ded24243940b55167c6e0f5c86064a248b780078572ae)
	// 	100% no-repeat;
	display: flex;
	flex-direction: column;
}
.icon1 {
	z-index: 110;
	position: absolute;
	left: 0rpx;
	top: 0rpx;
	width: 80rpx;
	height: 80rpx;
}
.outer3 {
	z-index: auto;
	width: 384rpx;
	height: 78rpx;
	margin-left: 12rpx;
	display: flex;
	flex-direction: column;
}
.txt2 {
	z-index: 104;
	width: 84rpx;
	height: 40rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(51, 51, 51, 1);
	font-size: 28rpx;
	font-family: PingFangSC-Medium;
	white-space: nowrap;
	line-height: 40rpx;
	text-align: center;
	align-self: flex-start;
}
.info4 {
	z-index: 106;
	width: 384rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(153, 153, 153, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 4rpx;
}
.outer4 {
	z-index: 102;
	height: 56rpx;
	border-radius: 4rpx;
	background-color: rgba(255, 130, 46, 1);
	width: 136rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
	margin: 12rpx 0 0 26rpx;
}
.word5 {
	z-index: 103;
	width: 112rpx;
	height: 40rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(255, 255, 255, 1);
	font-size: 28rpx;
	font-family: PingFangSC-Semibold;
	white-space: nowrap;
	line-height: 40rpx;
	text-align: left;
}
.outer5 {
	z-index: 137;
	height: 80rpx;
	border-radius: 12rpx;
	background-color: rgba(255, 255, 255, 1);
	box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
	align-self: center;
	margin-top: 20rpx;
	width: 702rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.section7 {
	width: 654rpx;
	height: 40rpx;
	flex-direction: row;
	display: flex;
	align-items: center;
	justify-content: space-between;
}
.word6 {
	width: 84rpx;
	height: 40rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(51, 51, 51, 1);
	font-size: 28rpx;
	font-family: PingFangSC-Medium;
	white-space: nowrap;
	line-height: 40rpx;
	text-align: center;
}
.bd1 {
	z-index: 170;
	width: 12rpx;
	height: 22rpx;
	background-position: 0rpx -2rpx;
	background-size: 12rpx 24rpx;
	margin-top: 10rpx;
	display: flex;
	flex-direction: column;
}
.outer6 {
	z-index: 138;
	height: 168rpx;
	border-radius: 12rpx;
	background-color: rgba(255, 255, 255, 1);
	box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
	align-self: center;
	margin-top: 20rpx;
	width: 702rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.wrap2 {
	z-index: auto;
	width: 652rpx;
	height: 148rpx;
	flex-direction: row;
	display: flex;
	justify-content: space-between;
}
.bd2-0 {
	z-index: 139;
	height: 148rpx;
	border-radius: 8rpx;
	background-color: rgba(255, 255, 255, 1);
	margin-right: 4rpx;
	width: 160rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.outer7-0 {
	z-index: auto;
	width: 96rpx;
	height: 90rpx;
	display: flex;
	flex-direction: column;
}
.label3-0 {
	z-index: 142;
	width: 28rpx;
	height: 36rpx;
	align-self: center;
}
.word7-0 {
	z-index: 141;
	width: 96rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(153, 153, 153, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 20rpx;
}
.bd2-1 {
	z-index: 139;
	height: 148rpx;
	border-radius: 8rpx;
	background-color: rgba(255, 255, 255, 1);
	margin-right: 4rpx;
	width: 160rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.outer7-1 {
	z-index: auto;
	width: 96rpx;
	height: 90rpx;
	display: flex;
	flex-direction: column;
}
.label3-1 {
	z-index: 142;
	width: 28rpx;
	height: 36rpx;
	align-self: center;
}
.word7-1 {
	z-index: 141;
	width: 96rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(153, 153, 153, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 20rpx;
}
.bd2-2 {
	z-index: 139;
	height: 148rpx;
	border-radius: 8rpx;
	background-color: rgba(255, 255, 255, 1);
	margin-right: 4rpx;
	width: 160rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.outer7-2 {
	z-index: auto;
	width: 96rpx;
	height: 90rpx;
	display: flex;
	flex-direction: column;
}
.label3-2 {
	z-index: 142;
	width: 28rpx;
	height: 36rpx;
	align-self: center;
}
.word7-2 {
	z-index: 141;
	width: 96rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(153, 153, 153, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 20rpx;
}
.bd2-3 {
	z-index: 139;
	height: 148rpx;
	border-radius: 8rpx;
	background-color: rgba(255, 255, 255, 1);
	margin-right: 4rpx;
	width: 160rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.outer7-3 {
	z-index: auto;
	width: 96rpx;
	height: 90rpx;
	display: flex;
	flex-direction: column;
}
.label3-3 {
	z-index: 142;
	width: 28rpx;
	height: 36rpx;
	align-self: center;
}
.word7-3 {
	z-index: 141;
	width: 96rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(153, 153, 153, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 20rpx;
}
.outer8 {
	z-index: auto;
	width: 750rpx;
	height: 98rpx;
	margin-top: 204rpx;
	flex-direction: row;
	display: flex;
}
.section9 {
	z-index: auto;
	width: 36rpx;
	height: 58rpx;
	display: flex;
	flex-direction: column;
}
.word8 {
	z-index: 55;
	width: 36rpx;
	height: 18rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(153, 153, 153, 1);
	font-size: 18rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 18rpx;
	text-align: center;
	margin-top: 8rpx;
}
.bd3 {
	z-index: auto;
	width: 54rpx;
	height: 56rpx;
	display: flex;
	flex-direction: column;
}
.txt3 {
	z-index: 75;
	width: 54rpx;
	height: 18rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(153, 153, 153, 1);
	font-size: 18rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 18rpx;
	text-align: center;
	margin-top: 4rpx;
}
.layer5 {
	z-index: auto;
	width: 42rpx;
	height: 58rpx;
	display: flex;
	flex-direction: column;
}
.txt4 {
	z-index: 76;
	width: 36rpx;
	height: 18rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(51, 51, 51, 1);
	font-size: 18rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 18rpx;
	text-align: center;
	align-self: flex-start;
	margin-top: 6rpx;
}
.wrap3 {
	z-index: 97;
	height: 252rpx;
	border-radius: 12rpx;
	background-color: rgba(255, 255, 255, 1);
	box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
	width: 702rpx;
	justify-content: center;
	align-items: center;
	position: absolute;
	left: 24rpx;
	top: 492rpx;
	display: flex;
	flex-direction: column;
}
.outer10 {
	margin: 0 auto;
	width: 702rpx;
	height: 252rpx;
	padding: 20rpx 24rpx;
	display: flex;
	flex-direction: column;
	justify-content: center;
	align-items: center;
	background-color: rgba(255, 255, 255, 1);
	border-radius: 12rpx;
	box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
}
.word9 {
	z-index: 105;
	width: 112rpx;
	height: 40rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(51, 51, 51, 1);
	font-size: 28rpx;
	font-family: PingFangSC-Medium;
	white-space: nowrap;
	line-height: 40rpx;
	text-align: center;
	align-self: flex-start;
}
.bd4 {
	z-index: auto;
	width: 652rpx;
	height: 148rpx;
	margin-top: 20rpx;
	flex-direction: row;
	display: flex;
	justify-content: space-between;
}
.wrap4-0 {
	z-index: 98;
	height: 148rpx;
	border-radius: 8rpx;
	margin-right: 4rpx;
	width: 160rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.block3-0 {
	z-index: auto;
	width: 48rpx;
	height: 88rpx;
	display: flex;
	align-items: center;
	flex-direction: column;
}
.main3-0 {
	// z-index: 111;
	flex-shrink: 0;
	width: 54rpx;
	height: 54rpx;
	// background-size: 44rpx 44rpx;
	// display: flex;
	// flex-direction: column;
	// background-position: -2rpx -2rpx;
}
.word10-0 {
	z-index: 122;
	width: 72rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(102, 102, 102, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Medium;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 14rpx;
}
.wrap4-1 {
	z-index: 98;
	height: 148rpx;
	border-radius: 8rpx;
	margin-right: 4rpx;
	width: 160rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.block3-1 {
	z-index: auto;
	width: 48rpx;
	height: 88rpx;
	display: flex;
	align-items: center;
	flex-direction: column;
}
.main3-1 {
	z-index: 111;
	width: 40rpx;
	height: 40rpx;
	background-size: 44rpx 44rpx;
	display: flex;
	flex-direction: column;
	background-position: -2rpx -2rpx;
}
.word10-1 {
	z-index: 122;
	width: 72rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(102, 102, 102, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Medium;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 14rpx;
}
.wrap4-2 {
	z-index: 98;
	height: 148rpx;
	border-radius: 8rpx;
	margin-right: 4rpx;
	width: 160rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.block3-2 {
	z-index: auto;
	width: 48rpx;
	height: 88rpx;
	display: flex;
	align-items: center;
	flex-direction: column;
}
.main3-2 {
	z-index: 111;
	width: 40rpx;
	height: 40rpx;
	background-size: 44rpx 44rpx;
	display: flex;
	flex-direction: column;
	background-position: -2rpx -2rpx;
}
.word10-2 {
	z-index: 122;
	width: 72rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(102, 102, 102, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Medium;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 14rpx;
}
.wrap4-3 {
	z-index: 98;
	height: 148rpx;
	border-radius: 8rpx;
	margin-right: 4rpx;
	width: 160rpx;
	justify-content: center;
	align-items: center;
	display: flex;
	flex-direction: column;
}
.block3-3 {
	z-index: auto;
	width: 48rpx;
	height: 88rpx;
	display: flex;
	align-items: center;
	flex-direction: column;
}
.main3-3 {
	z-index: 111;
	width: 40rpx;
	height: 40rpx;
	background-size: 44rpx 44rpx;
	display: flex;
	flex-direction: column;
	background-position: -2rpx -2rpx;
}
.word10-3 {
	z-index: 122;
	width: 72rpx;
	height: 34rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(102, 102, 102, 1);
	font-size: 24rpx;
	font-family: PingFangSC-Medium;
	white-space: nowrap;
	line-height: 34rpx;
	text-align: center;
	margin-top: 14rpx;
}
.group1 {
	z-index: auto;
	width: 38rpx;
	height: 56rpx;
	display: flex;
	flex-direction: column;
}
.word11 {
	z-index: 65;
	width: 36rpx;
	height: 18rpx;
	display: block;
	overflow-wrap: break-word;
	color: rgba(153, 153, 153, 1);
	font-size: 18rpx;
	font-family: PingFangSC-Regular;
	white-space: nowrap;
	line-height: 18rpx;
	text-align: center;
	align-self: flex-start;
	margin-top: 4rpx;
}
.pop {
	width: 750rpx;
	height: 920rpx;
	background: #ffffff;
	border-radius: 40rpx 40rpx 0rpx 0rpx;
	padding: 40rpx 44rpx 80rpx 44rpx;
	.line4 {
		font-size: 26rpx;

		font-weight: 400;
		color: #333333;
		line-height: 44rpx;
	}
	.table {
		width: 664rpx;
		border-left: 2rpx solid #ddd;
		border-bottom: 2rpx solid #ddd;
		.ee {
			background: #eeeeee;
		}
		.f9 {
			background: #f9f9f9;
		}
		.tr {
			.td {
				height: 72rpx;
				border-top: 2rpx solid #ddd;
				border-right: 2rpx solid #ddd;
				flex: 1;
				font-size: 26rpx;
				color: #333333;
			}
		}
	}
}
</style>
