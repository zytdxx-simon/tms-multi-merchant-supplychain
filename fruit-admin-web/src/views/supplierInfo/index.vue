<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <label class="el-form-item-label">供应商编码</label>
        <el-input v-model="query.supplierCode" clearable placeholder="供应商编码" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">供应商名称</label>
        <el-input v-model="query.supplierName" clearable placeholder="供应商名称" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">地址</label>
        <el-input v-model="query.supplierAddress" clearable placeholder="地址" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">联系人</label>
        <el-input v-model="query.supplierLinkman" clearable placeholder="联系人" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">联系电话</label>
        <el-input v-model="query.supplierLinkmobile" clearable placeholder="联系电话" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">供应商类型</label>
        <el-input v-model="query.supplierType" clearable placeholder="供应商类型" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <label class="el-form-item-label">供应商全名</label>
        <el-input v-model="query.supplierFullname" clearable placeholder="供应商全名" style="width: 185px;" class="filter-item" @keyup.enter.native="crud.toQuery" />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission" />
      <!--表单组件-->
      <el-dialog :close-on-click-modal="false" :before-close="crud.cancelCU" :visible.sync="crud.status.cu > 0" :title="crud.status.title" width="800px">
        <el-form ref="form" :model="form" :rules="rules" size="small" label-width="100px">
          <el-form-item label="供应商编码" prop="supplierCode">
            <el-input v-model="form.supplierCode" style="width: 370px;" aria-placeholder="自动生成无需填写" readonly  />
          </el-form-item>
          <el-form-item label="供应商名称" prop="supplierName">
            <el-input v-model="form.supplierName" style="width: 370px;" />
          </el-form-item>
          <el-form-item label="地址">
            <el-input v-model="form.supplierAddress" :rows="3" type="textarea" style="width: 370px;" />
          </el-form-item>
          <el-form-item label="联系人">
            <el-input v-model="form.supplierLinkman" style="width: 370px;" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.supplierLinkmobile" style="width: 370px;" />
          </el-form-item>
          <el-form-item label="供应商类型">
            <el-input v-model="form.supplierType" style="width: 370px;" />
          </el-form-item>
          <el-form-item label="供应商全名">
            <el-input v-model="form.supplierFullname" style="width: 370px;" />
          </el-form-item>
        </el-form>
        <div slot="footer" class="dialog-footer">
          <el-button type="text" @click="crud.cancelCU">取消</el-button>
          <el-button :loading="crud.status.cu === 2" type="primary" @click="crud.submitCU">确认</el-button>
        </div>
      </el-dialog>
      <!--表格渲染-->
      <el-table ref="table" v-loading="crud.loading" :data="crud.data" size="small" style="width: 100%;" @selection-change="crud.selectionChangeHandler">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="supplierId" label="供应商id" />
        <el-table-column prop="supplierCode" label="供应商编码" />
        <el-table-column prop="supplierName" label="供应商名称" />
        <el-table-column prop="supplierAddress" label="地址" />
        <el-table-column prop="supplierLinkman" label="联系人" />
        <el-table-column prop="supplierLinkmobile" label="联系电话" />
        <el-table-column prop="supplierType" label="供应商类型" />
        <el-table-column prop="supplierFullname" label="供应商全名" />
        <el-table-column v-if="checkPer(['admin','supplierInfo:edit','supplierInfo:del'])" label="操作" width="150px" align="center">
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
import crudSupplierInfo from '@/api/supplierInfo'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'

const defaultForm = { supplierId: null, supplierCode: null, supplierName: null, supplierAddress: null, supplierLinkman: null, supplierLinkmobile: null, supplierType: null, supplierFullname: null }
export default {
  name: 'SupplierInfo',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  cruds() {
    return CRUD({ title: '供应商', url: 'api/supplierInfo', idField: 'supplierId', sort: 'supplierId,desc', crudMethod: { ...crudSupplierInfo }})
  },
  data() {
    return {
      permission: {
        add: ['admin', 'supplierInfo:add'],
        edit: ['admin', 'supplierInfo:edit'],
        del: ['admin', 'supplierInfo:del']
      },
      rules: {
        /*supplierCode: [
          { required: true, message: '供应商编码不能为空', trigger: 'blur' }
        ],*/
        supplierName: [
          { required: true, message: '供应商名称不能为空', trigger: 'blur' }
        ]
      },
      queryTypeOptions: [
        { key: 'supplierCode', display_name: '供应商编码' },
        { key: 'supplierName', display_name: '供应商名称' },
        { key: 'supplierAddress', display_name: '地址' },
        { key: 'supplierLinkman', display_name: '联系人' },
        { key: 'supplierLinkmobile', display_name: '联系电话' },
        { key: 'supplierType', display_name: '供应商类型' },
        { key: 'supplierFullname', display_name: '供应商全名' }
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
