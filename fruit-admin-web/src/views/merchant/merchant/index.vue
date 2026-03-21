<template>
  <div class="app-container">
    <!--    工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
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
        </div>
        <div style="clear: both;" />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission" />
      <!--抽屉-->
      <el-drawer
        :close-on-click-modal="false"
        :before-close="crud.cancelCU"
        :visible.sync="crud.status.cu > STATUS.NORMAL"
        :title="crud.status.title"
        size="50%"
      >
        <!--表单组件-->
        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          size="small"
          label-width="80px"
        >
          <el-form-item
            label="商户编号"
            required
          >
            <el-input
              v-model="form.merchantInfoCode"
              style="width: 370px;"
              disabled
            />
          </el-form-item>
          <el-form-item
            label="登录账号"
            required
          >
            <el-input
              v-model="form.loginAccount"
              style="width: 370px;"
              disabled
            />
          </el-form-item>
          <el-form-item
            label="创建时间"
            required
          >
            <el-input
              v-model="form.createTime"
              style="width: 370px;"
              disabled
            />
          </el-form-item>
          <el-form-item label="店铺数量">
            <el-link
              type="primary"
              @click="toStoreTab(detailObj.merchantInfoCode)"
            >
              {{ detailObj.storeCount }}
            </el-link>
          </el-form-item>
          <el-form-item
            label="商户姓名"
            prop="merchantName"
          >
            <el-input
              v-model="form.merchantName"
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item
            label="联系电话"
            prop="merchantPhone"
          >
            <el-input
              v-model.number="form.merchantPhone"
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item label="备注">
            <el-input
              v-model="form.remark"
              :rows="3"
              type="textarea"
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item label=" ">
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
        <el-table-column
          type="selection"
          width="55"
        />
        <el-table-column
          prop="merchantInfoCode"
          label="商户编号"
        />
        <el-table-column
          prop="loginAccount"
          label="登录账号"
        />
        <el-table-column
          prop="merchantName"
          label="商户姓名"
        />
        <el-table-column
          prop="merchantPhone"
          label="联系电话"
        />
        <el-table-column
          v-if="checkPer(['admin','merchantInfo:edit','merchantInfo:del'])"
          label="操作"
          width="250px"
          align="center"
        >
          <template slot-scope="scope">
            <el-button
              v-permission="permission.storeList"
              :loading="crud.status.cu === 2"
              size="mini"
              :data="scope.row"
              type="primary"
              @click="toStoreTab(scope.row.merchantInfoCode)"
            >门店
            </el-button>
            <udOperation
              :data="scope.row"
              style="display: inline"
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
import crudMerchantInfo, { detail } from '@/api/merchant/merchantInfo'
import CRUD, { crud, form, header, presenter } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'
import { isvalidPhone } from '@/utils/validate'

const defaultForm = {
  merchantInfoId: null,
  merchantInfoCode: null,
  userInfoCode: null,
  merchantName: null,
  merchantPhone: null,
  createTime: null,
  updateTime: null,
  loginAccount: null
}
export default {
  name: 'MerchantInfo',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  cruds() {
    return CRUD({
      title: '在籍商户',
      url: 'api/merchantInfo',
      idField: 'merchantInfoId',
      sort: 'merchantInfoId,desc',
      crudMethod: { ...crudMerchantInfo }
    })
  },
  data() {
    // 自定义验证
    const validPhone = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入电话号码'))
      } else if (!isvalidPhone(value)) {
        callback(new Error('请输入正确的11位手机号码'))
      } else {
        callback()
      }
    }
    return {
      searchData: {
        userInfoType: '1'
      },
      userInfoTypeOptions: [
        { label: '登录账号', value: '1' },
        { label: '商户姓名', value: '2' },
        { label: '联系方式', value: '3' },
        { label: '商户编号', value: '4' }
      ],
      detailObj: {},
      ...CRUD,
      permission: {
        add: [''],
        edit: ['admin', 'merchantInfo:edit'],
        del: [''],
        storeList: ['admin', 'storeInfo:list'],
        optShow: {
          add: true,
          edit: true,
          del: true,
          download: false,
          reset: true
        }
      },
      rules: {
        merchantName: [
          { required: true }
        ],
        merchantPhone: [
          { required: true, trigger: 'blur', validator: validPhone }
        ]
      },
      queryTypeOptions: [
        { key: 'merchantInfoCode', display_name: '商户编号' },
        { key: 'merchantName', display_name: '姓名' },
        { key: 'merchantPhone', display_name: '联系电话' },
        { key: 'loginAccount', display_name: '登录账号' }
      ]
    }
  },
  methods: {
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      this.query.loginAccount = this.searchData.userInfoType === '1' ? this.query.userInfo : '' // 登录账号
      this.query.merchantName = this.searchData.userInfoType === '2' ? this.query.userInfo : '' // 商户姓名
      this.query.merchantPhone = this.searchData.userInfoType === '3' ? this.query.userInfo : '' // 联系方式
      this.query.merchantInfoCode = this.searchData.userInfoType === '4' ? this.query.userInfo : '' // 商户编号
      return true
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeToEdit](item) {
      console.log(item)
      this.getDetail(item.form.merchantInfoId)
      return true
    },
    toStoreTab(merchantInfoCode) {
      console.log(merchantInfoCode)
      this.$router.push({
        name: 'StoreInfo',
        // path: '/user/storeInfo',
        params: { 'merchantInfoCode': merchantInfoCode }
      })
    },
    getDetail(merchantInfoId) {
      detail({ merchantInfoId: merchantInfoId })
        .then((resolve, reject) => {
          this.detailObj = resolve
          console.log('then')
          console.log(resolve)
          console.log(reject)
        })
        .catch(() => {
          console.log('catch')
        })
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
      .select>>>.el-input__inner{
        border-top-right-radius: 0 ;
        border-bottom-right-radius: 0 ;
        border-right: 0;
      }
  }
  & ::v-deep .el-input-group__append,
  & ::v-deep .el-input-group__prepend {
      background: transparent !important;
  }
}
</style>
