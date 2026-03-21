<template>
	<view class="warp">
		<view class="header">
			<view v-if="dataVisible" class="bg" @click="dataVisible = false"></view>
			<view class="date d-flex d-c-b">
				<view style="width: 100rpx;height: 100rpx;" class="d-flex d-c-c" @click="sub">
					<u-icon name="arrow-left" color="rgba(0, 0, 0, 0.9);" size="28"></u-icon>
				</view>
				<!-- monthChange('2019/7/01') -->
				<view class="d-flex d-c" @click="handleData">
					<text style="margin-right: 10rpx;">{{ showTime }}</text>
					<u-icon
						name="arrow-down-fill"
						color="rgba(0, 0, 0, 0.9);"
						size="16rpx"
					></u-icon>
				</view>
				<view style="width: 100rpx;height: 100rpx;" class="d-flex d-c-c" @click="add">
					<u-icon name="arrow-right" color="rgba(0, 0, 0, 0.9);" size="28"></u-icon>
				</view>
			</view>
			<view
				class=""
				style="position: absolute;top:100rpx;z-index: 10;background-color: #fff;"
			>
				<Calendar
					:mark="dateList"
					:currentTime="time"
					@dayChange="dayChange"
					@monthChange="monthChange"
					@rangeChange="rangeChange"
					:showLunar="false"
					ref="Calendars"
					v-if="dataVisible && dateList"
				></Calendar>
				<!-- :dateStart="dateStart"
					:dateEnd="time" -->
			</view>
		</view>

		<view v-if="!payload" class="empty d-flex f-d d-c-c">
			<image
				src="../../static/images/common/f_empty.png"
				mode=""
				style="width: 212rpx;height: 182rpx;margin-top: 400rpx;"
			></image>
			<view class="" style="font-size: 24rpx;line-height: 34rpx;margin-top: 102rpx;">
				没有发现收货单
			</view>
			<view
				class=""
				style="font-size: 24rpx;color: #999999;line-height: 34rpx;margin-top: 12rpx;"
			>
				当日提交的订单于次日凌晨生成收货单
			</view>
		</view>

		<view v-else class="list-main">
			<view class="list-head d-flex d-c">
				<image
					class="bg"
					style="height: 100%;"
					src="../../static/images/common/shouhuodan-bg.png"
					mode=""
				></image>
				<view class="psimsg">
					<image
						v-if="payload.tallySheet.status == 1"
						class="logo"
						src="../../static/images/common/status-1.png"
						mode=""
					></image>
					<image
						v-if="payload.tallySheet.status == 2"
						class="logo"
						src="../../static/images/common/status-2.png"
						mode=""
					></image>
					<image
						v-if="payload.tallySheet.status == 3"
						class="logo"
						src="../../static/images/common/status-3.png"
						mode=""
					></image>
					<image
						v-if="payload.tallySheet.status == 4"
						class="logo"
						src="../../static/images/common/status-4.png"
						mode=""
					></image>
					<image
						v-if="payload.tallySheet.status == 5"
						class="logo"
						src="../../static/images/common/status-5.png"
						mode=""
					></image>
					<image
						v-if="payload.tallySheet.status == 6"
						class="logo"
						src="../../static/images/common/status-6.png"
						mode=""
					></image>
				</view>

				<view class="group d-flex f-d">
					<text style="font-size: 24rpx;color: #999999;margin-bottom: 14rpx;">
						校核总金额(元)
					</text>
					<text class="price">{{ payload.tallySheet.actualRealPayAmount }}</text>
				</view>

				<view class="group d-flex f-d">
					<text style="font-size: 24rpx;color: #999999;margin-bottom: 14rpx;">
						商品数量
					</text>
					<text class="price">{{ payload.tallySheet.goodsTotalCount }}</text>
				</view>

				<view v-if="payload.tallySheet.status == 4" class="group d-flex f-d">
					<text style="font-size: 24rpx;color: #999999;margin-bottom: 14rpx;">
						商品货款实付(元)
					</text>
					<text class="price">{{ payload.tallySheet.actualRealPayAmount }}</text>
				</view>
				<view v-if="payload.tallySheet.status == 4" class="group d-flex f-d">
					<text style="font-size: 24rpx;color: #999999;margin-bottom: 14rpx;">
						线下实付(元)
					</text>
					<text class="price">{{ payload.tallySheet.offlineFreightAmount }}</text>
				</view>
				<!-- <image
					v-if="payload.tallySheet.status == 4"
					class="logo"
					src="../../static/images/common/finsh.png"
					mode="" -->
				<!-- ></image> -->
			</view>
			<view
				v-for="(item, index) in payload.tallySheetGoodsList"
				:key="index"
				class="goods-list"
				style="padding: 24rpx 0;border-bottom: 2rpx solid #ddd;"
			>
				<view
					class="title"
					style="font-size: 28rpx;
			font-weight: 400;
			color: #333333;
			line-height: 40rpx;
			margin-bottom: 16rpx;"
				>
					{{ item.goodsName }}
				</view>
				<view
					class="sku"
					style="font-size: 28rpx;
			font-weight: 400;
			color: #999999;
			line-height: 40rpx;
			margin-bottom: 16rpx;"
				>
					{{ `规格：${item.specification}    数量：${item.goodsNum}${item.sellUnit}` }}
				</view>
				<view
					v-if="item.originalSalePrice == 0 || !item.originalSalePrice"
					class="price"
					style="font-size: 28rpx;
			font-weight: 400;
			color: #999999;
			line-height: 40rpx;
			margin-bottom: 16rpx;"
				>
					{{ `单价：${item.salePrice}元/${item.priceUnit}` }}
				</view>
				<view
					v-else
					style="font-size: 28rpx;font-weight: 400;color: #999999;line-height: 40rpx;margin-bottom: 16rpx;"
				>
					<text style="color: #999999;text-decoration:line-through">
						{{ `单价：${item.originalSalePrice}元/${item.priceUnit}` }}
					</text>
					<text style="color: #999999;margin-left: 40rpx;">
						{{ `活动单价：${item.salePrice}元/${item.priceUnit}` }}
					</text>
				</view>
				<view
					v-if="payload.tallySheet.status != 3 || payload.tallySheet.status != 5"
					style="font-size: 28rpx;font-weight: 500;color: #333333;"
				>
					{{ item.priceUnit == '斤' ? '校核总重' : '校核总量' }} ：
					<text style="color: #FF5148;">{{ item.actualTotalWeight }}</text>
					{{ item.priceUnit }}

					<text style="margin-left: 40rpx;">
						校核金额：
						<text style="color: #FF5148;">{{ item.actualRealPayAmount }}元</text>
					</text>
				</view>
			</view>
			<!-- forecastTotalAmount
