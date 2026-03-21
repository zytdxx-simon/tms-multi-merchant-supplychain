<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">电子秤编号</div>
            <el-input
              v-model="query.electronicScaleCode"
              clearable
              size="medium"
              placeholder="请输入电子秤编号"
              style="width: 185px;"
              @keyup.enter.native="crud.toQuery"
            />
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">商品名称</div>
            <el-input
              v-model="query.goodsInfoName"
              clearable
              size="medium"
              placeholder="请输入商品名称"
              style="width: 185px;"
              @keyup.enter.native="crud.toQuery"
            />
          </div>
        </div>
        <div style="clear:both;" />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission">
        <template slot="left">
          <el-button
            size="mini"
            type="primary"
            icon="el-icon-plus"
            @click="handleAdd"
          >新增</el-button>
        </template>
      </crudOperation>
      <!--表格渲染-->
      <el-table ref="table" v-loading="crud.loading" :data="crud.data" size="small" style="width: 100%;" @selection-change="crud.selectionChangeHandler">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="electronicScaleCode" label="电子秤编号" />
        <el-table-column prop="goodsInfoName" label="商品名称" />
        <el-table-column prop="goodsInfoPriceUnit" label="商品单价单位" />
        <el-table-column prop="goodsInfoSalePrice" label="商品销售单价(按kg单位计算)" />
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column v-if="checkPer(['admin','electronicScaleTemplate:edit','electronicScaleTemplate:del'])" label="操作" width="150px" align="center">
          <template slot-scope="{row}">
            <el-button type="text" @click="handleEdit(row)">编辑</el-button>
            <el-button type="text" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <!--分页组件-->
      <pagination />
    </div>

    <!-- 新增/编辑表单 -->
    <el-drawer
      :title="drawerTitle"
      :visible.sync="drawerVisible"
    >
      <div class="drawer_box">
        <el-form ref="form" :model="form" label-width="80px" :rules="rules">
          <el-form-item label="编号" prop="electronicScaleCode">
            <el-input v-model="form.electronicScaleCode" placeholder="编号" />
          </el-form-item>
          <el-form-item label="商品名称" prop="goodsInfoName">
            <el-select
              v-model="getGoodsInfoType"
              size="medium"
              placeholder="请选择"
              style="width: 150px"
              @change="changeGoodsInfoType"
            >
              <el-option
                v-for="item in goodsTypeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <el-select
              ref="selectlabel"
              v-model="form.goodsInfoName"
              filterable
              remote
              reserve-keyword
              clearable
              :loading="selectGoodsLoading"
              size="medium"
              placeholder="请输入并选择"
              :remote-method="goodsRemoteMethod"
              @change="getLabel"
            >
              <el-option
                v-for="item in goodsOptions"
                :key="item.goodsInfoCode"
                :label="item.goodsInfoName"
                :value="item.goodsInfoCode"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="单价单位" prop="goodsInfoPriceUnit">
            <el-input v-model="form.goodsInfoPriceUnit" disabled placeholder="单价单位" />
          </el-form-item>
          <el-form-item label="销售单价" prop="goodsInfoSalePrice">
            <el-input v-model="form.goodsInfoSalePrice" disabled placeholder="销售单价" />
          </el-form-item>
        </el-form>
        <div class="oprate_content">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveSubmit">保存</el-button>
        </div>
      </div>

    </el-drawer>
  </div>
</template>

<script>
import crudTallySheet from '@/api/order/tallySheet'
import crudElectronicScaleTemplate from '@/api/electronic/electronicScaleTemplate'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'
import { isEmpty } from '@/utils/index'

