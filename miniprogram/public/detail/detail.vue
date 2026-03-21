<template>
	<view class="warp wrap1">
		<view v-if="loading" class="loading-box">
			<u-loading mode="circle" show></u-loading>
		</view>
		<template v-else>
			<view class="top_navbar">
				<view class="top_pos" :style="'height:' + totalHeight + 'px;'"></view>
				<view class="navbar-fixed" :style="navStyle">
					<view :style="'height:' + statusBarHeight + 'px;'"></view>
					<view class="navbar-content">
						<view class="title" :style="fontColor">商品详情</view>
						<uni-goBack></uni-goBack>
					</view>
				</view>
			</view>
			<u-swiper :list="payload.goodsDetailImgs" :autoplay="true" mode="rect" indicator-pos="bottomCenter"
				height="750"></u-swiper>

			<view v-if="type == 'activity'" class="block1 d-flex d-c-b">
				<view class="ms d-flex d-c-c" :style="{
						backgroundImage: `url(${img1})`
					}">
					{{ payload.activityPrefix }}
				</view>
				<view class="left d-flex f-d ">
					<text v-if="isLogin && userInfo.rolePermission == 3" style="display: block;">
						<text style="font-size: 28prx;">￥</text>
						{{ payload.salePrice }}/{{ payload.priceUnit }}
						<text
							style="margin-left: 8rpx;font-size: 24rpx;font-family: PingFangSC-Regular, PingFang SC;font-weight: 400;color: #FFFFFF;">
							{{ payload.priceLabel }}
						</text>
					</text>
					<template v-else>
						<view style="display: block;margin-bottom: 10rpx;">
							<text style="font-size: 28prx;">￥??.??/斤</text>
						</view>
					</template>
					<!-- v-if="payload.sales > 0" -->
					<view class="" style="font-size: 18rpx;
								font-family: PingFangSC-Regular, PingFang SC;
								font-weight: 400;
								color: #fff;
								margin-bottom: 4px;">
						已售{{ payload.sales }}件
					</view>
					<view v-if="payload.sales > 0" class="j-bg">
						<view class="_main d-flex d-c-c" :style="{
								width:
									(Number(payload.sales) /
										(Number(payload.sales) + Number(payload.stock))) *
										100 +
									'%'
							}"></view>
					</view>
				</view>
				<view class="right" :style="{
						backgroundImage: `url(${img2})`
					}">
					<view style="font-size: 24rpx;
