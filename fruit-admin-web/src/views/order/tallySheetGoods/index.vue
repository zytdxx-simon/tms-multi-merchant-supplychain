<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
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
        <el-table-column prop="tallySheetGoodsId" label="序号" />
        <el-table-column prop="tallSheetCode" label="理货单编号" />
        <el-table-column prop="relatedOrderNo" label="json数据" />
        <el-table-column prop="storeInfoCode" label="门店编号" />
        <el-table-column prop="goodsType" label="商品类型 area区域商品 activity活动商品" />
        <el-table-column prop="goodsInfoCode" label="商品编号" />
        <el-table-column prop="goodsName" label="商品名字" />
        <el-table-column prop="goodsImg" label="商品主图" />
        <el-table-column prop="originalSalePrice" label="商品原始价格，目前针对活动商品" />
        <el-table-column prop="salePrice" label="销售单价" />
        <el-table-column prop="priceUnit" label="单价单位" />
        <el-table-column prop="sellUnit" label="售价单位" />
        <el-table-column prop="forecastWeight" label="预估重量/数量" />
        <el-table-column prop="actualWeight" label="实际重量/数量" />
        <el-table-column prop="goodsNum" label="商品数量" />
        <el-table-column prop="forecastTotalAmount" label="预估总金额" />
        <el-table-column prop="forecastDiscountAmount" label="预估优惠总金额" />
        <el-table-column prop="forecastRealPayAmount" label="预估实付总金额" />
        <el-table-column prop="actualDiscountAmount" label="实际优惠总金额" />
        <el-table-column prop="actualRealPayAmount" label="实际实付总金额" />
        <el-table-column prop="actualTotalAmount" label="实际总金额" />
        <el-table-column prop="specification" label="商品规格" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column prop="updateTime" label="更新时间" />
        <el-table-column v-if="checkPer(['admin','tallySheetGoods:edit','tallySheetGoods:del'])" label="操作" width="150px" align="center">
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
import crudTallySheetGoods from '@/api/order/tallySheetGoods'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'

const defaultForm = { tallySheetGoodsId: null, tallSheetCode: null, relatedOrderNo: null, storeInfoCode: null, goodsType: null, goodsInfoCode: null, goodsName: null, goodsImg: null, originalSalePrice: null, salePrice: null, priceUnit: null, sellUnit: null, forecastWeight: null, actualWeight: null, goodsNum: null, forecastTotalAmount: null, forecastDiscountAmount: null, forecastRealPayAmount: null, actualDiscountAmount: null, actualRealPayAmount: null, actualTotalAmount: null, specification: null, createTime: null, updateTime: null }
export default {
  name: 'TallySheetGoods',
  components: { pagination, crudOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  cruds() {
    return CRUD({ title: '理货单商品', url: 'api/tallySheetGoods', idField: 'tallySheetGoodsId', sort: 'tallySheetGoodsId,desc', crudMethod: { ...crudTallySheetGoods }})
  },
  data() {
    return {
      permission: {
        add: ['admin', 'tallySheetGoods:add'],
        edit: ['admin', 'tallySheetGoods:edit'],
        del: ['admin', 'tallySheetGoods:del']
      },
      rules: {
      }}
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
