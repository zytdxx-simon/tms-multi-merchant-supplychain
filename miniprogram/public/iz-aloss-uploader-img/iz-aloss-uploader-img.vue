<template>
	<view class="sunui-uploader-bd">
		<view class="sunui-uploader-files">
			<block v-for="(item, index) in images" :key="index">
				<view
					class="sunui-uploader-file"
					:class="[item.progress < 100 ? 'sunui-uploader-file-status' : '']"
					@click="previewImage(index)"
				>
					<!-- step1.这里修改服务器返回字段 ！！！ -->
					<!-- <view class="sunui-uploader-file"  @click="previewImage(index)"> -->
					<image
						class="sunui-uploader-img"
						:style="upload_img_wh"
						:src="item.path"
						mode="aspectFill"
					/>
					<!-- <view class="sunui-img-removeicon right" @click.stop="removeImage(index)" v-show="upimg_move">×</view> -->
					<view class="sunui-loader-filecontent" v-if="item.progress < 100">
						{{ item.progress }}%
					</view>
					<view class="btn-box">
						<text
							class="iconfont icon-shanchu"
							style="font-size:34rpx;color: #fff;"
							@click.stop="removeImage(index)"
						></text>
						<view
							style="width: 2rpx;background-color: #FFFFFF;height: 100%;margin: 0 52rpx;"
						></view>
						<text
							class="iconfont icon-qiehuan"
							style="font-size:34rpx;color: #fff;"
							@click.stop="again(index)"
						></text>
					</view>
				</view>
			</block>
			<view
				v-if="images.length < upload_count"
				hover-class="sunui-uploader-hover"
				class="sunui-uploader-inputbox"
				@click="chooseImage"
				:style="upload_img_wh"
			>
				<view>
					<text class="iconfont icon-tianjia" style="font-size:48rpx;color: #ddd;"></text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
import uploader from '@/common/iz-aloss-uploader.js';
export default {
	data() {
		return {
			images: []
		};
	},
	name: 'upload-img',
	props: {
		// 上传样式宽高
		upload_img_wh: {
			type: String,
			default: 'width: 266rpx;height: 200rpx;'
		},
		// 上传数量
		upload_count: {
			type: [Number, String],
			default: 1
		},
		// 是否显示删除
		upimg_move: {
			type: Boolean,
			default: true
		},
		// 服务器预览图片
		upimg_preview: {
			type: Array,
			default: () => {
				return [];
			}
		},
		// 服务器返回预览(看服务器卡顿情况设定)
		upimg_delaytime: {
			type: [Number, String],
			default: 300
		}
	},
	methods: {
		init(imgs) {
			imgs.forEach(img => {
				this.images.push({
					path: img.src,
					url: img.url,
					uploadTask: null,
					progress: 100,
					uploadInfo: null,
					status: 6
				});
			});
			this.emit();
		},
		again(index) {
			this.removeImage(index);
			this.chooseImage();
		},
		/* ************************上传方法***************************************** */
		upImage() {
			let that = this;
			let promises = [];
			this.images.forEach(img => {
				if (img.status == 0) {
					img.status = 1;
					let promise = new Promise(function(resolve, reject) {
						let uploadTask = uploader(
							img.path,
							'png',
							data => {
								that.emit();
								resolve(data);
							},
							reject
						);
						img.uploadTask = uploadTask;
						uploadTask.onProgressUpdate(async function(res) {
							img.progress = res.progress;
							img.uploadInfo = res;
						});
					})
						.then(res => {
							img.progress = 100;
							img.status = 2;
							img.url = res;
						})
						.catch(e => {
							img.status = 99;
							console.log(e);
						});
					console.log('promise', promise);
					promises.push(promise);
				}
			});

			uni.showLoading({
				title: `正在上传...`
			});
			// console.log("promises===>",promises)
			Promise.all(promises)
				.then(res => {
					uni.hideLoading();
					that.emit();
				})
				.catch(function(e) {
					uni.hideLoading();
				});
		},
		chooseImage() {
			let that = this;
			uni.chooseImage({
				count: that.upload_count - that.images.length,
				sizeType: ['compressed', 'original'],
				sourceType: ['album', 'camera'],
				success: function(res) {
					for (let i = 0, len = res.tempFiles.length; i < len; i++) {
						that.images.push({
							path: res.tempFiles[i].path,
							size: res.tempFiles[i].size,
							url: '',
							uploadTask: null,
							progress: 0,
							uploadInfo: null,
							status: 0
						});
					}
					that.upImage();
				},
				fail: function(err) {
					console.log(err);
				}
			});
		},
		previewImage(index) {
			console.log(index);
			let list = [];
			this.images.forEach(img => {
				list.push(img.path);
			});
			console.log(list);
			uni.previewImage({
				urls: list,
				current: index,
				longPressActions: {
					itemList: ['发送给朋友', '保存图片', '收藏'],
					success: function(data) {
						console.log(
							'选中了第' +
								(data.tapIndex + 1) +
								'个按钮,第' +
								(data.index + 1) +
								'张图片'
						);
					},
					fail: function(err) {
						console.log(err.errMsg);
					}
				}
			});
		},
		removeImage(idx) {
			this.images[idx].uploadTask.abort();
			this.images.splice(idx, 1);
			this.emit();
		},
		emit() {
			let list = [];
			let upSuccessCount = 0;
			let upLoadingCount = 0;
			this.images.forEach(img => {
				if (img.status == 2 || img.status == 6) {
					upSuccessCount++;
					list.push(img.url);
				}
				if (img.status == 1) {
					upLoadingCount++;
				}
			});
			let data = {
				details: this.images,
				upLoadingCount: upLoadingCount,
				upSuccessCount: upSuccessCount,
				imgCount: this.images.length
			};
			this.$emit('change', data);
		}
	}
};
</script>

