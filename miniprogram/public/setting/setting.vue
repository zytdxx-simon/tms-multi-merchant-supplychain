<template>
	<view class="warp">
		<view class="top d-flex f-d d-c-c" style="margin-bottom: 20rpx;">
			<image src="../../static/images/common/logo.png" mode=""></image>
			<view class="version">当前版本号：V{{ version }}</view>
		</view>

		<view class="line d-flex d-c-b">
			<view class="">清理缓存</view>
			<view class="">
				<i
					class="iconfont icon-shanchu"
					style="color: #333; font-size: 32rpx;"
					@click="clearHistory"
				></i> 
			</view>
		</view>

		<view class="line d-flex d-c-b" @click="handle(1)">
			<view class="">集采采用户隐私协议</view>
			<view class="">
				<i class="iconfont icon-youjiantou" style="color: #333; font-size: 32rpx;"></i>
			</view>
		</view>

		<view class="line d-flex d-c-b" @click="handle(2)">
			<view class="">集采采合作协议</view>
			<view class="">
				<i class="iconfont icon-youjiantou" style="color: #333; font-size: 32rpx;"></i>
			</view>
		</view>
		<view class="btn d-flex d-c-c" @click="loginOut">退出登录</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			version: ''
		};
	},
	onLoad() {
		const mini = wx.getAccountInfoSync();
		this.version = mini.miniProgram.version;
	},
	methods: {
		clearHistory() {
			uni.clearStorageSync();
		},
		handle(type) {
			if (type == 1) {
				uni.navigateTo({
					url: '/public/webView/webView?type=1'
				});
			} else {
				uni.navigateTo({
					url: '/public/webView/webView?type=2'
				});
			}
		},
		loginOut(){
			uni.clearStorageSync();
			uni.redirectTo({
				url:'/pages/login/login'
			})
		}
	}
};
</script>

<style lang="scss" scoped>
.warp {
	width: 100vw;
	background-color: #ffffff;
	padding: 0 30rpx;
	image {
		width: 204rpx;
		height: 204rpx;
		margin: 90rpx auto 30rpx;
	}
	.version {
		font-size: 32rpx;
		font-weight: 500;
		color: #333333;
		line-height: 44rpx;
	}
	.line {
		padding: 30rpx 0;
		font-size: 28rpx;
		font-weight: 500;
		color: #444444;
		border-bottom: 2rpx solid #eee;
	}
	.btn {
		margin: 0 auto;
		margin-top: 246rpx;
		width: 434rpx;
		height: 88rpx;
		border-radius: 44rpx;
		border: 2rpx solid #979797;
		font-size: 32rpx;
		font-weight: 500;
		color: #666666;
	}
}
</style>
