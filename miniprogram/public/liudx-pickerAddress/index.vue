<template>
	<uuPopup
		:maskCloseAble="maskCloseAble"
		mode="bottom"
		:popup="false"
		v-model="value"
		length="auto"
		:safeAreaInsetBottom="safeAreaInsetBottom"
		@close="close"
		z-index="999"
	>
		<view class="u-picker-header" @touchmove.stop.prevent="stop" catchtouchmove="stop">
			<view
				class="u-btn-picker u-btn-picker--tips"
				hover-class="u-opacity"
				:hover-stay-time="150"
				@tap="getResult('cancel')"
			>
				取消
			</view>
			<view
				class="u-btn-picker u-btn-picker--primary"
				hover-class="u-opacity"
				:hover-stay-time="150"
				@touchmove.stop=""
				@tap.stop="getResult('confirm')"
			>
				确定
			</view>
		</view>
		<view class="u-picker-body">
			<picker-view :value="pickVal" @change="bindChange" class="u-picker-view">
				<picker-view-column>
					<view
						class="u-column-item"
						v-for="(item, index) in districtsObj.provinces"
						:key="index"
					>
						<view class="u-line-1">{{ item.AreaName }}</view>
					</view>
				</picker-view-column>
				<picker-view-column>
					<view
						class="u-column-item"
						v-for="(item, index) in districtsObj.cities"
						:key="index"
					>
						<view class="u-line-1">{{ item.AreaName }}</view>
					</view>
				</picker-view-column>
				<picker-view-column>
					<view
						class="u-column-item"
						v-for="(item, index) in districtsObj.areas"
						:key="index"
					>
						<view class="u-line-1">{{ item.AreaName }}</view>
					</view>
				</picker-view-column>
			</picker-view>
		</view>
	</uuPopup>
</template>

<script>
import uuPopup from './u-popup';
export default {
	props: {
		safeAreaInsetBottom: {
			type: Boolean,
			default: false
		},
		// 是否允许通过点击遮罩关闭Picker
		maskCloseAble: {
			type: Boolean,
			default: true
		},
		// 通过双向绑定控制组件的弹出与收起
		value: {
			type: Boolean,
			default: false
		}
	},
	data() {
		return {
			pickVal: [0, 0, 0],
			districtsObj: {
				provinces: [],
				cities: [],
				areas: []
			},
			province: 0,
			city: 0,
			area: 0,
			citiesList: [],
			areasList: []
		};
	},
	watch: {
		// 如果地区发生变化，为了让picker联动起来，必须重置this.citys和this.areas
		province(val) {
			this.districtsObj.cities = []
			this.matchingRegion(val, 'city');
			// this.loadCities(this.districtsObj.provinces[this.province].AreaId);
		},
		city(val) {
			this.districtsObj.areas = [];
			this.matchingRegion(val, 'area');
		}
	},
	mounted() {
		// this.loadDistrict();
		this.openCity();
	},
	methods: {
		// 匹配市区
		matchingRegion(id, type) {
			if (type == 'city') {
				const p_obj = this.districtsObj.provinces[this.province];
				this.citiesList.forEach(e => {
					if (p_obj.AreaId == e.ParentCode) {
						this.districtsObj.cities.push(e);
					}
				});
			} else {
				const c_obj = this.districtsObj.cities[this.city];
				this.areasList.forEach(e => {
					if (e.ParentCode == c_obj.AreaId) {
						this.districtsObj.areas.push(e);
					}
				});
			}
		},
		openCity() {
			this.$apis.openCity().then(res => {
				if (res) {
					const data = res;
					console.log('res', data);
					data.forEach(e => {
						const _pObj = {
							AreaId: e.code,
							AreaName: e.name
						};
						this.districtsObj.provinces.push(_pObj);
						if (e.children) {
							e.children.forEach(el => {
								const _cObj = {
									AreaId: el.code,
									AreaName: el.name,
									ParentCode: el.parent_code
								};
								this.citiesList.push(_cObj);

								if (el.children) {
									el.children.forEach(ele => {
										const _aObj = {
											AreaId: ele.code,
											AreaName: ele.name,
											ParentCode: ele.parent_code
										};
										this.areasList.push(_aObj);
									});
								}
							});
						}
					});
				}
				this.matchingRegion('', 'city');
				this.matchingRegion('', 'area');
				console.log('districtsObj', this.districtsObj);
			});
		},
		close() {
			this.$emit('input', false);
		},
		async loadDistrict() {
			this.loadProvinces();
		},
		loadProvinces() {
			// 加载省份
			uni.request({
				url: 'http://test-api.tiananhub.com/api/province/GetListProvince',
				method: 'get',
				success: async res => {
					let { data } = res.data;
					this.districtsObj.provinces = data;
					this.loadCities(data[0].AreaId);
				},
				fail: async res => {}
			});
		},
		loadCities(AreaId) {
			uni.request({
				url: 'http://test-api.tiananhub.com/api/province/GetListCity',
				data: {
					AreaId
				},
				method: 'get',
				success: async res => {
					let { data } = res.data;
					this.districtsObj.cities = data;
					this.loadAreas(data[0].AreaId);
				},
				fail: async res => {}
			});
		},
		loadAreas(AreaId) {
			uni.request({
				url: 'http://test-api.tiananhub.com/api/province/GetListCity',
				data: {
					AreaId
				},
				method: 'get',
				success: async res => {
					let { data } = res.data;
					this.districtsObj.areas = data;
				},
				fail: async res => {}
			});
		},
		bindChange(event) {
			this.pickVal = event.detail.value;
			console.log('bindChange', event.detail.value,this.pickVal);
			let i = 0;
			this.province = this.pickVal[i++];
			this.city = this.pickVal[i++];
			this.area = this.pickVal[i++];
		},
		getResult(event = null) {
			let result = {
				province: this.districtsObj.provinces[this.province],
				city: this.districtsObj.cities[this.city],
				area: this.districtsObj.areas[this.area]
			};
			if (event) this.$emit(event, result);
			this.close();
		}
	},
	components: {
		uuPopup
	}
};
</script>
<style lang="scss" scoped>
.u-datetime-picker {
	position: relative;
	z-index: 999;
}

.u-picker-view {
	height: 100%;
	box-sizing: border-box;
}

.u-picker-header {
	width: 100%;
	height: 90rpx;
	padding: 0 40rpx;
	display: flex;
	justify-content: space-between;
	align-items: center;
	box-sizing: border-box;
	font-size: 32rpx;
	background: #ddd;
	position: relative;
}

.u-picker-header::after {
	content: '';
	position: absolute;
	border-bottom: 1rpx solid #eaeef1;
	-webkit-transform: scaleY(0.5);
	transform: scaleY(0.5);
	bottom: 0;
	right: 0;
	left: 0;
}

.u-picker-body {
	width: 100%;
	height: 500rpx;
	overflow: hidden;
	background-color: #fff;
}

.u-column-item {
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 32rpx;
	padding: 0 8rpx;
}

.u-text {
	font-size: 24rpx;
	padding-left: 8rpx;
}

.u-btn-picker {
	padding: 16rpx;
	box-sizing: border-box;
	text-align: center;
	text-decoration: none;
}

.u-opacity {
	opacity: 0.5;
}

.u-btn-picker--primary {
}

.u-btn-picker--tips {
}
</style>
