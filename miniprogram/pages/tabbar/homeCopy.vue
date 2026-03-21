<template>
	<view v-if="!loading" class="home-warp">
		<view class="head u-skeleton">
			<view
				class="header"
				:style="{ height: `${settingInfo.statusBarHeight}px`, backgroundColor: bgc }"
			></view>
			<view
				class="navbar-fixed d-flex d-c-c"
				:style="{
					top: `${settingInfo.statusBarHeight}px`,
					height: `${settingInfo.mainHeight}px`,
					backgroundColor: bgc
				}"
			>
				<view
					class="address d-flex d-c"
					style="font-size: 30rpx; font-weight: 500; color: #ffffff"
				>
					<i
						class="iconfont icon-dizhi"
						style="color: #fff; font-size: 40rpx; margin-right: 10rpx"
					></i>
					{{ cityMsg || '西安站' }}
				</view>
				<text class="title"></text>
			</view>

			<view class="main" :style="{ paddingTop: settingInfo.navBarHeight + 'px' }">
				<view class="search-box d-flex d-c">
					<view
						v-if="isLogin && userInfo.rolePermission == 3"
						class="user-logo d-flex d-c-c"
						@click="showStoreList = !showStoreList"
					>
						<image :src="storeInfo.shopImage" mode=""></image>
					</view>
					<view class="search d-flex d-c" @click="handlerSearch">
						<i
							class="iconfont icon-sousuo"
							style="color: #999; font-size: 40rpx; margin-right: 10rpx"
						></i>
						<text>搜索想要买的商品</text>
					</view>

					<view v-if="showStoreList" class="pb-group" :style="{ top: 36 + 84 + 'px' }">
						<view class="pb-main">
							<view class="h1">我在当前站点有 {{ storeList.length }} 个门店</view>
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
									<image
										src="../../static/images/common/checked_2.png"
										mode=""
									></image>
								</view>
							</view>

							<view class="apply d-flex d-c-c" @click="applyNew">
								<image src="../../static/images/common/apply.png" mode=""></image>
								申请门店
							</view>
						</view>
						<view class="bg1" @click="showStoreList = false"></view>
					</view>
				</view>
				<view class="swiper-box-group">
					<swiper
						class="swiper-box"
						:indicator-dots="true"
						:indicator-color="'rgba(255,255,255,0.5)'"
						:indicator-active-color="'#fff'"
						:autoplay="true"
						:interval="5000"
						:duration="1000"
						:current="currentSwiper"
						@change="swiperChange"
					>
						<swiper-item v-for="(item, index) in bannerList" :key="index">
							<image class="item" :src="item.img" @click="toBannerDetail(item)" />
						</swiper-item>
					</swiper>
				</view>
				<view class="icon-line d-flex d-c">
					<view class="d-flex d-c">
						<i
							class="iconfont icon-peisongkuai"
							style="color: #fff; font-size: 28rpx"
						></i>
						<text>次日达</text>
					</view>
					<view class="d-flex d-c">
						<i
							class="iconfont icon-mianyunfei"
							style="color: #fff; font-size: 28rpx"
						></i>
						<text>满500元免配送费</text>
					</view>
					<view class="d-flex d-c">
						<i
							class="iconfont icon-pinzhihao"
							style="color: #fff; font-size: 28rpx"
						></i>
						<text>营业时间：15:00-次日14:00</text>
					</view>
				</view>
				<view class="hot-box">
					<view
						class="title d-flex d-c"
						style="color: #ff6c09; font-size: 24rpx; margin-bottom: 24rpx"
					>
						<text
							style="
									font-size: 30rpx;
									font-weight: 600;
									color: #ff6c09;
									margin-right: 16rpx;
								  "
						>
							{{ activeGoodsInfo.activityTitle }}
						</text>
						| {{ activeGoodsInfo.activityDescription }}
					</view>
					<scroll-view
						scroll-x="true"
						class="goods-box"
						style="height: 324rpx;width: 100%;"
						@scrolltolower="getActivityGoodsList"
					>
						<view
							v-for="(item, index) in activeGoods"
							:key="index"
							class="good"
							style="margin-right: 10rpx;"
						>
							<view class="d-flex f-d" @click="detail(item, 1)">
								<image class="goods-img" :src="item.goodsImg" mode=""></image>
								<view class="title ellipsis">{{ item.goodsName }}</view>
								<view
									v-if="isLogin && userInfo.rolePermission == 3"
									class="pirice d-flex d-c-b"
									style="flex-wrap: nowrap;"
								>
									<view class="">
										￥
										<text>{{ `${item.salePrice}/${item.priceUnit}` }}</text>
										<!-- <view
											style="font-size: 24rpx;font-weight: 400;color: #999;"
										>
											{{ item.priceLabel }}
										</view> -->
									</view>
									<view class="add-box" style="position: relative;">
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
											src="../../static/images/common/add.png"
											mode=""
											@click.stop="addGoods(item.goodsInfoCode, 'activity')"
										></image>
										<image
											v-else
											class="add"
											src="../../static/images/common/cantadd.png"
											mode=""
										></image>
									</view>
								</view>
								<view v-else class="pirice"><text>￥?/斤</text></view>
							</view>
						</view>
					</scroll-view>
				</view>
				<view class="goods-list">
					<view class="goods-type d-flex">
						<view
							v-for="(item, index) in typeList.slice(0, 4)"
							:key="index"
							class="group d-flex f-d d-c-c"
							:class="item.active ? 'active' : ''"
							@click="clickGroup(item)"
						>
							<text class="fs16">{{ item.name }}</text>
							<text class="fs12">{{ item.description }}</text>
						</view>
					</view>
					<view v-if="flowList.length > 0" class="" style="padding: 28rpx 20rpx">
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
										:class="item.stock == 0 ? 'opacity2' : ''"
									></u-lazy-load>
									<image
										v-if="item.stock == 0"
										src="../../static/images/common/sell_out.png"
										mode=""
										style="width: 100%;height: 324rpx;position: absolute;top: 0;left: 0;"
									></image>
									<view class="card-name ellipsis">{{ item.goodsName }}</view>
									<view v-if="item.cornerMark" class="mark">
										{{ item.cornerMark }}
									</view>
									<view v-if="item.tag && item.tag.length" class="tag-box d-flex">
										<view v-for="(it, ind) in item.tag" :key="ind">
											<view v-if="it" class="tag d-flex d-c-c">{{ it }}</view>
										</view>
									</view>
									<view
										v-if="isLogin && userInfo.rolePermission == 3"
										class="priceUnit d-flex d-c-b"
										style="flex-wrap: nowrap;"
									>
										<view class="">
											<text style="font-size: 20rpx">￥</text>
											<text>{{ `${item.salePrice}/${item.priceUnit}` }}</text>
											<view class="priceLabel">{{ item.priceLabel }}</view>
										</view>
										<view class="" style="position: relative;">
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
												src="../../static/images/common/add.png"
												mode=""
												@click.stop="addGoods(item.goodsInfoCode, 'area')"
											></image>
											<image
												v-else
												class="add"
												src="../../static/images/common/cantadd.png"
												mode=""
											></image>
										</view>
									</view>
									<template v-else>
										<view class="priceUnit"><text>￥?/斤</text></view>
									</template>
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- last -->
		<view v-if="!isLogin || (userInfo && userInfo.rolePermission != 3)" class="bg d-flex d-c-b">
			<!-- 			:style="{ bottom: tabbarHeight + 'px' }" -->
			<text>
				{{
					!isLogin
						? '合作商户登录后可查看商品价格'
						: userInfo && userInfo.rolePermission == 0
						? '您还没有申请合作的门店'
						: userInfo && userInfo.rolePermission == 1
						? '您的合作申请正在审核中'
						: userInfo && userInfo.rolePermission == 2
						? '您的申请单已被驳回，赶紧看看吧'
						: ''
				}}
			</text>
			<view class="btn d-flex d-c-c" @click="login">
				{{
					!isLogin
						? '立即登录'
						: userInfo && userInfo.rolePermission == 0
						? '立即申请'
						: '查看申请'
				}}
			</view>
		</view>
		<u-skeleton :loading="loading" :animation="true" bgColor="#fff"></u-skeleton>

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
				:info="item.name == 'buycar' && carNum1 > 0 ? carNum1 : ''"
				icon-prefix="icon"
			>
				{{ item.text }}
			</lb-tabbar-item>
		</lb-tabbar> -->
	</view>
