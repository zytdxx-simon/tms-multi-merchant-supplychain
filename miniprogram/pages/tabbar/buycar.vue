<template>
	<view class="warp">
		<view class="header-fixed">
			<view :style="{ height: `${settingInfo.statusBarHeight}px`}"></view>
			<view class="content-wrap" :style="{height: `${settingInfo.mainHeight}px`,width:`${fixedWidth}`}">
				<view class="address d-flex d-c"
					style="font-size: 30rpx; font-weight: 500; color: #fefefe;flex-shrink: 0;">
					<image src="/static/images/common/cartWrite.png" mode=""
						style="width: 40rpx;height:35rpx; margin-right: 10rpx"></image>
					购物车
				</view>
		
			</view>
		</view>
		<view :style="{ height: `${settingInfo.statusBarHeight}px`}"></view>
		<view :style="{height: `${settingInfo.mainHeight}px`}"></view>
		<view class="header d-flex d-c-b">
			<view class="address d-flex">
				<i
					class="iconfont icon-dizhi"
					style="color: #000;font-size: 28rpx;margin-right: 12rpx;"
				></i>
				送至：{{ storeInfo.address }}
			</view>
			<view class="store-name">{{ storeInfo.storeName }}</view>
		</view>

		<view
			v-if="!dataList.effective || (dataList.effective && dataList.effective.length == 0)"
			class="empty d-flex f-d d-c-c"
		>
			<image src="../../static/images/common/f_empty.png" mode=""></image>
			<view class="h3">购物车居然是空的~</view>
			<view class="btn_1 d-flex d-c-c" @click="handlerIndex">去首页逛逛</view>
		</view>

		<view v-else class="car-main">
			<view class="title d-flex d-c-b">
				<text
					style=" 
font-size: 24rpx;"
				>
					已经加购商品 {{ dataList.effective.length || 0 }} 件
				</text>
				<!-- <view style="font-size: 24rpx;" @click="deleteItem">删除</view> -->
			</view>
			<view class="car_effective">
				<view
					v-for="(item, index) in dataList.effective"
					:key="index"
					class="effective-group d-flex d-c"
				>
					<!-- <image
						:src="
							item.isSelect
								? '../../static/images/common/checked.png'
								: '../../static/images/common/un_select.png'
						"
						style="margin-right:24rpx;width: 44rpx;height: 44rpx;"
						mode=""
						@click="selectGoods(item.goodsInfoCode)"
					></image> -->
					<!-- <image v-if="!item.isSelect"
						src="/static/images/common/un_select.png"
						style="margin-right:24rpx;width: 44rpx;height: 44rpx;"
						mode=""
						@click="selectGoods(item.goodsInfoCode)"
					></image> -->
					<view style="margin-right:24rpx;flex-shrink: 0;" class="select-box-no" v-if="!item.isSelect" @click="selectGoods(item.goodsInfoCode)">
						
					</view>
					
					<view style="flex-shrink: 0;" @click="selectGoods(item.goodsInfoCode)" class="select-box flex-item-center" v-if="item.isSelect">
						<!-- <view class="circle"></view> -->
						<image src="/static/images/common/duigou.png" style="width: 30rpx;height: 30rpx" mode=""></image>					</view>
					<image
						:src="item.goodsImg"
						style="width: 160rpx; 
