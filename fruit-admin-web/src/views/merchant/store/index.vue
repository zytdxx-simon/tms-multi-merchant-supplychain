<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item">
            <el-input
              v-model="query.storeInfo"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.storeInfoType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in storeInfoTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item">
            <el-input
              v-model="query.userInfo"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.userInfoType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in userInfoTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">送货标志包含</div>
            <el-input
              v-model="query.deliverMemo"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            />
          </div>
        </div>
        <div style="clear: both;" />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission" />
      <!--表单组件-->
      <el-drawer
        :close-on-click-modal="false"
        :before-close="crud.cancelCU"
        :visible.sync="crud.status.cu > STATUS.NORMAL"
        :title="crud.status.title"
        size="50%"
      >
        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          size="small"
          label-width="80px"
        >
          <el-form-item
            v-show="false"
            label="商户编号"
          >
            <el-input
              v-model="form.merchantInfoCode"
              disabled
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item
            label="门店名称"
            required
          >
            <el-input
              v-model="form.storeName"
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item
            label="店铺联系手机号"
            required
          >
            <el-input
              v-model="form.contactPhone"
              clearable
              placeholder="店铺联系手机号"
              style="width: 185px;"
              class="filter-item"
              @keyup.enter.native="crud.toQuery"
            />
          </el-form-item>
          <el-form-item
            label="店铺联系人"
            required
          >
            <el-input
              v-model="form.contactName"
              clearable
              placeholder="店铺联系人"
              style="width: 185px;"
              class="filter-item"
              @keyup.enter.native="crud.toQuery"
            />
          </el-form-item>
          <el-form-item
            label="送货标志"
            required
          >
            <el-input
              v-model="form.deliverMemo"
              clearable
              placeholder="例如： 泾阳1号线-1"
              style="width: 185px;"
              class="filter-item"
            />
          </el-form-item>
          <el-form-item label="门店区域">
            <el-cascader
              v-model="initCityCodes"
              :options="openRegions"
              clearable
              @change="cascaderChange"
            />
          </el-form-item>
          <el-form-item
            label="详情地址"
          >
            <el-input
              v-model="form.address"
              style="width: 370px;"
            />
          </el-form-item>

          <el-form-item label="门店定位" prop="address">
            <el-input
              v-model="form.address"
              size="medium"
              placeholder="搜索选择位置"
              style="width: 350px"
              disabled
            />
            <el-button :disabled="!tempPosition.adcode" @click="handleChangePos()">更改地址</el-button>
            <div id="mapWrap" style="width: 100%; height: 420px" tabindex="0">
              <div id="container" class="map" tabindex="0" />
              <div id="panel" class="scrollbar1">
                <div id="searchBar">
                  <input id="searchInput" placeholder="输入关键字搜索地点">
                </div>
                <div id="searchResults" />
              </div>
            </div>
          </el-form-item>

          <el-form-item
            v-show="false"
            label="备注"
          >
            <el-input
              v-model="form.remark"
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item label>
            <el-button
              size="medium"
              type="text"
              @click="crud.cancelCU"
            >取消
            </el-button>
            <span style="width: 140px" />
            <el-button
              size="medium"
              :loading="crud.status.cu === 2"
              type="primary"
              @click="crud.submitCU"
            >确认
            </el-button>
          </el-form-item>
        </el-form>
      </el-drawer>
      <!--表格渲染-->
      <el-table
        ref="table"
        v-loading="crud.loading"
        :data="crud.data"
        size="small"
        style="width: 100%;"
        @selection-change="crud.selectionChangeHandler"
      >
        <el-table-column
          type="selection"
          width="55"
        />
        <el-table-column
          prop="storeInfoCode"
          label="门店编号"
        />
        <el-table-column
          prop="storeName"
          label="门店名称"
        />
        <!--        <el-table-column-->
        <!--          prop="province"-->
        <!--          label="省"-->
        <!--        />-->
        <!--        <el-table-column-->
        <!--          prop="city"-->
        <!--          label="市"-->
        <!--        />-->
        <!--        <el-table-column-->
        <!--          prop="region"-->
        <!--          label="区"-->
        <!--        />-->
        <el-table-column
          prop="deliverMemo"
          label="送货标志"
        />
        <el-table-column
          prop="contactPhone"
          label="店铺联系手机号"
        />
        <el-table-column
          prop="contactName"
          label="店铺联系人"
        />
        <el-table-column label="门店地址">
          <template slot-scope="scope">
            {{ scope.row.province }}{{ scope.row.city }}{{ scope.row.region }}{{ scope.row.address }}
          </template>
        </el-table-column>
        <!--        <el-table-column-->
        <!--          prop="remark"-->
        <!--          label="备注"-->
        <!--        />-->
        <!--        <el-table-column-->
        <!--          prop="applyTime"-->
        <!--          label="提交申请时间"-->
        <!--        />-->
        <el-table-column
          v-if="checkPer(['admin','storeInfo:edit','storeInfo:del'])"
          label="操作"
          width="150px"
          align="center"
        >
          <template slot-scope="scope">
            <udOperation
              @click.native="handleInitMap"
              :data="scope.row"
              :permission="permission"
            />
          </template>
        </el-table-column>
      </el-table>
      <!--分页组件-->
      <pagination />
    </div>
  </div>
