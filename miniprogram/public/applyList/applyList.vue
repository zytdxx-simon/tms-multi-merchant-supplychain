<template>
	<view>
		<view
			v-for="(item, index) in rows"
			:key="index"
			class="line"
			@click="handlerDetail(item.applyCode)"
		>
			<view class="text">{{ `申请单号：${item.applyCode}` }}</view>
			<view class="text">{{ `门店名称：${item.storeName}` }}</view>
			<view class="text">{{ `申请时间：${item.applyTime}` }}</view>
			<view v-if="item.auditStatus != 1" class="text">
				{{
					item.auditStatus == 3
						? `驳回时间：${item.auditFailureTime}`
						: '通过时间：' + item.approvedTime
				}}
			</view>
			<view
				class="status"
				:style="{
					color:
						item.auditStatus == 2
							? '#5CB249'
							: item.auditStatus == 1
							? '#FF822E'
							: '#FF5148'
				}"
			>
				{{ item.auditStatus == 2 ? '已通过' : item.auditStatus == 1 ? '审核中' : '已驳回' }}
			</view>
		</view>
		<view class="btn-box">
			<view class="btn-main d-flex d-c-c">
				<view class="kf d-flex d-c-c" @click="openCustomerServiceChat">联系客服</view>
				<view
					class="sq d-flex d-c-c"
					:class="canApply ? 'canApply' : 'cantApply'"
					@click="apply"
				>
					立即申请
				</view>
			</view>
		</view>
	</view>
</template>

<script>
export default {
	data() {
		return {
			rows: []
		};
	},
	computed: {
		canApply() {
			const pass = this.rows.every(e => {
				return e.auditStatus == 2;
			});
			return pass;
		}
	},
	onLoad() {
		this.applyList();
	},
	methods: {
		apply() {
			uni.navigateTo({
				url: '/public/application/application?new=1'
			});
		},
		handlerDetail(id) {
			uni.navigateTo({
				url: '/public/application-loading/application-loading?applyCode=' + id
			});
		},
		applyList(callback) {
			callback && callback();
			this.$apis.applyList().then(res => {
				console.log(res);
				if (res) {
					this.rows = res.rows;
				}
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
		}
	}
};
</script>

<style lang="scss" scoped>
.line {
	position: relative;
	width: 750rpx;
	height: auto;
	background: #ffffff;
	padding: 24rpx;
	border-bottom: 2rpx solid #eee;
	.status {
		position: absolute;
		right: 24rpx;
		top: 24rpx;
	}
}
.btn-box {
	border-top: 2rpx solid #eee;
	position: fixed;
	bottom: 0;
	width: 100%;
	padding: 0 0 40rpx 0;
	.btn-main {
		height: 100rpx;
	}
	.kf {
		width: 50%;
		height: 100%;
		background: #ffffff;
		font-size: 32rpx;
	}
	.sq {
		width: 50%;
		height: 100%;
		background: #ff822e;
		font-size: 32rpx;
	}
	.canApply,
	.cantApply {
		background: #ff822e;
		color: #ffffff;
	}
}
</style>
