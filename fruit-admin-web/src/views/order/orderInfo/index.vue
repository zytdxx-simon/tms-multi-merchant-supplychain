<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item">
            <el-input
              v-model="query.orderNumber"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.orderType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in orderTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item">
            <el-input
              v-model="query.goodsInfo"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.goodsInfoType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in goodsInfoTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">订单状态</div>
            <el-select
              v-model="query.status"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in dict.order_info_status"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">下单时间</div>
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
                v-model="searchData.storeType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in storeTypeOptions"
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
            <div class="search-data-item-label">销售站点</div>
            <el-select
              v-model="query.cityCode"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in cityOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
        </div>
        <div style="clear:both;" />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission">
       <!-- <template slot="right">
          <el-button
            size="mini"
            type="primary"
            class="filter-item"
            @click="dialogDatePickerVisible = true"
          >采购单导出
          </el-button>
        </template>-->
      </crudOperation>
      <!--表格渲染-->
      <el-table
        ref="table"
        v-loading="crud.loading"
        class="main_table"
        :data="crud.data"
        size="small"
        style="width: 100%;"
        default-expand-all
        :span-method="arraySpanMethod"
      >
        <!-- 自定义表格 -->
        <el-table-column type="expand">
          <template slot-scope="{row, $index}">
            <div class="self-table" style="display:flex; width: 100%;">

              <div class="self-table-column" style="width: 548px;">
                <div v-for="(item, index) in row.goodsInfoList" :key="index" class="goods_info">
                  <div class="goods_des">
                    <img :src="item.goodsImg" class="goods_image">
                    <div>
                      <div class="goods_name">{{ item.goodsName }}</div>
                      <div class="goods_weight">{{ item.specification }}</div>
                    </div>
                  </div>
                  <div class="goods_amount">
                    <div>¥{{ getforecastSalePrice(item.forecastWeight, item.salePrice)}}</div>
                    <div>{{ item.goodsNum }}件</div>
                  </div>
                </div>
              </div>
              <div class="self-table-column" style="width: 300px;">
                <div>{{ row.storeInfoName }}</div>
                <div>{{ row.contactName }}</div>
                <div>{{ row.contactPhone }}</div>
              </div>
              <div class="self-table-column">¥{{ row.realPayAmount }}</div>
              <div class="self-table-column">{{ dict.label.order_info_status[row.status] }}</div>
              <div class="self-table-column" style="flex: 1;">
                <div style="display: flex;width: 100%;justify-content: space-around;">
                  <el-button type="text" @click="detail(row)">详情</el-button>
                  <el-button type="text" @click="handleOrderRemark(row, $index)">备注</el-button>
                  <el-button v-if="row.tallySheetCode !== ''" type="text" @click="goTallySheetDetail(row)">理货单</el-button>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <!-- 表头渲染 -->
        <el-table-column label="商品名称" align="left" width="300" header-align="left">
          <template slot-scope="{row}">
            订单编号：{{ row.orderNo }}
            <el-tooltip class="item" effect="dark" placement="top">
              <el-button type="text">更多</el-button>
              <div slot="content">交易单号：{{ row.outTradeNo }}<br>门店编号：{{ row.storeInfoCode }}</div>
            </el-tooltip>
            | 下单时间：{{ row.createTime }}
          </template>
        </el-table-column>
        <el-table-column label="售价/数量" width="200" align="center" />
        <el-table-column label="门店/联系人" width="300" align="center" />
        <el-table-column label="商品应付" width="200" align="center" />
        <el-table-column label="订单状态" width="200" align="center" />
        <el-table-column label="操作" min-width="200" align="center" />
      </el-table>
      <!--分页组件-->
      <pagination />
      <!-- 订单备注 -->
      <el-dialog title="订单备注" :visible.sync="dialogFormVisible">
        <el-form ref="form" :model="formData" label-width="120px" :rules="rules">
          <el-form-item label="备注内容:" prop="backgroundRemark">
            <el-input v-model="formData.backgroundRemark" placeholder="填写顾客线下提出的要求/备注" />
          </el-form-item>
        </el-form>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogFormVisible = false">取 消</el-button>
          <el-button type="primary" @click="submitOrderRemark">确 定</el-button>
        </div>
      </el-dialog>
      <!-- 采购单导出日期选择 -->
      <el-dialog title="选择日期" :visible.sync="dialogDatePickerVisible" width="20%">
        <el-date-picker
          v-model="exportTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择日期"
        />
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogDatePickerVisible = false">取 消</el-button>
          <el-button type="primary" :disabled="exportTime === ''" @click="exportPurchaseOrder">确 定</el-button>
        </div>
      </el-dialog>
    </div>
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

const defaultForm = { orderInfoId: null, orderNo: null, outTradeNo: null, merchantInfoCode: null, storeInfoCode: null, tallySheetCode: null, orderAmount: null, discountAmount: null, realPayAmount: null, needFreightAmount: null, freightAmount: null, refundFreightAmount: null, payType: null, ext: null, remark: null, status: null, payTime: null, cutOffTime: null, deliveryTime: null, completeTime: null, createTime: null, updateTime: null }
export default {
  name: 'OrderInfo',
  components: { pagination, crudOperation, rrOperation, DateRangePicker },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['order_info_status'],
  cruds() {
    return CRUD({ title: '订单', url: 'api/orderInfo', idField: 'orderInfoId', sort: 'orderInfoId,desc', crudMethod: { ...crudOrderInfo },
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
      orderTypeOptions: [
        { label: '订单编号', value: '1' },
        { label: '交易单号', value: '2' },
        { label: '商户单号', value: '3' }
      ],
      goodsInfoTypeOptions: [
        { label: '商品名称', value: '1' },
        { label: '商品编号', value: '2' }
      ],
      storeTypeOptions: [
        { label: '门店名称', value: '1' },
        { label: '门店编号', value: '2' }
      ],
      userInfoTypeOptions: [
        { label: '登录账号', value: '1' },
        { label: '商户编号', value: '2' },
        { label: '用户编号', value: '3' },
        { label: '收货人姓名', value: '4' },
        { label: '收货人联系方式', value: '5' }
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
      queryTypeOptions: [
        { key: 'orderNo', display_name: '订单号' },
        { key: 'status', display_name: '订单状态' }
      ]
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
    // 订单备注
    handleOrderRemark(row, $index) {
      this.dialogFormVisible = true
      this.formData = row
    },
    // 提交订单备注
    submitOrderRemark() {
      this.$refs['form'].validate((valid) => {
        if (valid) {
          const data = this.formData
          crudOrderInfo.putOrderRemark(data).then((res) => {
            this.$message({
              message: '备注成功',
              type: 'success'
            })
            this.dialogFormVisible = false
            this.$router.go(0)
          })
        } else {
          this.$message({
            message: '请填写备注内容',
            type: 'warning'
          })
          return false
        }
      })
    },
    // 订单详情
    detail(row) {
      this.$router.push({
        path: '/order/orderInfo/detail',
        query: {
          orderInfoId: row.orderInfoId
        }
      })
    },
    // 理货单详情跳转
    goTallySheetDetail(row) {
      this.$router.push({
        path: '/order/tallySheet/detail',
        query: {
          tallySheetCode: row.tallySheetCode
        }
      })
    },
    // 合并行
    arraySpanMethod({ row, column, rowIndex, columnIndex }) {
      const columnArray = [1]
      if (columnArray.includes(columnIndex)) {
        return [1, 10]
      }
    }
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

