<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">名字</div>
            <el-input
              v-model="query.title"
              clearable
              size="medium"
              placeholder="请输入名字"
              style="width: 185px;"
              @keyup.enter.native="crud.toQuery"
            />
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">跳转类型</div>
            <el-select
              v-model="query.type"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in dict.banner_type"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">投放城市</div>
            <el-select
              v-model="query.cityCode"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in cityOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">状态</div>
            <el-select
              v-model="query.status"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in dict.banner_status"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
        </div>
        <div style="clear:both;"></div>
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission">
        <template slot="left">
          <el-button
            type="primary"
            icon="el-icon-plus"
            @click="handleAdd"
          >新增</el-button>
        </template>
      </crudOperation>
      <!--表格渲染-->
      <el-table ref="table" v-loading="crud.loading" :data="crud.data" size="small" style="width: 100%;" @selection-change="crud.selectionChangeHandler">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="名字" />
        <el-table-column prop="type" label="跳转类型 ">
          <template slot-scope="scope">
            {{ dict.label.banner_type[scope.row.type] }}
          </template>
        </el-table-column>
        <el-table-column prop="url" label="链接" />
        <el-table-column prop="goodsInfoCode" label="商品" />
        <el-table-column prop="img" label="图片">
          <template slot-scope="{ row }">
            <img :src="row.img" style="width:100px;height:100px;object-fit:cover;" @click="handlePreView(row)">
          </template>
        </el-table-column>
        <el-table-column prop="cityCode" label="投放城市">
          <template slot-scope="{row}">
            {{row.cityCode == GLOBAL.defaultSecondCityCode ? GLOBAL.defaultSecondCityName : GLOBAL.defaultFirstCityName}}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template slot-scope="scope">
            {{ dict.label.banner_status[scope.row.status] }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column v-if="checkPer(['admin','banner:edit','banner:del'])" label="操作" width="150px" align="center">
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
          <el-form-item label="名字" prop="title">
            <el-input v-model="form.title" placeholder="填写名字" />
          </el-form-item>
          <el-form-item label="跳转类型" prop="type">
            <el-select v-model="getType" placeholder="请选择">
              <el-option
                v-for="item in dict.banner_type"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="链接" prop="url" v-if="form.type == 1">
            <el-input v-model="form.url" placeholder="请填写链接" />
          </el-form-item>
          <el-form-item label="商品" prop="goodsInfoCode" v-else>
            <el-select
              ref="selectlabel"
              v-model="form.goodsInfoCode"
              filterable
              remote
              reserve-keyword
              clearable
              :loading="selectGoodsLoading"
              size="medium"
              placeholder="请输入并选择"
              :remote-method="goodsRemoteMethod"
            >
              <el-option
                v-for="item in goodsOptions"
                :key="item.goodsInfoCode"
                :label="item.goodsInfoName"
                :value="item.goodsInfoCode"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="图片" prop="img">
            <el-upload
              class="avatar-uploader"
              action
              :show-file-list="false"
              :multiple="false"
              list-type="picture"
              :http-request="handleUpload"
            >
              <img v-if="form.img" :src="form.img" class="avatar">
              <i v-else class="el-icon-plus avatar-uploader-icon" />
              <el-button
                v-if="form.img"
                style="border:none;"
                icon="el-icon-search"
                circle
                @click.stop="isPreview = true"
              />
            </el-upload>
          </el-form-item>
          <el-form-item label="投放城市" prop="url">
            <el-select v-model="form.cityCode" placeholder="请选择投放城市">
              <el-option
                v-for="item in cityOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="getStatus" placeholder="请选择状态">
              <el-option
                v-for="item in dict.banner_status"
                :key="item.value"
                :label="item.label"
                :value="item.value">
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>
        <div class="oprate_content">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveSubmit">保存</el-button>
        </div>
      </div>

    </el-drawer>

    <el-dialog :visible.sync="isPreview" @close="dialogVisible = false">
      <img width="100%" :src="form.img">
    </el-dialog>
    <el-dialog :visible.sync="isPreviewBig" @close="dialogVisible = false">
      <img width="100%" :src="bigImg">
    </el-dialog>
  </div>
</template>

<script>
import crudTallySheet from '@/api/order/tallySheet'
import crudBanner from '@/api/marketing/banner'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'
import { uploadImageToLocal } from '@/api/oss/ossApi'
import { isEmpty } from '@/utils/index'

const defaultForm = { bannerId: null, title: null, type: null, url: null, goodsInfoCode: null, img: null, cityCode: null, status: null, createTime: null, updateTime: null }
export default {
  name: 'Banner',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['banner_type', 'banner_status'],
  cruds() {
    return CRUD({ title: '营销', url: 'api/banner', idField: 'bannerId', sort: 'bannerId,desc', crudMethod: { ...crudBanner },
      optShow: {
        add: false,
        edit: false,
        del: false,
        download: false,
        reset: true
      }
    })
  },
  computed: {
    getStatus: {
      set(val) {
        this.form.status = val
      },
      get() {
        return this.dict.label.banner_status[this.form.status]
      }
    },
    getType: {
      set(val) {
        this.form.type = val
      },
      get() {
        return this.dict.label.banner_type[this.form.type]
      }
    }
  },
  data() {
    return {
      form: {
        img: '',
        type: '',
        status: '',
        goodsInfoCode: ''
      },
      //  商品选择搜索
      selectGoodsLoading: false,
      goodsOptions: [],
      isPreviewBig: false, // 大图预览
      bigImg: '', // 大图
      isPreview: false,
      drawerTitle: '',
      drawerVisible: false,
      permission: {
        add: ['admin', 'banner:add'],
        edit: ['admin', 'banner:edit'],
        del: ['admin', 'banner:del']
      },
      cityOptions: [
        { label: this.GLOBAL.defaultSecondCityName, value: this.GLOBAL.defaultSecondCityCode },
        { label: this.GLOBAL.defaultFirstCityName, value: this.GLOBAL.defaultFirstCityCode }
      ],
      rules: {
        title: [
          { required: true, message: '请填写名字', trigger: 'blur' }
        ],
        type: [
          { required: true, message: '请选择跳转类型', trigger: 'blur' }
        ],
        url: [
          { required: true, message: '请填写链接', trigger: 'blur' }
        ],
        goodsInfoCode: [
          { required: true, message: '请选择商品', trigger: 'blur' }
        ],
        img: [
          { required: true, message: '请上传图片', trigger: 'blur' }
        ],
        cityCode: [
          { required: true, message: '请选择投放城市', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'blur' }
        ],
      },
      queryTypeOptions: [
        { key: 'title', display_name: '名字' },
        { key: 'type', display_name: '跳转类型 ' },
        { key: 'cityCode', display_name: '投放城市' },
        { key: 'status', display_name: '状态' }
      ]
    }
  },
  methods: {
    //  商品搜索
    async goodsRemoteMethod(query) {
      if (query !== '') {
        this.selectGoodsLoading = true
        const params = {
          keywords: query,
          goodsType: this.form.type == 2 ? 'area': 'activity'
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
    // 预览大图
    handlePreView(row) {
      this.isPreviewBig = true
      this.bigImg = row.img
    },
    // 新增
    handleAdd() {
      this.drawerTitle = '新增banner'
      this.drawerVisible = true
    },
    // 编辑
    async handleEdit(row) {
      this.drawerTitle = '编辑banner'
      this.drawerVisible = true
      const params = {
        bannerId: row.bannerId
      }
      const res = await crudBanner.getBannerDetail(params)
      this.form = res
    },
    // 删除
    handleDelete(row) {
      let ids = []
      ids.push(row.bannerId)
      crudBanner.del(ids).then(()=> {
        this.$message({
          type: 'success',
          message: '删除成功!'
        })
        this.crud.toQuery()
      })
    },
    // 保存表单
    handleSaveSubmit() {
      if (this.drawerTitle === '编辑banner') {
        crudBanner.edit(this.form).then(res => {
          this.$message({
            type: 'success',
            message: '编辑成功!'
          })
          this.drawerVisible = false
          this.crud.toQuery()
        })
      }
      if (this.drawerTitle === '新增banner') {
        crudBanner.add(this.form).then(res => {
          this.$message({
            type: 'success',
            message: '新增成功!'
          })
          this.drawerVisible = false
          this.crud.toQuery()
        })
      }
    },
    //  图片上传
    handleUpload(file) {
      uploadImageToLocal(file.file).then((url) => {
        this.form.img = url
        this.$refs['form'].clearValidate('img')
      }).catch(() => {
        this.$message.error('图片上传失败')
      })
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      return true
    }
  }
}
</script>

<style scoped  lang="scss">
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


</style>
<style lang="scss">
  /* 图片上传样式 */
  .avatar-uploader .el-upload {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }
  .avatar-uploader .el-upload:hover {
    border-color: #409EFF;
  }
  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 178px;
    height: 178px;
    line-height: 178px !important;
    text-align: center;
  }
  .avatar {
    width: 178px;
    height: 178px;
    display: block;
  }
</style>
