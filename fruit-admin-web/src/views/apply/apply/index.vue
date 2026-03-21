<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <div class="search-data">
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">申请单号</div>
            <el-input
              v-model="query.applyCode"
              clearable
              size="medium"
              placeholder="请输入"
              @keyup.enter.native="crud.toQuery"
            />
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
            <div class="search-data-item-label">申请日期</div>
            <date-range-picker
              v-model="query.applyTime"
              size="medium"
              class="date-picker"
              type="datetimerange"
              value-format="yyyy-MM-dd HH:mm:ss"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
            />
          </div>
          <div class="search-data-item cp-item">
            <label class="search-data-item-label">门店区域</label>
            <el-cascader
              class="region-select"
              size="medium"
              :options="openRegions"
              :props="{ checkStrictly: true }"
              clearable
              @change="cascaderChange"
            />
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">申请状态</div>
            <el-select
              v-model="query.auditStatus"
              size="medium"
              filterable
              clearable
              placeholder="请选择"
            >
              <el-option
                v-for="item in dict.store_info_audit_status"
                :key="parseInt(item.value)"
                :label="item.label"
                :value="parseInt(item.value)"
              />
            </el-select>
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
          <el-form-item label="申请单号">
            <el-input
              v-model="form.applyCode"
              style="width: 370px;"
              disabled
            />
          </el-form-item>
          <el-form-item label="门店名称">
            <el-input
              v-model="form.storeName"
              style="width: 370px;"
              disabled
            />
          </el-form-item>
          <el-form-item label="店铺联系手机号">
            <el-input
              v-model="form.contactPhone"
              style="width: 370px;"
              disabled
            />
          </el-form-item>
          <el-form-item label="店铺联系人">
            <el-input
              v-model="form.contactName"
              style="width: 370px;"
              disabled
            />
          </el-form-item>
          <el-form-item
            v-show="false"
            label="店铺logo图"
          >
            <el-input
              v-model="form.logo"
              style="width: 370px; "
              disabled
            />
          </el-form-item>
          <el-form-item label="店铺门头图">
            <img
              v-if="form.shopImage"
              :src="form.shopImage"
              style="width: 100px; height: 100px"
              @click="dialogImageVisible = true"
            >
          </el-form-item>
          <el-form-item label="申请状态">
            <el-select
              v-model="form.auditStatus"
              filterable
              placeholder="请选择"
              :disabled="disabledStatus"
            >
              <el-option
                v-for="item in dict.store_info_audit_status"
                :key="parseInt(item.value)"
                :label="item.label"
                :value="parseInt(item.value)"
              />
            </el-select>
          </el-form-item>
          <el-form-item
            v-show="form.auditStatus===3"
            label="审核失败原因"
          >
            <el-input
              v-model="form.auditReason"
              :rows="3"
              type="textarea"
              style="width: 370px;"
              :disabled="disabledStatus"
            />
          </el-form-item>
          <el-form-item label="备注">
            <el-input
              v-model="form.remark"
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item label=" ">
            <el-button
              size="medium"
              @click="crud.cancelCU"
            >取消
            </el-button>
            <el-button
              size="medium"
              :loading="crud.status.cu === STATUS.PROCESSING"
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
        size="medium"
        style="width: 100%;"
        @selection-change="crud.selectionChangeHandler"
      >
        <el-table-column
          type="selection"
          width="55"
        />
        <el-table-column
          prop="applyCode"
          label="申请单号"
        />
        <el-table-column
          prop="storeName"
          label="门店名称"
        />
        <el-table-column
          label="门店区域"
        >
          <template slot-scope="scope">
            {{ scope.row.province }}-{{ scope.row.city }}-{{ scope.row.region }}
          </template>
        </el-table-column>
        <!--        <el-table-column-->
        <!--          prop="province"-->
        <!--          label="省"-->
        <!--        />-->
        <!--        <el-table-column-->
        <!--          prop="city"-->
        <!--          label="市"-->
        <!--        />-->
        <!--        <el-table-column-->
        <!--          prop="region"-->
        <!--          label="区"-->
        <!--        />-->
        <el-table-column
          prop="contactName"
          label="店铺联系人"
        >
          <template slot-scope="scope">
            {{ scope.row.contactName }}/{{ scope.row.contactPhone }}
          </template>
        </el-table-column>
        <!--        <el-table-column-->
        <!--          prop="contactPhone"-->
        <!--          label="店铺联系手机号"-->
        <!--        />-->
        <!--        <el-table-column-->
        <!--          prop="contactName"-->
        <!--          label="店铺联系人"-->
        <!--        />-->
        <!--        <el-table-column-->
        <!--          prop="remark"-->
        <!--          label="备注"-->
        <!--        />-->
        <el-table-column
          prop="applyTime"
          label="提交申请时间"
        />
        <el-table-column
          prop="auditStatus"
          label="申请状态"
        >
          <template slot-scope="scope">
            <span :style="applyStatus(scope.row)">●</span>
            {{ dict.label.store_info_audit_status[scope.row.auditStatus] }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="checkPer(['admin','apply:edit','apply:del'])"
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
      <!-- 图片预览 -->
      <el-dialog :visible.sync="dialogImageVisible">
        <img width="100%" :src="form.shopImage" alt="">
      </el-dialog>
      <!--分页组件-->
      <pagination />
    </div>
  </div>
</template>

<script>
import crudapply from '@/api/apply/apply'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import openRegions from '@/utils/regions'
import shortcutsDateTime from '@/utils/shortcutsDateTime'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'
import DateRangePicker from '@/components/DateRangePicker'

const defaultForm = {
  storeInfoId: null,
  applyCode: null,
  storeName: null,
  merchantInfoCode: null,
  province: null,
  city: null,
  cityCode: null,
  region: null,
  address: null,
  contactPhone: null,
  contactName: null,
  logo: null,
  shopImage: null,
  auditStatus: null,
  auditReason: null,
  status: null,
  lon: null,
  lat: null,
  remark: null,
  applyTime: null,
  approvedTime: null,
  createTime: null,
  updateTime: null
}
export default {
  name: 'Apply',
  components: { pagination, crudOperation, rrOperation, udOperation, DateRangePicker },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['store_info_audit_status'],
  cruds() {
    return CRUD({
      title: '申请单管理',
      url: 'api/apply',
      idField: 'storeInfoId',
      sort: 'applyTime,desc',
      crudMethod: { ...crudapply },
      query: {
        selectOpenRegions: null
      },
      optShow: {
        add: true,
        edit: true,
        del: true,
        download: false,
        reset: true
      }
    })
  },
  data() {
    return {
      ...CRUD,
      ...openRegions,
      disabledStatus: true,
      pickerOptions: {
        shortcuts: shortcutsDateTime
      },
      permission: {
        add: [''],
        edit: ['admin', 'apply:edit'],
        del: ['']
      },
      dialogImageVisible: false, // 图片预览
      rules: {},
      searchData: {
        userInfoType: '1'
      },
      userInfoTypeOptions: [
        { label: '联系人', value: '1' },
        { label: '联系方式', value: '2' },
        { label: '门店名称', value: '3' }
      ],
      queryTypeOptions: [
        { key: 'applyCode', display_name: '申请单号' },
        { key: 'storeName', display_name: '门店名称' },
        { key: 'address', display_name: '详细地址' },
        { key: 'contactPhone', display_name: '店铺联系手机号' },
        { key: 'contactName', display_name: '店铺联系人' },
        { key: 'auditStatus', display_name: '申请状态' }
      ]
    }
  },
  methods: {
    // 申请状态
    applyStatus(row) {
      switch (row.auditStatus) {
        case 1:
          return 'color: #3e91f7;'
        case 2:
          return 'color: #4ba45d;'
        case 3:
          return 'color: #de503f;'
        default:
          return 'color: #000000'
      }
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      this.query.contactName = this.searchData.userInfoType === '1' ? this.query.userInfo : '' // 联系人
      this.query.contactPhone = this.searchData.userInfoType === '2' ? this.query.userInfo : '' // 联系方式
      this.query.storeName = this.searchData.userInfoType === '3' ? this.query.userInfo : '' // 门店名称
      return true
    },
    [CRUD.HOOK.beforeToEdit]() {
      console.log('CRUD.HOOK.beforeCrudToEdit')
      this.disabledStatus = this.form.auditStatus !== 1
      console.log(this.disabledStatus, this.form.auditStatus)
      return true
    },
    cascaderChange(val) {
      if (val.length === 0) {
        this.query.provinceCode = undefined
        this.query.cityCode = undefined
        this.query.regionCode = undefined
      } else {
        val.forEach((item, index) => {
          if (index === 0) {
            this.query.provinceCode = item
          } else if (index === 1) {
            this.query.cityCode = item
          } else if (index === 2) {
            this.query.regionCode = item
          }
        })
      }
      this.crud.toQuery()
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

// 门店区域选择样式修改
.region-select {
  & ::v-deep .el-input__inner {
    border-top-left-radius: 0;
    border-bottom-left-radius: 0;
    border-top-right-radius: 4px !important;
    border-bottom-right-radius: 4px !important;
  }
}
</style>
