<template>
	<view class="wrap">
		<!-- 加载中 -->
		<view v-if="state === 'loading'" class="loading-box">
			<view class="loading-text">检查授权状态...</view>
		</view>

		<!-- 未授权：引导用户进入插件授权 -->
		<view v-else-if="state === 'unauth'" class="unauth-box">
			<image class="top-img" src="../../static/images/common/loading_check.png" mode="aspectFit" />
			<view class="title">微信门店授权认证</view>
			<view class="desc">
				通过微信官方「门店助手」完成门店认证{{ '\n' }}信息真实可靠，审核更快速
			</view>
			<view class="steps-box">
				<view class="step">
					<view class="step-num">1</view>
					<view class="step-text">点击下方按钮进入微信门店助手</view>
				</view>
				<view class="step">
					<view class="step-num">2</view>
					<view class="step-text">填写并完成门店信息认证授权</view>
				</view>
				<view class="step">
					<view class="step-num">3</view>
					<view class="step-text">返回本页确认提交即可完成</view>
				</view>
			</view>
			<!-- 通过 navigator 跳转到 B2B 门店助手插件页 -->
			<navigator url="plugin://bb-plugin/info-regist" hover-class="none" class="auth-nav">
				<view class="auth-btn">前往微信门店助手授权</view>
			</navigator>
		</view>

		<!-- 已授权：展示信息并确认提交 -->
		<view v-else-if="state === 'authorized'" class="info-box">
			<view class="success-tip">
				<image src="../../static/images/common/loading_check.png" mode="aspectFit" class="check-img" />
				<text class="success-text">门店授权成功</text>
			</view>

			<view class="card">
				<view class="card-title">授权门店信息</view>
				<view class="info-line">
					<text class="label">门店名称</text>
					<text class="value">{{ retailInfo.retailName || '-' }}</text>
				</view>
				<view class="info-line">
					<text class="label">联系电话</text>
					<text class="value">{{ retailInfo.phone || '-' }}</text>
				</view>
				<view class="info-line">
					<text class="label">门店地址</text>
					<text class="value">{{ retailInfo.storeAddress || '-' }}</text>
				</view>
				<view class="info-line">
					<text class="label">门店类型</text>
					<text class="value">{{ retailInfo.storeType || '-' }}</text>
				</view>
				<view class="info-line">
					<text class="label">企业名称</text>
					<text class="value">{{ retailInfo.businessName || '-' }}</text>
				</view>
				<view class="info-line">
					<text class="label">经营者</text>
					<text class="value">{{ retailInfo.managerName || '-' }}</text>
				</view>
				<view class="info-line">
					<text class="label">营业执照号</text>
					<text class="value">{{ retailInfo.businessId || '-' }}</text>
				</view>
			</view>

			<!-- 补充信息表单 -->
			<view class="card form-card">
				<view class="card-title">补充联系信息</view>
				
				<view class="form-item">
					<view class="form-label"><text class="required">*</text>联系人</view>
					<input
						type="text"
						v-model="form.contactName"
						placeholder="请输入联系人姓名"
						placeholder-style="color:#d6d6d6"
						class="form-input"
					/>
				</view>

				<view class="form-item">
					<view class="form-label"><text class="required">*</text>门店地址</view>
					<view
						v-if="!form.province"
						class="form-select"
						@click="addressShow = true"
					>
						<text class="placeholder">点击选择省/市/区</text>
						<i class="iconfont icon-youjiantou arrow-icon"></i>
					</view>
					<view v-else class="form-select" @click="addressShow = true">
						<text class="value-text">{{ form.province }} {{ form.city }} {{ form.region }}</text>
						<i class="iconfont icon-youjiantou arrow-icon"></i>
					</view>
				</view>
			</view>

			<view v-if="!submitted">
				<view class="submit-btn" @click="submitAuth">确认提交</view>
				<navigator url="plugin://bb-plugin/info-regist" hover-class="none">
					<view class="re-auth-btn">重新授权</view>
				</navigator>
			</view>
			<view v-else class="submitted-box">
				<view class="submitted-tip">已提交，正在跳转...</view>
			</view>
		</view>

		<!-- 授权失败 -->
		<view v-else-if="state === 'error'" class="error-box">
			<view class="error-text">插件加载失败，请检查是否已开通B2b门店助手</view>
			<view class="retry-btn" @click="checkAuth">重试</view>
		</view>

		<!-- 地址三级联动选择器 -->
		<pickerAddress v-model="addressShow" @confirm="addresspick" />
	</view>
</template>

<script>
import pickerAddress from '../liudx-pickerAddress/index.vue';

