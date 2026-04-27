<template>
	<view class="page-view">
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
		<view class="section-wrap">
			<view class="group-one-wrap">
				<view class="title-box base-flex-between">
					<view class="left-box flex-center">
						<!-- <view class="select-box flex-item-center">
							<view class="circle"></view>
						</view> -->
						<view class="circle1"></view>
						<text class="text1">福中旺</text>
					</view>
					<view class="right-box flex-center">
						<!-- <view class="action-btn">管理</view> -->
					</view>
				</view>
				<view class="cart-list-wrap">
					<view class="item-cart-goods">
						<view class="left-box flex-center">
							<!-- <view class="select-box flex-item-center">
								<view class="circle"></view>
							</view> -->
							<view class="circle1"></view>
						</view>
						<view class="right-box">
							<view class="line"></view>
							<view class="left-inner flex-item-center">
								<image class="left-img"
									src="http://119.6.50.233:9009/api/file/ad96e676-f04c-42e5-8a47-c6aa4a72cd34.png"
									mode="aspectFill"></image>
							</view>

							<view class="right-inner">
								<view>
									<view class="box1">
										<view class="text1 text-two-line">新鲜农家纯天然现摘黄瓜新鲜农家纯天然现摘黄瓜新鲜农家纯天然现摘黄瓜</view>
										<view class="delete-btn">
											<image class="delete-icon" src="/static/images/common/deleteBtn.png"
												mode=""></image>
												<text class="text2">删除</text>
										</view>
									</view>
									<view>
										<view class="box2">250g</view>
									</view>

								</view>
								<view>
									<view class="box3 flex-center">
										<view class="btn1">促销</view>
										<view class="text2">限时优惠促销活动</view>
									</view>
									<view class="box4">
										<view>
											<text class="text3">￥2.00</text>
											<text class="text4">￥2.50</text>
										</view>
										<view class="flex-center action2">
											<view class="add-icon-box1">
												<image class="add-icon" src="/static/images/common/jian-icon1.png"
													mode=""></image>
											</view>

											<view style="width: 32rpx;margin: 0 4rpx;">
												<input type="number"
													style="font-size: 24rpx;color: #333;text-align: center;width: 100%;"
													placeholder-style="font-size:24rpx;">
											</view>
											<view class="add-icon-box2">
												<image class="add-icon" src="/static/images/common/jia-icon1.png"
													mode=""></image>
											</view>

										</view>
									</view>
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>
			
			<view class="group-three-wrap">
				<view class="title-wrap base-flex-between">
					<view class="left-box flex-center">
						<view class="line"></view>
						<text class="left-text">热门推荐</text>
					</view>
					<view class="right-box flex-center">
						<text class="right-text">查看更多</text>
						<image src="/static/images/common/arrow2.png" class="right-icon"></image>
					</view>
				</view>
				<view class="goods-list base-flex-between">
					<view class="goods-item" v-for="(item,i) in flowList" :key="item.categoryId">
						<view class="top-box flex-item-center">
							<image class="goods-img"
								:src="item.goodsImg"
								mode="aspectFill"></image>
						</view>
						<view class="text1 text-one-line">{{item.goodsName}}</view>
						<view class="box1 base-flex-between">
							<text class="text2">{{item.specification}}</text>
							<!-- <text class="text2">月售1535</text> -->
						</view>
						<view class="box2 base-flex-between">
							<view>
								<text class="text3">￥</text>
								<text class="text4">{{ `${item.salePrice}/${item.priceUnit}` }}</text>
							</view>
							<image @click.stop="addGoods(item.goodsInfoCode, 'area')" src="/static/images/common/home-cart.png" class="cart-box"></image>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>
