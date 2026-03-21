<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <el-row>
          <!-- 搜索 -->
          <label class="el-form-item-label">用户编码</label>
          <el-input
            v-model="query.userInfoCode"
            clearable
            placeholder="用户编码"
            style="width: 185px;"
            class="filter-item"
            @keyup.enter.native="crud.toQuery"
          />
          <label class="el-form-item-label">登录账号</label>
          <el-input
            v-model="query.phone"
            clearable
            placeholder="登录账号"
            style="width: 185px;"
            class="filter-item"
            @keyup.enter.native="crud.toQuery"
          />
          <label class="el-form-item-label">账号状态</label>
          <el-select v-model="query.status" filterable placeholder="请选择" clearable>
            <el-option
              v-for="item in dict.user_info_status"
              :key="parseInt(item.value)"
              :label="item.label"
              :value="parseInt(item.value)"
            />
          </el-select>
          <rrOperation :crud="crud" />
        </el-row>
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission" />
      <!--表单组件-->
      <el-drawer
        :close-on-click-modal="false"
        :before-close="crud.cancelCU"
        :visible.sync="crud.status.cu > STATUS.NORMAL"
        :title="crud.status.title"
        size="50%"
      >
        <el-form ref="form" :model="form" :rules="rules" size="small" label-width="80px">
          <el-form-item label="用户编码">
            <el-input
              v-model="form.userInfoCode"
              style="width: 370px;"
              :disabled="true"
            />
          </el-form-item>
          <el-form-item label="登录账号">
            <el-input
              v-model="form.phone"
              style="width: 370px;"
              :disabled="true"
            />
          </el-form-item>
          <el-form-item label="账号状态">
            <el-select v-model="form.status" filterable placeholder="请选择">
              <el-option
                v-for="item in dict.user_info_status"
                :key="parseInt(item.value)"
                :label="item.label"
                :value="parseInt(item.value)"
              />
            </el-select>
          </el-form-item>

          <el-form-item label=" ">
            <el-button type="text" @click="crud.cancelCU">取消</el-button>
            <el-button :loading="crud.status.cu === 2" type="primary" @click="crud.submitCU">确认</el-button>
          </el-form-item>
        </el-form>
      </el-drawer>
      <!--表格渲染-->
      <el-table
        ref="table"
        v-loading="crud.loading"
        :data="crud.data"
        size="small"
        style="width: 100%;"
        @selection-change="crud.selectionChangeHandler"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="userInfoCode" label="用户编码" />
        <el-table-column prop="phone" label="登录账号" />
        <el-table-column prop="status" label="账号状态">
          <template slot-scope="scope">
            <span :style="accountStatus(scope.row)">●</span>
            {{ dict.label.user_info_status[scope.row.status] }}
          </template>
        </el-table-column>
        <!--        <el-table-column prop="type" label="账号类型">-->
        <!--          <template slot-scope="scope">-->
        <!--            {{ dict.label.user_info_type[scope.row.type] }}-->
        <!--          </template>-->
        <!--        </el-table-column>-->
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column
          v-if="checkPer(['admin','userInfo:edit','userInfo:del'])"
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
import crudUserInfo from '@/api/user/userInfo'
import CRUD, { crud, form, header, presenter } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'

const defaultForm = {
  userInfoId: null,
  userInfoCode: null,
  username: null,
  nickname: null,
  realname: null,
  avatar: null,
  sex: null,
  passwordHash: null,
  email: null,
  phone: null,
  parentId: null,
  status: null,
  type: null,
  createTime: null,
  updateTime: null,
  loginSalt: null
}
export default {
  name: 'UserInfo',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['user_info_status', 'user_info_type'],
  cruds() {
    return CRUD({
      title: '用户',
      url: 'api/userInfo',
      idField: 'userInfoId',
      sort: 'userInfoId,desc',
      crudMethod: { ...crudUserInfo }
    })
  },
  data() {
    return {
      ...CRUD,
      permission: {
        add: ['admin', 'userInfo:add'],
        edit: ['admin', 'userInfo:edit'],
        del: ['', '']
      },
      rules: {},
      queryTypeOptions: [
        { key: 'userInfoCode', display_name: '用户编码' },
        { key: 'phone', display_name: '登录账号' },
        { key: 'status', display_name: '账号状态' },
        { key: 'type', display_name: '账号类型' }
      ]
    }
  },
  methods: {
    // 账号状态
    accountStatus(row) {
      switch (row.status) {
        case 1:
          return 'color: #4ba45d;'
        case 2:
          return 'color: #de503f;'
        default:
          return 'color: #000000'
      }
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      return true
    }
  }
}
</script>

<style scoped>

</style>