<style scoped lang="scss">
.btn-box {
	position: absolute;
	bottom: 0;
	left: 0;
	width: 266rpx;
	height: 54rpx;
	background: rgba($color: #000000, $alpha: 0.79);
	border-radius: 0rpx 0rpx 8rpx 8rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}
.sunui-uploader-img {
	display: block;
}

.sunui-uploader-input {
	position: absolute;
	z-index: 1;
	top: 0;
	left: 0;
	width: 100%;
	height: 100%;
	opacity: 0;
}

.sunui-uploader-inputbox {
	position: relative;
	margin-bottom: 16rpx;
	box-sizing: border-box;
	width: 266rpx;
	height: 200rpx;
	background: #f9f9f9;
	border-radius: 8rpx;
	border: 2rpx solid #dddddd;
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	justify-content: center;
}

.sunui-img-removeicon {
	position: absolute;
	color: #fff;
	width: 40upx;
	height: 40upx;
	line-height: 40upx;
	z-index: 2;
	text-align: center;
	background-color: #e54d42;

	&.right {
		top: 0;
		right: 0;
	}
}

.sunui-uploader-file {
	position: relative;
	margin-right: 16rpx;
	margin-bottom: 16rpx;
}

.sunui-uploader-file-status:before {
	content: ' ';
	position: absolute;
	top: 0;
	right: 0;
	bottom: 0;
	left: 0;
	background-color: rgba(0, 0, 0, 0.5);
}

.sunui-loader-filecontent {
	position: absolute;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
	color: #fff;
	z-index: 9;
}

.sunui-uploader-bd {
	// padding: 26rpx;
	margin: 0;
	// background-color: #F0F0F0;
}

.sunui-uploader-files {
	display: flex;
	flex-wrap: wrap;
	// justify-content: space-around;
}

.sunui-uploader-file:nth-child(4n + 0) {
	//margin-right: 0;
}

.sunui-uploader-inputbox > view {
	text-align: center;
}

.sunui-uploader-file-status:after {
	content: ' ';
	position: absolute;
	top: 0;
	right: 0;
	bottom: 0;
	left: 0;
	background-color: rgba(0, 0, 0, 0.5);
}

.sunui-uploader-hover {
	box-shadow: 0 0 0 #e5e5e5;
	background: #e5e5e5;
}
</style>
