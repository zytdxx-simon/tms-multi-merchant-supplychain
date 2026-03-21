<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <label class="el-form-item-label">序号</label>
        <el-input v-model="query.orderGoodsId" clearable placeholder="序号" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">订单号</label>
        <el-input v-model="query.orderNo" clearable placeholder="订单号" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">门店编号</label>
        <el-input v-model="query.storeInfoCode" clearable placeholder="门店编号" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">理货单编码</label>
        <el-input v-model="query.tallySheetCode" clearable placeholder="理货单编码" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission" />
      <!--表单组件-->
      <el-dialog :close-on-click-modal="false" :before-close="crud.cancelCU" :visible.sync="crud.status.cu > 0" :title="crud.status.title" width="500px">
        <el-form ref="form" :model="form" :rules="rules" size="small" label-width="80px" />
        <div slot="footer" class="dialog-footer">
          <el-button type="text" @click="crud.cancelCU">取消</el-button>
          <el-button :loading="crud.status.cu === 2" type="primary" @click="crud.submitCU">确认</el-button>
        </div>
      </el-dialog>
      <!--表格渲染-->
      <el-table ref="table" v-loading="crud.loading" :data="crud.data" size="small" style="width: 100%;" @selection-change="crud.selectionChangeHandler">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="orderGoodsId" label="序号" />
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column prop="storeInfoCode" label="门店编号" />
        <el-table-column prop="tallySheetCode" label="理货单编码" />
        <el-table-column prop="goodsType" label="商品类型 area区域商品 activity活动商品" />
        <el-table-column prop="goodsInfoCode" label="商品编号" />
        <el-table-column prop="goodsName" label="商品名字" />
        <el-table-column prop="goodsImg" label="商品主图" />
        <el-table-column prop="originalSalePrice" label="商品原始价格，目前针对活动商品" />
        <el-table-column prop="salePrice" label="销售单价" />
        <el-table-column prop="priceUnit" label="单价单位" />
        <el-table-column prop="sellUnit" label="售价单位" />
        <el-table-column prop="forecastWeight" label="预估重量/数量" />
        <el-table-column prop="goodsNum" label="商品数量" />
        <el-table-column prop="forecastTotalAmount" label="预估总金额" />
        <el-table-column prop="forecastDiscountAmount" label="预估优惠总金额" />
        <el-table-column prop="forecastRealPayAmount" label="预估实付总金额" />
        <el-table-column prop="specification" label="商品规格" />
        <el-table-column prop="status" label="1正常 2已退款" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column prop="updateTime" label="更新时间" />
        <el-table-column v-if="checkPer(['admin','orderGoods:edit','orderGoods:del'])" label="操作" width="150px" align="center">
          <template slot-scope="scope">
            <udOperation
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
import crudOrderGoods from '@/api/order/orderGoods'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'

const defaultForm = { orderGoodsId: null, orderNo: null, storeInfoCode: null, tallySheetCode: null, goodsType: null, goodsInfoCode: null, goodsName: null, goodsImg: null, originalSalePrice: null, salePrice: null, priceUnit: null, sellUnit: null, forecastWeight: null, goodsNum: null, forecastTotalAmount: null, forecastDiscountAmount: null, forecastRealPayAmount: null, specification: null, status: null, createTime: null, updateTime: null }
export default {
  name: 'OrderGoods',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  cruds() {
    return CRUD({ title: '订单商品', url: 'api/orderGoods', idField: 'orderGoodsId', sort: 'orderGoodsId,desc', crudMethod: { ...crudOrderGoods }})
  },
  data() {
    return {
      permission: {
        add: ['admin', 'orderGoods:add'],
        edit: ['admin', 'orderGoods:edit'],
        del: ['admin', 'orderGoods:del']
      },
      rules: {
      },
      queryTypeOptions: [
        { key: 'orderGoodsId', display_name: '序号' },
        { key: 'orderNo', display_name: '订单号' },
        { key: 'storeInfoCode', display_name: '门店编号' },
        { key: 'tallySheetCode', display_name: '理货单编码' }
      ]
    }
  },
  methods: {
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      return true
    }
  }
}
</script>

<style scoped>

</style>
