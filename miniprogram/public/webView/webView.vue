<template>
	<view><web-view :webview-styles="webviewStyles" :src="url"></web-view></view>
</template>

<script>
export default {
	data() {
		return {
			url: ''
		};
	},
	onLoad(options) {
		if (options.type == 1) {
			this.url = `https://www.fuzhongwang.cn/agreement/#/home?type=privacy`;
		} else {
			this.url = `https://www.fuzhongwang.cn/agreement/#/home`;
		}
	},
	methods: {}
};
</script>

<style>
.webviewStyles {
	width: 100vw;
	height: 100vh;
}
</style>