<script>
	export default {
		data() {
			return {
				content: '是否确认删除选中的商品',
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
				carNum3: 0,
				selectId: [],

				fixedWidth: null,
				settingInfo: {},
				scrollHeight: null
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
		},
		onShow() {
			// if (!this.isLogin) {
			// 	uni.redirectTo({
			// 		url: '/pages/login/login'
			// 	});
			// }
			// this.storeInfo = uni.getStorageSync('storeInfo');
			// this.getUserInfo();
			// this.refresh();
			// this.getGoodsList()
		},
		onPullDownRefresh() {},
		onUnload() {},
		onReachBottom() {},
		onHide() {
			clearInterval(this.temp);
		},
		onReady() {
			this.nav();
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
						url: '/public/detail/detail?goodsInfoCode=' + item.goodsInfoCode + '&&activity=1'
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
			deleteItem() {
				this.selectArr = [];
				this.dataList.effective.forEach(e => {
					if (e.isSelect) {
						const obj = {
							goodsType: e.goodsType,
							goodsInfoCode: e.goodsInfoCode,
							goodsNum: e.goodsNum
						};
						this.selectArr.push(obj);
					}
				});
				this.showDel = true;
			},
			getUserInfo() {
				this.$apis.getInfo().then(res => {
					if (res) {
						this.userInfo = res;
						uni.setStorageSync('userInfo', res);
						if (res.rolePermission != 3) {
							// 未申请门店：跳转到B2B门店助手插件页面
							uni.redirectTo({
								url: '/public/storeAuth/storeAuth'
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
					if (res) {
						this.refresh();
					}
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
				if (!uni.getStorageSync('storeInfo')) return;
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
				this.totalPrice = price + '';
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
				this.freight = freight;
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
					cityCode: uni.getStorageSync('storeInfo') ?
						uni.getStorageSync('storeInfo').cityCode : '710000',
					isIndex: 0,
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

	.section-wrap {
		padding: 0 20rpx;

		.group-one-wrap {
			padding: 0 19rpx;
			background-color: #ffffff;
				box-shadow: 4rpx 6rpx 5rpx 0px 
					rgba(225, 235, 226, 0.41);
				border-radius: 10rpx;
			.title-box {
				height: 60rpx;
				position: relative;

				.left-box {
					.select-box {
						width: 24rpx;
						height: 24rpx;
						border: 1px solid #0099ff;
						border-radius: 50%;

						.circle {
							width: 12rpx;
							height: 12rpx;
							background-color: #0099ff;
							border-radius: 50%;
						}
					}

					.circle1 {
						width: 24rpx;
						height: 24rpx;
						border: 1px solid #333;
						border-radius: 50%;
					}

					.text1 {
						font-size: 24rpx;
						color: #646464;
						margin-left: 20rpx;
					}
				}

				.right-box {
					height: 60rpx;
					padding-left: 40rpx;

					.action-btn {
						width: 58rpx;
						height: 30rpx;
						background-color: #9cebff;
						border-radius: 10rpx;
						font-size: 18rpx;
						color: #0099ff;
						text-align: center;
						line-height: 30rpx;
					}
				}
			}

			.title-box::after {
				content: " ";
				position: absolute;
				left: 0;
				bottom: 0;
				width: 100%;
				height: 1px;
				background-color: rgba(100, 100, 100, .5);
				transform: translateY(0.3);
			}

			.cart-list-wrap {
				.item-cart-goods {
					display: flex;
					align-items: center;

					.left-box {
						width: 44rpx;
						flex-shrink: 0;
						height: 188rpx;

						.select-box {
							width: 24rpx;
							height: 24rpx;
							border: 1px solid #0099ff;
							border-radius: 50%;

							.circle {
								width: 12rpx;
								height: 12rpx;
								background-color: #0099ff;
								border-radius: 50%;
							}
						}

						.circle1 {
							width: 24rpx;
							height: 24rpx;
							border: 1px solid #333;
							border-radius: 50%;
						}
					}

					.right-box {
						width: 100%;
						padding: 18rpx 0;
						position: relative;
						display: flex;
						.line{
							position: absolute;
							left: 0;
							bottom: 0;
							width: 100%;
							height: 1px;
							background-color: rgba(100, 100, 100, .5);
							transform: translateY(0.3);
						}
						.left-inner {
							width: 223rpx;
							height: 188rpx;
							background-color: #d0f0ff;
							box-shadow: 4rpx 6rpx 5rpx 0px rgba(225, 235, 226, 0.41);
							border-radius: 10rpx;
							flex-shrink: 0;
							margin-right: 32rpx;

							.left-img {
								width: 170rpx;
								height: 170rpx;
							}
						}

						.right-inner {
							width: 100%;
							height: 188rpx;
							display: flex;
							flex-direction: column;
							justify-content: space-between;
							
							.box1 {
								position: relative;

								.text1 {
									font-size: 24rpx;
									color: #646464;
									width: 280rpx;
								}

								.delete-btn {
									position: absolute;
									right: 0;
									top: 0;
									padding: 0 0 20rpx 0rpx;
									.text2{
										font-size: 20rpx;
										color: #00ccff;
										margin-left: 4rpx;
									}
									.delete-icon {
										width: 16rpx;
										height: 21rpx;
										position: relative;
										top: 2rpx;
									}
								}
							}

							.box2 {
								height: 30rpx;
								background-color: #00ccff;
								border-radius: 10rpx;
								padding: 0 12rpx;
								line-height: 30rpx;
								font-size: 18rpx;
								color: #fff;
								margin-top: 10rpx;
								display: inline-flex;
							}

							.box3 {
								.btn1 {
									height: 30rpx;
									background-color: #fff7ec;
									border-radius: 10rpx;
									padding: 0 12rpx;
									font-size: 18rpx;
									color: #ffac36;
									line-height: 30rpx;
									margin-right: 10rpx;
								}

								.text2 {
									font-size: 18rpx;
									color: #646464;
								}
							}

							.box4 {
								display: flex;
								align-items: flex-end;
								justify-content: space-between;

								.text3 {
									font-size: 28rpx;
									color: #f26b1a;
									margin-right: 10rpx;
								}

								.text4 {
									font-size: 18rpx;
									color: #646464;
									text-decoration: line-through;
								}

								.action2 {
									.add-icon {
										width: 26rpx;
										height: 26rpx;
									}

									.add-icon-box1 {
										padding: 6rpx 10rpx 0;
									}

									.add-icon-box2 {
										padding: 6rpx 0 0 10rpx;
									}
								}
							}
						}
					}
					
				}
			}
		}
		
		.group-three-wrap {
			padding: 10rpx 0rpx 10rpx;
			margin-top: 26rpx;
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
						background-color: #d0f0ff;
						border-radius: 20rpx;
						margin-bottom: 18rpx;
						.goods-img{
							width: 263rpx;
							height: 263rpx;
						}
					}
					.text1{
						font-size: 28rpx;
						color: #333;
					}
					.box1{
						margin: 4rpx 0;
						.text2{
							font-size: 18rpx;
							color: #777;
						}
					}
					.box2{
						.text3{
							font-size: 20rpx;
							color: #fb5746;
						}
						.text4{
							font-size: 32rpx;
							color: #fb5746;
						}
						.cart-box{
							width: 40rpx;
							height: 40rpx;
						}
					}
				}
			}
		}
	}
</style>
