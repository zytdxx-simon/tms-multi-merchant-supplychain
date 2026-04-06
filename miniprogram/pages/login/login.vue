<template>
	<view class="wrap">
		<image class="logo" :src="logoUrl" mode=""></image>
		<!-- <button type="default" class="btn-o" @click="authLogin">本机号码一键登录</button> -->
		<!-- <button class="btn2" open-type="getPhoneNumber" @getphonenumber="getPhoneNumber" lang="zh_CN">立即提现</button> -->
		<button
			class="btn-o"
			v-if="agreed"
			open-type="getPhoneNumber"
			@getphonenumber="getPhoneNumber"
			lang="zh_CN"
		>
			本机号码一键登录
		</button>
		<button v-else class="btn-o" @click="getPhoneNumber_disagreed">本机号码一键登录</button>
		<button type="default" class="btn-s" @click="handleSms()">手机号验证登录</button>
		<!-- <view class="line x-f">
			<i class="iconfont icon-peisongkuai" style="color: #FF822E;font-size: 28rpx;"></i>
			<text>结单次日达</text>
		</view> -->
		<!-- <view class="line x-f">
			<i class="iconfont icon-mianyunfei" style="color: #FF822E;font-size: 28rpx"></i>
			<text>满500元免配送费</text>
		</view> -->
		<view class="line x-f">
			<i class="iconfont icon-pinzhihao" style="color: #FF822E;font-size: 28rpx"></i>
			<text>营业时间：每天16:00前下单，次日送达</text>
		</view>
		<view class="agree-group d-flex d-c-c ">
			<image
				:src="
					agreed
						? '../../static/images/common/checked.png'
						: '../../static/images/common/unchecked.png'
				"
				@click="agreed = !agreed"
				mode=""
			></image>
			<text style="display: inline-block;line-height: 28rpx;" @click="agreed = !agreed">
				新用户将自动注册，阅读并同意
			</text>
			<text
				style="display: inline-block;color:#299FFF;line-height: 28rpx;"
				@click="handlerWebView"
			>
				《福中旺用户隐私协议》
			</text>
		</view>
		<!-- <uni-agreement /> -->
		<!-- <uni-goBack /> -->
		<!-- <button type="default" @click="authLogin">测试</button> -->
		<u-modal
			v-model="showAgree"
			:show-confirm-button="true"
			:show-cancel-button="true"
			:confirm-text="'同意'"
			:cancel-text="'拒绝'"
			@confirm="showAgreeConfirm"
			@cancel="showAgreeCancel"
		>
			<view class="slot-content" style="padding: 0 24rpx;margin: 40rpx 0;">
				为了更好的保障您的合法权益，请您阅读并同意
				<text style="color:#299FFF;" @click="handlerWebView">《福中旺用户隐私协议》</text>
			</view>
		</u-modal>
	</view>
</template>

<script>
export default {
	components: {
		// argeement
	},
	data() {
		return {
			agreed: false,
			code: '',
			showAgree: false,
			smscodeTag: false
		};
	},
	computed: {
		logoUrl() {
			// 使用配置文件中的assetsPath + fuzhongwang.jpg
			const config = require('@/config/index.config.js').default;
			return `${config.assetsPath}/fuzhongwang.jpg`;
		}
	},
	onLoad() {},
	onShow() {
		const that = this;
		uni.login({
			provider: 'weixin',
			scopes: 'auth_base',
			success: async function(loginRes) {
				// console.log('loginRes', loginRes);
				that.code = loginRes.code;
			}
		});
	},
	methods: {
		handlerWebView() {
			uni.navigateTo({
				url: '/public/webView/webView?type=1'
			});
		},
		getPhoneNumber_disagreed() {
			if (!this.agreed) {
				this.showAgree = true;
			}
		},
		handleSms() {
			console.log('handleSms');
			if (!this.agreed) {
				this.showAgree = true;
				this.smscodeTag = true;
				return false;
			}
			uni.navigateTo({
				url: 'public/smcodeLogin/smcodeLogin'
			});
		},
		// auth login
		showAgreeConfirm() {
			this.showAgree = false;
			this.agreed = true;
			if (this.smscodeTag) {
				this.smscodeTag = false;
				uni.navigateTo({
					url: 'public/smcodeLogin/smcodeLogin'
				});
			}
		},
		showAgreeCancel() {
			this.showAgree = false;
		},
		async getPhoneNumber(e) {
			const that = this;
			if (!this.agreed) {
				this.showAgree = true;
				return false;
			}
			if (!e.detail.encryptedData) {
				return false;
			}
			let dataA = {
				code: that.code
			};
			let r = {};
			try {
				r = await that.$apis.wxlogin(dataA);
				uni.setStorage({
					key: 'openId',
					data: r.openId
				});
			} catch (err) {
				uni.redirectTo({
					url: '/pages/login/login'
				});
				return;
			}
			if (!that.$_.isEmpty(r)) {
				const parmars = {
					loginType: 'auth',
					phone: '',
					userType: 'merchant',
					verifyCode: '',
					openId: r.openId,
					encryptedData: e.detail.encryptedData,
					iv: e.detail.iv
				};
				let userInfo = await that.$apis.login(parmars);
				uni.setStorage({
					key: 'token',
					data: userInfo.token,
					success: () => {
						that.$apis.getInfo().then(res => {
							if (res) {
								that.userInfo = res;
								uni.setStorageSync('userInfo', res);
								if (res.rolePermission == 3) {
									uni.switchTab({
										url: '/pages/tabbar/home'
									});
								} else {
									uni.redirectTo({
										url: '/public/application/application'
									});
								}
							}
						});
					}
				});
			}
		}
	}
};
</script>

<style lang="scss" scoped>
.wrap {
	width: 100vw;
	height: 100vh;
	position: relative;
	.logo {
		display: block;
		margin: 120rpx auto 100rpx;
		width: 152rpx;
		height: 152rpx;
	}
	.btn-o {
		width: 500rpx;
		height: 88rpx;
		line-height: 88rpx;
		background: #ff822e;
		border-radius: 44rpx;
		color: #fff;
		font-weight: 500;
		font-size: 32rpx;
		margin-bottom: 44rpx;
	}
	.btn-s {
		width: 500rpx;
		height: 88rpx;
		line-height: 88rpx;
		background: #fff;
		border-radius: 44rpx;
		color: #333;
		font-weight: 500;
		font-size: 32rpx;
		margin-bottom: 72rpx;
		border: 2rpx solid #979797;
	}
	.line {
		margin-bottom: 20rpx;
		font-size: 24rpx;
		color: #ff822e;
		font-weight: 300;
		text-align: center;
		display: flex;
		justify-content: center;
		align-items: center;
		text {
			padding-left: 6rpx;
		}
	}
	.agree-group {
		width: 100vw;
		height: 28rpx;
		// position: absolute;
		// padding-left: 58rpx;
		// left: 50%;
		// transform: translateX(-50%);
		// bottom: 20%;
		// flex-wrap: wrap;
		margin-top: 30vh;
		color: #666;
		font-size: 24rpx;
		image {
			flex-shrink: 0;
			width: 28rpx;
			height: 28rpx;
			margin-right: 8rpx;
		}
		text {
			flex-shrink: 0;
		}
	}
}
</style>
