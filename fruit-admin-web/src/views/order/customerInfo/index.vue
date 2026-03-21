<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div >
        <el-row :gutter="20">
          <el-col :span="6">
         <div class="search-data-item cp-item">
            <div class="search-data-item-label">近几天没下单</div>
            <el-select
              v-model="query.days"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in noOrderDays"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
          </el-col>
          <el-col :span="6">
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">(或按照)未下单时间</div>
            <date-range-picker
              v-model="query.createTime"
              size="medium"
              class="date-picker"
              type="datetimerange"
              value-format="yyyy-MM-dd HH:mm:ss"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
            />
          </div>
          </el-col>
          <el-col :span="6">
            <div class="search-data-item " style="margin-top:20px">
              <!--<crudOperation :permission="permission">
              <template slot="right">
                <el-button
                  size="mini"
                  type="primary"
                  class="filter-item"
                  @click="dialogDatePickerVisible = true"
                >查询客户
                </el-button>
              </template>
              </crudOperation>-->
              <rrOperation :crud="crud" />
            </div>
          </el-col>
        </el-row>
        </div>

      </div>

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
</template>

<script>
import { downloadFile } from '@/utils/index'
import crudOrderInfo from '@/api/order/orderInfo'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import pagination from '@crud/Pagination'
import DateRangePicker from '@/components/DateRangePicker'
import BigNumber from 'bignumber.js'

const defaultForm = { storeInfoId: null,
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
  updateTime: null }
export default {
  name: 'StoreInfo',
  components: { pagination, crudOperation, rrOperation, DateRangePicker },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['order_info_status'],
  cruds() {
    return CRUD({ title: '搜索客户', url: 'api/queryCustomer', idField: 'storeInfoId', sort: 'storeInfoId,desc', crudMethod: { ...crudOrderInfo },
      optShow: {
        add: false,
        edit: false,
        del: false,
        download: true,
        reset: true
      }
    })
  },
  data() {
    return {
      exportTime: '',
      dialogDatePickerVisible: false, // 日期选择
      dialogFormVisible: false, // 订单备注弹框
      searchData: {
        orderType: '1',
        goodsInfoType: '1',
        storeType: '1',
        userInfoType: '1'
      },
      formData: {
        backgroundRemark: ''
      },
      cityOptions: [
        { label: this.GLOBAL.defaultSecondCityName, value: this.GLOBAL.defaultSecondCityCode },
        { label: this.GLOBAL.defaultFirstCityName, value: this.GLOBAL.defaultFirstCityCode }
      ],
      noOrderDays: [
        { label: '近三天', value: '3' },
        { label: '近五天', value: '5' },
        { label: '近七天', value: '7' }
      ],

      permission: {
        add: ['admin', 'orderInfo:add'],
        edit: ['admin', 'orderInfo:edit'],
        del: ['admin', 'orderInfo:del']
      },
      rules: {
        backgroundRemark: [
          { required: true, message: '请填写备注内容', trigger: 'blur' }
        ]
      },

    }
  },
  computed: {

  },
  methods: {
    // 预估售价
    getforecastSalePrice(forecastWeight, salePrice) {
      return new BigNumber(forecastWeight).times(salePrice).toString();
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      this.query.orderNo = this.searchData.orderType === '1' ? this.query.orderNumber : '' // 订单单号
      this.query.outTradeNo = this.searchData.orderType === '2' ? this.query.orderNumber : '' // 交易单号
      this.query.merchantInfoCode = this.searchData.orderType === '3' ? this.query.orderNumber : '' // 商户单号
      this.query.goodsInfoName = this.searchData.goodsInfoType === '1' ? this.query.goodsInfo : '' // 商品名称
      this.query.goodsInfoCode = this.searchData.goodsInfoType === '2' ? this.query.goodsInfo : '' // 商品编号
      this.query.storeInfoName = this.searchData.storeType === '1' ? this.query.storeInfo : '' // 门店名称
      this.query.storeInfoCode = this.searchData.storeType === '2' ? this.query.storeInfo : '' // 门店编号
      this.query.loginAccount = this.searchData.userInfoType === '1' ? this.query.userInfo : '' // 登录账号
      this.query.merchantInfoCode = this.searchData.userInfoType === '2' ? this.query.userInfo : '' // 商户编号
      this.query.merchantInfoCode = this.searchData.userInfoType === '3' ? this.query.userInfo : '' // 用户编号
      this.query.contactName = this.searchData.userInfoType === '4' ? this.query.userInfo : '' // 收货人姓名
      this.query.contactPhone = this.searchData.userInfoType === '5' ? this.query.userInfo : '' // 收货人联系方式
      return true
    },
    // 采购单导出
    exportPurchaseOrder() {
      const params = {
        exportTime: this.exportTime
      }
      crudOrderInfo.exportPurchaseOrder(params).then((res) => {
        downloadFile(res, '采购单', 'xlsx')
      })
    },

  }
}
</script>

<style scoped lang="scss">
// 自定义表格样式
.self-table:last-child {
  border-right: 1px solid #EBEEF5;
}
.self-table-column {
  display: flex;
  flex-direction:column;
  justify-content: center;
  // align-items: center;
  width: 200px;
  min-height: 60px;
  text-align: center;
  border: 1px solid #EBEEF5;
  border-right: 0;
  border-bottom: 0;
  border-top: 0;
  .goods_info {
    display: flex;
    .goods_des {
      display: flex;
      width: 348px;
      padding: 5px;
      border-right: 1px solid #EBEEF5;
      border-bottom: 1px solid #EBEEF5;
      text-align: left;
      word-wrap: break-word;
      .goods_image {
        width: 80px;
        height: 80px;
        margin-right: 5px;
      }
    }
    .goods_amount {
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      width: 200px;
      border-bottom: 1px solid #EBEEF5;
    }
  }
}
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
</style>
<style lang="scss">
/* 表格样式调整 */
// 去除原生样式
.main_table tbody tr:hover>td {
  background-color:transparent !important
}
// 去除内边距
.main_table tbody tr td {
  padding: 0 !important;
}
// 表格颜色调整
.expanded {
  background-color:#e2e2e2 !important
}
// 第一列隐藏
.el-table__expand-column {
  .cell {
    display: none;
  }
}
</style>

