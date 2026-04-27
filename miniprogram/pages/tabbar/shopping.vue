<template>
	<view class="u-wrap">
		<!-- <view class="u-search-box d-flex d-c-b" @click="handlerSearch">
			<view class="u-search-inner">
				<u-icon name="search" color="#909399" :size="28"></u-icon>
				<text class="u-search-text">搜索想要买的商品</text>
			</view>
			<view class="d-flex d-c-c">搜索</view>
		</view> -->
		<view class="header-fixed">
			<view :style="{ height: `${settingInfo.statusBarHeight}px`}"></view>
			<view class="content-wrap" :style="{height: `${settingInfo.mainHeight}px`,width:`${fixedWidth}`}">
				<view class="address d-flex d-c"
					style="font-size: 30rpx; font-weight: 500; color: #fefefe;flex-shrink: 0;">
					<image src="/static/images/common/category.png" mode=""
						style="width: 28rpx;height:28rpx; margin-right: 10rpx"></image>
					分类
				</view>
				<view class="search-box flex-item-center" @click="handlerSearch">
					<image class="search-icon" src="/static/images/common/search1.png" mode=""
						style="width: 26rpx;height:26rpx;"></image>
					<text class="text1">搜索您想要的食品</text>
				</view>
			</view>
		</view>
		<!-- <view class="tab-box">
			<u-tabs
				:list="firstList"
				:active-color="'#FFA525'"
				:is-scroll="true"
				:current="currentTab"
				@change="change"
			></u-tabs>
			<view v-if="!showMore" @click="showMore = !showMore" class="show-more d-flex d-c-c">
				<u-icon name="arrow-down" color="#000" size="24"></u-icon>
			</view>
			<view v-if="showMore" class="more-box">
				<view class="bg"></view>
				<view style="position: relative; z-index: 11">
					<view class="more-title d-flex d-c-b">
						<text>全部分类</text>
						<u-icon
							name="close"
							color="#000"
							size="32"
							@click="showMore = !showMore"
						></u-icon>
					</view>
					<view class="more-main">
						<view
							v-for="(item, index) in firstList"
							:key="index"
							class="more-item"
							:class="currentTab == index ? 'active' : ''"
							@click="change(index)"
						>
							{{ item.name }}
						</view>
					</view>
				</view>
			</view>
		</view> -->

		<view class="u-menu-wrap" :style="{height:scrollHeight}">
			<scroll-view scroll-y scroll-with-animation class="u-tab-view menu-scroll-view" :scroll-top="scrollTop" :style="{height:scrollHeight}">
				<view v-for="(item, index) in secondList" :key="index" class="u-tab-item"
					:class="[current == index ? 'u-tab-item-active' : '']" :data-current="index"
					@tap.stop="swichMenu(index, item.categoryId)">
					<text class="u-line-1">{{ item.name }}</text>
					<view v-if="current == index" class="line"></view>
				</view>
			</scroll-view>
			<scroll-view scroll-y="true" class="goods-list" @scrolltolower="getGoodsList" :style="{height:scrollHeight}">
				<view v-if="flowList.length==0" style="font-size: 30rpx;color: #999999;padding-top: 100rpx;text-align: center;">暂无数据</view>
				<view class="goods-item" @click="detail(item)" v-for="(item,i) in flowList" :key="i">
					<image class="left-box"
						:src="item.goodsImg"
						mode="aspectFill"></image>
					<view class="right-box">
						<view class="title-box flex-center">
							<image src="/static/images/common/tag1.png" class="tag1" mode=""></image>
							<!-- <image src="/static/images/common/tag2.png" class="tag2" mode=""></image> -->
							<view class="text-one-line text1">{{item.goodsName}}</view>
						</view>
						<view class="discribe text-one-line">{{item.specification}}</view>
						<view class="bottom-box base-flex-between">
							<view class="action1">
								<text class="text2">￥{{ item.salePrice}}元</text>
								<text class="text3">/{{item.priceUnit}}</text>
								<!-- <text class="text4">满50减10</text> -->
							</view>
							<view class="flex-center action2">
								<view class="" style="position: relative">
									<view v-if="item.num && item.num > 0" class="dot-add">
										{{ item.num }}
									</view>
									<image @click.stop="addGoods(item.goodsInfoCode, 'area')" src="/static/images/common/home-cart.png" class="cart-box"></image>
								</view>	
								<!-- <image class="add-icon" src="/static/images/common/jian-icon.png" mode=""></image>
								<view style="width: 36rpx;margin: 0 4rpx;">
									<input type="number" style="font-size: 24rpx;color: #333;text-align: center;width: 100%;" placeholder-style="font-size:24rpx;">
								</view>
								
								<image class="add-icon" src="/static/images/common/jia-icon.png" mode=""></image> -->
							</view>
						</view>
					</view>
				</view>
				<!-- <view
					v-for="(item, index) in flowList"
					:key="index"
					class="goods"
					style="margin-bottom: 24rpx;"
				>
					<view class="add-image">
						<view v-if="item.num" class="dot-add">{{ item.num }}</view>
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
							@click="addGoods(item.goodsInfoCode, 'area')"
						></image>
						<image
							v-else
							class="add"
							src="../../static/images/common/cantadd.png"
							mode=""
						></image>
					</view>

					<view class="d-flex d-c" @click="detail(item)">
						<view v-if="item.cornerMark" class="mark">{{ item.cornerMark }}</view>
						<image
							class="gdimg"
							:src="item.goodsImg"
							mode=""
							:class="item.stock == 0 ? 'opacity2' : ''"
						></image>

						<image
							v-if="item.stock == 0"
							src="../../static/images/common/sell_out.png"
							mode=""
							style="width: 160rpx;height: 160rpx;position: absolute;top: 0;left: 0;"
						></image>
						<view class="info-box">
							<view class="title">{{ item.goodsName }}</view>
							<view v-if="item.tag.length > 0" class="tag-box d-flex d-c">
								<view v-for="(it, ind) in item.tag" :key="ind" class="">
									<view v-if="it" class="tag">{{ it }}</view>
								</view>
							</view>
							<view class="unit">{{ ` ${item.specification}` }}</view>
							<view v-if="isLogin && userInfo.rolePermission == 3" class="price">
								<text
									style="
						color: #FF822E;;font-weight: 600;padding-right: 8rpx;"
								>
									￥{{ item.salePrice }}/{{ item.priceUnit }}
								</text>
								<text
									style="
						color: #999;;font-weight: 400;"
								>
									{{ item.priceLabel }}
								</text>
							</view>
							<view v-else class="price">
								<text
									style="
													color: #FF822E;;font-weight: 600;"
								>
									￥ ? /斤
								</text>
							</view>
						</view>
					</view>
				</view> -->
			</scroll-view>
			<!-- <u-loadmore :status="loadStatus" @loadmore="getList()"></u-loadmore> -->
		</view>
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
				:info="item.name == 'buycar' && carNum2 > 0 ? carNum2 : ''"
				icon-prefix="icon"
			>
				{{ item.text }}
			</lb-tabbar-item>
		</lb-tabbar> -->
	</view>
