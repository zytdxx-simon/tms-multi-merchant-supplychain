<template>
	<view class="wrap">
		<view class="serach-box d-flex d-c-d">
			<view class="search d-flex d-c">
				<i
					class="iconfont icon-sousuo"
					style="color: #999;font-size: 40rpx;margin-right: 10rpx;"
				></i>
				<!-- <input
					class="input"
					type="text"
					:value="keyword"
					placeholder="搜索想要买的商品"
					:focus="true"
					:confirm-type="'search'"
					@input="inputChange"
					@confirm="submit"
				/> -->
				<u-input
					class="input"
					type="text"
					:value="keyword"
					placeholder="搜索想要买的商品"
					:focus="true"
					:clearable="true"
					:confirm-type="'search'"
					@input="inputChange"
					@confirm="submit"
				/>
			</view>
			<view class="d-flex d-c-c search-btn" @click="submit">搜索</view>
		</view>

		<!-- 搜索结果页面 -->
		<template v-if="searching">
			<view class="tab-box">
				<u-tabs
					:active-color="'#FFA525'"
					:list="list"
					:is-scroll="false"
					:current="current"
					@click="clickTab"
					@change="change"
				></u-tabs>
			</view>
			<view v-if="goodsList.length == 0" class="empty d-flex d-c-c f-d">
				<image src="../../static/images/common/f_empty.png" mode=""></image>
				<text>没有找到你想要的商品，可以换个词试试</text>
			</view>
			<view v-else class="good-list" style="margin-top: 28rpx;">
				<view v-for="(item, index) in goodsList" :key="index" class="goods d-flex d-c">
					<view class=" d-flex d-c" @click="detail(item)">
						<view class="mark">{{ item.cornerMark }}</view>
						<image
							:src="item.goodsImg"
							mode=""
							:class="item.stock == 0 ? 'opacity2' : ''"
						></image>
						<image
							v-if="item.stock == 0"
							src="../../static/images/common/sell_out.png"
							mode=""
							style="width: 184rpx;height: 184rpx;position: absolute;top: 0;left: 0;"
						></image>
						<view class="goods-info d-flex f-d d-b">
							<text>{{ item.goodsName }}</text>
							<view class="tag-box d-flex d-c">
								<view v-for="(it, index) in item.tag">
									<view v-if="it" class="tag">{{ it }}</view>
								</view>
							</view>
							<view
								v-if="isLogin && userInfo.rolePermission == 3"
								class="price d-flex d-c"
							>
								<text class="fir">￥{{ item.salePrice }}/{{ item.priceUnit }}</text>
								<text class="sen">{{ item.priceLabel }}</text>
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
							@tap.native.stop="addGoods(item.goodsInfoCode, 'activity')"
						></image>
						<image
							v-else
							class="add"
							src="../../static/images/common/cantadd.png"
							mode=""
						></image>
					</view>
				</view>
			</view>
		</template>
		<!-- 历史记录 -->
		<template v-if="historyList.length > 0 && !searching">
			<view class="his-box">
				<view class="title d-flex d-c-b">
					<text>历史记录</text>
					<i
						class="iconfont icon-shanchu"
						style="color: #333; font-size: 32rpx;"
						@click="clearHistory"
					></i>
				</view>
				<view class="main">
					<view
						v-for="(item, index) in historyList"
						:key="index"
						class="item"
						@click="handlerSearch(item)"
					>
						{{ item }}
					</view>
				</view>
			</view>
		</template>
	</view>
</template>