export default {
	components: {
		pickerAddress
	},
	data() {
		return {
			state: 'loading', // loading / unauth / authorized / error
			retailInfo: {},
			submitted: false,
			addressShow: false,
			form: {
				contactName: '',
				province: '',
				provinceCode: '',
				city: '',
				cityCode: '',
				region: '',
				regionCode: ''
			}
		};
	},
	onLoad() {
		this.checkAuth();
	},
	onShow() {
		// 从插件页返回后重新检查授权状态
		if (this.state !== 'loading') {
			this.checkAuth();
		}
	},
	methods: {
		checkAuth() {
			this.state = 'loading';
			try {
				// #ifdef MP-WEIXIN
				const plugin = requirePlugin('bb-plugin');
				plugin.getRetailInfo({
					success: res => {
						console.log('[storeAuth] getRetailInfo success:', JSON.stringify(res));
						if (res && res.status && res.data && res.data.isGrantRetailInfo) {
							this.retailInfo = res.data;
							this.state = 'authorized';
						} else {
							this.state = 'unauth';
						}
					},
					fail: err => {
						console.log('[storeAuth] getRetailInfo fail:', err);
						// 未授权则显示授权入口
						this.state = 'unauth';
					}
				});
				// #endif
				// #ifndef MP-WEIXIN
				// 非微信小程序环境，直接显示未授权页
				this.state = 'unauth';
				// #endif
			} catch (e) {
				console.log('[storeAuth] plugin error:', e);
				this.state = 'error';
			}
		},

		submitAuth() {
			// 验证表单
			if (!this.form.contactName) {
				uni.showToast({ title: '请填写联系人', icon: 'none', duration: 2000 });
				return;
			}
			if (!this.form.province) {
				uni.showToast({ title: '请选择门店地址', icon: 'none', duration: 2000 });
				return;
			}
			// 验证cityCode（关键字段）
			if (!this.form.cityCode) {
				uni.showToast({ title: '请完整选择省市区', icon: 'none', duration: 2000 });
				console.error('[storeAuth] cityCode is empty');
				return;
			}
		
			if (!this.retailInfo || !this.retailInfo.retailName) {
				uni.showToast({ title: '授权信息不完整', icon: 'none' });
				return;
			}
		
			uni.showLoading({ title: '提交中...' });
			// 合并B2B插件信息和表单信息，使用与application.vue相同的提交接口
			const data = {
				// 门店基本信息（从B2B插件获取）
				storeName: this.retailInfo.retailName,
				contactPhone: this.retailInfo.phone || uni.getStorageSync('userInfo')?.phone || '',
				shopImage: '', // B2B插件中已有门头照，此处为空
				remark: '',
				// 联系人和地址信息（从表单获取）
				contactName: this.form.contactName,
				province: this.form.province,
				provinceCode: this.form.provinceCode,
				city: this.form.city,
				cityCode: this.form.cityCode,  // ⚠️ 关键字段：关系商品和价格
				region: this.form.region,
				regionCode: this.form.regionCode,
				// B2B相关信息
				storeType: this.retailInfo.storeType,
				businessName: this.retailInfo.businessName,
				businessId: this.retailInfo.businessId,
				b2bOpenid: this.retailInfo.openid,
				managerName: this.retailInfo.managerName
			};
		
			console.log('[storeAuth] submit data:', data);
		
			// 使用与application.vue相同的提交接口
			this.$apis
				.applySubmit(data)
				.then(res => {
					uni.hideLoading();
					if (res) {
						this.submitted = true;
						uni.showToast({ title: '提交成功', icon: 'success' });
						// 跳转到申请结果页，与application.vue保持一致
						setTimeout(() => {
							uni.redirectTo({
								url: '/public/application-result/application-result?applyCode=' + res.applyCode
							});
						}, 1500);
					}
				})
				.catch(err => {
					uni.hideLoading();
					console.error('[storeAuth] submit error:', err);
					uni.showToast({ title: '提交失败，请重试', icon: 'none' });
				});
		},

		// 地址三级联动选择确认
		addresspick(e) {
			console.log('[storeAuth] addresspick:', e);
			// 与application.vue保持一致，保存名称和代码
			this.form.province = e.province ? e.province.AreaName : '';
			this.form.provinceCode = e.province ? e.province.AreaId : '';
			this.form.city = e.city ? e.city.AreaName : '';
			this.form.cityCode = e.city ? e.city.AreaId : '';  // ⚠️ 关键字段：关系商品和价格
			this.form.region = e.area ? e.area.AreaName : '';
			this.form.regionCode = e.area ? e.area.AreaId : '';
			console.log('[storeAuth] cityCode:', this.form.cityCode);
		}
	}
};
</script>

<style lang="scss">
page {
	background: #f8f8f8;
}
.wrap {
	min-height: 100vh;
	padding: 40rpx 30rpx;
	box-sizing: border-box;
}

/* 加载中 */
.loading-box {
	display: flex;
	align-items: center;
	justify-content: center;
	height: 400rpx;
	.loading-text {
		font-size: 28rpx;
		color: #999;
	}
}