height: 160rpx;border-radius: 10rpx;margin-right: 20rpx;flex-shrink: 0;"
						mode=""
						@click="detail(item, item.goodsType)"
					></image>
					<view class="good-info d-flex f-d d-b" style="width: 100%;">
						<view style="position: absolute;right: 0;top: 40rpx;width: 88rpx;height: 38rpx;border-radius: 40rpx;text-align: center;line-height: 38rpx;font-size: 24rpx;color: #fff;background-color: #0099ff;" @click="deleteItem(item)">删除</view>
						<view class="name">{{ item.goodsName }} <text v-if="Number(item.stock)<Number(item.goodsNum)">(库存不足)</text></view>
						<view class="sku">{{ item.specification }}</view>
						<view v-if="item.endTime" class="time d-flex d-c">
							<view class="ms-tag d-flex d-c-c">秒杀价</view>
							距离结束还有{{ item.dayTime || '?天' }}
						</view>
						<view class="price">
							<text
								style="font-size: 24rpx;
								font-weight: 600;
								margin-right:16rpx;
								color: #FF822E;"
							>
								￥{{ item.salePrice }}元/{{ item.priceUnit }}
							</text>
							<text
								style="font-size: 24rpx;
								font-weight: 600;
								margin-right:8rpx;
								color: #FF822E;"
							>
								
								库存:{{ item.stock }}
							</text>
							<!-- <text style="color: #999999;font-size: 24rpx;">
								{{ item.priceLabel }}
							</text> -->
						</view>

						<view class="count-box d-flex d-c-b">
							<image
								src="/static/images/common/jian-icon1.png"
								mode=""
								@click.stop="sub(item.goodsInfoCode)"
							></image>
							<view class="count">
								<input
									type="number"
									@input="intSingCount($event, item.goodsInfoCode)"
									:value="item.goodsNum ? item.goodsNum : ''"
								/>
								<!-- <u-input v-model="value" :type="type" :border="border" /> -->
								<!-- {{ item.goodsNum }} -->
							</view>
							<image
								src="/static/images/common/jia-icon1.png"
								mode=""
								@click.stop="add(item.goodsInfoCode)"
							></image>
						</view>
					</view>
				</view>
			</view>
			<view v-if="dataList.invalid.length > 0" class="car_invalid">
				<view class="line23 d-flex d-c-b" style="margin-bottom: 34rpx;">
					<text
						style="font-size: 24rpx;
							font-weight: 400;
							color: #666666;"
					>
						失效商品{{ dataList.invalid.length || 0 }}件
					</text>
					<text
						style="font-size: 24rpx;
							font-weight: 400;color: #FF822E;;"
						@click="delGoods('', false)"
					>
						清空失效商品
					</text>
				</view>
				<view
					v-for="(item, index) in dataList.invalid"
					:key="index"
					class="invalid-group d-flex d-c"
				>
					<image
						style="margin-right:24rpx;width: 44rpx;height: 44rpx;"
						src="../../static/images/common/disable.png"
						mode=""
					></image>
					<image
						:src="item.goodsImg"
						style="width: 160rpx; 
					height: 160rpx;border-radius: 10rpx;margin-right: 20rpx;"
						mode=""
					></image>
					<view class="goods-info d-flex f-d">
						<view
							class="name"
							style="font-size: 26rpx;
							font-weight: 400;
							color: #333333;
							line-height: 36rpx;"
						>
							{{ item.goodsName }}
						</view>
						<view
							class="reason"
							style="font-size: 24rpx;
							font-weight: 400;
							color: #999999;
							line-height: 24rpx;"
						>
							{{ item.reason }}
						</view>
					</view>
				</view>
			</view>
		</view>
		<view style="width: 100%;height: 20rpx; background: #F6F6F6;"></view>
		<view v-if="flowList.length > 0" class="goods-list">
			<view class="title d-flex d-c-c">
				<view class="line1" style="margin-right: 6rpx;"></view>
				<view class="quan" style="margin-right: 16rpx;"></view>
				<text style="margin-right: 16rpx;">热门推荐</text>
				<view class="quan" style="margin-right: 6rpx;"></view>
				<view class="line2"></view>
			</view>
			<view class="list-main">
				<view class="list-left d-flex d-c">
					<view class="card" v-for="(item, index) in flowList" :key="index">
						<view class="d-flex f-d" @click="detail(item)">
							<u-lazy-load
								threshold="-250"
								:image="item.goodsImg"
								:index="index"
								:border-radius="10"
								height="324rpx"
								:img-mode="'scaleToFill'"
							></u-lazy-load>
							<view class="card-name ellipsis">{{ item.goodsName }}</view>
							<view class="mark">{{ item.cornerMark }}</view>
							<view class="tag-box d-flex">
								<view
									v-for="(it, ind) in item.tag"
									:key="ind"
									class=" d-flex d-c-c"
								>
									<view v-if="it" class="tag">{{ it }}</view>
								</view>
							</view>
							<view
								v-if="isLogin && userInfo.rolePermission == 3"
								class="priceUnit d-flex d-c-b"
							>
								<view class="">
									<text style="font-size: 20rpx">￥</text>
									<text>{{ `${item.salePrice}元/${item.priceUnit}` }}</text>
									<view class="priceLabel">{{ item.priceLabel }}</view>
								</view>
								<view class="" style="position: relative">
									<view v-if="item.num && item.num > 0" class="dot-add">
										{{ item.num }}
									</view>
									<image
										v-if="
											item.stock &&
												item.stock > 0 &&
												isLogin &&
												userInfo.rolePermission == 3
										"
										class="add"
										src="/static/images/common/home-cart.png"
										mode=""
										@click.stop="addGoods(item.goodsInfoCode, 'area')"
									></image>
									<image
										v-else
										class="add"
										src="/static/images/common/home-cart.png"
										mode=""
									></image>
								</view>
							</view>
							<template v-else>
								<view class="priceUnit"><text>￥?/斤</text></view>
							</template>
						</view>
						<!-- <image
							v-if="
								item.stock &&
									item.stock > 0 &&
									isLogin &&
									userInfo.rolePermission == 3
							"
							class="add"
							src="../../static/images/common/add.png"
							mode=""
							@tap.native.stop="addGoods(item.goodsInfoCode, 'area')"
						></image>
						<image
							v-else
							class="add"
							src="../../static/images/common/cantadd.png"
							mode=""
						></image> -->
					</view>
				</view>
			</view>
		</view>

		<!-- 占位拉高 -->
		<view style="height: 300rpx;width: 100%;"></view>

		<view
			v-if="dataList.effective && dataList.effective.length > 0"
			class="bottom-box d-flex f-d"
			:style="{ bottom: tabbarHeight + 'px' }"
		>
			<view class="first-line d-flex d-c-b" @click="freightTag = true">
				<!-- <image
					style="width: 100rpx;
					height: 32rpx;"
					src="../../static/images/common/crd.png"
					mode=""
				></image> -->
				<text style="font-size: 36rpx;color: #0099ff;">次日达</text>
				<view class="line3" @click="freightTag = true">
					<!-- <template
						v-if="
							historyOrder.realPayAmount >= maxFee ||
								(totalPrice && totalPrice >= maxFee) ||
								historyOrder.realPayAmount + totalPrice * 1 >= maxFee
						"
					>
						订单总金额已满足免运费条件
					</template> -->
					<teleport>
						<text v-if="freight > 0 && totalPrice > 0">当前运费：¥{{ freight }}</text>
						<!-- <template
							v-if="
								maxFee -
									historyOrder.realPayAmount -
									(totalPrice ? totalPrice : 0) >
									0
							"
						>
							再买
							<text style="color: #0099ff;">
								¥{{
									(
										maxFee -
										historyOrder.realPayAmount -
										(totalPrice ? totalPrice : 0)
									).toFixed(2)
								}}
							</text>
							{{ `，即可免运费  ` }}
							<u-icon
								name="info-circle"
								style="
						color: rgba(0, 0, 0, 0.3); font-size: 36rpx; "
							></u-icon>
						</template> -->
					</teleport>
				</view>
			</view>
			<view class="second d-flex d-c-b">
				<view class="one d-flex d-c" style="margin-right: 50rpx;">
					<image v-if="!isAllSelect"
						src="/static/images/common/un_select.png"
						style="margin-right:24rpx;width: 44rpx;height: 44rpx;"
						mode=""
						@click="allSelect"
					></image>
					<view @click="allSelect" class="select-box flex-item-center" v-if="isAllSelect">
						<view class="circle"></view>
					</view>
					<!-- <image
						:src="
							isAllSelect
								? '../../static/images/common/checked.png'
								: '../../static/images/common/un_select.png'
						"
						style="margin-right:24rpx;width: 44rpx;height: 44rpx;"
						mode=""
						@click="allSelect"
					></image> -->

					<text style="font-size: 24rpx;font-weight: 400;color: #666666;">全选</text>
				</view>

				<view class="two d-flex f-d">
					<view class="">
						<!-- <text style="color:#999">(不含运费)</text> -->
						合计：
						<text style="color: #FF822E;">￥</text>
						<text style="color: #FF822E;font-size: 44rpx;">
							{{
								totalPrice.includes('.')
									? totalPrice.substr(0, totalPrice.indexOf('.'))
									: totalPrice
							}}
						</text>
						<text style="color: #FF822E;">
							{{
								totalPrice.includes('.')
									? '.' +
									  totalPrice.substr(
											totalPrice.indexOf('.') + 1,
											totalPrice.length
									  )
									: ''
							}}
						</text>
					</view>
					<view v-if="discount > 0" class="coupon d-flex d-c">
						已优惠￥{{ discount }}
						<view class="a d-flex d-c-c" @click="showMain = true">查看明细</view>
					</view>
				</view>

				<view class="three d-flex d-c-c" @click="submit">
					{{ count > 0 ? `结算(${count})` : '结算' }}
				</view>
			</view>
		</view>
		<u-popup v-model="showMain" :mode="'bottom'" :closeable="true" :border-radius="'40'">
			<view class="pop" style="height: 760rpx;">
				<view
					class="title"
					style="font-size: 32rpx;font-weight: 500;text-align: center;margin-bottom: 60rpx;"
				>
					商品价格明细（不含运费）
				</view>

				<view class="line2 d-flex d-c-b" style="margin-bottom: 26rpx;font-size: 26rpx;">
					<view class="head">商品总计</view>
					<view class="">￥{{ (Number(totalPrice) + discount).toFixed(2) }}</view>
				</view>
				<view class="line2 d-flex d-c-b" style="margin-bottom: 26rpx;font-size: 26rpx;">
					<view class="head">活动优惠</view>
					<view style="color: #FF822E;">- ￥{{ discount }}</view>
				</view>
				<view
					style="width: 100%;height: 2rpx;background-color: #ddd;margin-bottom: 30rpx;"
				></view>
				<view class="line2 d-flex d-c-b" style="margin-bottom: 26rpx;font-size: 26rpx;">
					<view class="head">共减</view>
					<view style="color: #FF822E;">-￥{{ discount }}</view>
				</view>
				<view class="line2 d-flex d-c-b" style="margin-bottom: 26rpx;font-size: 26rpx;">
					<view class="head">商品合计</view>
					<view class="">￥{{ totalPrice }}</view>
				</view>
			</view>
		</u-popup>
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
		<u-modal
			v-model="showDel"
			:mask-close-able="true"
			:content="content"
			:show-cancel-button="true"
			:cancel-text="'我再想想'"
			:confirm-text="'删除'"
			@confirm="confirm"
			@cancel="cancel"
		></u-modal>
		<u-toast ref="uToast" />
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
				:info="item.name == 'buycar' && carNum3 > 0 ? carNum3 : ''"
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
			content: '是否确认删除当前商品',
			showDel: false,
			flowList: [],
			acitveId: 0,
			activeGoodsInfo: null,
			goodsListPage: 1,
			freightTag: false,
			showNoMore: false, //控制底部“我也是有底线view的显示
			loadText: {
				loadmore: '轻轻上拉',
				loading: '努力加载中',
				nomore: '实在没有了'
			},
			loadStatus: 'loadmore',
			//
			storeList: [],
			storeInfo: null,
			showStoreList: false,
			// isAllSelect: false,
			dataList: {},
			totalPrice: '0',
			count: 0,
			freightTemplate: [],
			historyOrder: {},
			freight: 0,
			residue: 0,
			refund: 0,
			userInfo: {},
			selectArr: [],
			deleteSingle: '',
			temp: null, //倒计时初始
			discount: 0,
			showMain: false,
			storeInfo: {},
			maxFee: 0,
			tabbarHeight: 0,
			dataList: [],
			active: 'buycar',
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
			carNum3: 0,
			selectId: [],
			fixedWidth: null,
			settingInfo: {},
			scrollHeight: null,
			payRatio:1
		};
	},
	computed: {
		isLogin() {
			return !this.$_.isEmpty(uni.getStorageSync('token'));
		},
		isAllSelect() {
			if (!this.dataList.effective || this.dataList.effective.length == 0) {
				return false;
			} else {
				return (
					this.dataList &&
					this.dataList.effective.every(e => {
						return e.isSelect;
					})
				);
			}
		}
	},
	//onLoad 生命周期函数前，加async/await,用此方法同步执行顺序
	async onLoad() {
		//async/await,当执行完APP生命周期中的onlaunch，再执行页面中的业务逻辑
		await this.$onLaunched;
		const that = this;
		this.storeInfo = uni.getStorageSync('storeInfo');
		console.log(uni.getStorageSync('storeInfo'));
		this.getGoodsList();
		this.nav();
	},
	onShow() {
		let payRatio=uni.getStorageSync('payRatio');
		if(payRatio){
			this.payRatio=Number(payRatio)
		}
		if (!this.isLogin) {
			uni.redirectTo({
				url: '/pages/login/login'
			});
		}
		this.storeInfo = uni.getStorageSync('storeInfo');
		this.getUserInfo();
		this.refresh();
		// this.getGoodsList()
	},
	onReady() {

	},
	onPullDownRefresh() {},
	onUnload() {},
	onReachBottom() {},
	onHide() {
		clearInterval(this.temp);
	},
	methods: {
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
		getTabbarHeight(e) {
			console.log('eeeeeeeee', e);
			this.tabbarHeight = e;
		},
		// refresh() {
		// 	if (!uni.getStorageSync('storeInfo')) return;
		// 	const data = {
		// 		storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode
		// 	};
		// 	this.$apis.refresh(data).then(res => {
		// 		if (res) {
		// 			this.dataList = res;
		// 			this.dataList.effective.forEach(e => {
		// 				this.carNum3 += e.goodsNum;
		// 			});
		// 		}
		// 	});
		// },
		checkIndex() {
			if (this.dataList && this.dataList.effective.length == 0) {
				this.selectId = [];
				return;
			}
			const tag = this.dataList.effective.some(e => {
				return e.isSelect;
			});
			if (!tag) {
				this.selectId = [];
				return;
			}
			this.dataList.effective.forEach((e, ind) => {
				if (e.isSelect) {
					this.selectId.push(ind);
				}
			});
			console.log('checkIndex', this.selectId);
		},
		handleChange(e) {
			// if (e.name == this.active) return false;
			console.log('change::', e);
			this.active = e.name;
			uni.switchTab({
				url: `/pages/tabbar/${e.name}`
			});
		},
		detail(item, type) {
			if (type && type == 'activity') {
				uni.navigateTo({
					url:
						'/public/detail/detail?goodsInfoCode=' + item.goodsInfoCode + '&&activity=1'
				});
			} else {
				uni.navigateTo({
					url: '/public/detail/detail?goodsInfoCode=' + item.goodsInfoCode
				});
			}
		},
		dateToTimestamp(dateStr) {
			if (!dateStr) {
				return '';
			}
			let newDataStr = dateStr.replace(/\.|\-/g, '/');
			let date = new Date(newDataStr);
			let timestamp = date.getTime();
			return timestamp;
		},
		timer(list) {
			//页面多个定时器 //主要逻辑都在这页面更新
			let _that = this;
			this.temp = setInterval(() => {
				list.forEach((item, index) => {
					if (item.endTime) {
						this.$set(
							item,
							'dayTime',
							_that.countDownFun(_that.dateToTimestamp(item.endTime))
						);
					}
					// item.dayTime = countDownFun(item.endAt);
					// console.log(this.temp, '6');
				});
			}, 1000);
		},
		countDownFun(time) {
			time--;
			let nowTime = new Date().getTime(); //现在时间
			if (nowTime <= time) {
				//获取时间差
				let timediff = Math.round((time - nowTime) / 1000);
				//获取还剩多少天
				let day = parseInt(timediff / 3600 / 24);
				//获取还剩多少小时
				let hour = parseInt((timediff / 3600) % 24);
				//获取还剩多少分钟
				let minute = parseInt((timediff / 60) % 60);
				//获取还剩多少秒
				let second = timediff % 60;
				return day + '天' + hour + '小时' + minute + '分' + second + '秒';
			} else {
				return '00天00小时00分00秒';
			}
		},
		handlerIndex() {
			uni.switchTab({
				url: '/pages/tabbar/home'
			});
		},
		confirm(id) {
			const arr = [];
			this.selectArr.forEach(e => {
				arr.push(e.goodsInfoCode);
			});
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				isEffective: true,
				goodsInfoCode: this.deleteSingle ? this.deleteSingle : arr.join(',')
			};
			this.$apis.delGoods(data).then(res => {
				this.refresh();
			});
		},
		cancel() {
			this.showDel = false;
		},
		deleteItem(item) {
			this.selectArr = [{
						goodsType: item.goodsType,
						goodsInfoCode: item.goodsInfoCode,
						goodsNum: item.goodsNum
					}];
			
			this.showDel = true;
		},
		// deleteItem() {
		// 	this.selectArr = [];
		// 	this.dataList.effective.forEach(e => {
		// 		if (e.isSelect) {
		// 			const obj = {
		// 				goodsType: e.goodsType,
		// 				goodsInfoCode: e.goodsInfoCode,
		// 				goodsNum: e.goodsNum
		// 			};
		// 			this.selectArr.push(obj);
		// 		}
		// 	});
		// 	this.showDel = true;
		// },
		getUserInfo() {
			this.$apis.getInfo().then(res => {
				if (res) {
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
		// 更改数量
		goodsCountChange(goodsInfoCode, count) {
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				count,
				goodsInfoCode
			};
			this.$apis.goodsCountChange(data).then(res => {
				this.refresh();
			});
		},
		// 删除
		delGoods(goodsInfoCode, isEffective) {
			if (!isEffective) {
				this.dataList.invalid.forEach(e => {
					goodsInfoCode += e.goodsInfoCode.toString() + ',';
				});
			}
			console.log('goodsInfoCode', goodsInfoCode);
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				isEffective,
				goodsInfoCode
			};
			this.$apis.delGoods(data).then(res => {
				this.refresh();
			});
		},
		refresh() {
			console.log(11111111)
			if (!uni.getStorageSync('storeInfo')) return;
			console.log(3333333333)
			if (this.dataList && this.dataList.effective && this.dataList.effective.length == 0) {
				this.selectId = [];
				// return;
			} else if (this.dataList && this.dataList.effective) {
				const tag = this.dataList.effective.some(e => {
					return e.isSelect;
				});
				if (!tag) {
					this.selectId = [];
				} else {
					this.dataList.effective.forEach((e, ind) => {
						if (e.isSelect) {
							this.selectId.push(e.goodsInfoCode);
						}
					});
				}
			}

			console.log('checkIndex', this.selectId);
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode
			};
			this.count = 0;
			// this.isAllSelect = false;
			this.totalPrice = '0';
			this.freight = 0;
			this.residue = 0;
			this.$apis.refresh(data).then(res => {
				this.getFreightTemplate();
				this.freightAndRealPayAmount();
				if (res) {
					this.dataList = res;
					let carNum1 = 0;
					if (this.dataList.effective.length == 0) {
						wx.hideTabBarRedDot({
							index: 2
						});
						this.flowList.forEach(e1 => {
							e1.num = 0;
						});
					} else {
						this.dataList.effective.forEach((e, index) => {
							const estimatedPrice = (
								(e.salePrice + 0) *
								(e.forecastWeight + 0)
							).toFixed(2);
							this.$set(e, 'estimatedPrice', estimatedPrice);
							this.$set(e, 'isSelect', false);
							// console.log('e.goodsNum', e.goodsNum, e);
							carNum1 += e.goodsNum;

							this.flowList.forEach(e1 => {
								// console.log(e.goodsInfoCode, e1.goodsInfoCode);
								if (e.goodsInfoCode == e1.goodsInfoCode) {
									e1.num = e.goodsNum;
								}
							});
							if (carNum1 > 0) {
								carNum1 = carNum1 > 999 ? 999 : carNum1;
								uni.setTabBarBadge({
									index: 2,
									text: carNum1.toString()
								});
								console.log(11111111111)
							}
							// console.log('carNum1', carNum1);
						});
						console.log('this.selectId', this.selectId);
						this.selectId.forEach(b => {
							this.dataList.effective.forEach(e => {
								if (e.goodsInfoCode == b) {
									e.isSelect = true;
								}
							});
						});
						this.selectId = [];
					}

					this.flowList.forEach(e1 => {
						const tag = this.dataList.effective.some(e => {
							return e.goodsInfoCode == e1.goodsInfoCode;
						});
						// console.log(tag);
						if (!tag) {
							e1.num = 0;
						}
					});
					this.timer(this.dataList.effective);
				} else {
					this.dataList = [];
				}
				this.computedPrice();
			});
			// this.dataList.effective.forEach(e => {
			// 	// e.isSelect = false;
			// 	const estimatedPrice = ((e.salePrice + 0) * (e.forecastWeight + 0)).toFixed(2);
			// 	this.$set(e, 'estimatedPrice', estimatedPrice);
			// 	this.$set(e, 'isSelect', false);
			// });
		},
		// 前往订单确认页
		submit() {
			let tag = this.dataList.effective.some(e => {
				return e.isSelect;
			});
			if (tag) {
				let arr = [];
				this.dataList.effective.forEach(e => {
					if (e.isSelect) {
						const obj = {
							goodsType: e.goodsType,
							goodsInfoCode: e.goodsInfoCode,
							goodsNum: e.goodsNum
						};
						arr.push(obj);
					}
				});
				let data = {
					storeInfo: this.storeInfo,
					freight: this.freight,
					residue: this.residue,
					refund: this.refund,
					goodList: arr,
					total: this.totalPrice
				};
				const dataInfo = {
					storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
					shoppingCartGoodsList: arr
				};
				this.$apis.confirm(dataInfo).then(res => {
					// data = JSON.stringify(data);
					// console.log('data', data);
					// res.dialogList = ['错误提示'];
					if (res.dialogList.length == 0) {
						data.orderGoodsList = res.orderGoodsList;
						getApp().globalData.dataInfo = res;
						this.selectId = [];
						// console.log('before', getApp().globalData.dataInfo);
						uni.navigateTo({
							url: `/public/submit/submit`
						});
					} else {
						const errorList = res.dialogList;
						// let errMsg;
						// if (errorList.length == 1) {
						// 	errMsg = errorList[0];
						// } else if (errorList.length > 1) {
						// 	errMsg == errorList.split(',');
						// }
						// console.log('errMsg', errMsg);
						uni.showModal({
							title: '提示',
							content: errorList.toString(),
							success: function(res) {
								if (res.confirm) {
									console.log('用户点击确定');
								} else if (res.cancel) {
									console.log('用户点击取消');
								}
							}
						});
						// uni.showModal({
						// 	title: '提交失败',
						// 	content: errMsg,
						// 	confirmText: '好的，我知道了',
						// 	showCancel: false
						// });
					}
				});
			} else {
				this.$refs.uToast.show({
					title: '未选择商品',
					type: 'error'
				});
			}
		},
		// 减少数量
		sub(id) {
			this.dataList.effective.forEach(e => {
				// e.isSelect = false;
				if (e.goodsInfoCode == id) {
					if (e.goodsNum == 1) {
						// this.confirm();
						this.deleteSingle = id;
						this.showDel = true;
					} else {
						e.goodsNum -= 1;
						this.goodsCountChange(id, e.goodsNum);
					}
					if (e.isSelect) {
						this.computedPrice();
					}
				}
			});
			// this.computedPrice();
		},
		// 增加数量
		add(id) {
			this.dataList.effective.forEach(e => {
				// e.isSelect = false;
				if (e.goodsInfoCode == id) {
					if (e.goodsNum >= e.stock) {
						uni.showToast({
							title: '该商品库存数量不足',
							icon: 'none' 
						});
						return;
					}
					e.goodsNum += 1;
					this.goodsCountChange(id, e.goodsNum);
					if (e.isSelect) {
						this.computedPrice();
					}
				}
			});
		},
		// 输入数量
		intSingCount(value, id) {
			let num = value.detail.value;
			if (!num || num == '') {
				num = 1;
				// console.log('value-----------del', num);
			}
			this.dataList.effective.forEach(e => {
				// e.isSelect = false;
				if (e.goodsInfoCode == id) {
					if (num == 0) {
						e.goodsNum = 1;
					} else {
						e.goodsNum = Number(num);
					}
					console.log('e.goodsNum', e.goodsNum);
					this.goodsCountChange(id, e.goodsNum);
					if (e.isSelect) {
						this.computedPrice();
					}
				}
			});
			// this.computedPrice();
			return num;
		},
		// 单选
		selectGoods(goodsInfoCode) {
			// console.log('selectGoods', goodsInfoCode);
			this.dataList.effective.forEach(e => {
				if (e.goodsInfoCode == goodsInfoCode) {
					console.log(e.goodsInfoCode);
					e.isSelect = !e.isSelect;
				}
			});
			const tag = this.dataList.effective.every(e => {
				return e.isSelect;
			});
			if (tag) {
				// this.isAllSelect = true;
			} else {
				// this.isAllSelect = false;
			}
			this.computedPrice();
		},
		// 全选
		allSelect() {
			const tag = this.dataList.effective.every(e => {
				return e.isSelect;
			});
			this.dataList.effective.forEach(e => {
				if (tag) {
					e.isSelect = false;
					// this.isAllSelect = false;
					this.residue = 0;
					this.freight = 0;
				} else {
					e.isSelect = true;
					// this.isAllSelect = true;
				}
			});
			this.computedPrice();
		},
		// 总金额计算
		computedPrice() {
			let price = 0,
				count = 0,
				discount = 0;
				console.log(this.dataList.effective,'this.dataList.effective')
			// 优惠金额
			this.dataList.effective.forEach(e => {
				// console.log('e.isSelect', e.isSelect);
				if (e.isSelect) {
					let itemPrice = (e.goodsNum * e.estimatedPrice).toFixed(2) * 1;
					count += e.goodsNum;
					price += itemPrice;
					if (e.originalSalePrice != e.salePrice && e.endTime) {
						discount += Number(
							(
								(Number(e.originalSalePrice) * Number(e.forecastWeight) -
									Number(e.estimatedPrice)) *
								Number(e.goodsNum)
							).toFixed(2)
						);
					}
				}
			});
			this.totalPrice = price*this.payRatio + '';
			this.count = count;
			this.discount = discount;
			this.computedFreight();
			// console.log('price', price);
		},
		// 运费计算
		computedFreight() {
			// 运费规则
			const rules = this.freightTemplate;
			// 当前购物车金额
			const nowPrice = this.totalPrice;
			// 今日下单记录
			const history = this.historyOrder;
			// 当前运费金额
			let freight = 0;
			// 再满多少免运费
			let residue = 0;
			// 需要退的金额
			let refund = 0;

			const that = this;
			if (history.realPayAmount == 0) {
				// console.log('computedFreight----1');
				freight = applyRules(nowPrice)[0];
				residue = applyRules(nowPrice)[1];
			} else if (history.realPayAmount > 0 && history.freight == 0) {
				// console.log('computedFreight----2');
				freight = 0;
				residue = 0;
			} else if (history.freight > 0) {
				// console.log('computedFreight----3');
				freight = 0;
				// 带入本单金额及历史金额计算
				residue = applyRules(parseFloat(nowPrice) + parseFloat(history.realPayAmount))[1];
				// 带入0计算最大运费金额（50） 减去本单金额+历史金额抛出的运费
				refund =
					history.freight -
					applyRules(parseFloat(nowPrice) + parseFloat(history.realPayAmount))[0];
			}
			// else if (history.freight < this.applyRules(0)[3] && history.freight > 0) {
			// 	freight = 0;
			// 	// 带入本单金额及历史金额计算
			// 	residue = this.applyRules(nowPrice + history.realPayAmount)[1];
			// }
			// console.log(
			// 	'nowPrice:',
			// 	nowPrice,
			// 	';freight:',
			// 	freight,
			// 	';refund:',
			// 	refund,
			// 	';residue:',
			// 	residue
			// );
			this.freight = freight*this.payRatio;
			this.residue = residue;
			this.refund = refund;
			function applyRules(nowPrice) {
				// console.log('applyRules begin', nowPrice);
				// 运费
				let freight = 0;
				// 免运额度
				let max = 0;
				// 还需多少免运
				let need = 0;
				// 最大运费金额（50）
				let biggest = 0;
				rules.forEach(e => {
					if (e.accruingAmountsFloor == 0) {
						// 获取最大运费金额
						biggest = e.freight;
						if (nowPrice < e.accruingAmountsCeiling) {
							freight = e.freight;
						}
					} else if (e.accruingAmountsCeiling == -1) {
						// 获取免运费需要满足的额度
						max = e.accruingAmountsFloor;
						if (nowPrice >= e.accruingAmountsFloor) {
							freight = 0;
						}
					} else {
						if (
							nowPrice >= e.accruingAmountsFloor &&
							nowPrice <= e.accruingAmountsCeiling
						) {
							freight = e.freight;
						}
					}
				});
				if (nowPrice > max) {
					need = 0;
				} else {
					need = (max - nowPrice).toFixed(2);
				}
				console.log(nowPrice, [freight, need, max, biggest]);
				return [freight, need, max, biggest];
			}
		},
		freightAndRealPayAmount() {
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode
			};
			this.$apis.freightAndRealPayAmount(data).then(res => {
				if (res) {
					this.historyOrder = res;
				}
			});
		},
		getFreightTemplate() {
			this.$apis.freightTemplate().then(res => {
				if (res) {
					this.freightTemplate = res.reverse();
					this.freightTemplate.forEach(e => {
						if (e.freight == 0) {
							this.maxFee = e.accruingAmountsFloor;
						}
					});
				}
			});
		},
		addGoods(item, type) {
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				goodsType: type,
				goodsInfoCode: item
			};
			this.$apis.addGoods(data).then(res => {
				uni.showToast({
					title: '添加成功',
					duration: 2000
				});
				this.refresh();
			});
		},
		getTypeList() {
			this.$apis.indexList().then(res => {
				if (res) {
					res.forEach((e, i) => {
						e.active = false;
						if (i == 0) {
							e.active = true;
							this.acitveId = e.categoryId;
						}
					});
					this.typeList = res;
				}
			});
		},

		getGoodsList() {
			this.loadStatus = 'loading';
			const data = {
				cityCode: uni.getStorageSync('storeInfo')
					? uni.getStorageSync('storeInfo').cityCode
					: '710000',
				isIndex: 0,
				// categoryId: 1,
				isShoppingCart: 1,
				pageSize: 10,
				pageNo: this.goodsListPage
			};
			let newcardList = [];
			this.$apis.goodsList(data).then(res => {
				if (res) {
					newcardList = res.rows;
					newcardList.forEach(e => {
						e.tag = e.tag.split(',');
					});
					if (!newcardList.length == 0) {
						//判断是否还有新数据
						this.goodsListPage++;
						this.flowList = this.flowList.concat(newcardList);
						this.flowList.forEach(e => {
							this.$set(e, 'num', 0);
						});
						this.loadStatus = 'loadmore';
					} else {
						this.loadStatus = 'nomore';
						this.showNoMore = true;
					}
				}
				this.refresh();
				// this.listId = res.listId;
			});
		}
	}
};
</script>
<style lang="scss" scoped>
	.header-fixed {
		position: fixed;
		left: 0;
		top: 0;
		width: 100%;
		background-color: $themeColor;
		z-index: 90;
		.content-wrap {
			display: flex;
			align-items: center;
			padding: 0 28rpx;
	
			.search-box {
				margin-left: 30rpx;
				height: 46rpx;
				border: 1px solid #fff;
				position: relative;
				width: 100%;
				border-radius: 23rpx;
	
				.search-icon {
					position: absolute;
					left: 13rpx;
					top: 50%;
					transform: translateY(-50%);
				}
	
				.text1 {
					color: rgba(254, 254, 254, .5);
					font-size: 20rpx;
				}
			}
	
		}
	}
