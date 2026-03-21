<template>
	<view class="warp">
		<view v-if="type == 'loading'" class="status d-flex d-c-b" style="height: 88rpx;">
			<view class="left d-flex d-c">
				<image src="../../static/images/common/loading_2.png" mode=""></image>
				<text>审核中，请耐心等待</text>
			</view>
			<view class="kefu d-flex d-c-c" @click="openCustomerServiceChat">联系客服</view>
		</view>
		<view v-else-if="type == 'error'" class="status status2">
			<view class="line d-flex d-c-b">
				<view class="left d-flex d-c">
					<image src="../../static/images/common/errrr.png" mode=""></image>
					<text>您的申请已被驳回</text>
					<!-- <view>{{ detail.auditReason }}</view> -->
				</view>
				<view class="kefu d-flex d-c-c" @click="revise">立即修改</view>
			</view>
			<view class="line2">{{ detail.auditReason }}</view>
		</view>
		<view class="line-box">
			<view class="title">联系人</view>
			<view class="">{{ detail.contactName }}</view>
		</view>

		<view class="line-box">
			<view class="title">手机号码</view>
			<view class="">{{ detail.contactPhone }}</view>
		</view>

		<view class="line-box">
			<view class="title">门店名称</view>
			<view class="">{{ detail.storeName }}</view>
		</view>

		<view class="line-box">
			<view class="title">门店地址</view>
			<view class="">{{ detail.province + detail.city + detail.region }}</view>
		</view>

		<view class="line-box">
			<view class="title">详细地址</view>
			<view class="">{{ detail.address }}</view>
		</view>

		<view class="line-box">
			<view class="title">门头照片</view>
			<image
				class="store-logo"
				:src="detail.shopImage"
				mode=""
				@previewImg="detail.shopImage"
			></image>
		</view>

		<view class="line-box">
			<view class="title">备注</view>
			<view class="">{{ detail.remark }}</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			type: 'loading',
			applyCode: null,
			detail: {}
		};
	},
	onLoad(options) {
		console.log('options', options);
		// this.type = options.type;
		this.applyCode = options.applyCode;
		this.applyDetail();
	},
	methods: {
		previewImg(url) {
			wx.previewImage({
				current: url, // 当前显示图片的http链接
				urls: [url] // 需要预览的图片http链接列表
			});
		},
		openCustomerServiceChat() {
			wx.openCustomerServiceChat({
				extInfo: {
					url: 'https://work.weixin.qq.com/kfid/kfc71cdb121ae7d978d'
				},
				corpId: 'ww7c5ac1ae46651fa4',
				success(res) {
					console.log('openCustomerServiceChat-suc', res);
				},
				fail(res) {
					console.log('openCustomerServiceChat-err', res);
				}
			});
		},
		applyDetail() {
			const data = {
				applyCode: this.applyCode
			};
			this.$apis.applyDetail(data).then(res => {
				if (res) {
					this.detail = res;
					this.type =
						res.auditStatus == 1
							? 'loading'
							: res.auditStatus == 2
							? 'success'
							: 'error';
				}
				// console.log(JSON.stringify(this.detail));
			});
		},
		revise() {
			// const formData = JSON.stringify(this.detail);
			getApp().globalData.formData = this.detail;
			uni.redirectTo({
				url: '/public/application/application?jumpTag=' + false
			});
		}
	}
};
</script>

<style scoped lang="scss">
.warp {
	width: 100vw;
	height: 100vh;
	.status {
		width: 750rpx;
		background: rgba(41, 159, 255, 0.2);
		padding: 16rpx 20rpx;
		.left {
			image {
				width: 40rpx;
				height: 40rpx;
				margin-right: 8rpx;
			}
			text {
				font-size: 28rpx;

				font-weight: 400;
				color: #299fff;
			}
		}
		.kefu {
			width: 168rpx;
			height: 56rpx;
			border-radius: 8rpx;
			border: 2rpx solid #299fff;
			font-size: 28rpx;
			color: #299fff;
		}
	}
	.status2 {
		min-height: 88rpx !important;
		background: rgba(255, 81, 72, 0.2);
		.left {
			text {
				color: rgba(255, 81, 72, 0.8);
			}
		}
		.kefu {
			width: 168rpx;
			height: 56rpx;
			border-radius: 8rpx;
			border: 2rpx solid #ff5148;
			font-size: 28rpx;
			color: #ff5148;
		}
		.line2 {
			padding-left: 40rpx;
			width: 500rpx;
			font-size: 24rpx;
			font-weight: 400;
			color: rgba(255, 81, 72, 0.8);
			line-height: 34rpx;
		}
	}

	.btn {
		display: flex;
		align-items: center;
		justify-content: center;
		width: 710rpx;
		height: 88rpx;
		border-radius: 4rpx;
		font-size: 32rpx;
		font-weight: 500;
		color: #ffffff;
		margin: 80rpx auto 38rpx;
	}
	.lock-btn {
		background: #dddddd;
	}
	.unlock-btn {
		background: #ff822e;
	}
	.store-logo {
		width: 266rpx;
		height: 200rpx;
		border-radius: 8rpx;
	}
	.line-box {
		width: 710rpx;
		min-height: 116rpx;
		background: #ffffff;
		padding: 42rpx 0rpx;
		margin: 0 20rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		font-size: 28rpx;
		color: #333;
		border-bottom: 2rpx solid #eeeeee;
		input {
			width: 50%;
			text-align: right;
		}
		.tips-gray {
			display: flex;
			align-items: center;
			color: #d6d6d6;
			line-height: 48rpx;
		}
	}
}
</style>
