<template>
	<view class="warp">
		<view class="header">
			<view class="store-name" style="margin-bottom: 20rpx;">{{ storeInfo.storeName }}</view>
			<view class="store-add" style="margin-bottom: 16rpx;">{{ storeInfo.address }}</view>
			<view class="store-info">{{ `${storeInfo.contactName}  ${storeInfo.contactPhone}` }}</view>
			<image src="../../static/images/common/address_line.png" mode=""></image>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {};
	},
	computed: {
		userInfo() {
			return uni.getStorageSync('userInfo');
		},
		storeInfo() {
			return uni.getStorageSync('storeInfo');
		}
	},
	methods: {
		getStroeDetail() {
			const data = {
				storeInfoCode: this.dataInfo.storeInfo.storeInfoCode
			};
			this.$apis.stroeDetail(data).then(res => {
				if (res) {
					this.storeDetail = res;
				}
			});
		}
	}
};
</script>

<style lang="scss">
.warp {
	width: 100vw;
	height: 100vh;
	background: #f6f6f6;
	padding-bottom: 200rpx;
	.header {
		position: relative;
		width: 750rpx;
		height: 196rpx;
		background: #ffffff;
		padding: 40rpx 24rpx;
		margin-bottom: 20rpx;
		.store-name {
			font-size: 32rpx;
			font-weight: 500;
			color: #333333;
			line-height: 32rpx;
		}
		.store-add {
			font-size: 28rpx;
			font-weight: 400;
			color: #333333;
			line-height: 32rpx;
		}
		.store-info {
			font-size: 28rpx;
			font-weight: 400;
			color: #666666;
		}
		image {
			position: absolute;
			bottom: 0;
			left: 0;
			width: 100%;
			height: 8rpx;
		}
	}
}
</style>