<script>
export default {
	data() {
		return {
			keyword: '',
			current: 0,
			searching: false,
			list: [
				{
					name: '综合'
				},
				{
					name: '销量'
				},
				{
					name: '价格'
				}
			],
			goodsList: [],
			historyList: [],
			goodsListPage: 1,
			userInfo: {},
			sortType: 1,
			loadStatus: ''
		};
	},
	onShow() {
		this.getUserInfo();
		this.historyList = uni.getStorageSync('historyWord') || [];
	},
	onReachBottom() {
		console.log('-----------触底——------------');
		this.getGoodsList();
	},
	computed: {
		isLogin() {
			return !this.$_.isEmpty(uni.getStorageSync('token'));
		},
		storeInfo() {
			return uni.getStorageSync('storeInfo');
		}
	},
	watch: {
		keyword() {
			if (this.keyword == '') {
				this.searching = false;
				this.historyList = uni.getStorageSync('historyWord') || [];
			}
		}
	},
	methods: {
		refresh() {
			if (!uni.getStorageSync('storeInfo')) return;
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode
			};
			this.$apis.refresh(data).then(res => {
				if (res && res.effective.length > 0) {
					let carNum1 = 0;
					res.effective.forEach(e => {
						this.goodsList.forEach(e1 => {
							console.log(e.goodsInfoCode, e1.goodsInfoCode);
							if (e.goodsInfoCode == e1.goodsInfoCode) {
								e1.num = e.goodsNum;
							}
						});
						carNum1 += e.goodsNum;
					});
					carNum1 = carNum1 > 999 ? 999 : carNum1;
					this.goodsList.forEach(e1 => {
						const tag = res.effective.some(e => {
							return e.goodsInfoCode == e1.goodsInfoCode;
						});
						if (!tag) {
							e1.num = 0;
						}
					});
					uni.setTabBarBadge({
						index: 2,
						text: carNum1.toString()
					});
				} else {
					this.goodsList.forEach(e1 => {
						e1.num = 0;
					});
					wx.hideTabBarRedDot({
						index: 2
					});
				}
			});
		},
		detail(item) {
			uni.navigateTo({
				url: '/public/detail/detail?goodsInfoCode=' + item.goodsInfoCode
			});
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
		handlerSearch(item) {
			this.keyword = item;
			this.submit();
		},
		submit() {
			console.log('submitsubmit');
			this.searching = true;
			const historyWord = uni.getStorageSync('historyWord') || [];
			if (!historyWord.includes(this.keyword)) {
				historyWord.push(this.keyword);
			}
			uni.setStorageSync('historyWord', historyWord);
			this.goodsListPage = 1;
			this.goodsList = [];
			this.getGoodsList();
		},
		inputChange(e) {
			this.keyword = e;
			return this.keyword;
		},
		clearHistory() {
			const that = this;
			wx.showModal({
				title: '提示',
				content: '是否确认清空历史记录',
				success(res) {
					if (res.confirm) {
						console.log('用户点击确定');
						uni.setStorage({
							key: 'historyWord',
							data: [],
							success: function() {
								that.historyList = [];
								uni.showToast({
									title: '清除成功',
									duration: 2000
								});
							}
						});
					} else if (res.cancel) {
						console.log('用户点击取消');
					}
				}
			});
		},
		getGoodsList() {
			// keywords
			/*
			4.商品列表(/goods/list)增加排序字段 sortType
			* 1 综合
			* 2 销量降序
			* 3 价格升序
			* 4 价格降序
			*/
			this.loadStatus = 'loading';
			const data = {
				cityCode: uni.getStorageSync('storeInfo')
					? uni.getStorageSync('storeInfo').cityCode
					: '710000',
				keywords: this.keyword,
				isIndex: 0,
				// categoryId: this.acitveId,
				isShoppingCart: 0,
				pageSize: 10,
				pageNo: this.goodsListPage,
				sortType: this.sortType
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
						this.goodsList = this.goodsList.concat(newcardList);
						this.goodsList.forEach(e => {
							this.$set(e, 'num', 0);
						});
						this.loadStatus = 'loadmore';
					} else {
						this.loadStatus = 'nomore';
						this.showNoMore = true;
					}
					// this.goodsList = newcardList;
				}
				this.refresh();
			});
		},
		change(index) {
			this.goodsList = [];
			console.log(index);
			if (this.current == 2 && index == 2) {
				this.sortType = 4;
				this.goodsListPage = 1;
				this.getGoodsList();
			} else {
				this.current = index;
				this.sortType = index + 1;
				this.goodsListPage = 1;
				this.getGoodsList();
			}
		},
		clickTab() {
			console.log(this.current);
		},
		addGoods(item, type) {
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				goodsType: 'area',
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
		}
	}
};
</script>

<style lang="scss" scoped>
.wrap {
	width: 100%;
	height: 100vh;
	padding: 24rpx;
	.serach-box {
		margin-bottom: 24rpx;
		.search-btn {
			width: 52rpx;
			height: 80rpx;
			white-space: nowrap;
		}

		.search {
			width: 626rpx;
			height: 80rpx;
			background: #f7f7f7;
			border-radius: 40rpx;
			padding: 22rpx 26rpx;
			margin-right: 24rpx;
		}
		.input {
			width: 90%;
		}
	}
	.his-box {
		margin-top: 40rpx;
		.title {
			margin-bottom: 30rpx;
			text {
				font-size: 26rpx;
				font-family: PingFangSC-Medium, PingFang SC;
				font-weight: 500;
				color: #333333;
				line-height: 36rpx;
			}
		}
		.main {
			.item {
				display: inline-block;
				margin-right: 20rpx;
				// width: 148rpx;
				padding: 8rpx;
				background: #eeeeee;
				border-radius: 8rpx;
				font-size: 22rpx;
				font-weight: 400;
				color: #666666;
			}
		}
	}
	.tab-box {
		width: 100%;
		height: 100rpx;
		background: #ffffff;
		border-bottom: 2rpx solid #f7f7f7;
	}
	.good-list {
		.goods {
			position: relative;
			margin-bottom: 32rpx;
			.add-image {
				position: absolute;
				z-index: 10;
				right: 12rpx;
				bottom: 12rpx;
			}
			.add {
				width: 40rpx;
				height: 40rpx;
			}
			.mark {
				position: absolute;
				top: 0;
				left: 0;
				display: flex;
				align-items: center;
				justify-content: center;
				padding: 4rpx 12rpx;
				font-size: 24rpx;
				font-weight: 500;
				color: #ffffff;
				background: linear-gradient(90deg, #ff660f 0%, #ff5148 100%);
				border-radius: 12rpx 0rpx 12rpx 0rpx;
			}
			image {
				width: 184rpx;
				height: 184rpx;
				border-radius: 10rpx;
				margin-right: 20rpx;
			}
			.goods-info {
				height: 184rpx;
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
				.price {
					.fir {
						font-size: 28rpx;
						font-weight: 600;
						color: #ff822e;
						line-height: 32rpx;
						padding-right: 12rpx;
					}
					.sen {
						font-size: 24rpx;
						font-weight: 400;
						color: #999;
						line-height: 24rpx;
					}
				}
			}
		}
	}
	.empty {
		padding-top: 176rpx;
		image {
			width: 212rpx;
			height: 182rpx;
			margin-bottom: 102rpx;
		}
		text {
			font-size: 24rpx;
			font-family: PingFangSC-Regular, PingFang SC;
			font-weight: 400;
			color: #999999;
			line-height: 34rpx;
		}
	}
}
</style>
