<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <label class="el-form-item-label">理货单编号</label>
        <el-input v-model="query.tallySheetCode" clearable placeholder="理货单编号" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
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
        <el-table-column prop="operationPersonName" label="操作人名字" />
        <el-table-column prop="operationPersonPhone" label="操作人联系号码" />
        <el-table-column prop="action" label="动作" />
        <el-table-column prop="operationContent" label="操作内容" />
        <el-table-column prop="createTime" label="操作时间" />
        <el-table-column prop="tallySheetCode" label="理货单编号" />
        <el-table-column v-if="checkPer(['admin','tallySheetOperationLog:edit','tallySheetOperationLog:del'])" label="操作" width="150px" align="center">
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
import crudTallySheetOperationLog from '@/api/order/tallySheetOperationLog'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'

const defaultForm = { tallySheetOperationLogId: null, goodsInfoType: null, goodsInfoCode: null, operationPersonName: null, operationPersonPhone: null, action: null, operationContent: null, createTime: null, updateTime: null, tallySheetCode: null }
export default {
  name: 'TallySheetOperationLog',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  cruds() {
    return CRUD({ title: '理货单操作日志', url: 'api/tallySheetOperationLog', idField: 'tallySheetOperationLogId', sort: 'tallySheetOperationLogId,desc', crudMethod: { ...crudTallySheetOperationLog }})
  },
  data() {
    return {
      permission: {
        add: ['admin', 'tallySheetOperationLog:add'],
        edit: ['admin', 'tallySheetOperationLog:edit'],
        del: ['admin', 'tallySheetOperationLog:del']
      },
      rules: {
      },
      queryTypeOptions: [
        { key: 'tallySheetCode', display_name: '理货单编号' }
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
