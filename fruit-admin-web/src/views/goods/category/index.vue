<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">分类位置</div>
            <el-select
              v-model="query.type"
              size="medium"
              filterable
              placeholder="请选择"
              clearable
            >
              <el-option
                v-for="item in dict.category_type"
                :key="parseInt(item.value)"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">分类名称</div>
            <el-input
              v-model="query.name"
              size="medium"
              clearable
              placeholder="分类名称"
              @keyup.enter.native="crud.toQuery"
            />
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">分类状态</div>
            <el-select
              v-model="query.status"
              size="medium"
              filterable
              placeholder="请选择"
              clearable
            >
              <el-option
                v-for="item in dict.category_status"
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
      <!--表单组件-->
      <el-drawer
        :close-on-click-modal="false"
        :before-close="crud.cancelCU"
        :visible.sync="crud.status.cu > STATUS.NORMAL"
        :title="crud.status.title"
        size="50%"
      >
        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          size="small"
          label-width="80px"
        >
          <el-form-item
            label="分类名称"
            prop="name"
            required
          >
            <el-input
              v-model="form.name"
              style="width: 370px;"
            />
          </el-form-item>

          <el-form-item
            label="分类位置"
            prop="type"
            required
          >
            <el-select
              v-model="form.type"
              filterable
              prop="type"
              placeholder="请选择"
              clearable
              @change="categoryTypeChange"
            >
              <el-option
                v-for="item in dict.category_type"
                :key="parseInt(item.value)"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item
            v-if="form.type==1"
            label="分类上级"
            prop="parentId"
            required
          >
            <treeselect
              v-model="form.parentId"
              :options="categorys"
              :load-options="loadCategorys"
              :normalizer="normalizer"
              placeholder="选择上级类目"
            />
          </el-form-item>

          <el-form-item label="分类状态">
            <el-select
              v-model="form.status"
              filterable
              placeholder="请选择"
              clearable
            >
              <el-option
                v-for="item in dict.category_status"
                :key="parseInt(item.value)"
                :label="item.label"
                :value="parseInt(item.value)"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="分类描述">
            <el-input
              v-model="form.description"
              style="width: 370px;"
            />
          </el-form-item>

          <el-form-item label="分类权重">
            <el-input-number
              v-model="form.weight"
              style="width: 370px;"
              :controls="false"
              placeholder="选填，数值越小越靠前展示"
            />
          </el-form-item>

          <el-form-item label="分类图片">
            <el-upload
              class="avatar-uploader"
              action
              :show-file-list="false"
              :multiple="false"
              list-type="picture"
              :http-request="handleUpload"
            >
              <img v-if="form.catpic" :src="form.catpic" class="avatar">
              <i v-else class="el-icon-plus avatar-uploader-icon" />
              <el-button
                v-if="form.catpic"
                style="border:none;"
                icon="el-icon-search"
                circle
                @click.stop="isPreview = true"
              />
            </el-upload>
          </el-form-item>

          <el-form-item label="">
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

      <!-- 图片预览对话框 -->
      <el-dialog :visible.sync="isPreview" @close="isPreview = false">
        <img width="100%" :src="form.catpic">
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
          prop="type"
          label="分类位置"
        >
          <template slot-scope="scope">
            {{ dict.label.category_type[scope.row.type] }}
          </template>
        </el-table-column>
        <el-table-column
          prop="name"
          label="分类名称"
        />
        <el-table-column
          prop="catpic"
          label="分类图片"
        >
          <template slot-scope="{ row }">
            <img v-if="row.catpic" :src="row.catpic" style="width:60px;height:60px;object-fit:cover;" @click="handlePreView(row)">
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column
          prop="weight"
          label="分类权重"
        />
        <el-table-column
          prop="status"
          label="分类状态"
        >
          <template slot-scope="scope">
            <span :style="categoryStatus(scope.row)">●</span>
            {{ dict.label.category_status[scope.row.status] }}
          </template>
        </el-table-column>
        <el-table-column
          prop="createTime"
          label="创建时间"
        />
        <el-table-column
          v-if="checkPer(['admin','category:edit','category:del'])"
          fixed="right"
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
import crudCategory from '@/api/goods/category'
import Treeselect from '@riophae/vue-treeselect'
import '@riophae/vue-treeselect/dist/vue-treeselect.css'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'
import { uploadImageToLocal } from '@/api/oss/ossApi'