</template>
<script>
const amapFile = require('../../static/libs/amap-wx.130.js'),
	markersData = {
		latitude: '', //纬度
		longitude: '', //经度
		key: 'aa7d40bc4f62409e147c722995f643d8' //申请的高德地图key
	};
export default {
	data() {
		return {
			//
			navH: 0,
			showIndexTip: true,
			// topbar
			totalHeight: '', // 总高度
			statusBarHeight: '', // 状态栏高度
			navBarHeight: 45, // 导航栏高度
			windowWidth: 375,
			navStyle: '',
			fontColor: '',
			bgc: '',
			navOpacity: 0,
			navInpWid: '',
			navRemain: '',
			widRemain: '',
			scrollTop: 0,
			imgOpacity: 1,
			logo_block_width: 0,
			city: '',
			province: '',
			currentSwiper: 0,
			flowList: [],
			bannerList: [],
			tagList: [],
			typeList: [],
			acitveId: 0,
			activeGoodsInfo: {
				activityDescription: '每日限量发售，手慢无',
				activityTitle: '超值低价'
			},
			goodsListPage: 1,
			//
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
			userInfo: {},
			loading: true,
			cityMsg: '',
			acitveIdPageNo: 1,
			activeGoods: [],
			settingInfo: {},
			tabbarHeight: 0,
			dataList: [],
			active: 'home',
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
			carNum1: 0
		};
	},
	computed: {
		isLogin() {
			return !this.$_.isEmpty(uni.getStorageSync('token'));
		}
	},
	onReady() {
		this.nav();
	},
	//onLoad 生命周期函数前，加async/await,用此方法同步执行顺序
	async onLoad() {
		//async/await,当执行完APP生命周期中的onlaunch，再执行页面中的业务逻辑
		await this.$onLaunched;
		console.log('getApp().globalData.cityCode', getApp().globalData.cityCode);
		this.cityMsg = getApp().globalData.city.replace('市', '站');
		const that = this;
		uni.getLocation({
			type: 'wgs84',
			success: function(res) {
				var myAmapFun = new amapFile.AMapWX({ key: markersData.key });
				console.log('当前位置：' + JSON.stringify(res));
				// res.latitude, res.longitude
				myAmapFun.getRegeo({
					location: '' + res.longitude + ',' + res.latitude + '', //location的格式为'经度,纬度'
					success: e => {
						that.city = e[0].regeocodeData.addressComponent.city; //城市
						that.province = e[0].regeocodeData.addressComponent.province; //省份
						console.log(that.city, that.province);
					},
					fail: info => {
						
						that.city = '西安市'; //城市
						that.province = '陕西省'; //省份
						
						console.log('定位失败 改为西安',info);
					}
				}); 
			},
			fail: function(res) {
				that.city = '西安市'; //城市
				that.province = '陕西省'; //省份
				console.log(res,'infoinfoinfo');
				console.log('拒接授权改为西安');
			}
		});
		// this.getUserInfo();
		// this.applyList(() => {
		// 	// this.switchList();
		// 	// this.applyList();
		// 	this.switchList();
		// 	this.getActivityGoodsList();
		// 	this.getTypeList();
		// 	this.banner();
		// });
	},
	onShow() {
		this.getUserInfo();
		this.applyList(() => {
			this.switchList(() => {
				this.getActivityGoodsList();
			});
			this.banner();
			this.getTypeList();
		});
		this.showStoreList = false;
	},
	onPullDownRefresh() {
		this.goodsListPage = 1;
		this.acitveIdPageNo = 1;
		this.flowList = [];
		this.activeGoods = [];
		this.getUserInfo();
		this.applyList(() => {
			this.switchList(() => {
				this.banner();
				this.getTypeList();
				this.getActivityGoodsList();
				uni.stopPullDownRefresh();
			});
			// this.applyList();
		});
	},
	onUnload() {},
	onReachBottom() {
		console.log('-----------触底——------------');
		this.getGoodsList();
	},
	onPageScroll(e) {
		let topHeight = e.scrollTop;
		let navOp = 0;
		navOp = topHeight / this.totalHeight;
		// console.log('navOp:...', navOp);
		let mobileTop = this.navRemain;
		this.navOpacity = navOp;
		this.navInpWid = navOp > 0 ? mobileTop + this.widRemain * navOp : this.navRemain;
		this.logo_block_width = this.windowWidth - this.navInpWid - 10;
		// console.log('scroll:...', this.navInpWid);
		this.imgOpacity = navOp <= 1 ? 1 - navOp : 0;
		const styles = `
		      background: rgba(255,108,10, ${navOp});
		      `;
		const styles1 = `
			    color: rgba(255, 255, 255, ${navOp});
			    `;
		this.navStyle = topHeight > 10 ? styles : '';
		this.bgc = topHeight > 10 ? `rgba(255,108,10, ${navOp})` : '';
		this.fontColor = topHeight > 10 ? styles1 : '';
	},
	methods: {
		getTabbarHeight(e) {
			console.log('eeeeeeeee', e);
			this.tabbarHeight = e;
		},
		checkGoodNumber(goodsInfoCode, count) {
			const active = this.activeGoods;
			const goods = this.flowList;
			this.flowList.forEach(e => {
				if (goodsInfoCode == e.goodsInfoCode) {
					e.num = count;
				}
			});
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
					// 如果没有在购物车内情空角标
					this.flowList.forEach(e1 => {
						const tag = res.effective.some(e => {
							return e.goodsInfoCode == e1.goodsInfoCode;
						});
						if (!tag) {
							e1.num = 0;
						}
					});
					this.activeGoods.forEach(e1 => {
						const tag = res.effective.some(e => {
							return e.goodsInfoCode == e1.goodsInfoCode;
						});
						if (!tag) {
							e1.num = 0;
						}
					});
					res.effective.forEach(e => {
						carNum1 += e.goodsNum;
						this.flowList.forEach(e1 => {
							console.log(e.goodsInfoCode, e1.goodsInfoCode);
							if (e.goodsInfoCode == e1.goodsInfoCode) {
								e1.num = e.goodsNum;
							}
						});

						this.activeGoods.forEach(e1 => {
							console.log(e.goodsInfoCode, e1.goodsInfoCode);
							if (e.goodsInfoCode == e1.goodsInfoCode) {
								e1.num = e.goodsNum;
							}
						});
						// this.checkGoodNumber(e.goodsInfoCode, e.goodsNum);
					});
					console.log('carNum1', carNum1);
					carNum1 = carNum1 > 999 ? 999 : carNum1;
					uni.setTabBarBadge({
						index: 2,
						text: carNum1.toString()
					});
				} else {
					this.flowList.forEach(e1 => {
						e1.num = 0;
					});

					this.activeGoods.forEach(e1 => {
						e1.num = 0;
					});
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

		applyNew() {
			uni.navigateTo({
				url: '/public/application/application?new=1'
			});
		},
		login() {
			if (!this.isLogin) {
				uni.redirectTo({
					url: '/pages/login/login'
				});
			} else {
				this.$apis.applyList().then(res => {
					// console.log('res', res);
					if (res) {
						if (res.rows.length == 0) {
							uni.navigateTo({
								url: '/public/application/application'
							});
						} else {
							const arr = res.rows;
							const haveLoading = arr.some(el => {
								return el.auditStatus == 1;
							});
							const haveError = arr.some(el => {
								return el.auditStatus == 3;
							});
							console.log('haveLoading', haveLoading, 'haveError', haveError);
							if (haveLoading) {
								console.log('haveLoading');
								let applyCode = null;
								arr.forEach(e => {
									if (e.auditStatus == 1) {
										applyCode = e.applyCode;
									}
								});
								console.log('haveLoading', applyCode);
								// if (this.new == 1) {
								// 	this.loading = false;
								// 	return;
								// }
								uni.redirectTo({
									url:
										'/public/application-loading/application-loading?applyCode=' +
										applyCode +
										'&type=loading'
								});
								return;
							}
							if (haveError) {
								console.log('haveError');
								let applyCode = null;
								arr.forEach(e => {
									if (e.auditStatus == 3) {
										applyCode = e.applyCode;
									}
								});
								console.log('haveLoading', applyCode);
								uni.redirectTo({
									url:
										'/public/application-loading/application-loading?applyCode=' +
										applyCode +
										'&type =err'
								});
								return;
							}
							this.loading = false;
						}
					}
				});
			}
		},

		handlerSearch() {
			uni.navigateTo({
				url: '/public/search/search'
			});
		},
		getUserInfo() {
			if (!this.isLogin) {
				this.loading = false;
				return false;
			}
			this.$apis.getInfo().then(res => {
				if (res) {
					this.loading = false;
					// res.rolePermission = 0;
					this.userInfo = res;
					uni.setStorageSync('userInfo', res);
				}
			});
		},
		detail(item, type) {
			if (type) {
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
		toBannerDetail(item) {
			if (item.type == 1) {
				if (item.url) {
					uni.navigateTo({
						url: '/public/bannerWebView/bannerWebView?url=' + item.url
					});
				}
			} else if (item.type == 3) {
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
		nav() {
			let info = uni.getSystemInfoSync();
			let menuButtonInfo = uni.getMenuButtonBoundingClientRect();
			console.log(menuButtonInfo,'menuButtonInfo')
			this.statusBarHeight = info.statusBarHeight;
			this.windowWidth = info.windowWidth;
			this.navBarHeight =
				menuButtonInfo.bottom -
				info.statusBarHeight +
				(menuButtonInfo.top - info.statusBarHeight) +
				4;
			this.statusBarHeight = info.statusBarHeight;
			this.navH = info.statusBarHeight;
			this.totalHeight = this.statusBarHeight + this.navBarHeight;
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
			console.log('this.globalData.navBarHeight------------', navBarHeight);
		},
		banner() {
			const data = {
				cityCode: uni.getStorageSync('storeInfo')
					? uni.getStorageSync('storeInfo').cityCode
					: '710000'
			};
			this.$apis.banner(data).then(res => {
				console.log(res);
				if (res) {
					this.bannerList = res.rows;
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
				// if (res) {
				console.log('res', res);
				uni.showToast({
					title: '添加成功',
					duration: 2000
				});
				this.refresh();
				// }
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
					this.getGoodsList();
				}
			});
		},
		clickGroup(item) {
			this.goodsListPage = 1;
			this.typeList.forEach(e => {
				if (e.categoryId == item.categoryId) {
					e.active = true;
					this.acitveId = e.categoryId;
				} else {
					e.active = false;
				}
			});
			this.flowList = [];
			this.getGoodsList();
		},
		getActivityGoodsList() {
			// console.log('-----------触底——------------');
			const data = {
				cityCode: uni.getStorageSync('storeInfo')
					? uni.getStorageSync('storeInfo').cityCode
					: '710000',
				pageSize: 10,
				pageNo: this.acitveIdPageNo
			};
			let newcardList = [];
			this.$apis.activityGoodsList(data).then(res => {
				if (res) {
					// 	activityDescription: '每日限量发售，手慢无',
					// activityTitle: '超值低价'
					this.activeGoodsInfo.activityDescription = res.activityDescription;
					this.activeGoodsInfo.activityTitle = res.activityTitle;
					newcardList = res.page.rows;

					if (!newcardList.length == 0) {
						//判断是否还有新数据
						this.acitveIdPageNo++;
						this.activeGoods = this.activeGoods.concat(newcardList);
						this.activeGoods.forEach(e => {
							this.$set(e, 'num', 0);
						});
						this.loadStatus = 'loadmore';
					} else {
						this.loadStatus = 'nomore';
						this.showNoMore = true;
					}
				}
				this.refresh();
			});
		},
		getGoodsList() {
			this.loadStatus = 'loading';
			const data = {
				cityCode: uni.getStorageSync('storeInfo')
					? uni.getStorageSync('storeInfo').cityCode
					: '710000',
				isIndex: 1,
				categoryId: this.acitveId,
				isShoppingCart: 0,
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
			});
		},

		switchList(callback) {
			if (!this.isLogin) return false;
			// if (!uni.getStorageSync('storeInfo')) return false;
			this.$apis.switchList().then(res => {
				console.log(res);
				if (res) {
					this.storeList = res.rows;
					// this.storeList.forEach(res => {
					// 	this.$set(res, 'checked', false);
					// });
					console.log(uni.getStorageSync('storeList'));
					if (
						!uni.getStorageSync('storeList') ||
						(uni.getStorageSync('storeList') &&
							uni.getStorageSync('storeList').length == 0)
					) {
						console.log('--------------2--------------');
						this.storeList.forEach((e, i) => {
							if (i == 0) {
								// e.checked = true;
								this.$set(e, 'checked', true);
								this.storeInfo = e;
							} else {
								// e.checked = false;
								this.$set(e, 'checked', false);
							}
						});
					} else {
						const oldList = uni.getStorageSync('storeList');
						console.log('--------------3--------------', oldList);
						let checkedId = '';
						oldList.forEach(e => {
							if (e.checked) {
								checkedId = e.storeInfoCode;
							}
							// this.storeList.forEach((ee, index) => {
							// 	if (index == 0) {
							// 		ee.checked = true;
							// 		this.storeInfo = e;
							// 	}
							// });20220210444430931017729
							// 20220212493512806402
							// 20220210444430931017729
						});
						this.storeList.forEach(res => {
							if (res.storeInfoCode == checkedId) {
								this.$set(res, 'checked', true);
								this.storeInfo = res;
							} else {
								this.$set(res, 'checked', false);
							}
						});
					}
					uni.setStorageSync('storeInfo', this.storeInfo);
					uni.setStorage({
						key: 'storeInfo',
						data: this.storeInfo,
						success: () => {
							callback && callback();
						}
					});
					uni.setStorageSync('storeList', this.storeList);
				} else {
					callback && callback();
				}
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
		},
		applyList(callback) {
			callback && callback();
			// this.$apis.applyList().then(res => {
			// 	console.log(res);
			// 	if (res) {
			// 		res.rows.forEach(e => {
			// 			if (e.auditStatus == 2) {
			// 				uni.setStorageSync('storeInfo', e);
			// 			}
			// 		});
			// 	}
			// });
		},
		swiperChange(e) {
			this.currentSwiper = e.detail.current;
		},
		chooseTag(index) {
			this.tagList[index].isSelect = true;
		}
	}
};
</script>
<style lang="scss" scoped>
.home-warp {
	width: 100%;
	height: 100vh;
	margin-bottom: 200rpx;
	.head {
		width: 750rpx;
		height: 684rpx;
		background: linear-gradient(180deg, #ff6c0a 0%, #ffa847 80%, rgba(255, 175, 78, 0) 100%);
		.header {
			// background-color: #ff6c0a;
			position: fixed;
			left: 0;
			top: 0;
			width: 100vw;
			z-index: 999999;
		}
		.title {
			font-size: 34rpx;
			font-family: PingFangSC-Medium, PingFang SC;
			font-weight: 500;
			color: #ffffff;
		}
	}
}
.navbar-fixed {
	position: fixed;
	width: 100vw;
	left: 0;
	z-index: 999999;
	// background-color: #ff6c0a;
	.address {
		position: absolute;
		left: 20rpx;
	}
}

.main {
	position: relative;
	padding: 0 20rpx;
	.search-box {
		width: 100%;
		margin-bottom: 20rpx;
		// position: relative;
		.user-logo {
			flex-shrink: 0;
			border-radius: 50%;
			width: 72rpx;
			height: 72rpx;
			border: 2rpx solid #ffffff;
			margin-right: 24rpx;
			overflow: hidden;
			image {
				flex-shrink: 0;
				width: 100%;
				height: 100%;
			}
		}
		.search {
			width: 710rpx;
			height: 72rpx;
			padding: 0 20rpx;
			background: #f8f8f8;
			border-radius: 16rpx;
			color: #999;
		}
		.pb-group {
			position: absolute;
			left: 0rpx;
			// bottom: -200rpx;
			width: 100vw;
			z-index: 99999;
			// padding: 24rpx 20rpx;
			.pb-main {
				width: 100%;
				min-height: 354 rpx;
				background: #ffffff;
				padding: 24rpx 20rpx 28rpx 20rpx;
				.h1 {
					font-size: 28rpx;
					font-family: PingFangSC-Medium, PingFang SC;
					font-weight: 500;
					color: #333333;
					margin-bottom: 24rpx;
				}
				.store {
					width: 710rpx;
					height: 152rpx;
					border-radius: 8rpx;
					border: 2rpx solid #dddddd;
					padding: 16rpx;
					margin-bottom: 20rpx;
					// overflow: hidden;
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
						right: -2rpx;
						top: -2rpx;
						width: 54rpx;
						height: 54rpx;
						background: #ff822e;
						border-radius: 0rpx 8rpx 0rpx 8rpx;
						image {
							width: 24rpx;
							height: 24rpx;
						}
					}
				}

				.active {
					border-color: #ff822e !important;
				}
				.apply {
					font-size: 28rpx;
					font-family: PingFangSC-Medium, PingFang SC;
					font-weight: 500;
					color: #ff822e;
					image {
						width: 16rpx;
						height: 16rpx;
						margin-right: 8rpx;
					}
				}
			}
			.bg1 {
				width: 100vw;
				height: 100vh;
				background-color: #333;
				opacity: 0.6;
			}
		}
	}
	.swiper-box-group {
		margin-bottom: 16rpx;
	}
	.swiper-box {
		width: 710rpx;
		height: 226rpx;
		// background: red;
		.item {
			width: 710rpx;
			height: 226rpx;
			border-radius: 10rpx;
		}
	}
	.icon-line {
		margin-bottom: 20rpx;
		color: #fff;
		// font-size: 300;
		// font-size: 24rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		i {
			margin-right: 6rpx;
		}
		text {
			font-size: 20rpx;
			margin-right: 14rpx;
			&:last-of-type {
				margin-right: 0;
			}
		}
	}
	.hot-box {
		width: 710rpx;
		// height: 408rpx;
		margin-bottom: 24rpx;
		font-weight: 200;
		background: #ffffff;
		border-radius: 16rpx;
		padding: 20rpx 24rpx;
		box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
		.goods-box {
			display: inline-block;
			white-space: nowrap;
			.good {
				display: inline-block;
				flex-shrink: 0;
				position: relative;
				width: 216rpx;
				// height: 316rpx;
				background: #ffffff;
				border-radius: 12rpx;
				padding: 12rpx;
				z-index: 8;
			}
			.goods-img {
				width: 192rpx;
				height: 192rpx;
				border-radius: 10rpx;
				margin-bottom: 12rpx;
			}

			.title {
				width: 192rpx;
				height: 36rpx;
				font-size: 26rpx;
				font-weight: 500;
				color: #333333;
				margin-bottom: 8rpx;
			}
			.pirice {
				font-size: 24rpx;
				font-weight: 600;
				color: #ff822e;
			}
			.add {
				// position: absolute;
				z-index: 10;
				width: 40rpx;
				height: 40rpx;
				// right: 12rpx;
				// bottom: 12rpx;
			}
		}
	}
	.goods-list {
		width: 100%;
		margin-bottom: 20rpx;
		// height: 1196rpx;
		// background: #FFFFFF;
		box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
		border-radius: 16rpx;
		.list-left {
			flex-wrap: wrap;
		}
		.goods-type {
			width: 100%;
			height: 108rpx;
			background: rgba(193, 172, 158, 0.1);
			border-radius: 16rpx 16rpx 0rpx 0rpx;
			.group {
				width: 178rpx;
				height: 100%;
			}
			.active {
				background: linear-gradient(180deg, #ffb85b 0%, #ff822e 100%);
				border-radius: 16rpx 16rpx 0rpx 0rpx;
				text {
					&:nth-of-type(1) {
						color: #ffffff;
					}
					&:nth-of-type(2) {
						color: rgba(255, 255, 255, 0.8);
					}
				}
			}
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
	.mark {
		position: absolute;
		top: 0;
		left: 0;
		width: 120rpx;
		height: 44rpx;
		background: linear-gradient(90deg, #ff660f 0%, #ff5148 100%);
		border-radius: 12rpx 0rpx 12rpx 0rpx;
		font-size: 24rpx;
		font-weight: 500;
		color: #ffffff;
		display: flex;
		align-items: center;
		justify-content: center;
	}
	.add {
		width: 40rpx;
		height: 40rpx;
		// position: absolute;
		// right: 8rpx;
		// bottom: 50rpx;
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
			background: #ffebea;
			border-radius: 4rpx;
			font-size: 24rpx;
			font-weight: 400;
			color: #ff5148;
			margin-right: 8rpx;
		}
	}
	.priceUnit {
		margin-top: 20rpx;
		text {
			font-size: 28rpx;
			font-weight: 600;
			color: #ff822e;
		}
	}
	.priceLabel {
		margin-top: 6rpx;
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
		background: #ff822e;
		border-radius: 28rpx;
		color: #fff;
	}
}
</style>