</template>

<script>
import crudStoreInfo from '@/api/merchant/storeInfo'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import openRegions from '@/utils/regions'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'
import { deepClone, isEmpty } from '@/utils/index'

const defaultForm = {
  storeInfoId: null,
  storeInfoCode: null,
  applyCode: null,
  storeName: null,
  merchantInfoCode: null,
  province: null,
  provinceCode: null,
  city: null,
  cityCode: null,
  region: null,
  regionCode: null,
  address: null,
  contactPhone: null,
  contactName: null,
  deliverMemo: null,
  logo: null,
  shopImage: null,
  auditStatus: null,
  auditReason: null,
  status: null,
  lon: null,
  lat: null,
  remark: null,
  applyTime: null,
  approvedTime: null,
  createTime: null,
  updateTime: null
}
export default {
  name: 'StoreInfo',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['store_info_audit_status'],
  cruds() {
    return CRUD({
      title: '商户门店',
      url: 'api/storeInfo',
      idField: 'storeInfoId',
      sort: 'storeInfoId,desc',
      query: {
        merchantInfoCode: null
      },
      crudMethod: { ...crudStoreInfo }
    })
  },
  data() {
    return {
      tempPosition: {}, //  临时地址
      searchData: {
        storeInfoType: '1',
        userInfoType: '1'
      },
      storeInfoTypeOptions: [
        { label: '门店名称', value: '1' },
        { label: '门店编号', value: '2' }
      ],
      userInfoTypeOptions: [
        { label: '联系人', value: '1' },
        { label: '联系方式', value: '2' }
      ],
      ...CRUD,
      ...openRegions,
      initCityCodes: [],
      permission: {
        add: ['admin', 'storeInfo:add'],
        edit: ['admin', 'storeInfo:edit'],
        del: ['', '']
      },
      rules: {},
      queryTypeOptions: [
        { key: 'applyCode', display_name: '申请单号' },
        { key: 'storeName', display_name: '门店名称' },
        { key: 'merchantInfoCode', display_name: '商户编号' },
        { key: 'province', display_name: '省' },
        { key: 'city', display_name: '市' },
        { key: 'region', display_name: '区' },
        { key: 'contactPhone', display_name: '店铺联系手机号' },
        { key: 'contactName', display_name: '店铺联系人' },
        { key: 'auditStatus', display_name: '申请状态' }
      ]
    }
  },
  created() {
    console.log(this.$route.params.merchantInfoCode)
    if (this.$route.params.merchantInfoCode) {
      this.query.merchantInfoCode = this.$route.params.merchantInfoCode
      setTimeout(() => {
        this.crud.toQuery()
      }, 300)
    }
  },
  methods: {
    // 初始化地图
    handleInitMap() {
      this.initAddressMap()
    },
    /** 更新定位操作 */
    handleChangePos() {
      const tempPos = deepClone(this.tempPosition)
      if (!isEmpty(tempPos)) {
        this.form.address = tempPos.address
        this.form.region_code = tempPos.adcode
        this.form.lat = tempPos.location.lat
        this.form.lon = tempPos.location.lng
        this.form.address_priority = tempPos.address
        this.tempPosition = {}
      }
    },
    /** 城市搜索相关初始化*/
    initAddressMap() {
      const self = this
      const locationL = [
        self.form.lon || '120.026022',
        self.form.lat || '30.279033'
      ]
      const map = new AMap.Map('container', {
        zoom: 88,
        center: locationL // 中心点坐标
      })
      //  初始化搜索
      AMapUI.loadUI(['misc/PoiPicker'], function(PoiPicker) {
        const poiPicker = new PoiPicker({
          input: 'searchInput',
          placeSearchOptions: {
            map: map,
            pageSize: 10
          },
          searchResultsContainer: 'searchResults'
        })
        poiPicker.on('poiPicked', function(poiResult) {
          poiPicker.hideSearchResults()
          const source = poiResult.source
          const poi = poiResult.item
          if (source !== 'search') {
            self.tempPosition = poi
            poiPicker.searchByKeyword(poi.name)
          } else {
            self.tempPosition = poi
          }
        })
      })
      //  POI关键字检索
      AMapUI.loadUI(['control/BasicControl'], function(BasicControl) {
        // 缩放控件，显示Zoom值
        map.addControl(
          new BasicControl.Zoom({
            position: 'lt',
            showZoomNum: true
          })
        )
        // 图层切换控件
        map.addControl(
          new BasicControl.LayerSwitcher({
            position: 'lb'
          })
        )
      })
      AMapUI.loadUI(['overlay/SimpleMarker'], function(SimpleMarker) {
        new SimpleMarker({
          iconLabel: {
            innerHTML: '',
            style: {
              color: '#fff',
              fontSize: '100%',
              marginTop: '2px'
            }
          },
          iconStyle: 'red',
          map: map,
          position: locationL
        })
        const infoWindow = new AMap.InfoWindow({
          offset: new AMap.Pixel(0, -35)
        })
        const _info = `
            搜索点: ${self.form.storeName}<br />
            详细地址: ${self.form.address}<br />
            经纬度: ${locationL.join(',')}
          `
        infoWindow.setMap(map)
        infoWindow.setPosition(locationL)
        infoWindow.setContent(_info)
      })
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      this.query.storeName = this.searchData.storeInfoType === '1' ? this.query.storeInfo : '' // 门店名称
      this.query.storeInfoCode = this.searchData.storeInfoType === '2' ? this.query.storeInfo : '' // 门店编号
      this.query.contactName = this.searchData.userInfoType === '1' ? this.query.userInfo : '' // 联系人
      this.query.contactPhone = this.searchData.userInfoType === '2' ? this.query.userInfo : '' // 联系方式
      return true
    },
    [CRUD.HOOK.afterRefresh]() {
      return true
    },
    [CRUD.HOOK.beforeToEdit](item) {
      console.log(item.form)
      this.initCityCodes = [
        parseInt(item.form.provinceCode),
        parseInt(item.form.cityCode),
        parseInt(item.form.regionCode)
      ]
      console.log(this.initCityCodes)
      return true
    },
    cascaderChange(val) {
      console.log(val)
      if (val.length === 0) {
        this.query.provinceCode = undefined
        this.query.cityCode = undefined
        this.query.regionCode = undefined
      } else {
        val.forEach((item, index) => {
          console.log(item)
          console.log(index)
          if (index === 0) {
            this.form.provinceCode = item
          } else if (index === 1) {
            this.form.cityCode = item
          } else if (index === 2) {
            this.form.regionCode = item
          }
        })
        console.log(this.form.provinceCode)
        console.log(this.form.cityCode)
        console.log(this.form.regionCode)
      }
    }
  }
}
</script>

