<template>
	<view class="_wrap" :style="{ top: `${Number(nav) + 8}px` }" @click="back">
		<u-icon name="arrow-left" color="#fff" size="40"></u-icon>
	</view>
</template>

<script>
export default {
	props: {
		nav: {
			type: String,
			default: () => {
				return '50rpx';
			}
		}
	},
	methods: {
		back() {
			let pages = getCurrentPages(); //获取当前页面信息栈
			console.log('pages', pages);
			pages.length > 1
				? uni.navigateBack({})
				: uni.switchTab({
						url: '/pages/tabbar/home'
				  });
		}
	}
};
</script>

<style>
._wrap {
	position: absolute;
	left: 14rpx;
	z-index: 9999;
	width: 64rpx;
	height: 64rpx;
	background: rgba(208, 208, 208, 0.2);
	border-radius: 32rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}
</style>