</template>

<script>
	// import classifyData from "@/common/classify.data.js";
	export default {
		data() {
			return {
				// tabbar: classifyData,
				scrollTop: 0, //tab标题的滚动条位置
				current: 0, // 预设当前项的值
				menuHeight: 0, // 左边菜单的高度
				menuItemHeight: 0, // 左边菜单item的高度
				currentTab: 0,
				firstList: [],
				secondList: [],
				showMore: false,
				acitveId: 0,
				goodsListPage: 1,
				flowList: [],
				userInfo: {},
				empty: true,
				tabbarHeight: 0,
				dataList: [],
				active: 'shopping',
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
				carNum2: 0,
				fixedWidth: null,
				settingInfo: {},
				scrollHeight: null
			};
		},
		computed: {
			isLogin() {
				return !this.$_.isEmpty(uni.getStorageSync('token'));
			},
			storeInfo() {
				return uni.getStorageSync('storeInfo');
			}
		},
		onLoad() {
			this.getTypeList();
			this.nav();
		},
		onReady() {
			
		},
		onShow() {
			let categoryId=uni.getStorageSync('categoryId');
			if(categoryId){
				this.getTypeList();
			}
			this.getUserInfo();
			this.refresh();
			// this.storeInfo = uni.getStorageSync('storeInfo');
		},
		onReachBottom() {
			console.log('-----------触底——------------');
			this.getGoodsList();
		},
		onPullDownRefresh() {
			this.goodsListPage = 1;
			// this.firstList = [];
			// this.secondList = [];
			this.flowList = [];
			// this.current = 0;
			this.getTypeList();
		},
		methods: {
			handlerSearch() {
				uni.navigateTo({
					url: '/public/search/search'
				});
			},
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
						let carNum1 = 0;
						res.effective.forEach(e => {
							this.flowList.forEach(e1 => {
								console.log(e.goodsInfoCode, e1.goodsInfoCode);
								if (e.goodsInfoCode == e1.goodsInfoCode) {
									e1.num = e.goodsNum;
								}
							});
							carNum1 += e.goodsNum;
						});

						if (carNum1 > 0) {
							carNum1 = carNum1 > 999 ? 999 : carNum1;
							uni.setTabBarBadge({
								index: 2,
								text: carNum1.toString()
							});
						}
						this.flowList.forEach(e1 => {
							const tag = res.effective.some(e => {
								return e.goodsInfoCode == e1.goodsInfoCode;
							});
							if (!tag) {
								e1.num = 0;
							}
						});
					} else {
						this.flowList.forEach(e1 => {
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
				// this.active = e.name;
				uni.switchTab({
					url: `/pages/tabbar/${e.name}`
				});
			},
			getTypeList() {
				this.$apis
					.categoryList()
					.then(res => {
						uni.stopPullDownRefresh();
						if (res) {
							this.secondList = res;
							let categoryId=uni.getStorageSync('categoryId');
							//console.log('少时诵诗书所所所所所所所所所所所所所所所所所所所所所所',this.secondList)
							if (this.secondList && this.secondList.length > 0) {
								//console.log(222222222222,categoryId)
								if(categoryId){
									this.secondList.forEach((item,i)=>{
										if(item.categoryId==categoryId){
											this.current=i;
										}
									})
								}
								this.acitveId = res[this.current].categoryId;
								
								this.getGoodsList();
								uni.removeStorageSync('categoryId')
							} else {
								this.empty = true;
							}
						}
					})
					.catch(() => {
						uni.stopPullDownRefresh();
					});
			},

			detail(item, type) {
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
			handlerSearch() {
				uni.navigateTo({
					url: '/public/search/search'
				});
			},
			getUserInfo() {
				if (!this.isLogin) return false;
				this.$apis.getInfo().then(res => {
					// if (res) {
					this.userInfo = res;
					uni.setStorageSync('userInfo', res);
					// }
				});
			},
			addGoods(item, type) {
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
			change(index) {
				console.log('-----change----', index);
				this.currentTab = index;
				this.current = 0;
				this.secondList = this.firstList[index].children || [];
				this.goodsListPage = 1;
				this.flowList = [];
				// this.acitveId = acitveId;
				if (this.secondList && this.secondList.length > 0) {
					this.acitveId = this.secondList[0].categoryId;
					this.getGoodsList();
				} else {
					this.empty = true;
				}
				this.showMore = false;
			},
			getImg() {
				return Math.floor(Math.random() * 35);
			},
			// 点击左边的栏目切换
			async swichMenu(index, acitveId) {
				if (index == this.current) return;
				this.current = index;
				this.goodsListPage = 1;
				this.acitveId = acitveId;
				this.flowList = [];
				this.getGoodsList();
				// 如果为0，意味着尚未初始化
				// if (this.menuHeight == 0 || this.menuItemHeight == 0) {
				// 	await this.getElRect('menu-scroll-view', 'menuHeight');
				// 	await this.getElRect('u-tab-item', 'menuItemHeight');
				// }
				// // 将菜单菜单活动item垂直居中
				// this.scrollTop =
				// 	index * this.menuItemHeight + this.menuItemHeight / 2 - this.menuHeight / 2;
			},
			// 获取一个目标元素的高度
			getElRect(elClass, dataVal) {
				new Promise((resolve, reject) => {
					const query = uni.createSelectorQuery().in(this);
					query
						.select('.' + elClass)
						.fields({
							size: true
						}, res => {
							// 如果节点尚未生成，res值为null，循环调用执行
							if (!res) {
								setTimeout(() => {
									this.getElRect(elClass);
								}, 10);
								return;
							}
							this[dataVal] = res.height;
						})
						.exec();
				});
			},
			getGoodsList() {
				this.loadStatus = 'loading';
				const data = {
					cityCode: uni.getStorageSync('storeInfo') ?
						uni.getStorageSync('storeInfo').cityCode :
						'710000',
					isIndex: 0,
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
							this.empty = false;
						} else {
							this.loadStatus = 'nomore';
							this.showNoMore = true;
						}
					}
					this.refresh();
					// this.listId = res.listId;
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
				this.scrollHeight = info.screenHeight - statusBarHeight - mainHeight-50 + 'px';
			},
		}
	};
</script>

<style lang="scss" scoped>
	page {}

	.header-fixed {
		width: 100%;
		background-color: $themeColor;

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

	.u-wrap {
		width: 100vw;
		height: calc(100vh);
		overflow: hidden;
		// /* #ifdef H5 */
		height: calc(100vh - var(--window-top));
		// /* #endif */
		// display: flex;
		// flex-direction: column;
	}

	.u-search-box {
		padding: 26rpx;
		height: 10vh;
	}

	.u-menu-wrap {
		height: 100%;
		// flex: 1;
		display: flex;
		// overflow: hidden;
	}

	.u-search-inner {
		display: flex;
		align-items: center;
		padding: 26rpx;
		width: 626rpx;
		height: 80rpx;
		background: #f7f7f7;
		border-radius: 40rpx;
	}

	.u-search-text {
		font-size: 26rpx;
		color: $u-tips-color;
		margin-left: 10rpx;
	}

	.u-tab-view {
		width: 180rpx;
		height: 100%;
		background: #f6f6f6;
	}

	.u-tab-item {
		width: 200rpx;
		height: 110rpx;
		background: #f3f3f3;
		box-sizing: border-box;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 28rpx;
		color: #7e7578;
		font-weight: 400;
		line-height: 1;
		position: relative;

		.line {
			width: 6rpx;
			height: 28rpx;
			background-color: $themeColor;
			position: absolute;
			left: 0;
			top: 50%;
			transform: translateY(-50%);
			border-radius: 3rpx;
		}
	}

	.u-tab-item-active {
		position: relative;
		color: #7e7578;
		font-size: 28rpx;
		font-weight: 600;
		background: #fff;
	}

	.u-tab-view {
		height: 100%;
	}

	.right-box {
		background-color: #fff;
	}

	.tab-box {
		position: relative;
		width: calc(100% - 90rpx);
		height: 7vh;

		// height: 96rpx;
		.show-more {
			position: absolute;
			top: 0;
			right: -90rpx;
			width: 90rpx;
			height: 96rpx;
			background: #ffffff;
			box-shadow: -10rpx 0rpx 18rpx -18rpx rgba(50, 50, 50, 0.55);
		}

		.more-box {
			position: absolute;
			top: 0;
			left: 0;
			width: 750rpx;
			min-height: 416rpx;
			background-color: #ffffff;
			z-index: 10;

			.more-title {
				background-color: #ffffff;
				padding: 0 24rpx;
				height: 100rpx;
				font-weight: 500;
				color: #333;
				font-size: 28rpx;
				border-bottom: 2rpx solid;
				border-color: rgba($color: #eee, $alpha: 1);
			}

			.more-main {
				width: 100%;
				padding: 24rpx;
				background-color: #ffffff;

				.more-item {
					display: inline-block;
					width: 164rpx;
					height: 64rpx;
					line-height: 64rpx;
					text-align: center;
					background: #f6f6f6;
					border-radius: 32rpx;
					margin-right: 16rpx;
					color: #666666;
					margin-bottom: 28rpx;

					&:nth-of-type(4n) {
						margin-right: 0;
					}
				}

				.active {
					color: #fff;
					background: #ff822e;
				}
			}
		}

		.bg {
			position: absolute;
			top: 0;
			left: 0;
			width: 100vw;
			height: 100vh;
			z-index: 9;
			background-color: rgba($color: #000000, $alpha: 0.5);
		}
	}

	.goods-list {
		// height: 90vh;
		flex-shrink: 0;
		padding: 28rpx 0 10rpx;
		width: 570rpx;
		// margin-bottom: 160rpx;
		.goods-item {
			margin-bottom: 30rpx;
			padding: 0 20rpx;
			display: flex;

			.left-box {
				width: 158rpx;
				height: 158rpx;
				border-radius: 5rpx;
				margin-right: 20rpx;
				flex-shrink: 0;
			}

			.right-box {
				width: 100%;
				padding-top: 14rpx;

				.title-box {
					.tag1 {
						width: 29rpx;
						height: 32rpx;
						margin-right: 12rpx;
					}

					.tag2 {
						width: 34rpx;
						height: 30rpx;
						margin-right: 12rpx;
					}

					.text1 {
						font-size: 24rpx;
						color: #333;
						width: 300rpx;
					}
				}
				.discribe{
					font-size: 20rpx;
					color: #b4b4b4;
					margin: 12rpx 0 20rpx;
					width: 340rpx;
				}
				.bottom-box{
					width: 350rpx;
					.action1{
						.text2 {
							font-size: 28rpx;
							color: #f82300;
						}
						.text3 {
							font-size: 28rpx;
							color: #cccccc;
						}
						.text4{
							font-size: 20rpx;
							color: #b4b4b4;
							margin-left: 20rpx;
						}
					}
					.action2{
						
						.add-icon{
							width: 40rpx;
							height: 40rpx;
						}
						.cart-box {
							width: 40rpx;
							height: 40rpx;
						}
					}
				}
			}
		}

		.goods {
			position: relative;
			display: flex;
			align-items: center;
			width: 570rpx;

			.gdimg {
				width: 160rpx;
				height: 160rpx;
				margin-right: 12rpx;
				border-radius: 10rpx;
			}

			.info-box {
				display: flex;
				flex-direction: column;
				justify-content: space-between;
				height: 160rpx;

				.title {
					font-size: 26rpx;
					color: #333333;
					margin-bottom: 12rpx;
				}

				.tag-box {
					margin-bottom: 12rpx;
					height: 40rpx;

					.tag {
						display: inline-block;
						padding: 0 8rpx;
						height: 40rpx;
						line-height: 40rpx;
						background: #ffebea;
						border-radius: 4rpx;
						font-size: 24rpx;
						color: #ff5148;
						margin-right: 8rpx;
					}
				}

				.unit {
					font-size: 24rpx;
					font-weight: 400;
					color: #999999;
					line-height: 24rpx;
					padding-left: 3rpx;
					// margin-bottom: 8rpx;
				}

				.price {
					text {
						font-size: 24rpx;
					}
				}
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

			.add-image {
				position: absolute;
				right: 35rpx;
				bottom: 5rpx;
			}

			.add {
				width: 40rpx;
				height: 40rpx;
			}
		}
	}
</style>