.warp {
	width: 100%;
	height: 100vh;
	// padding-bottom: 178rpx;
	// margin-bottom: 300rpx;
	.header {
		width: 100%;
		height: 72rpx;
		background: #f6f6f6;
		padding: 24rpx 28rpx;
		.address {
			font-size: 24rpx;
			font-family: PingFangSC-Regular, PingFang SC;
			font-weight: 400;
			color: #333333;
		}
		.store-name {
			font-size: 24rpx;
			font-family: PingFangSC-Semibold, PingFang SC;
			font-weight: 600;
			color: #333333;
		}
	}
	.empty {
		margin-top: 124rpx;
		padding-bottom: 80rpx;
		border-bottom: 20rpx solid #f6f6f6;
		image {
			width: 220rpx;
			height: 180rpx;
			margin-bottom: 112rpx;
		}
		.h3 {
			font-size: 28rpx;
			font-weight: 400;
			color: #333333;
			margin-bottom: 60rpx;
		}
		.btn_1 {
			width: 240rpx;
			height: 64rpx;
			background: #0099ff;
			border-radius: 40rpx;
			color: #fff;
			font-size: 28rpx;
		}
	}
	.car-main {
		.title {
			width: 100%;
			height: 88rpx;
			background: #ffffff;
			padding: 28rpx 24rpx;
			border-bottom: 20rpx solid #f6f6f6;
		}
		.car_invalid {
			width: 100%;
			background: #f6f6f6;
			padding: 24rpx;
			.invalid-group {
				margin-bottom: 28rpx;
				.goods-info {
					height: 160rpx;
					// align-items: flex-start;
					justify-content: space-between;
				}
			}
		}
		.car_effective {
			padding: 24rpx;
			.effective-group {
				position: relative;
				margin-bottom: 28rpx;
				.select-box-no{
					width: 44rpx;
					height: 44rpx;
					border: 1px solid #999999;
					border-radius: 4rpx;
				}
				.select-box {
					width: 44rpx;
					height: 44rpx;
					border: 1px solid #0099ff;
					// border-radius: 50%;
					border-radius: 4rpx;
					margin-right: 24rpx;
					.circle {
						width: 22rpx;
						height: 22rpx;
						background-color: #0099ff;
						border-radius: 50%;
					}
				}
				.good-info {
					padding-bottom: 4rpx;
					height: 160rpx;
					position: relative;
					.name {
						font-size: 26rpx;
						font-weight: 400;
						color: #333333;
						line-height: 36rpx;
						margin-bottom: 4rpx;
					}
					.sku {
						font-size: 24rpx;
						font-weight: 400;
						color: #999999;
						line-height: 24rpx;
						margin-bottom: 4rpx;
					}
					.time {
						// width: 296rpx;
						padding: 0 8rpx 0 0;
						height: 36rpx;
						background: #ffebea;
						color: #0099ff;
						border-radius: 4rpx;
						margin-bottom: 12rpx;
						font-size: 20rpx;
						.ms-tag {
							width: 76rpx;
							height: 36rpx;
							// background: linear-gradient(90deg, #ff660f 0%, #ff5148 100%);
							background: #0099ff;
							border-radius: 4rpx;
							font-size: 20rpx;
							font-weight: 500;
							color: #ffffff;
							margin-right: 8rpx;
							// line-height: 36rpx;
						}
					}
					.price {
						line-height: 24rpx;
					}
					
				}
				.count-box {
					position: absolute;
					bottom: 0;
					right: 0;
					min-width: 120rpx;
					image {
						width: 36rpx;
						height: 36rpx;
					}
					input {
						// display: inline-block;
						text-align: center;
						width: 68rpx;
						padding: 0 10rpx;
					}
				}
			}
		}
	}
	.goods-list {
		padding-top: 40rpx;
		padding-bottom: 80rpx;
		.list-left {
			flex-wrap: wrap;
		}
		.title {
			font-size: 28rpx;
			font-weight: 600;
			color: #0099ff;
			.quan {
				width: 10rpx;
				height: 10rpx;
				background: #0099ff;
				border-radius: 50%;
			}
			.line1 {
				width: 254rpx;
				height: 2rpx;
				background: linear-gradient(270deg, #0099ff 0%, #ffffff 100%);
			}
			.line2 {
				width: 254rpx;
				height: 2rpx;

				background: linear-gradient(270deg, #ffffff 0%, #0099ff 100%);
			}
		}
		.list-main {
			padding: 40rpx;
		}
	}
}
.card {
	margin-right: 20rpx;
	margin-bottom: 20rpx;
	width: 324rpx;
	// height: 544rpx;
	position: relative;
	&:nth-of-type(2n) {
		margin-right: 0;
	}
	.add {
		width: 40rpx;
		height: 40rpx;
		// position: absolute;
		// right: 8rpx;
		// bottom: 0rpx;
	}
	.mark {
		position: absolute;
		top: 0;
		left: 0;
		width: 120rpx;
		height: 44rpx;
		// background: linear-gradient(90deg, #ff660f 0%, #ff5148 100%);
		background: #0099ff;
		border-radius: 12rpx 0rpx 12rpx 0rpx;
		font-size: 24rpx;
		font-weight: 500;
		color: #ffffff;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	.card-name {
		margin-top: 12rpx;
		width: 308rpx;
		line-height: 36rpx;
		font-size: 26rpx;
		font-weight: 500;
		color: #333333;
	}
	.tag-box {
		height: 40rpx;
		.tag {
			// width: 112rpx;
			display: inline-block;
			padding: 0 8rpx;
			height: 40rpx;
			line-height: 40rpx;
			background: #d0f0ff;
			border-radius: 4rpx;
			font-size: 24rpx;
			font-weight: 400;
			color: #0099ff;
			margin-right: 8rpx;
		}
	}
	.priceUnit {
		margin-top: 6rpx;
		text {
			font-size: 28rpx;
			font-weight: 600;
			color: #ff822e;
		}
	}
	.priceLabel {
		margin-top: 12rpx;
		font-size: 24rpx;
		font-family: PingFangSC-Regular, PingFang SC;
		font-weight: 400;
		color: #999;
	}
}

.u-waterfall {
	padding: 28rpx 20rpx;
}
.fs16 {
	font-weight: 500;
	color: #333333;
	font-size: 32rpx;
	line-height: 44rpx;
}
.fs12 {
	font-size: 24rpx;
	font-weight: 500;
	color: rgba(51, 51, 51, 0.4);
	line-height: 34rpx;
}
.bg {
	position: fixed;
	bottom: 0;
	width: 100%;
	height: 88rpx;
	background: rgba($color: #000000, $alpha: 0.7);
	color: #fff;
	padding: 0 20rpx;
	.btn {
		width: 184rpx;
		height: 56rpx;
		background: #0099ff;
		border-radius: 28rpx;
		color: #fff;
	}
}
.bottom-box {
	position: fixed;
	z-index: 1000;
	bottom: 0;
	left: 0;
	width: 100vw;
	height: 178rpx;
	.first-line {
		width: 100%;
		height: 80rpx;
		background: #d0f0ff;
		padding: 24rpx;
		.line3 {
			font-size: 26rpx;
		}
	}
	.second {
		width: 100%;
		height: 98rpx;
		background: #ffffff;
		padding: 8rpx 24rpx;
		.select-box {
			width: 44rpx;
			height: 44rpx;
			border: 1px solid #0099ff;
			border-radius: 50%;
			margin-right: 24rpx;
			.circle {
				width: 22rpx;
				height: 22rpx;
				background-color: #0099ff;
				border-radius: 50%;
			}
		}
		.two {
			font-size: 24rpx;
			align-items: flex-end;
			.coupon {
				font-size: 20rpx;
				font-family: PingFangSC-Regular, PingFang SC;
				font-weight: 400;
				color: #0099ff;
				line-height: 24rpx;
				.a {
					width: 96rpx;
					height: 28rpx;
					background: #ffebea;
					border-radius: 14rpx;
					font-size: 20rpx;
					font-weight: 400;
					color: #0099ff;
				}
			}
		}
		.three {
			width: 200rpx;
			height: 82rpx;
			background: #0099ff;
			border-radius: 42rpx;
			font-size: 32rpx;
			font-weight: 400;
			color: #ffffff;
		}
	}
}
.pop {
	width: 100%;
	height: 1082rpx;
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