const defaultForm = {
  categoryId: null,
  name: null,
  description: null,
  parentId: null,
  type: null,
  weight: null,
  status: null,
  catpic: null
}
export default {
  name: 'Category',
  components: { Treeselect, pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['category_type', 'category_status'],
  cruds() {
    return CRUD({
      title: '分类',
      url: 'api/category',
      idField: 'categoryId',
      sort: 'categoryId,desc',
      crudMethod: { ...crudCategory },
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
      categorys: [],
      isPreview: false, // 图片预览
      permission: {
        add: ['admin', 'category:add'],
        edit: ['admin', 'category:edit'],
        del: ['admin', 'category:del']
      },
      rules: {
        name: [{ required: true, trigger: 'blur', message: '分类名不能为空' }],
        type: [{ required: true, trigger: 'blur', message: '分类位置不能为空' }]
      },
      queryTypeOptions: [
        { key: 'name', display_name: '分类名称' },
        { key: 'type', display_name: '分类位置' },
        { key: 'status', display_name: '分类状态' }
      ]
    }
  },
  methods: {
    // 分类状态
    categoryStatus(row) {
      switch (row.status) {
        case 1:
          return 'color: #3e91f7;'
        case 2:
          return 'color: #de503f;'
        default:
          return 'color: #000000'
      }
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      return true
    },
    [CRUD.HOOK.beforeSubmit]() {
      // if (this.categorys[0].children.length === 4) {
      //   this.$message({
      //     message: '首页最多4个分类',
      //     type: 'warning'
      //   })
      //   return false
      // }
      if (this.crud.form.type === 1 && this.crud.form.parentId === undefined) {
        this.$message({
          message: '分类上级不能为空',
          type: 'warning'
        })
        return false
      }
      return true
    },
    // 新增与编辑前做的操作
    [CRUD.HOOK.afterToCU](crud, form) {
      // this.categorys = []
      // console.log(form)
      // if (form.categoryId != null) {
      //   if (form.parentId === null) {
      //     form.parentId = 0
      //   }
      //   this.getCategorys(form)
      // } else {
      //   this.categorys.push({ id: 0, label: '顶级类目', children: null })
      // }
      this.loadCategorys(form)
    },
    getCategorys(form) {
      console.log(form)
    },
    loadCategorys(form) {
      // if (action === LOAD_CHILDREN_OPTIONS) {
      //   // crudMenu.getMenusTree(1).then(res => {
      //   //   parentNode.children = res.map(function(obj) {
      //   //     if (!obj.leaf) {
      //   //       obj.children = null
      //   //     }
      //   //     return obj
      //   //   })
      //   //   setTimeout(() => {
      //   //     callback()
      //   //   }, 100)
      //   // })
      // }
      this.categoryTypeChange(form.type)
    },
    normalizer(node) {
      return {
        id: node.categoryId,
        label: node.name,
        children: node.children
      }
    },
    categoryTypeChange(item) {
      console.log('item', item)

      const _self = this

      function buildTree(res) {
        _self.categorys = []
        _self.categorys.push({
          categoryId: 0,
          name: '顶级分类',
          children: []

        })
        for (const index in res) {
          const node = res[index]
          _self.categorys[0].children.push(node)
        }
      }

      if (_self.dict.category_type[0].value === item) {
        crudCategory.normalList().then(res => {
          buildTree.call(_self, res)
        })
      } else if (_self.dict.category_type[1].value === item) {
        crudCategory.indexList().then(res => {
          buildTree.call(_self, res)
        })
      }
    },
    // 图片上传到本地
    handleUpload(file) {
      uploadImageToLocal(file.file).then((url) => {
        this.form.catpic = url
      }).catch(() => {
        this.$message.error('图片上传失败')
      })
    },
    // 表格中图片预览
    handlePreView(row) {
      if (row.catpic) {
        this.form.catpic = row.catpic
        this.isPreview = true
      }
    }
  }
}
</script>
<style
  rel="stylesheet/scss"
  lang="scss"
  scoped
>
::v-deep .vue-treeselect__control, ::v-deep .vue-treeselect__placeholder, ::v-deep .vue-treeselect__single-value {
  height: 30px;
  line-height: 30px;
}
</style>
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
