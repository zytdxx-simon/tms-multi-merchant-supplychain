<template>
	<view v-if="!loading" class="home-warp">
		<view class="head u-skeleton">
			<view class="header-fixed">
				<view :style="{ height: `${settingInfo.statusBarHeight}px`}"></view>
				<view class="content-wrap" :style="{height: `${settingInfo.mainHeight}px`,width:`${fixedWidth}`}">
					<view class="address d-flex d-c"
						style="font-size: 30rpx; font-weight: 500; color: #fefefe;flex-shrink: 0;">
						<image src="/static/images/common/locationNew.png" mode=""
							style="width: 15rpx;height:26rpx; margin-right: 10rpx"></image>
						{{ cityMsg || '西安站' }}
					</view>
					<view class="search-box flex-item-center" @click="handlerSearch">
						<image class="search-icon" src="/static/images/common/search1.png" mode=""
							style="width: 26rpx;height:26rpx;"></image>
						<text class="text1">搜索您想要的食品</text>
					</view>
				</view>
			</view>
			<view :style="{ height: `${settingInfo.statusBarHeight}px`}"></view>
			<view :style="{height: `${settingInfo.mainHeight}px`}">

			</view>
			<view class="swiper-container">
				<swiper class="swiper-wrap" @change="changeSwiper" :indicator-dots="false" :autoplay="true"
					:interval="5000">
					<swiper-item v-for="(item,i) in bannerList" :key="i">
						<image @click="toBannerDetail(item)" class="swiper-item-img" :src="item.img" mode="aspectFill"></image>
					</swiper-item>

				</swiper>

				<view class="dots-wrap flex-item-center">
					<view
						:style="{'marginRight':i==(bannerList.length-1)?'0':'28rpx','background':swiperIndex==i?'#c1d94d':'#b4b4b4'}"
						class="item-dots flex-center" v-for="(item,i) in bannerList" :key="i">

					</view>
				</view>

			</view>
			<view class="group-one-wrap">
				<view @click="navCategory(index)" class="menu-item" v-for="(info,index) in typeList" key="index">
					<image :src="info.catpic" mode="" class="icon"></image>
					<text class="text1">{{info.name}}</text>
				</view>
			</view>
			<view class="group-two-wrap">
				<scroll-view scroll-x="true" >
					<view style="display: flex;flex-wrap: nowrap;">
						<view @click="detail(item, 1)" class="left-box" v-for="(item,i) in activeGoods" :key="i" style="flex-shrink: 0;margin-right: 24rpx;">
							<text class="title">{{activeGoodsInfo.activityTitle}}</text>
							<!-- <view class="time-box flex-center">
								<view class="action1">3</view>
								<view class="action1">1</view>
								<view class="action2">:</view>
								<view class="action1">2</view>
								<view class="action1">6</view>
							</view> -->
							<view class="text-one-line" style="text-align: center;">{{item.goodsName}}</view>
							<image class="goods-img"
								:src="item.goodsImg"
								mode="aspectFill"></image>
						</view>
					</view>
				</scroll-view>
				
				<!-- <view class="right-box">
					<view class="box1">
						<image class="bg-img"
							src="http://119.6.50.233:9009/api/file/ad96e676-f04c-42e5-8a47-c6aa4a72cd34.png"
							mode="aspectFill"></image>
						<view class="content-wrap">
							<view class="text1">每日新鲜</view>
							<view class="text2">特价商品 准时抢鲜</view>
						</view>
					</view>
					<view class="box1">
						<image class="bg-img"
							src="http://119.6.50.233:9009/api/file/ad96e676-f04c-42e5-8a47-c6aa4a72cd34.png"
							mode="aspectFill"></image>
						<view class="content-wrap">
							<view class="text1">每日新鲜</view>
							<view class="text2">特价商品 准时抢鲜</view>
						</view>
					</view>
				</view> -->
			</view>
			<view class="group-three-wrap">
				<view class="title-wrap base-flex-between">
					<view class="left-box flex-center">
						<view class="line"></view>
						<text class="left-text">热门推荐</text>
					</view>
					<view class="right-box flex-center">
						<!-- <text class="right-text">查看更多</text>
						<image src="/static/images/common/arrow2.png" class="right-icon"></image> -->
					</view>
				</view> 
				<view class="goods-list base-flex-between">
					<view @tap="detail(item)" class="goods-item" v-for="(item,i) in flowList" :key="item.goodsInfoCode">
						<view class="top-box flex-item-center">
							<image class="goods-img" :src="item.goodsImg" mode="aspectFill"></image>
						</view>
						<view class="text1 text-one-line">{{item.goodsName}}</view>
						<view class="box1 base-flex-between">
							<text class="text2">{{item.specification}}</text>
							<!-- <text class="text2">月售1535</text> -->
						</view>
						<view class="box2 base-flex-between">
							<view v-if="isLogin && userInfo.rolePermission == 3">
								<text class="text3">￥</text>
								<text class="text4">{{ `${item.salePrice}元/${item.priceUnit}` }}</text>
							</view>
							<view v-else>
								<text class="text3">￥</text>
								<text class="text4">?/件</text>
							</view>
							<view class="" style="position: relative">
								<view v-if="item.num && item.num > 0" class="dot-add">
									{{ item.num }}
								</view>
								<image @tap.native.stop="addGoods(item.goodsInfoCode)" src="/static/images/common/home-cart.png" class="cart-box"></image>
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
		<!-- <view @tap="showStoreSelect" v-if="isLogin && userInfo.rolePermission == 3" class="fixed-btn flex-item-center" :style="{top:storeTop}">
			<view class="content-box">
				<view class="text">切换门店</view>
			</view>
		</view>  v-if="isLogin && userInfo.rolePermission == 3"-->
		<view @tap="showStoreSelect" :class="drawClass" v-if="isLogin && userInfo.rolePermission == 3 && leftDrawBtn" class="fixed-btn flex-center uni-transition"
			:style="{top:storeTop}">
			切换门店
			
		</view>
		<view class="action-btn flex-item-center" :style="{top:storeTop}" v-if="isLogin && userInfo.rolePermission == 3" @tap="changeStoreBtn">
			<view class="action-box flex-item-center">
				<image :class="leftDrawBtn?'btn1':'btn2'" class="btn3" src="/static/images/common/add-new.png" style="width: 40rpx;height: 40rpx;" mode=""></image>
			</view> 
			
		</view>
		<uni-popup type="center" ref="popup">
			<view class="pb-main">
				<view class="h1">我在当前站点有 {{ storeList.length }} 个门店</view>
				<scroll-view scroll-y="true" style="max-height: 500rpx;">
					<view v-for="(item, index) in storeList" :key="index" class="store d-flex"
						@click="changeStore(item.storeInfoCode)" :class="item.checked ? 'active' : ''">
						<image class="img1" :src="item.shopImage" mode=""></image>
						<view class="store-info">
							<view class="h2">{{ item.storeName }}</view>
							<view class="h3">{{ item.address }}</view>
						</view>
						<view v-if="item.checked" class="checked d-flex d-c-c">
							<image src="../../static/images/common/checked_2.png" mode=""></image>
						</view>
					</view>
				</scroll-view>


				<view class="apply d-flex d-c-c" @click="applyNew">
					<image src="../../static/images/common/apply1.png" mode=""></image>
					申请门店
				</view>
			</view>
		</uni-popup>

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
	import uniPopup from '@/components/uni-popup/uni-popup.vue'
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
				tabbars: [{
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
				carNum1: 0,
				fixedWidth: null,
				swiperList: [{
					image: 'http://119.6.50.233:9009/api/file/ad96e676-f04c-42e5-8a47-c6aa4a72cd34.png'
				}, {
					image: 'http://119.6.50.233:9009/api/file/9399cd60-b316-4bb4-a30d-2a7814471346.png'
				}, {
					image: 'http://119.6.50.233:9009/api/file/11af28b9-2183-4831-b9ae-cd7edc75a5cc.png'
				}],
				swiperIndex: 0,
				storeTop: null,
				leftDrawBtn: true,
				drawClass: "slide-right-active",
				categoryImgList:['/static/imgs/catepic/cate1.png','/static/imgs/catepic/cate2.png','/static/imgs/catepic/cate3.png','/static/imgs/catepic/cate4.png','/static/imgs/catepic/cate5.png','/static/imgs/catepic/cate6.png','/static/imgs/catepic/cate7.png']
			};
		},
		computed: {
			isLogin() {
				return !this.$_.isEmpty(uni.getStorageSync('token'));
			}
		},
		components: {
			uniPopup
		},
		onReady() {
			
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
					var myAmapFun = new amapFile.AMapWX({
						key: markersData.key
					});
					console.log('当前位置：' + JSON.stringify(res));
					// res.latitude, res.longitude
					myAmapFun.getRegeo({
						location: '' + res.longitude + ',' + res.latitude +
							'', //location的格式为'经度,纬度'
						success: e => {
							that.city = e[0].regeocodeData.addressComponent.city; //城市
							that.province = e[0].regeocodeData.addressComponent.province; //省份
							console.log(that.city, that.province);
						},
						fail: info => {

							that.city = '西安市'; //城市
							that.province = '陕西省'; //省份

							console.log('定位失败 改为西安', info);
						}
					});
				},
				fail: function(res) {
					that.city = '西安市'; //城市
					that.province = '陕西省'; //省份
					console.log(res, 'infoinfoinfo');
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
			this.getGoodsList();
			this.nav();
		},
		onShow() {
			this.getUserInfo();
			this.applyList(() => {
				this.switchList(() => {
					// this.getActivityGoodsList();
					this.getGoodsList();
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
			this.pageNo = 1;
			this.getUserInfo();
			this.applyList(() => {
				this.switchList(() => {
					this.banner();
					this.getTypeList();
					this.getGoodsList();
					// this.getActivityGoodsList();
					uni.stopPullDownRefresh();
				});
				// this.applyList();
			});
		},
		onUnload() {
			// 清理可能存在的定时器，防止页面卸载后继续执行
			// 这可以避免开发者工具的 __subPageFrameEndTime__ 错误
			console.log('home page unloaded');
		},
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
			navCategory(index){
				let categoryId=uni.getStorageSync('categoryId');
				uni.setStorageSync('categoryId',this.typeList[index].categoryId);
				uni.switchTab({
					url:'/pages/tabbar/shopping'
				})
			},
			addGoods(item) {
				if (!this.isLogin) {
					uni.redirectTo({
						url: '/pages/login/login'
					});
					return;
				}
				if(this.userInfo.rolePermission != 3){
					// 未申请门店：跳转到B2B门店助手插件页面
					uni.redirectTo({
						url: '/public/storeAuth/storeAuth'
					});
					return;
				}
				uni.showLoading({
					title:'加载中...'
				})
				const data = {
					storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
					goodsType: 'area',
					goodsInfoCode: item
				};
				this.$apis.addGoods(data).then(res => {
					uni.hideLoading();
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
			changeStoreBtn() {
				if (this.leftDrawBtn) {
					this.hideDras();
				} else {
					this.showDraw();
				}
			},
			showDraw() {
				this.leftDrawBtn = true;
				setTimeout(() => {
					this.drawClass = "slide-right-active";
				}, 25);
			},
			hideDras() {
				this.drawClass = "slide-right-in";
				setTimeout(() => {
					this.leftDrawBtn = false;
				}, 330);
			},
			showStoreSelect() {
				this.$refs.popup.open();
			},
			changeSwiper(e) {
				//console.log(e);
				this.swiperIndex = e.detail.current;
			},
			// 计算两个时间差 dateBegin 开始时间
			timeFn(dateBegin) {
				//如果时间格式是正确的，那下面这一步转化时间格式就可以不用了
				var dateEnd = new Date(); //获取当前时间
				var dateDiff = dateEnd.getTime() - dateBegin; //时间差的毫秒数
				//计算相差分钟数
				var minutes = Math.floor(dateDiff / (60 * 1000)) //计算相差分钟数
				//计算相差秒数
				var leave3 = dateDiff % (60 * 1000) //计算分钟数后剩余的毫秒数
				var seconds = Math.round(leave3 / 1000);
				seconds < 10 ? '0' + seconds : seconds;
				var leave4 = leave3 % (60 * 1000) //计算分钟数后剩余的毫秒数
				var minseconds = Math.round(leave4 / 1000)
				secominsecondsnds < 10 ? '0' + minseconds : minseconds;
				return timeFn;
			},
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
				// 新用户：跳转到B2B门店助手插件页面
				uni.navigateTo({
					url: '/public/storeAuth/storeAuth'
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
								// 新用户：跳转到B2B门店助手插件页面
								uni.navigateTo({
									url: '/public/storeAuth/storeAuth'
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
										url: '/public/application-loading/application-loading?applyCode=' +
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
										url: '/public/application-loading/application-loading?applyCode=' +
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
					// console.log(res,'reslogin')
					if (res) {
						this.loading = false;
						// res.rolePermission = 0;
						this.userInfo = res;
						uni.setStorageSync('userInfo', res);
						this.$forceUpdate();
					}
				});
			},
			detail(item, type) {
				console.log(item, 'detail')
				if (type) {
					uni.navigateTo({
						url: '/public/detail/detail?goodsInfoCode=' + item.goodsInfoCode + '&&activity=1'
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
						url: '/public/detail/detail?goodsInfoCode=' + item.goodsInfoCode + '&&activity=1'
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
				this.fixedWidth = menuButtonInfo.left + 'px';
				console.log(menuButtonInfo, 'menuButtonInfo')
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
				this.storeTop = navBarHeight + uni.upx2px(40) + 'px';
				console.log(this.storeTop, 'this.storeTop')
			},
			banner() {
				const data = {
					cityCode: uni.getStorageSync('storeInfo') ?
						uni.getStorageSync('storeInfo').cityCode : '710000'
				};
				this.$apis.banner(data).then(res => {
					console.log(res);
					if (res) {
						this.bannerList = res.rows;
					}
				});
			},
			addGoodsNew(item, type) {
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
				this.$apis
					.categoryList()
					.then(res => {
						if (res) {
							let dataList=res.slice(0, 12);
							// 使用后端返回的catpic，如果没有则使用默认图片
							dataList.forEach((item,i)=>{
								// 如果catpic为空或无效，使用默认图片
								if (!item.catpic || item.catpic.trim() === '') {
									item.catpic = this.categoryImgList[i % this.categoryImgList.length];
								}
							})
							console.log(dataList,'dataList')
							this.typeList = dataList;
						}
					})
					.catch(() => {
						
					});
				// this.$apis.indexList().then(res => {
				// 	if (res) {
				// 		res.forEach((e, i) => {
				// 			e.active = false;
				// 			if (i == 0) {
				// 				e.active = true;
				// 				this.acitveId = e.categoryId;
				// 			}
				// 		});
				// 		this.typeList = res.slice(0, 7);
				// 		console.log(this.typeList, 'typeList')
				// 		this.getGoodsList();
				// 	}
				// });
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
					cityCode: uni.getStorageSync('storeInfo') ?
						uni.getStorageSync('storeInfo').cityCode : '710000',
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
					cityCode: uni.getStorageSync('storeInfo') ?
						uni.getStorageSync('storeInfo').cityCode : '710000',
					isIndex: 1, //1首页 0非首页
					categoryId: getApp().globalData.homeCategoryId,
					isShoppingCart: 0, //0非购车 1购物车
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
	.fixed-btn {
		position: fixed;
		right: 29rpx;
		width: 169rpx;
		height: 58rpx;
		background-color: $themeColor;
		z-index: 90;
		border-radius: 58rpx 0 0 58rpx;
		padding-left: 26rpx;
		font-size: 24rpx;
		color: #fff;
		
	}
	.action-btn{
		position: fixed;
		right: 0;
		height: 58rpx;
		width: 58rpx;
		background-color: transparent;
		.action-box{
			// background-color: $themeColor;
			background-color: #fff;
			height: 58rpx;
			width: 58rpx;
			border-radius: 58rpx;
		}
		.btn1{
			transform: rotate(135deg);
		}
		.btn2{
			transform: rotate(0deg); 
		}
		.btn3{
			transition-timing-function: ease;
			transition-duration: 0s;
			transition-property: transform, opacity;
		}
		// border-radius: 58rpx;
		
		z-index: 91;
	}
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

	.swiper-container {
		position: relative;

		.dots-wrap {
			position: absolute;
			bottom: 24rpx;
			left: 0;
			width: 100%;
			z-index: 20;

			.item-dots {
				width: 9rpx;
				height: 9rpx;
				border-radius: 8rpx;
				background-color: rgba(255, 255, 255, .36);
			}
		}

		.swiper-wrap {
			width: 100%;
			height: 316rpx;

			.swiper-item-img {
				width: 100%;
				height: 316rpx;
			}
		}

	}

	.group-one-wrap {
		display: flex;
		flex-wrap: wrap;
		padding: 42rpx 0 24rpx;

		.menu-item {
			margin-bottom: 18rpx;
			width: 25%;
			display: flex;
			flex-direction: column;
			align-items: center;
			margin-bottom: 18rpx;

			.icon {
				width: 95rpx;
				height: 95rpx;
				margin-bottom: 10rpx;
			}

			.text1 {
				font-size: 24rpx;
				color: #787878;
			}
		}
	}

	.group-two-wrap {
		// background-color: #eef5ed;
		padding: 16rpx 30rpx;
		box-shadow: 0px 0px 10rpx -6rpx rgba(97, 155, 81, 0.2);

		.left-box {
			width: 255rpx;
			height: 282rpx;
			background-color: #ffffff;
			box-shadow: 0px 0px 57rpx 0px rgba(97, 155, 81, 0.2);
			padding-top: 16rpx;
			display: flex;
			flex-direction: column;
			align-items: center;

			.title {
				font-size: 24rpx;
				color: $themeColor;
				margin-bottom: 10rpx;
			}

			.time-box {
				.action1 {
					width: 34rpx;
					height: 34rpx;
					background-color: #d74c1b;
					text-align: center;
					line-height: 34rpx;
					font-size: 24rpx;
					color: #fff;
					margin-left: 10rpx;
				}

				.action2 {
					font-size: 24rpx;
					color: #d74c1b;
					margin-left: 10rpx;
				}
			}

			.goods-img {
				width: 158rpx;
				height: 158rpx;
				margin-top: 16rpx;
				border-radius: 50%;
			}
		}

		.right-box {
			display: flex;
			flex-direction: column;
			justify-content: space-between;
			height: 282rpx;

			.box1,
			.box1 {
				width: 413rpx;
				height: 134rpx;
				background-color: #ffffff;
				box-shadow: 0px 0px 57rpx 0px rgba(97, 155, 81, 0.2);
				position: relative;

				.bg-img {
					width: 100%;
					height: 100%;
					position: absolute;
					left: 0;
					top: 0;
				}

				.content-wrap {
					position: relative;
					z-index: 5;
					padding: 12rpx 20rpx;

					.text1 {
						font-size: 24rpx;
						color: $themeColor;
					}

					.text2 {
						font-size: 18rpx;
						color: #646464;
						margin-top: 8rpx;
					}
				}
			}
		}
	}

	.group-three-wrap {
		padding: 10rpx 30rpx 10rpx;

		.title-wrap {
			margin-bottom: 10rpx;

			.left-box {
				.line {
					width: 4rpx;
					height: 30rpx;
					background-color: #fb5746;
				}

				.left-text {
					font-size: 32rpx;
					color: #333;
					margin-left: 12rpx;
				}
			}

			.right-box {
				padding: 10rpx 0 10rpx 40rpx;

				.right-text {
					font-size: 22rpx;
					color: #777777;
				}

				.right-icon {
					width: 10rpx;
					height: 20rpx;
					margin-left: 12rpx;
				}
			}
		}

		.goods-list {
			margin-top: 18rpx;
			flex-wrap: wrap;

			.goods-item {
				width: 330rpx;
				margin-bottom: 24rpx;

				.top-box {
					width: 330rpx;
					height: 330rpx;
					background-color: #ececec;
					border-radius: 20rpx;
					margin-bottom: 18rpx;

					.goods-img {
						width: 263rpx;
						height: 263rpx;
					}
				}

				.text1 {
					font-size: 28rpx;
					color: #333;
				}

				.box1 {
					margin: 4rpx 0;

					.text2 {
						font-size: 18rpx;
						color: #777;
					}
				}

				.box2 {
					.text3 {
						font-size: 20rpx;
						color: #fb5746;
					}

					.text4 {
						font-size: 32rpx;
						color: #fb5746;
					}

					.cart-box {
						width: 40rpx;
						height: 40rpx;
					}
				}
			}
		}
	}

	.home-warp {
		width: 100%;
		height: 100vh;
		padding-bottom: 300rpx;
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
			background: #0099ff;
			border-radius: 28rpx;
			color: #fff;
		}
	}

	.pb-main {
		width: 100%;
		min-height: 154 rpx;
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
				background: #0099ff;
				border-radius: 0rpx 8rpx 0rpx 8rpx;

				image {
					width: 24rpx;
					height: 24rpx;
				}
			}
		}

		.active {
			border-color: #0099ff !important;
		}

		.apply {
			font-size: 28rpx;
			font-family: PingFangSC-Medium, PingFang SC;
			font-weight: 500;
			color: #0099ff;

			image {
				width: 16rpx;
				height: 16rpx;
				margin-right: 8rpx;
			}
		}
	}
	// .slide-right-in {
	//   // transform: translateX(100%);
	// 	width: 0 !important;
	// }
	
	// .slide-right-active {
	//   // transform: translateX(0%);
	// 	width: 170rpx !important;
	// }
	.uni-transition {
	  transition-timing-function: ease;
	  transition-duration: 0.36s;
	  transition-property: transform, opacity,width;
	}
</style>
