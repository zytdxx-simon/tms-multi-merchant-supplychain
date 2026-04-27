<template>
	<view class="wrap">
		<view class="form-group">
			<view class="input-group x-f">
				<input
					type="number"
					value=""
					style="width: 70%;"
					@input="intPhone"
					placeholder="请输入手机号"
					maxlength="11"
					placeholder-style="color:#d6d6d6"
				/>
			</view>
			<view class="input-group x-f">
				<input
					type="text"
					placeholder="请输入验证码"
					placeholder-style="color:#d6d6d6"
					@input="intSms"
				/>
				<view class="send-box" @click="sendSms">{{ countStr }}</view>
			</view>
			<view class="btn d-flex d-c-c" @click="loginIn">登录</view>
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
		<u-modal
			v-model="showAgree"
			:show-confirm-button="true"
			:show-cancel-button="true"
			:confirm-text="'同意'"
			:cancel-text="'拒绝'"
			@confirm="showAgreeConfirm"
			@cancel="showAgreeCancel"
		>
			<view class="slot-content" style="padding: 0 24rpx;">
				为了更好的保障您的合法权益，请您阅读并同意
				<text style="color:#299FFF;" @click="handlerWebView">《福中旺用户隐私协议》</text>
			</view>
		</u-modal>
	</view>
</template>

<script>
// import $mUtils from '@/common/utils.js';
import _ from 'loadsh';
export default {
	onLoad() {},
	onShow() {
		const that = this;
		uni.login({
			provider: 'weixin',
			scopes: 'auth_base',
			success: async function(loginRes) {
				console.log('loginRes', loginRes);
				that.code = loginRes.code;
			}
		});
	},
	data() {
		return {
			agreed: true,
			phone: '',
			smcode: '',
			smDisable: false,
			countStr: '获取验证码',
			code: 0,
			showAgree: false
		};
	},
	methods: {
		intPhone(event) {
			console.log(event);
			this.phone = event.detail.value;
		},
		intSms(event) {
			this.smcode = event.detail.value;
		},
		handlerWebView() {
			uni.navigateTo({
				url: '/public/webView/webView?type=1'
			});
		},
		sendSms: _.debounce(function() {
			console.log(111111111)
			if (!this.agreed) {
				this.showAgree = true;
				return;
			}
			if (this.smDisable) return false;
			if (!this.phone) {
				uni.showToast({
					title: '请填写手机号码',
					icon: 'none',
					duration: 3000
				});
				return;
			}
			const data = {
				type: 'phone_login_verify_code',
				phone: this.phone
			};
			this.$apis.send(data).then(res => {
				this.countStr = '60s';
				this.countdownHandler();
			});
		}, 1000),
		// 短信倒计时
		countdownHandler() {
			let number = 59;
			const that = this;
			function _countdown() {
				if (number == 0) {
					that.smDisable = false;
					that.countStr = '获取验证码';
					number = 59;
					return;
				} else {
					that.smDisable = true;
					that.countStr = `${number}s `;
					number--;
				}
				setTimeout(_countdown, 1000);
			}
			setTimeout(_countdown, 1000);
		},
		handleSms() {
			console.log('handleSms');
			uni.navigateTo({
				url: '/public/smcodeLogin'
			});
		},
		showAgreeConfirm() {
			this.showAgree = false;
			this.agreed = true;
		},
		showAgreeCancel() {
			this.showAgree = false;
		},
		async loginIn() {
			const that = this;
			if (!this.agreed) {
				this.showAgree = true;
				return;
			}
			if (!this.phone) {
				uni.showToast({
					title: '请填写手机号码',
					icon: 'none',
					duration: 3000
				});
				return;
			}
			if (!this.smcode) {
				uni.showToast({
					title: '请填写验证码',
					icon: 'none',
					duration: 3000 
				});
				return;
			}
				
			// 每次登录时重新获取最新的code，避免code过期
			uni.showLoading({ title: '登录中...' });
			try {
				const loginRes = await new Promise((resolve, reject) => {
					uni.login({
						provider: 'weixin',
						scopes: 'auth_base',
						success: resolve,
						fail: reject
					});
				});
					
				if (!loginRes.code) {
					uni.hideLoading();
					uni.showToast({ title: '获取登录凭证失败', icon: 'none' });
					return;
				}
					
				console.log('获取到最新的login code:', loginRes.code);
					
				let dataA = {
					code: loginRes.code
				};
				let r = await that.$apis.wxlogin(dataA);
				const data = {
					loginType: 'sms',
					phone: that.phone,
					userType: 'merchant',
					verifyCode: that.smcode,
					openId: r.openId
				};
				let userInfo = await that.$apis.login(data);
				uni.setStorage({
					key: 'token',
					data: userInfo.token,
					success: () => {
						uni.hideLoading();
					}
				});
				that.$apis.getInfo().then(res => {
					if (res) {
						that.userInfo = res;
						uni.setStorageSync('userInfo', res);
						if (res.rolePermission == 3) {
							uni.switchTab({
								url: '/pages/tabbar/home'
							});
						} else {
							// 新用户：跳转到B2B门店助手插件页面
							uni.redirectTo({
								url: '/public/storeAuth/storeAuth'
							});
						}
					}
				});
			} catch (err) {
				uni.hideLoading();
				console.error('登录失败:', err);
				uni.showToast({ title: '登录失败，请重试', icon: 'none' });
			}
			// this.applyList();
		},
		applyList() {
			this.$apis.applyList().then(res => {
				console.log(res);
				if (res) {
					const rows = res.rows;
					if (rows.length == 0) {
						uni.redirectTo({
							url: '/public/application/application'
						});
					} else {
						rows.forEach(e => {
							if (e.auditStatus == 2) {
								uni.switchTab({
									url: '/pages/tabbar/home'
								});
							} else {
								uni.redirectTo({
									url:
										'/public/application-loading/application-loading?applyCode=' +
											e.applyCode +
											'&type=' +
											e.auditStatus ==
										1
											? 'loading'
											: e.auditStatus == 3
											? 'err'
											: ''
								});
							}
						});
					}
				}
			});
		}
	}
};
</script>

<style lang="scss" scoped>
.wrap {
	width: 100vw;
	height: 100vh;
	position: relative;
	.form-group {
		margin: 60rpx auto;
		width: 662rpx;
		.input-group {
			position: relative;
			padding-left: 36rpx;
			width: 662rpx;
			height: 96rpx;
			background: #ffffff;
			border-radius: 4rpx;
			border: 2rpx solid #dddddd;
			margin-bottom: 32rpx;
			input {
				width: 40%;
			}
		}
		.send-box {
			position: absolute;
			z-index: 100;
			top: 50%;
			transform: translateY(-50%);
			right: 12rpx;
			width: 252rpx;
			height: 72rpx;
			line-height: 72rpx;
			background: rgba(255, 130, 46, 0.13);
			border-radius: 12rpx;
			border: 2rpx solid #ff822e;
			font-size: 28rpx;
			font-weight: 400;
			color: #ff822e;
			text-align: center;
		}
		.btn {
			width: 662rpx;
			height: 88rpx;
			line-height: 88rpx;
			background: #ff822e;
			border-radius: 4rpx;
			color: #fff;
			font-size: 28rpx;
			font-weight: 500;
			margin-top: 88rpx;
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
			display: inline-block;
			line-height: 28rpx;
			flex-shrink: 0;
		}
	}
}
</style>
