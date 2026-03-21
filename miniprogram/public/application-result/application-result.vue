<template>
	<view class="warp">
		<image src="../../static/images/common/loading_check.png" mode=""></image>
		<view class="h1">等待处理</view>
		<view class="h2">已提交申请，工作人员会尽快与您取得联系</view>
		<view class="box">
			<view v-if="general.time" class=" d-flex d-c-b" style="margin-bottom: 30rpx;">
				<text>服务时间</text>
				<text>{{ general.time }}</text>
			</view>
			<view v-if="general.phone" class=" d-flex d-c-b">
				<text>服务热线</text>
				<text>{{ general.phone }}</text>
			</view>
		</view>
		<view class="btn d-flex d-c-c" @click="handle('loading')">查看申请</view>
		<view class="btn2 d-flex d-c-c" @click="handle('home')">返回首页</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			applyCode: '',
			general: {
				phone: '',
				time: ''
			}
		};
	},
	onLoad(options) {
		this.applyCode = options.applyCode;
		this.getGeneral();
	},
	methods: {
		getGeneral() {
			this.$apis.general().then(res => {
				this.general = res.kefu;
				console.log(res);
			});
		},
		handle(e) {
			if (e == 'loading') {
				uni.navigateTo({
					url:
						'/public/application-loading/application-loading?applyCode=' +
						this.applyCode
				});
			} else {
				uni.switchTab({
					url: 'pages/tabbar/home'
				});
			}
		}
	}
};
</script>

<style scoped lang="scss">
.warp {
	width: 100vw;
	height: 100vh;
	display: flex;
	flex-direction: column;
	align-items: center;
	image {
		margin-top: 160rpx;
		width: 128rpx;
		height: 128rpx;
		margin-bottom: 28rpx;
	}
	.h1 {
		font-size: 32rpx;
		font-weight: 500;
		color: #333333;
		margin: 24rpx;
	}
	.h2 {
		font-size: 24rpx;
		font-weight: 400;
		color: #999999;
		margin-bottom: 72rpx;
	}
	.box {
		width: 456rpx;
		height: 102rpx;
		margin-bottom: 108rpx;
	}
	.btn {
		width: 500rpx;
		height: 72rpx;
		background: #ff822e;
		border-radius: 40rpx;
		font-size: 28rpx;
		font-weight: 500;
		color: #ffffff;
		margin-bottom: 48rpx;
	}

	.btn2 {
		width: 500rpx;
		height: 72rpx;
		border-radius: 40rpx;
		border: 2rpx solid #979797;
		font-size: 28rpx;
		font-weight: 500;
		color: #333333;
	}
}
</style>