/* 未授权 */
.unauth-box {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding-top: 60rpx;

	.top-img {
		width: 180rpx;
		height: 180rpx;
		margin-bottom: 40rpx;
	}
	.title {
		font-size: 38rpx;
		font-weight: 700;
		color: #222;
		margin-bottom: 20rpx;
	}
	.desc {
		font-size: 28rpx;
		color: #999;
		text-align: center;
		line-height: 1.6;
		margin-bottom: 50rpx;
		white-space: pre-line;
	}
	.steps-box {
		width: 100%;
		background: #fff;
		border-radius: 20rpx;
		padding: 30rpx 40rpx;
		margin-bottom: 50rpx;
		box-sizing: border-box;

		.step {
			display: flex;
			align-items: center;
			margin-bottom: 30rpx;
			&:last-child {
				margin-bottom: 0;
			}
			.step-num {
				width: 48rpx;
				height: 48rpx;
				border-radius: 50%;
				background: #07c160;
				color: #fff;
				font-size: 26rpx;
				font-weight: 600;
				display: flex;
				align-items: center;
				justify-content: center;
				flex-shrink: 0;
				margin-right: 24rpx;
			}
			.step-text {
				font-size: 28rpx;
				color: #555;
			}
		}
	}
	.auth-nav {
		width: 100%;
	}
	.auth-btn {
		height: 100rpx;
		line-height: 100rpx;
		text-align: center;
		background: #07c160;
		color: #fff;
		border-radius: 50rpx;
		font-size: 34rpx;
		font-weight: 600;
		letter-spacing: 2rpx;
	}
}

/* 已授权信息展示 */
.info-box {
	.success-tip {
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 40rpx;
		.check-img {
			width: 60rpx;
			height: 60rpx;
			margin-right: 16rpx;
		}
		.success-text {
			font-size: 34rpx;
			font-weight: 700;
			color: #07c160;
		}
	}
	.card {
		background: #fff;
		border-radius: 20rpx;
		padding: 30rpx 40rpx;
		margin-bottom: 40rpx;
		.card-title {
			font-size: 30rpx;
			font-weight: 600;
			color: #333;
			margin-bottom: 30rpx;
			padding-bottom: 20rpx;
			border-bottom: 1rpx solid #f0f0f0;
		}
		.info-line {
			display: flex;
			align-items: flex-start;
			padding: 18rpx 0;
			border-bottom: 1rpx solid #f8f8f8;
			&:last-child {
				border-bottom: none;
			}
			.label {
				width: 180rpx;
				font-size: 28rpx;
				color: #999;
				flex-shrink: 0;
			}
			.value {
				font-size: 28rpx;
				color: #333;
				flex: 1;
				line-height: 1.5;
			}
		}
	}
	.submit-btn {
		height: 100rpx;
		line-height: 100rpx;
		text-align: center;
		background: #0099ff;
		color: #fff;
		border-radius: 50rpx;
		font-size: 34rpx;
		font-weight: 600;
		margin-bottom: 24rpx;
	}
	.re-auth-btn {
		height: 90rpx;
		line-height: 90rpx;
		text-align: center;
		border: 2rpx solid #0099ff;
		color: #0099ff;
		border-radius: 50rpx;
		font-size: 30rpx;
	}
	.submitted-box {
		.submitted-tip {
			text-align: center;
			font-size: 28rpx;
			color: #999;
			margin-top: 40rpx;
		}
	}
}

/* 错误页 */
.error-box {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding-top: 100rpx;
	.error-text {
		font-size: 28rpx;
		color: #ff5148;
		text-align: center;
		margin-bottom: 40rpx;
	}
	.retry-btn {
		padding: 20rpx 60rpx;
		background: #0099ff;
		color: #fff;
		border-radius: 50rpx;
		font-size: 28rpx;
	}
}

/* 表单样式 */
.form-card {
	.form-item {
		margin-bottom: 30rpx;
		&:last-child {
			margin-bottom: 0;
		}
		.form-label {
			font-size: 28rpx;
			color: #333;
			margin-bottom: 16rpx;
			font-weight: 500;
			.required {
				color: #ff4444;
				margin-right: 4rpx;
			}
		}
		.form-input {
			height: 80rpx;
			background: #f8f8f8;
			border-radius: 8rpx;
			padding: 0 24rpx;
			font-size: 28rpx;
			color: #333;
		}
		.form-select {
			height: 80rpx;
			background: #f8f8f8;
			border-radius: 8rpx;
			padding: 0 24rpx;
			display: flex;
			align-items: center;
			justify-content: space-between;
			.placeholder {
				font-size: 28rpx;
				color: #d6d6d6;
			}
			.value-text {
				font-size: 28rpx;
				color: #333;
				flex: 1;
				overflow: hidden;
				text-overflow: ellipsis;
				white-space: nowrap;
			}
			.arrow-icon {
				font-size: 32rpx;
				color: #999;
				margin-left: 16rpx;
				flex-shrink: 0;
			}
		}
	}
}
</style>