forecastDiscountAmount
forecastRealPayAmount
actualTotalAmount
actualDiscountAmount
actualRealPayAmount -->

			<view style="margin-top: 28rpx;">
				<template payload.tallySheet.status !="1">
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;margin-bottom: 24rpx;
					"
					>
						<view class="">商品预估总计</view>
						<view class="">￥{{ payload.tallySheet.forecastTotalAmount }}</view>
					</view>
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;margin-bottom: 24rpx;
					"
					>
						<view class="">商品预估总优惠</view>
						<view class="">￥{{ payload.tallySheet.forecastDiscountAmount }}</view>
					</view>
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;margin-bottom: 24rpx;
					"
					>
						<view class="">商品预估合计</view>
						<view class="">￥{{ payload.tallySheet.forecastRealPayAmount }}</view>
					</view>

					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;padding-bottom: 24rpx;
					"
					>
						<view style="font-weight: 500;">商品校核总计</view>
						<view style="font-weight: 600;color: #FF822E;">
							￥{{ payload.tallySheet.actualTotalAmount }}
						</view>
					</view>
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;padding-bottom: 24rpx;
					"
					>
						<view style="font-weight: 500;">商品校核总优惠</view>
						<view style="font-weight: 600;color: #FF822E;">
							￥{{ payload.tallySheet.actualDiscountAmount }}
						</view>
					</view>
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;padding-bottom: 24rpx;border-bottom: 2rpx solid #ddd
					"
					>
						<view style="font-weight: 500;">商品校核合计</view>
						<view style="font-weight: 600;color: #FF822E;">
							￥{{ payload.tallySheet.actualRealPayAmount }}
						</view>
					</view>
				</template>

				<!-- <view
					v-if="payload.tallySheet.actualDiscountAmount > 0"
					class="line d-flex d-c-b"
					style="font-size: 26rpx;margin-bottom: 24rpx; 
				"
				>
					<view class="">活动优惠</view>
					<view class="">-￥{{ payload.tallySheet.actualDiscountAmount }}</view>
				</view>
				<view
					class="line d-flex d-c-b"
					style="font-size: 26rpx;padding-bottom: 24rpx;border-bottom: 2rpx solid #ddd
				"
				>
					<view style="font-weight: 500;">商品校验合计</view>
					<view style="font-weight: 600;color: #FF822E;">
						￥{{ payload.tallySheet.actualTotalAmount }}
					</view>
				</view> -->
				<view
					style="padding: 22rpx 0;font-size: 26rpx;border-bottom: 2rpx solid #ddd;margin-bottom:24rpx;"
					class="line d-flex d-c-b"
				>
					<view class="">费用</view>
					<view class="">￥{{ payload.tallySheet.actualFreightAmount }}</view>
				</view>
				<view class="">
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;align-items: flex-start;
					"
					>
						<view class="">收货信息</view>
						<view style="width:360rpx;text-align: right;">
							<view>{{ payload.tallySheet.deliveryAddress }}</view>
							<view class="">
								{{
									payload.tallySheet.storeContactName +
										'  ' +
										payload.tallySheet.storeContactPhone
								}}
							</view>
						</view>
					</view>
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;margin-bottom: 24rpx;
					"
					>
						<view class="">送达时间</view>
						<view class="">
							{{ payload.tallySheet.checkTime ? payload.tallySheet.checkTime : '-' }}
						</view>
					</view>
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;margin-bottom: 24rpx;
					"
					>
						<view class="">关联单号</view>
						<view @click="showAboutOrder" class="d-flex d-c">
							查看
							<i
								class="iconfont icon-youjiantou"
								style="color: #3d3d3d; font-size: 34rpx;"
							></i>
						</view>
					</view>
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;margin-bottom: 24rpx;
					"
					>
						<view class="">收货单号</view>
						<view class="">{{ payload.tallySheet.tallySheetCode }}</view>
					</view>
					<view
						class="line d-flex d-c-b"
						style="font-size: 26rpx;margin-bottom: 60rpx;
					"
					>
						<view class="">支付方式</view>
						<!-- <view class="">货到付款</view> -->
					</view>
					<view
						style="width: 100%;text-align: center;font-size: 24rpx;