margin-top: 20rpx;
margin-left: 116rpx;
font-weight: 400;
color: #FF5148;">
						距优惠结束
					</view>
					<view class="time-box d-flex d-c-b">
						<view class="black d-flex d-c-c">{{ endTime[0] }}</view>
						:
						<view class="black d-flex d-c-c">{{ endTime[1] }}</view>
						:
						<view class="black d-flex d-c-c">{{ endTime[2] }}</view>
						:
						<view class="black d-flex d-c-c">{{ endTime[3] }}</view>
					</view>
				</view>
			</view>

			<view class="block2 d-flex f-d ">
				<view class="tag-box">
					<view v-if="payload.cornerMark" class="mark">{{ payload.cornerMark }}</view>
					<view v-for="(item, index) in payload.tag" :key="index" class="tag">
						{{ item }}
					</view>
				</view>
				<view class="name" v-if="payload.goodsName">{{ payload.goodsName }}</view>
				<view v-if="payload.goodsDescription" class="goodsDescription">
					{{ payload.goodsDescription }}
				</view>
				<view v-if="!type" class="d-flex d-b">
					<view class="price">
						<view v-if="isLogin && userInfo.rolePermission == 3" class="priceUnit">
							<text style="font-size: 20rpx">￥</text>
							<text style="margin-right: 8rpx;" v-if="payload.salePrice">
								{{ `${payload.salePrice}/${payload.priceUnit}` }}
							</text>
							<text class="priceLabel">{{ payload.priceLabel }}</text>
						</view>
						<template v-else>
							<view class="priceUnit"><text>￥?/斤</text></view>
						</template>
					</view>
					<!-- <view class="count" style="color: #666666;">
						{{ `还剩 ${payload.stock}件` }}
					</view> -->
				</view>
			</view>
			<view class="block3" style="padding: 0 24rpx;">
				<!-- <view class="line d-flex d-c" style="border-bottom: 1px solid #eee;padding: 30rpx 0;">
					<view class="title" style="font-size: 28rpx;color: #999999;margin-right: 48rpx;">
						发货
					</view>
					<view class="value" style="color: #333333;">{{cityName}} | 一件起批</view>
				</view> -->
				<view class="line d-flex d-c" style="padding: 30rpx 0;border-bottom: 1px solid #eee;" v-if="payload.stock!=null && payload.stock!=undefined && payload.stock!=''">
					<view class="title" style="font-size: 28rpx;color: #999999;margin-right: 48rpx;">
						库存
					</view>
					<view class="value" style="color: #333333;" v-if="payload.stock>0">{{ payload.stock }}{{payload.priceUnit}}</view>
					<image v-else src="https://agreement.qinrongyi.com/catepic/shouqing.png" mode="" style="width: 90rpx;height: 46rpx;"></image>
				</view>
				<view class="line d-flex d-c" style="border-bottom: 1px solid #eee;padding: 30rpx 0;">
					<view class="title" style="font-size: 28rpx;color: #999999;margin-right: 48rpx;flex-shrink: 0;">
						属性
					</view>
					<scroll-view v-if="payload.attribute" scroll-x="true" class="goods-box" style="width: 100%;white-space: nowrap;">
						<view v-for="(item, index) in payload.attribute" :key="index" class="value"
							style="color: #333333;margin-right: 80rpx;width: 120rpx;display: inline-block;">
							<view style="font-size: 24rpx; color: #333;text-align: center;">
								{{ Object.values(item) }}
							</view>
							<view style="font-size: 24rpx;color: #999;text-align: center;">
								{{ Object.keys(item) }}
							</view>
						</view>
						<!-- <view
							v-for="(item, index) in payload.attribute"
							:key="index" 
							class="value"
							style="color: #333333;margin-right: 80rpx;width: 120rpx;display: inline-block;"
						>
							<view style="font-size: 24rpx; color: #333;text-align: center;">
								{{ Object.values(item) }}
							</view>
							<view style="font-size: 24rpx;color: #999;text-align: center;">
								{{ Object.keys(item) }}
							</view>
						</view> -->
					</scroll-view>
				</view>
				<view class="line d-flex d-c" style="padding: 30rpx 0;">
					<view class="title" style="font-size: 28rpx;color: #999999;margin-right: 48rpx;">
						规格
					</view>
					<view class="value" style="color: #333333;">{{ payload.specification }}</view>
				</view>
			</view>
			<view class="block3">
				<view class="first-line">
					<view class="line"></view>
					<view class="title">商品详情</view>
				</view>
				<!-- <view class="main">{{ payload.goodsDetail }}</view> -->
				<rich-text :nodes="payload.goodsDetail"></rich-text>
			</view>
			<view v-if="payload.purchaseSpecification" class="block3">
				<view class="first-line">
					<view class="line"></view>
					<view class="title">购买须知</view>
				</view>
				<rich-text :nodes="payload.purchaseSpecification"></rich-text>
				<!-- <view class="main"> 
					售价变动：因果蔬行业特殊，商品重量存在差异，实际以门店称重出货价格为准。
					<view style="margin-bottom: 40rpx;"></view>
					外表损伤：因商品均以整件配送，经过若干小时的配送后，商品之间会相互碰撞，如遇外皮损伤及个别碰撞，属正常现象。
					<view style="margin-bottom: 40rpx;"></view>
					退货服务：因生鲜商品特殊性，一律不接收拒收，请当场验货并付款签收。若发生退货，且经平台判断商品无问题，则不全额退款。
					<view style="margin-bottom: 40rpx;"></view>
					客服服务：商品若有任何质量问题，请在接收当天24:00前联系所属销售处理跟进，或在平台直接联系人工客服处理（我的-客服或我的订单-售后服务）。我们会在第一时间解决并赔偿您的损失
				</view> -->
			</view>

			<view class="btn-box-warp">
				<view v-if="!isLogin || (userInfo && userInfo.rolePermission != 3)" class="bg d-flex d-c-b">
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
				<view class="btn-box">
					<view class="home d-flex f-d d-c-c" @click="handler('index')">
						<image src="../../static/images/tabbar/home_0.png" mode=""></image>
						<text>首页</text>
					</view>
					<view class="home d-flex f-d d-c-c" style="margin-right: 40rpx;position: relative;"
						@click="handler('buycar')">
						<image src="../../static/images/tabbar/shopping_0.png" mode=""></image>
						<text>购物车</text>
						<view v-if="dataList.effective.length > 0" class="dot">{{ count }}</view>
					</view>
					<view :style="{background:Number(payload.stock)>0?'#0099ff':'#dddddd'}" class="add d-flex d-c-c" @click="addGoods">
						<text>{{ type ? '马上抢' : '加入购物车' }}</text>
					</view>
				</view>
			</view>
		</template>
		<view style="width: 100%;height:300rpx"></view>
	</view>
