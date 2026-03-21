<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div
        v-if="crud.props.searchToggle"
      >
        <!-- 搜索 -->
        <label class="el-form-item-label">区域商品序号</label>
        <el-input
          v-model="query.areaGoodsInfoId"
          clearable
          placeholder="区域商品序号"
          style="width: 185px;"
          class="filter-item"
          @keyup.enter.native="crud.toQuery"
        />
        <label class="el-form-item-label">区域商品编码</label>
        <el-input
          v-model="query.areaGoodsInfoCode"
          clearable
          placeholder="区域商品编码"
          style="width: 185px;"
          class="filter-item"
          @keyup.enter.native="crud.toQuery"
        />
        <label class="el-form-item-label">商品编码</label>
        <el-input
          v-model="query.goodsInfoCode"
          clearable
          placeholder="商品编码"
          style="width: 185px;"
          class="filter-item"
          @keyup.enter.native="crud.toQuery"
        />
        <label class="el-form-item-label">城市编码</label>
        <el-input
          v-model="query.cityCode"
          clearable
          placeholder="城市编码"
          style="width: 185px;"
          class="filter-item"
          @keyup.enter.native="crud.toQuery"
        />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission" />
      <!--表单组件-->
      <el-dialog
        :close-on-click-modal="false"
        :before-close="crud.cancelCU"
        :visible.sync="crud.status.cu > 0"
        :title="crud.status.title"
        width="500px"
      >
        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          size="small"
          label-width="80px"
        />
        <div
          slot="footer"
          class="dialog-footer"
        >
          <el-button
            type="text"
            @click="crud.cancelCU"
          >取消
          </el-button>
          <el-button
            :loading="crud.status.cu === 2"
            type="primary"
            @click="crud.submitCU"
          >确认
          </el-button>
        </div>
      </el-dialog>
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
          prop="areaGoodsInfoId"
          label="区域商品序号"
        />
        <el-table-column
          prop="areaGoodsInfoCode"
          label="区域商品编码"
        />
        <el-table-column
          prop="goodsInfoCode"
          label="商品编码"
        />
        <el-table-column
          prop="cityCode"
          label="城市编码"
        />
        <el-table-column
          prop="costPrice"
          label="成本单价"
        />
        <el-table-column
          prop="salePrice"
          label="销售单价"
        />
        <el-table-column
          prop="priceLabel"
          label="售价标签"
        />
        <el-table-column
          prop="status"
          label="商品状态"
        >
          <template slot-scope="scope">
            {{ dict.label.goods_info_status[scope.row.status] }}
          </template>
        </el-table-column>
        <el-table-column
          prop="stock"
          label="商品库存"
        />
        <el-table-column
          prop="actualSales"
          label="实际销量"
        />
        <el-table-column
          prop="createTime"
          label="创建时间"
        />
        <el-table-column
          v-if="checkPer(['admin','areaGoodsInfo:edit','areaGoodsInfo:del'])"
          label="操作"
          width="150px"
          align="center"
        >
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
import crudAreaGoodsInfo from '@/api/goods/areaGoodsInfo'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'

const defaultForm = {
  areaGoodsInfoId: null,
  areaGoodsInfoCode: null,
  goodsInfoCode: null,
  cityCode: null,
  costPrice: null,
  salePrice: null,
  priceLabel: null,
  status: null,
  stock: null,
  sales: null,
  actualSales: null,
  isDelete: null,
  createTime: null,
  updateTime: null
}
export default {
  name: 'AreaGoodsInfo',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['goods_info_status'],
  cruds() {
    return CRUD({
      title: '区域商品',
      url: 'api/areaGoodsInfo',
      idField: 'areaGoodsInfoId',
      sort: 'areaGoodsInfoId,desc',
      crudMethod: { ...crudAreaGoodsInfo }
    })
  },
  data() {
    return {
      permission: {
        add: ['admin', 'areaGoodsInfo:add'],
        edit: ['admin', 'areaGoodsInfo:edit'],
        del: ['admin', 'areaGoodsInfo:del']
      },
      rules: {},
      queryTypeOptions: [
        { key: 'areaGoodsInfoId', display_name: '区域商品序号' },
        { key: 'areaGoodsInfoCode', display_name: '区域商品编码' },
        { key: 'goodsInfoCode', display_name: '商品编码' },
        { key: 'cityCode', display_name: '城市编码' }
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
.el-form-item-label {
  vertical-align: top;
}

.el-select--small {
  vertical-align: top;
}

.el-cascader--small {
  vertical-align: top;
}

>>> .el-date-small {
  height: 32px;
  vertical-align: top !important;
}
</style>