font-weight: 400;
color: #999999;"
					>
						对收货单有疑问，可以与配送小哥沟通或即时与平台客服联系
					</view>
				</view>
			</view>
		</view>
		<view v-if="payload" class="pos">
			<view class="d-flex d-c d-end" style="padding-top:20rpx;">
				<view class="b" @click="openCustomerServiceChat">联系客服</view>
				<view v-if="payload.tallySheet.deliveryPhone" class="b" @click="callPhone">
					联系司机
				</view>
				<view v-if="payload.tallySheet.status == 2" class="h" @click="handlerToPay">
					支付货款
				</view>
			</view>
		</view>

		<u-popup v-model="showAbout" :mode="'bottom'" :closeable="true" :border-radius="'40'">
			<view class="pop">
				<view
					style="font-size: 32rpx;font-weight: 500;text-align: center;margin-bottom: 52rpx;"
				>
					相关订单
				</view>

				<view
					v-for="(item, index) in payload.arr"
					:key="index"
					style="padding:24rpx 0;border-bottom: 2rpx solid #ddd;"
					class="d-flex d-c-b"
					@click="orderDetail(item.orderNo)"
				>
					<view class="">订单编号：{{ item.orderNo }}</view>
					<view class="">
						<i
							class="iconfont icon-youjiantou"
							style="color: #000; font-size: 34rpx;"
						></i>
					</view>
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script>
import Calendar from '@/public/Li-Calendar/Li-Calendar.vue';
import dayjs from 'dayjs';
export default {
	components: { Calendar },
	data() {
		return {
			dataVisible: false,
			mark: [
				{
					time: '2019-8-23',
					text: '●',
					markPoint: true,
					markTextColor: 'blue',
					// pointText: '奖',
					pointTextColor: 'red'
				},
				{
					time: '2019-8-24',
					text: '上山打老虎',
					markPoint: true,
					pointText: '2'
				}
			],
			// currentTime: '2019-8-23',
			title: 'Hello',
			dateStart: '',
			dateEnd: '',
			dateList: [],
			time: '', // 今日时间
			yearAndMonth: '',
			tallySheetCode: '',
			dataInfo: null,
			showTime: null,
			touch: {},
			subtract: 0,
			addDate: 0,
			dateObj: null,
			payload: null,
			showAbout: false,
			selfMonth: '',
			checkId: []
		};
	},
	onLoad(options) {
		this.dateSignList();
		this.yearAndMonth = dayjs().format('YYYY-MM');
		this.time = dayjs().format('YYYY/MM/DD');
		this.dateObj = dayjs();
		this.dateStart = dayjs()
			.subtract(1, 'year')
			.format('YYYY-MM-DD');
		this.showTime = `${dayjs().month() + 1}月${dayjs().date()}日`;
		if (options && options.id) {
			this.tallySheetCode = options.id;
			this.tallySheetDetail();
		}
		// this.tallySheetCode = '20220213780879829798914';
		// this.tallySheetDetail();
	},
	methods: {
		handlerToPay() {
			uni.navigateTo({
				url:
					'/public/received-pay/received-pay?amount=' +
					this.payload.tallySheet.actualRealPayAmount +
					'&orderId=' +
					this.payload.tallySheet.tallySheetCode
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
		callPhone() {
			wx.makePhoneCall({
				phoneNumber: `${this.payload.tallySheet.deliveryPhone}` //仅为示例，并非真实的电话号码
			});
		},
		orderDetail(id) {
			uni.navigateTo({
				url: '/public/order-detail/order-detail?id=' + id
			});
		},
		showAboutOrder() {
			this.showAbout = true;
		},

		add() {
			const that = this;
			this.addDate++;
			this.subtract = 0;
			this.dateObj = this.dateObj.add(1, 'day');
			this.time = dayjs(this.dateObj).format('YYYY/MM/DD');
			console.log(this.dateObj);
			if (!this.selfMonth) {
				this.selfMonth = that.dateObj.month() + 1;
			} else if (this.selfMonth != that.dateObj.month() + 1) {
				this.monthChange(
					{
						date: dayjs(this.dateObj).format('YYYY-MM')
					},
					dayjs(this.dateObj).format('YYYY/MM/DD')
				);
				this.selfMonth = that.dateObj.month() + 1;
			}
			// this.$refs.Calendars.addMonth();
			const date = dayjs(this.dateObj).format('YYYY-MM-DD');
			// console.log(date, 'date');
			this.dateList.forEach(e => {
				if (e.date == date) {
					this.tallySheetDetail(e.tallySheetCode);
				} else {
					this.payload = null;
				}
			});
			this.showTime = `${that.dateObj.month() + 1}月${that.dateObj.date()}日`;
		},
		sub() {
			const that = this;
			this.subtract++;
			this.addDate = 0;
			this.dateObj = this.dateObj.subtract(1, 'day');
			console.log(that.dateObj.month() + 1, this.selfMonth);
			this.time = dayjs(this.dateObj).format('YYYY/MM/DD');
			if (!this.selfMonth) {
				this.selfMonth = that.dateObj.month() + 1;
			} else if (this.selfMonth != that.dateObj.month() + 1) {
				this.monthChange(
					{
						date: dayjs(this.dateObj).format('YYYY-MM')
					},
					dayjs(this.dateObj).format('YYYY/MM/DD')
				);
				this.selfMonth = that.dateObj.month() + 1;
			}
			// this.$refs.Calendars.subMonth();
			const date = dayjs(this.dateObj).format('YYYY-MM-DD');
			// console.log(date, 'date');
			this.dateList.forEach(e => {
				if (e.date == date) {
					this.tallySheetDetail(e.tallySheetCode);
				} else {
					this.payload = null;
				}
			});
			this.showTime = `${that.dateObj.month() + 1}月${that.dateObj.date()}日`;
		},
		touchStart(e) {
			// console.log(e)
			this.touch.x = e.changedTouches[0].clientX;
			this.touch.y = e.changedTouches[0].clientY;
			// 	this.setData({
			// "	,
			// 		'touch.y': e.changedTouches[0].clientY
			// 	});
		},
		touchEnd(e) {
			let x = e.changedTouches[0].clientX;
			let y = e.changedTouches[0].clientY;
			const result = this.getTouchData(x, y, touch.x, touch.y);
			console.log('[[[[[[[[result]]]]]]]]', result);
		},
		/***
		 * 判断用户滑动
		 * 左滑还是右滑
		 */
		getTouchData(endX, endY, startX, startY) {
			let turn = '';
			if (endX - startX > 50 && Math.abs(endY - startY) < 50) {
				//右滑
				turn = 'right';
			} else if (endX - startX < -50 && Math.abs(endY - startY) < 50) {
				//左滑
				turn = 'left';
			}
			return turn;
		},
		// 切换月份
		monthChange(str, strr) {
			console.log('monthChange', str, strr);
			this.time = strr;
			this.dateSignList(str.date);
			this.showTime = `${dayjs(strr).month() + 1}月${dayjs(strr).date()}日`;
		},
		handleData() {
			this.dataVisible = true;
		},
		dayChange(data) {
			this.dateObj = dayjs(data.time);
			// console.log(
			// 	'dayChange',
			// 	data,
			// 	dayjs(data.time).isValid(),
			// 	dayjs(data.time).year(),
			// 	`${dayjs(data.time).month()}月${dayjs(data.time).date()}日`
			// );
			this.showTime = `${dayjs(data.time).month() + 1}月${dayjs(data.time).date()}日`;
			// console.log('dayChange', this.showTime);
			this.dataVisible = false;
			const date = dayjs(data.time).format('YYYY-MM-DD');
			// console.log('dayChange-date', date);
			this.dateList.forEach(e => {
				console.log('date', date, e.date);
				if (date == e.date) {
					const id = e.tallySheetCode;
					this.tallySheetDetail(id);
				} else {
					this.time = dayjs(data.time).format('YYYY/MM/DD');
					this.payload = null;
				}
			});
		},
		// monthChange(data) {
		// 	console.log(data, 'monthChange左右的点击事件');
		// },
		setDate() {
			this.currentTime = '2019-7-10';
		},
		setRange() {
			this.range = {
				rangeStart: '2019-8-10', //设置标记范围开始，yyyyMM-dd
				rangeEnd: '2019-8-20' //设置标记范围结束，yyyyMM-dd
			};
		},
		setRangeMode() {
			this.rangeMode = !this.rangeMode;
		},
		rangeChange(data) {
			console.log(data);
		},
		tallySheetDetail(e) {
			// 状态 1待校验 2已校验 3已发货 4已完成
			const data = {
				tallySheetCode: e || this.tallySheetCode
			};
			this.$apis.tallySheetDetail(data).then(res => {
				if (res) {
					this.payload = res;
					console.log(res);
					const time = this.payload.tallySheet.createTime;
					console.log(time);
					let timeStrArr = time.split('-');
					console.log(timeStrArr);
					let timeStr = timeStrArr[1] + '月' + timeStrArr[2].split(' ')[0] + '日';
					console.log(timeStr);
					let arr = [];
					this.payload.tallySheetGoodsList.forEach(e => {
						let needParse = JSON.parse(e.relatedOrderNo);
						arr.push(...needParse);
						console.log('111111111', needParse, e.relatedOrderNo, arr);
					});
					arr = this.unique(arr, 'orderNo');
					console.log('111111111', arr);
					this.$set(this.payload, 'arr', arr);
					// this.showTime = timeStr;
					this.dateObj = dayjs(res.tallySheet.createTime);
					this.time = dayjs(res.tallySheet.createTime).format('YYYY/MM/DD');
					console.log('tallySheetDetail-this.dateObj', this.dateObj);
				} else {
					this.payload = null;
				}
			});
		},
		// 去重
		unique(arr, val) {
			const res = new Map();
			return arr.filter(item => !res.has(item[val]) && res.set(item[val], 1));
		},
		dateSignList(str) {
			let currDate = new Date();
			let _year = currDate.getFullYear();
			let __Month =
				currDate.getMonth() + 1 < 10
					? '0' + (currDate.getMonth() + 1)
					: currDate.getMonth() + 1;
			const data = {
				storeInfoCode: uni.getStorageSync('storeInfo').storeInfoCode,
				yearAndMonth: str || _year + '-' + __Month
			};
			this.$apis.dateSignList(data).then(res => {
				this.dateList = res;
				if (this.dateList.length == 0) {
					this.payload = null;
					return;
				}
				// [
				// 	// 收货单状态 1待校验(点灰色) 2已校验(点灰色) 3已发货(点蓝色) 4已完成(点蓝色)
				// 	// {
				// 	// 	date: '2021-12-12',
				// 	// 	tallySheetCode: '202112313',
				// 	// 	status: 4
				// 	// },
				// 	// {
				// 	// 	date: '2021-12-20',
				// 	// 	tallySheetCode: '20211231333',
				// 	// 	status: 3
				// 	// }
				// ];
				// {
				// 	time: '2019-8-23',
				// 	text: '●',
				// 	markPoint: true,
				// 	markTextColor: 'blue',
				// 	// pointText: '奖',
				// 	pointTextColor: 'red'
				// },
				// * time	标记时间	yyyy-MM-dd
				// * text	标记内容
				// * markPoint 是否显示标记点 默认false
				// * markTextColor 标记内容颜色
				// * pointText 左上角标记点内容
				// * pointTextColor 标记点颜色
				this.dateList.forEach(e => {
					this.$set(e, 'time', e.date);
					this.$set(e, 'text', '●');
					this.$set(e, 'markPoint', false);
					this.$set(
						e,
						'markTextColor',
						e.status == 1 || e.status == 2 ? '#777' : '#FF822E'
					);
					if (e.date == dayjs(this.time).format('YYYY-MM-DD')) {
						this.tallySheetCode = e.tallySheetCode;
						this.tallySheetDetail(e.tallySheetCode);
					} else {
						this.payload = null;
					}
				});
			});
		}
	}
};
</script>

<style lang="scss">
.warp {
	width: 100vw;
	.header {
		position: fixed;
		top: 0;
		left: 0;
		z-index: 11;
		.date {
			width: 750rpx;
			height: 100rpx;
			background: #ffffff;
			padding: 0 34rpx;
			border-bottom: 2rpx solid rgba(221, 221, 221, 0.5);
		}
		.bg {
			position: absolute;
			top: 0;
			left: 0;
			width: 100vw;
			height: 100vh;
			z-index: -1;
			background-color: rgba(0, 0, 0, 0.1);
		}
	}
	.list-main {
		position: relative;
		z-index: 6;
		padding: 24rpx;
		background: #ffffff;
		box-shadow: 0rpx 4rpx 16rpx 0rpx rgba(0, 0, 0, 0.1);
		border-radius: 8rpx;
		width: 702rpx;
		margin: 100rpx auto;
		.list-head {
			width: 702rpx;
			min-height: 216rpx;
			flex-wrap: wrap;
			position: relative;
			padding: 50rpx 0 24rpx;
			.psimg {
				position: absolute;
				top: 50%;
				right: 10rpx;
				transform: translateY(-50%);
				width: 160rpx;
				height: 160rpx;
				image {
					width: 160rpx;
					height: 160rpx;
				}
			}
			.bg {
				position: absolute;
				top: 0;
				left: -24rpx;
				width: 702rpx;
				height: 216rpx;
			}
			.group {
				position: relative;
				z-index: 1;
				min-width: 182rpx;
				margin-top: 10rpx;
				margin-right: 100rpx;
				.price {
					font-size: 56rpx;
					font-family: PingFangSC-Medium, PingFang SC;
					font-weight: 500;
					color: #333333;
					line-height: 56rpx;
				}
			}
			.logo {
				position: absolute;
				top: 50%;
				transform: translateY(-50%);
				right: 40rpx;
				width: 200rpx;
				height: 200rpx;
			}
		}
	}
}
.under_line {
	// display: none;
}
.pop {
	width: 750rpx;
	height: auto;
	background: #ffffff;
	border-radius: 40rpx 40rpx 0rpx 0rpx;
	padding: 40rpx 44rpx 80rpx 44rpx;
}
.pos {
	// position: fixed;
	bottom: 0rpx;
	// padding-bottom: 40rpx;
	width: 100%;
	height: 140rpx;
	background: #ffffff;
	border-top: 2rpx solid #ddd;
	padding-right: 24rpx;
	padding-bottom: 50rpx;
	.b {
		width: 232rpx;
		height: 64rpx;
		border-radius: 42rpx;
		border: 2rpx solid #dddddd;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 32rpx;
		font-weight: 400;
		color: #666666;
		margin-right: 16rpx;
	}
	.h {
		width: 232rpx;
		height: 64rpx;
		background: #ff822e;
		border-radius: 42rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 32rpx;
		font-weight: 400;
		color: #ffffff;
	}
}
</style>
