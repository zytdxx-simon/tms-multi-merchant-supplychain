<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item">
            <el-input
              v-model="query.driverInfoValue"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.driverInfoValueType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in driverInfoValueTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">账号状态</div>
            <el-select
              v-model="query.accountStatus"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in accountStatusOptions"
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
        <template slot="left">
          <el-button
            size="mini"
            type="primary"
            icon="el-icon-plus"
            class="filter-item"
            @click="addDriver"
          >新增
          </el-button>
        </template>
      </crudOperation>
      <!--表格渲染-->
      <el-table ref="table" v-loading="crud.loading" :data="crud.data" size="small" style="width: 100%;" @selection-change="crud.selectionChangeHandler">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="driverInfoCode" label="司机编号" />
        <el-table-column prop="driverName" label="司机姓名" />
        <el-table-column prop="driverPhone" label="联系方式" />
        <el-table-column prop="createTime" label="创建时间" />
        <!-- <el-table-column prop="aa" label="账号状态">
          <template>
            ● {{}}
          </template>
        </el-table-column> -->
        <el-table-column v-if="checkPer(['admin','driverInfo:edit','driverInfo:del'])" label="操作" width="150px" align="center">
          <template slot-scope="{row}">
            <el-button type="text" @click="editDriver(row)">编辑</el-button>
            <!-- <el-button type="text" @click="getUse(row)">启用</el-button> -->
          </template>
        </el-table-column>
      </el-table>
      <!--分页组件-->
      <pagination />
    </div>

    <!-- 弹框 -->
    <!-- 新增 -->
    <el-drawer
      :title="drawerTitle"
      :visible.sync="drawerVisible"
    >
      <div class="drawer_box">
        <el-form ref="form" :model="form" label-width="80px" :rules="rules">
          <el-form-item label="司机姓名" prop="driverName">
            <el-input v-model="form.driverName" placeholder="填写司机姓名/称呼" />
          </el-form-item>
          <el-form-item label="联系方式" prop="driverPhone">
            <el-input v-model="form.driverPhone" placeholder="填写司机联系方式，将用于登录司机端小程序使用" />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" placeholder="填写司机其他信息" />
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
import crudDriverInfo from '@/api/driver/driverInfo'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'

const defaultForm = { driverInfoId: null, driverInfoCode: null, loginAccount: null, userInfoCode: null, driverName: null, driverPhone: null, remark: null, createTime: null, updateTime: null }
export default {
  name: 'DriverInfo',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  cruds() {
    return CRUD({ title: '司机', url: 'api/driverInfo', idField: 'driverInfoId', sort: 'driverInfoId,desc', crudMethod: { ...crudDriverInfo },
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
      form: {},
      drawerTitle: '',
      drawerVisible: false,
      accountStatusOptions: [
        { label: '启用', value: 1 },
        { label: '停用', value: 2 }
      ],
      searchData: {
        driverInfoValueType: 1
      },
      driverInfoValueTypeOptions: [
        { label: '司机姓名', value: 1 },
        { label: '联系方式', value: 2 },
        { label: '司机编号', value: 3 }
      ],
      permission: {
        add: ['admin', 'driverInfo:add'],
        edit: ['admin', 'driverInfo:edit'],
        del: ['admin', 'driverInfo:del']
      },
      rules: {
        driverName: [
          { required: true, message: '请填写司机姓名/称呼', trigger: 'blur' }
        ],
        driverPhone: [
          { required: true, message: '请填写联系方式', trigger: 'blur' }
        ]
      },
      queryTypeOptions: [
        { key: 'driverInfoCode', display_name: '司机编号' },
        { key: 'driverName', display_name: '司机姓名' },
        { key: 'driverPhone', display_name: '联系方式' }
      ]
    }
  },
  methods: {
    // 新增司机
    addDriver() {
      this.drawerTitle = '新增司机'
      //新增的时候，需要将form中的内容清空
      this.form.driverInfoId='';
        this.form.driverInfoCode='';
        this.form.loginAccount='';
        this.form.userInfoCode='';
        this.form.driverName='';
        this.form.driverPhone='';
        this.form.remark='';
        this.form.createTime='';
        this.form.updateTime='';
      this.drawerVisible = true
    },
    // 编辑司机信息
    async editDriver(row) {
      this.drawerTitle = '编辑司机'
      this.drawerVisible = true
      const params = {
        driverInfoId: row.driverInfoId
      }
      const res = await crudDriverInfo.getDriverInfoDetail(params)
      this.form = res
    },
    // 提交修改
    handleSaveSubmit() {
      if (this.drawerTitle === '编辑司机') {
        crudDriverInfo.edit(this.form).then(res => {
          this.$message({
            type: 'success',
            message: '编辑成功!'
          })
          this.drawerVisible = false
        })
      }
      if (this.drawerTitle === '新增司机') {
        crudDriverInfo.add(this.form).then(res => {
          this.$message({
            type: 'success',
            message: '新增成功!'
          })
          this.drawerVisible = false
          this.crud.toQuery()
        })
      }
    },
    // 启用/停用
    getUse() {
      this.$confirm('此操作将永久删除该文件, 是否继续?', '启用账户', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message({
          type: 'success',
          message: '删除成功!'
        })
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消删除'
        })
      })
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      this.query.driverName = this.searchData.driverInfoValueType === 1 ? this.query.driverInfoValue : '' // 司机姓名
      this.query.driverPhone = this.searchData.driverInfoValueType === 2 ? this.query.driverInfoValue : '' // 联系方式
      this.query.driverInfoCode = this.searchData.driverInfoValueType === 3 ? this.query.driverInfoValue : '' // 司机编号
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
</style>
