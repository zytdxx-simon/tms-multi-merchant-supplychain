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
            <div class="search-data-item-label">退款时间</div>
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
            <div class="search-data-item-label">售后状态</div>
            <el-select
              v-model="query.status"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in dict.order_after_sale_status"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">售后方式</div>
            <el-select
              v-model="query.type"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in dict.order_after_sale_type"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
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
      <crudOperation :permission="permission" />
      <!--表格渲染-->
      <el-table
        ref="table"
        v-loading="crud.loading"
        :data="crud.data"
        class="main_table"
        size="small"
        style="width: 100%;"
        default-expand-all
        :span-method="arraySpanMethod"
      >
        <!-- 自定义表格 -->
        <el-table-column type="expand">
          <template slot-scope="{row}">
            <div class="self-table" style="display:flex; width: 100%;">
              <div class="self-table-column" style="width: 348px;">{{ row.goodsName }}</div>
              <div class="self-table-column">{{ row.refundNum + row.sellUnit }}</div>
              <div class="self-table-column" style="width: 300px;">¥{{ row.forecastRefundMoney }}</div>
              <div class="self-table-column">{{ row.refundTime }}</div>
              <div class="self-table-column">{{ dict.label.order_after_sale_status[row.status] }}</div>
              <div class="self-table-column" style="flex: 1;">
                <div style="display: flex;width: 100%;justify-content: space-around;">
                  <el-button type="text" @click="detail(row)">详情</el-button>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <!-- 表头渲染 -->
        <el-table-column label="商品名称" align="left" width="300" header-align="left">
          <template slot-scope="{row}">
            售后编号：{{ row.orderAfterSaleCode }}
            | 订单编号：<el-button type="text">{{ row.orderNo }}</el-button>
            <span :style="saleType(row)"> ● </span>
            {{ dict.label.order_after_sale_type[row.type] }}
          </template>
        </el-table-column>
        <el-table-column label="退货数量" width="200" align="center" />
        <el-table-column label="预估退款金额" width="300" align="center" />
        <el-table-column label="退款时间" width="200" align="center" />
        <el-table-column label="售后状态" width="200" align="center" />
        <el-table-column label="操作" min-width="200" align="center" />
      </el-table>
      <!--分页组件-->
      <pagination />
    </div>
  </div>
</template>

<script>
import crudOrderAfterSale from '@/api/order/orderAfterSale'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import pagination from '@crud/Pagination'
import DateRangePicker from '@/components/DateRangePicker'

const defaultForm = { orderAfterSaleId: null, orderAfterSaleCode: null, orderNo: null, forecastRefundMoney: null, forecastRealPayAmount: null, phone: null, type: null, refundNum: null, refundReason: null, refundImgs: null, goodsName: null, goodsImg: null, salePrice: null, priceUnit: null, sellUnit: null, forecastRefundAmount: null, goodsNum: null, specification: null, status: null, refundTime: null, createTime: null, updateTime: null }
export default {
  name: 'OrderAfterSale',
  components: { pagination, crudOperation, rrOperation, DateRangePicker },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['order_after_sale_type', 'order_after_sale_status'],
  cruds() {
    return CRUD({ title: '订单售后', url: 'api/orderAfterSale', idField: 'orderAfterSaleId', sort: 'orderAfterSaleId,desc', crudMethod: { ...crudOrderAfterSale },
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
      searchData: {
        orderType: '1',
        goodsInfoType: '1',
        storeType: '1',
        userInfoType: '1'
      },
      cityOptions: [
        { label: this.GLOBAL.defaultSecondCityName, value: this.GLOBAL.defaultSecondCityCode },
        { label: this.GLOBAL.defaultFirstCityName, value: this.GLOBAL.defaultFirstCityCode },
      ],
      orderTypeOptions: [
        { label: '订单编号', value: '1' },
        { label: '售后编号', value: '2' }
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
        add: ['admin', 'orderAfterSale:add'],
        edit: ['admin', 'orderAfterSale:edit'],
        del: ['admin', 'orderAfterSale:del']
      },
      rules: {
      }
    }
  },
  methods: {
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      return true
    },
    // 售后方式
    saleType(row) {
      switch (row.type) {
        case 1:
          return 'color: #FF7F18;'
        case 2:
          return 'color: #1890FF;'
        case 3:
          return 'color: red;'
        default:
          return 'color: #000000'
      }
    },
    // 售后详情
    detail(row) {
      this.$router.push({
        path: '/order/orderAfterSale/detail',
        query: {
          orderAfterSaleId: row.orderAfterSaleId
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