<style scoped lang="scss">
/* 搜索部分样式 */
.search-data {
  .search-data-item {
      margin-right: 20px;
      float: left;
      margin-bottom: 20px;
      &.cp-item {
          display: flex;
          align-items: center;
          & > div:nth-of-type(1) ::v-deep input {
              border-top-right-radius: 0;
              border-bottom-right-radius: 0;
          }
          & > div:nth-of-type(2) ::v-deep input {
              // border-left: none;
              border-top-left-radius: 0;
              border-bottom-left-radius: 0;
          }
          .search-data-item-label {
              flex: 0 0 100px;
              width: 100px;
              height: 36px;
              line-height: 36px;
              text-align: center;
              font-size: 14px;
              color: #888;
              border: 1px solid #dcdfe6;
              border-right: none;
              border-top-left-radius: 4px;
              border-bottom-left-radius: 4px;
              box-sizing: border-box;
              cursor: default;
          }
      }
      .date-picker {
         border-top-left-radius: 0;
         border-bottom-left-radius: 0;
      }
      .select>>>.el-input__inner{
        border-top-right-radius: 0 ;
        border-bottom-right-radius: 0 ;
        border-right: 0;
      }
      .autoinput>>>.el-input__inner {
         border-top-left-radius: 0;
         border-bottom-left-radius: 0;
      }
  }
  & ::v-deep .el-input-group__append,
  & ::v-deep .el-input-group__prepend {
      background: transparent !important;
  }
}

/* 位置 */
#mapWrap {
  position: relative;
  margin-top: 20px;
}
#outer-box {
  height: 100%;
  padding-right: 300px;
}
#container {
  height: 100%;
  width: 100%;
}
#panel {
  position: absolute;
  top: 0;
  bottom: 0;
  right: 0;
  height: 100%;
  overflow: auto;
  width: 300px;
  z-index: 999;
  border-left: 1px solid #eaeaea;
  background: #fff;
}
#searchBar {
  height: 30px;
  background: #ccc;
}
#searchInput {
  width: 100%;
  height: 30px;
  line-height: 30%;
  -webkit-box-sizing: border-box;
  box-sizing: border-box;
  border: none;
  border-bottom: 1px solid #ccc;
  padding: 0 5px;
}
#searchResults {
  overflow: auto;
  height: calc(100% - 30px);
}
.amap_lib_placeSearch,
.amap-ui-poi-picker-sugg-container {
  border: none !important;
}
.amap_lib_placeSearch .poibox.highlight {
  background-color: #cae1ff;
}
.poi-more {
  display: none !important;
}
</style>
