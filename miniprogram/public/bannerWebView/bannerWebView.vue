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
		this.url = options.url;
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