</template>

<script>
	import img1 from '@/static/images/common/tixing.png';
	import img2 from '@/static/images/common/miaosha.png';
	export default {
		data() {
			return {
				imgs: [
					'https://tywm.oss-cn-hangzhou.aliyuncs.com/frontend/banner_1.png',
					'https://tywm.oss-cn-hangzhou.aliyuncs.com/frontend/banner_1.png'
				],
				img1: img1,
				img2: img2,
				payload: {},
				loading: false,
				goodsSign: '',
				searchId: '',
				navH: 0,
				share: {
					title: '我强力推荐~',
					path: '',
					imageUrl: '',
					desc: '',
					content: ''
				},
				info: {},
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
				goodsInfoCode: '',
				userInfo: null,
				type: '',
				temp: null,
				endTime: ['0', '00', '00', '00'],
				dataList: [],
				count: 0,
				cityName:''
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
		async onLoad(options) {
			// await this.$onLaunched;/
			const goodsInfo = uni.getStorageSync('goodsInfo') || {};
			console.log('options', options, goodsInfo);
			this.goodsInfoCode = options.goodsInfoCode;
			// this.goodsInfoCode = '2021123456789123';
			if (options && options.activity) {
				this.type = 'activity';
				this.activityGoodsDetail();
			} else {
				this.detail();
			}
		},
		onShow() {
			this.getUserInfo();
			this.refresh();
		},
		onReady() {
			this.cityName=getApp().globalData.cityName;
			this.nav();
		},
		methods: {
			login() {
				if (!this.isLogin) {
					uni.redirectTo({
						url: '/pages/login/login'
					});
				} else {
					this.$apis.applyList().then(res => {
						// console.log('res', res);
						if (res) {
							const arr = res.rows;
							const haveLoading = arr.some(el => {
								return el.auditStatus == 1;
							});
							const haveError = arr.some(el => {
								return el.auditStatus == 3;
							});
							if (haveLoading) {
								let applyCode = null;
								arr.forEach(e => {
									if (e.auditStatus == 1) {
										applyCode = e.applyCode;
									}
								});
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
								let applyCode = null;
								arr.forEach(e => {
									if (e.auditStatus == 3) {
										applyCode = e.applyCode;
									}
								});
								uni.redirectTo({
									url: '/public/application-loading/application-loading?applyCode=' +
										applyCode +
										'&type =err'
								});
								return;
							}
							this.loading = false;
						}
					});
				}
			},
			refresh() {
				if (!uni.getStorageSync('storeInfo')) return;
				const data = {
					storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode
				};
				let count = 0;
				this.$apis.refresh(data).then(res => {
					if (res) {
						this.dataList = res;
						this.dataList.effective.forEach(e => {
							count += e.goodsNum;
						});
						this.count = count;
					}
				});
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
			timer(endTime) {
				//页面多个定时器 //主要逻辑都在这页面更新
				let _that = this;
				this.temp = setInterval(() => {
					this.endTime = _that.countDownFun(_that.dateToTimestamp(endTime));
					// list.forEach((item, index) => {
					// 	if (item.endTime) {
					// 		this.$set(
					// 			item,
					// 			'dayTime',
					// 			_that.countDownFun(_that.dateToTimestamp(item.endTime))
					// 		);
					// 	}
					// });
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
					let hour =
						parseInt((timediff / 3600) % 24) < 10 ?
						'0' + parseInt((timediff / 3600) % 24) :
						parseInt((timediff / 3600) % 24);
					//获取还剩多少分钟
					let minute =
						parseInt((timediff / 60) % 60) < 10 ?
						'0' + parseInt((timediff / 60) % 60) :
						parseInt((timediff / 60) % 60);
					//获取还剩多少秒
					let second = timediff % 60 < 10 ? '0' + (timediff % 60) : timediff % 60;
					// return day + '天' + hour + '小时' + minute + '分' + second + '秒';
					return [day, hour, minute, second];
				} else {
					// return '00天00小时00分00秒';
					return ['0', '00', '00', '00'];
				}
			},
			addGoods(item, type) {
				if (!this.isLogin) {
					uni.redirectTo({
						url: '/pages/login/login'
					});
					return false;
				}
				if(Number(this.payload.stock)>0){
					item = this.payload;
					type = this.type ? 'activity' : 'area';
					const data = {
						storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
						goodsType: type,
						goodsInfoCode: item.goodsInfoCode
					};
					this.$apis.addGoods(data).then(res => {
						uni.showToast({
							title: '添加成功',
							duration: 2000
						});
						this.refresh();
					});
				}
				
			},
			handler(type) {
				if (!this.isLogin) {
					uni.redirectTo({
						url: '/pages/login/login'
					});
					return;
				}
				if (type == 'index') {
					uni.switchTab({
						url: '/pages/tabbar/home'
					});
				} else {
					uni.switchTab({
						url: '/pages/tabbar/buycar'
					});
				}
			},
			getUserInfo() {
				if (!this.isLogin) return false;
				this.$apis.getInfo().then(res => {
					if (res) {
						this.userInfo = res;
						uni.setStorageSync('userInfo', res);
					}
				});
			},
			nav() {
				let info = uni.getSystemInfoSync();
				console.log(info);
				let menuButtonInfo = uni.getMenuButtonBoundingClientRect();
				console.log(menuButtonInfo);
				this.statusBarHeight = info.statusBarHeight;
				// this.globalData.navHeight = info.statusBarHeight;
				this.navH = info.statusBarHeight;
				// this.windowWidth = info.windowWidth;
				// this.navBarHeight =
				// 	menuButtonInfo.bottom -
				// 	info.statusBarHeight +
				// 	(menuButtonInfo.top - info.statusBarHeight) +
				// 	4;
				// this.windowWidth = menuButtonInfo.left;
				// this.widRemain = (info.windowWidth / 375) * 70;
				// // this.navInpWid = this.windowWidth - this.widRemain;
				// this.navInpWid = menuButtonInfo.left - 70;
				// // console.log('navInpWid:...', this.navInpWid);
				// this.navRemain = this.windowWidth - this.widRemain;
				// // console.log('navRemain:....................', this.navRemain);
				// this.totalHeight = this.statusBarHeight + this.navBarHeight;
				// // console.log('totalHeight:...', this.totalHeight);
				// this.logo_block_width = this.windowWidth - this.navInpWid - 10;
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
		      background: rgba(51, 51, 51, ${navOp});
		      `;
				const styles1 = `
			    color: rgba(255, 255, 255, ${navOp});
			    `;
				this.navStyle = topHeight > 10 ? styles : '';
				this.fontColor = topHeight > 10 ? styles1 : '';
			},
			home() {
				uni.switchTab({
					url: 'pages/tabbar/home'
				});
			},
			// 处理价格
			decimalPoint(val) {
				const splitPrice = (val || '0.00').split('.');
				const numb1 = splitPrice[0];
				let numb2 = '00';
				if (splitPrice.length > 1) {
					numb2 = splitPrice[1];
				}
				return [numb1, numb2];
			},
			detail(e, c) {
				uni.showLoading({
					title: '请稍候'
				});
				let data = {
					cityCode: uni.getStorageSync('storeInfo') ?
						uni.getStorageSync('storeInfo').cityCode :
						'710000',
					goodsInfoCode: this.goodsInfoCode
				};
				this.$apis.goodsDetail(data).then(res => {
					uni.hideLoading();
					uni.removeStorageSync('goodsInfo');
					// res.couponStartTime = res.couponStartTime
					// 	.substring(0, res.couponStartTime.length - 9)
					// 	.replace(/-/g, '.');
					// res.couponEndTime = res.couponEndTime
					// 	.substring(0, res.couponEndTime.length - 9)
					// .replace(/-/g, '.');
					if (res.tag) {
						res.tag = res.tag.split(',');
					}
					if (res.goodsDetailImgs) {
						res.goodsDetailImgs = res.goodsDetailImgs.split(',');
					}
					res.attribute = JSON.parse(res.attribute);
					this.payload = res;
					this.loading = false;
				});
			},
			activityGoodsDetail() {
				uni.showLoading({
					title: '请稍候'
				});
				let data = {
					cityCode: uni.getStorageSync('storeInfo') ?
						uni.getStorageSync('storeInfo').cityCode :
						'710000',
					goodsInfoCode: this.goodsInfoCode
				};
				this.$apis.activityGoodsDetail(data).then(res => {
					uni.hideLoading();
					if (res.tag) {
						res.tag = res.tag.split(',');
					}
					if (res.goodsDetailImgs) {
						res.goodsDetailImgs = res.goodsDetailImgs.split(',');
					}
					res.attribute = JSON.parse(res.attribute);
					this.payload = res;
					this.loading = false;
					this.timer(res.endTime);
				});
			}
		},
		onShareAppMessage(res) {
			// const userInfo = uni.getStorageSync('userInfo');
			// if (res.from === 'button') {
			// 	// 来自页面内分享按钮
			// 	console.log(res.target);
			// }
			// return {
			// 	title: this.share.title,
			// 	path: `/public/pages/detail/goodsDetail?goodsSign=${this.goodsSign}&searchId=${
			// 		this.searchId
			// 	}&uname=${userInfo.userId}`,
			// 	imageUrl: this.payload.goodsThumbnailUrl,
			// 	desc: this.share.desc,
			// 	content: this.share.content,
			// 	query: {
			// 		uname: userInfo.userId,
			// 		goodsSign: this.goodsSign,
			// 		searchId: this.searchId
			// 	}
			// };
		}
	};
</script>

<style lang="scss">
	button::after {
		border: none;
	}

	button {
		border-radius: 0;
		padding: 0;
	}

	.top_navbar {
		.top_pos {
			width: 100%;
			position: fixed;
			top: 0;
			left: 0;
			z-index: 9998;
			background-color: rgba(255, 255, 255, 0);
		}

		.navbar-fixed {
			position: fixed;
			top: 0;
			left: 0;
			z-index: 9999;
			width: 100%;

			.navbar-content {
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: center;
				height: 90rpx;
				padding: 0 20rpx 0 40rpx;
				box-sizing: border-box;
				position: relative;

				// background: yellowgreen;
				.top_icon {
					position: absolute;
					left: 30rpx;
					// transform: translateX(-50%);
					width: 80rpx;
					height: 80rpx;
					display: block;
					opacity: 0;
					border-radius: 50%;
					// background: gray;
				}

				.logo-block {
					position: relative;
					background: violet;
					// width: 100rpx;
					height: 80rpx;

					.top_icon {
						position: absolute;
						left: 50%;
						transform: translateX(-50%);
						width: 80rpx;
						height: 80rpx;
						display: block;
						opacity: 0;
						border-radius: 50%;
						// background: gray;
					}
				}

				.nav_input {
					width: 860rpx;
					height: 86rpx;
					line-height: 86rpx;
					border-radius: 80rpx;
					background-color: #fff;
					position: relative;
					padding-left: 30rpx;
					color: gray;

					.find-icon {
						color: gray;
						padding-right: 20rpx;
					}
				}

				.nav_inp_ac {
					transition: all ease 0.3s;
					background-color: #f7f7f7;
				}

				.return_icon {
					width: 54rpx;
					height: 54rpx;
					margin-bottom: 8rpx;
					display: block;
					border-radius: 50%;
				}

				.return_icon2 {
					width: 22rpx;
					height: 38rpx;
					transform: rotateY(180deg);
			}
				}
		}
	}

	.dot {
		position: absolute;
		top: 8rpx;
		left: 64rpx;
		display: inline-block;
		text-align: center;
		border-radius: 12rpx;
		padding: 0 8rpx;
		font-size: 18rpx;
		font-weight: 400;
		color: #ffffff;
		background-color: #0099ff;
		line-height: 24rpx;
	}

	.wrap1 {
		width: 100vw;
		min-height: 100vh;
		// margin-bottom: 300rpx;
		background: #f6f6f6;
		padding-bottom: calc(20rpx + env(safe-area-inset-bottom) / 2);

		.title {
			font-size: 34rpx;
			color: transparent;
		}

		.u-swiper-wrap {
			border-radius: 0 !important;

			view {
				border-radius: 0 !important;
			}
		}

		.u-list-scale {
			border-radius: 0 !important;
		}
	}

	.price {
		.priceUnit {
			text {
				font-size: 36rpx;
				font-family: PingFangSC-Semibold, PingFang SC;
				font-weight: 600;
				color: #0099ff;
			}

			.priceLabel {
				font-size: 24rpx;
				font-family: PingFangSC-Regular, PingFang SC;
				font-weight: 400;
				color: #999999;
			}
		}
	}

	.block {
		width: 750rpx;
		background: #ffffff;
		margin-bottom: 24rpx;
	}

	.block1 {
		position: relative;
		width: 750rpx;
		height: 143rpx;
		background: #0099ff;
	
	.ms {
			position: absolute;
			width: 144rpx;
			height: 56rpx;
			top: -56rpx;
			left: 0;
			font-size: 28rpx;
			font-weight: 500;
			background-size: 100% 100%;
			color: #fff;
			background-repeat: no-repeat;
		}

		.left {
			padding: 28rpx 0 20rpx 24rpx;

			text {
				font-size: 36rpx;
				font-family: PingFangSC-Semibold, PingFang SC;
				font-weight: 600;
				color: #ffffff;
				// height: 36rpx;
			}

			.j-bg {
				position: relative;
				width: 340rpx;
				height: 24rpx;
				background: rgba(177, 23, 15, 0.47);
				border-radius: 12rpx;

				._main {
					position: absolute;
					top: 0;
					left: 0;
					width: 60%;
					height: 100%;
					background: rgba(255, 205, 89, 0.95);
					border-radius: 12rpx;
					font-size: 18rpx;
					font-family: PingFangSC-Regular, PingFang SC;
					font-weight: 400;
					color: #ff5148;
				}
			}
		}
	
	.right {
			width: 274rpx;
			height: 143rpx;
			background-size: 100% 100%;
			background-repeat: no-repeat;

			.time-box {
				width: 160rpx;
				height: 40rpx;
				margin-top: 12rpx;
				margin-left: 60rpx;
				font-size: 24rpx;
				color: #0099ff;

				.black {
					flex-shrink: 0;
					width: 44rpx;
					height: 40rpx;
					background: #161100;
					border-radius: 4rpx;
					font-size: 24rpx;
					font-family: PingFangSC-Regular, PingFang SC;
					font-weight: 400;
					color: #ffffff;
				}
			}
		}
	}

	.block2 {
		width: 750rpx;
		// min-height: 226rpx;
		background: #ffffff;
		padding: 24rpx;

		.tag-box {
			margin-bottom: 12rpx;

			.mark {
				display: inline-block;
				padding: 4rpx 8rpx;
				margin-right: 12rpx;
				font-size: 24rpx;

				color: #ffffff;
				// width: 112rpx;
				// height: 40rpx;
				background: #0099ff;
				border-radius: 4rpx;
			}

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

		.name {
			font-size: 30rpx;
			font-weight: 500;
			color: #333333;
			line-height: 42rpx;
			margin-bottom: 8rpx;
		}

		.goodsDescription {
			font-size: 24rpx;
			font-weight: 400;
			color: #999999;
		}
	}

	.btn-box-warp {
		position: fixed;
		bottom: 0;
		width: 100%;
	}

	.btn-box {
		// height: 98rpx;
		background: #ffffff;
		display: flex;
		font-size: 24rpx;
		padding: 8rpx 24rpx;
		padding-bottom: 40rpx;
		border-bottom: 2rpx solid rgba(0, 0, 0, 0.1);

		image {
			width: 40rpx;
			height: 40rpx;
			margin-bottom: 8rpx;
		}

		.home {
			width: 120rpx;
			height: 98rpx;

			text {
				font-size: 18rpx;
				font-family: PingFangSC-Regular, PingFang SC;
				font-weight: 400;
				color: #333333;
			}
		}

		.add {
			width: 426rpx;
			height: 82rpx;
			background: #0099ff;
			border-radius: 42rpx;

			text {
				font-size: 32rpx;
				font-weight: 400;
				color: #ffffff;
			}
		}

		text {
			font-size: 36rpx;
			font-weight: 600;
		}
	}

	.block3 {
		border-top: 20rpx solid #f6f6f6;
		padding: 24rpx;
		background-color: #fff;

		.first-line {
			margin-bottom: 30rpx;
			display: flex;
			align-items: center;

			.line {
				width: 6rpx;
				height: 32rpx;
				background: #0099ff;
				border-radius: 8rpx;
				margin-right: 14rpx;
			}

			.title {
				font-size: 28rpx;
				font-weight: 500;
				color: #333333;
				line-height: 40rpx;
			}
		}

		.main {
			color: #666666;
			line-height: 40rpx;
		}
	}

	.bg {
		// position: fixed;
		// bottom: 82rpx;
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
</style>