const defaultForm = { electronicScaleTemplateId: null, electronicScaleCode: null, goodsInfoId: null, goodsInfoName: null, goodsInfoPriceUnit: null, goodsInfoSalePrice: null, goodsInfoType: null, status: null, isDelete: null, createTime: null, updateTime: null }
export default {
  name: 'ElectronicScaleTemplate',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  cruds() {
    return CRUD({ title: '电子秤', url: 'api/electronicScaleTemplate', idField: 'electronicScaleTemplateId', sort: 'electronicScaleTemplateId,desc', crudMethod: { ...crudElectronicScaleTemplate },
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
      form: {
        goodsInfoPriceUnit: 'kg',
        goodsInfoId: '',
        goodsInfoName: '',
        goodsInfoType: '',
        goodsInfoSalePrice: ''
      },
      drawerTitle: '',
      drawerVisible: false,
      permission: {
        add: ['admin', 'electronicScaleTemplate:add'],
        edit: ['admin', 'electronicScaleTemplate:edit'],
        del: ['admin', 'electronicScaleTemplate:del']
      },
      goodsTypeOptions: [
        { label: '区域商品', value: 'area' },
        { label: '活动商品', value: 'activity' }
      ],
      //  商品选择搜索
      selectGoodsLoading: false,
      goodsOptions: [],
      rules: {
        electronicScaleCode: [
          { required: true, message: '请填写电子秤编号', trigger: 'blur' }
        ],
        goodsInfoName: [
          { required: true, message: '请填写商品名称', trigger: 'blur' }
        ],
        goodsInfoPriceUnit: [
          { required: true, message: '请填写单价单位', trigger: 'blur' }
        ],
        goodsInfoSalePrice: [
          { required: true, message: '请填写销售单价', trigger: 'blur' }
        ]
      },
      queryTypeOptions: [
        { key: 'electronicScaleCode', display_name: '电子秤编号' },
        { key: 'goodsInfoName', display_name: '商品名称' }
      ]
    }
  },
  computed: {
    // 区域商品or活动商品选择
    getGoodsInfoType: {
      set(val) {
        this.form.goodsInfoType = val
      },
      get() {
        const val = this.form.goodsInfoType
        if (val === 1 || val === 'area') {
          return '区域商品'
        }
        if (val === 2 || val === 'activity') {
          return '活动商品'
        }
      }
    }
  },
  methods: {
    // 获取商品名称
    getLabel(val) {
      if (val) {
        let obj = {}
        obj = this.goodsOptions.find(item => item.goodsInfoCode === val)
        this.form.goodsInfoId = obj.goodsInfoId
        this.form.goodsInfoName = obj.goodsInfoName
        this.form.goodsInfoSalePrice = obj.goodsInfoName.split(' ')[1].split('元')[0] * 2
      }
    },
    // 商品类型改变
    changeGoodsInfoType() {
      this.form.goodsInfoName = null
      this.goodsOptions = []
    },
    //  商品搜索
    async goodsRemoteMethod(query) {
      if (query !== '') {
        this.selectGoodsLoading = true
        const params = {
          keywords: query,
          goodsType: this.form.goodsInfoType
        }
        const listRes = await crudTallySheet.getGoodsSearch(params)
        if (!isEmpty(listRes)) {
          setTimeout(() => {
            this.selectGoodsLoading = false
            this.goodsOptions = listRes
          }, 200)
        } else {
          this.selectGoodsLoading = false
          this.goodsOptions = []
        }
      } else {
        this.selectStaffLoading = false
        this.goodsOptions = []
      }
    },
    // 新增
    handleAdd() {
      this.drawerTitle = '新增电子秤'
      this.drawerVisible = true
    },
    // 编辑
    async handleEdit(row) {
      this.drawerTitle = '编辑电子秤'
      this.drawerVisible = true
      const params = {
        electronicScaleTemplateId: row.electronicScaleTemplateId
      }
      const res = await crudElectronicScaleTemplate.getElectronicScaleTemplateDetail(params)
      this.form = res
    },
    // 删除
    handleDelete(row) {
      const ids = []
      ids.push(row.electronicScaleTemplateId)
      crudElectronicScaleTemplate.del(ids).then(() => {
        this.$message({
          type: 'success',
          message: '删除成功!'
        })
        this.crud.toQuery()
      })
    },
    // 保存表单
    handleSaveSubmit() {
      if (this.form.goodsInfoType === 'area') {
        this.form.goodsInfoType = 1
      }
      if (this.form.goodsInfoType === 'activity') {
        this.form.goodsInfoType = 2
      }
      if (this.drawerTitle === '编辑电子秤') {
        crudElectronicScaleTemplate.edit(this.form).then(res => {
          this.$message({
            type: 'success',
            message: '编辑成功!'
          })
          this.drawerVisible = false
          this.crud.toQuery()
        })
      }
      if (this.drawerTitle === '新增电子秤') {
        crudElectronicScaleTemplate.add(this.form).then(res => {
          this.$message({
            type: 'success',
            message: '新增成功!'
          })
          this.drawerVisible = false
          this.crud.toQuery()
        })
      }
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      return true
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

// 表单样式
.drawer_box {
  position: relative;
  width: 100%;
  height: 100%;
  padding: 0 40px;
  .oprate_content {
    position: absolute;
    bottom: 0;
    right: 0;
    padding: 0 40px;
  }
}

button {
  margin: 0;
}
</style>
