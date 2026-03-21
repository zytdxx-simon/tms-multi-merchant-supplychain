<template>
	<view class="wrap">
		<image src="https://tywm.oss-cn-hangzhou.aliyuncs.com/frontend/404.png" mode=""></image>
		<view class="h4">{{ msg }}</view>
		<!-- <view class="" @click="login">登陆</view> -->
	</view>
</template>

<script>
export default {
	data() {
		return {
			msg: ''
		};
	},
	onLoad(data) {
		if (data) {
			this.msg = data.msg || `网络走丢了，请刷新重试`; 
		}
	},
	methods: {
		login() {
			uni.redirectTo({
				url: '/pages/login/login'
			});
		}
	}
};
</script>

<style scoped>
.wrap {
	padding-top: 360rpx;
	display: flex;
	flex-direction: column;
	align-items: center;

	justify-content: center;
}
image {
	width: 288rpx;
	height: 288rpx;
	display: block;
	margin: 0 autp;
}
.h4 {
	font-size: 36rpx;
	font-family: PingFangSC-Regular, PingFang SC;
	font-weight: 400;
	color: #676767;
	line-height: 34rpx;
	text-align: center;
}
</style>
