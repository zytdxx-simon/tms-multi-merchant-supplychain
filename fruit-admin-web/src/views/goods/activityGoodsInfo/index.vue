<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item">
            <el-input
              v-model="query.goodsInfoChoose"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.goodsInfoChooseType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in goodsInfoChooseTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">活动状态</div>
            <el-select
              v-model="query.status"
              size="medium"
              clearable
              filterable
              placeholder="请选择"
            >
              <el-option
                v-for="item in this.dict.activity_goods_info_status"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">创建时间</div>
            <el-date-picker
              v-model="query.createTime"
              size="medium"
              class="date-picker"
              value-format="yyyy-MM-dd HH:mm:ss"
              type="datetimerange"
              :picker-options="pickerOptions"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              :default-time="['00:00:00', '23:59:59']"
              align="right"
            />
          </div>
          <div class="search-data-item cp-item double-input">
            <div class="search-data-item-label">活动预估售价</div>
            <el-input-number
              v-model="query.forecastPriceStart"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
            <div class="search-data-item-label">至</div>
            <el-input-number
              v-model="query.forecastPriceEnd"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
          </div>
          <div class="search-data-item cp-item double-input">
            <div class="search-data-item-label">活动销售单价</div>
            <el-input-number
              v-model="query.salePriceStart"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
            <div class="search-data-item-label">至</div>
            <el-input-number
              v-model="query.salePriceEnd"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
          </div>
          <div class="search-data-item cp-item double-input">
            <div class="search-data-item-label">活动实际销量</div>
            <el-input-number
              v-model="query.actualSalesStart"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
            <div class="search-data-item-label">至</div>
            <el-input-number
              v-model="query.actualSalesEnd"
              size="medium"
              :controls="false"
              style="width: 80px"
              label="描述文字"
            />
          </div>
        </div>
        <div style="clear: both;" />
        <rrOperation :crud="crud" />
      </div>
      <!--如果想在工具栏加入更多按钮，可以使用插槽方式， slot = 'left' or 'right'-->
      <crudOperation :permission="permission" />
      <el-button
        type="warning"
        :disabled="crud.selections.length===0"
        size="mini"
        icon="el-icon-download"
        @click="handleStop"
      >
        暂停
      </el-button>
      <el-button
        type="warning"
        :disabled="crud.selections.length===0"
        size="mini"
        icon="el-icon-upload2"
        @click="handleStart(1)"
      >
        开始
      </el-button>
      <!--表单组件-->

      <el-drawer
        :close-on-click-modal="false"
        :before-close="crud.cancelCU"
        :title="crud.status.title"
        :visible.sync="crud.status.cu > STATUS.NORMAL"
        size="50%"
        @close="drawerClose"
      >
        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          size="small"
          label-width="80px"
        >
          <el-form-item
            label="活动商品"
            label-position="right"
            label-width="115px"
            required
          >
            <el-select
              v-model="currentBindGoodsInfos"
              multiple
              filterable
              remote
              :disabled="!isAddDraw"
              :multiple-limit="1"
              style="width: 370px;"
              reserve-keyword
              placeholder="输入商品编号/名称直接搜索添加"
              :remote-method="goodsSearchLoadRemoteMethod"
              :loading="goodsSearchLoad"
              @change="currentBindGoodsInfosChange"
            >
              <el-option
                v-for="item in remoteGoods"
                :key="item.goodsInfoId"
                :label="item.goodsName"
                :value="item.goodsInfoId"
              />
            </el-select>
          </el-form-item>
          <el-form-item
            label-position="right"
            label-width="115px"
          >
            <label class="el-form-item-label">
              成本单价{{ currentEditGoodsInfo.costPrice }}元/{{ currentEditGoodsInfo.priceUnit }}
            </label>
            <label class="el-form-item-label">
              销售单价{{ currentEditGoodsInfo.salePrice }}元/{{ currentEditGoodsInfo.sellUnit }}
            </label>
            <label class="el-form-item-label">
              预估重量{{ currentEditGoodsInfo.forecastWeight }}
            </label>
          </el-form-item>
          <el-form-item
            label="活动销售单价"
            label-position="right"
            label-width="115px"
            required
          >
            <el-input-number
              v-model="form.salePrice"
              style="width: 350px;"
              :controls="false"
              placeholder="填写活动销售单价"
              @change="salePriceChange"
            />
            元
          </el-form-item>
          <el-form-item
            label="活动预估售价"
            label-position="right"
            label-width="115px"
            required
          >
            <el-input-number
              ref="inputForecastPrice"
              :controls="false"
              disabled
              :value="currentEditGoodsInfo.forecastWeight*form.salePrice"
              placeholder="填写单价与重量后自动计算"
              :precision="2"
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item
            label="活动售价标签"
            label-position="right"
            label-width="115px"
            required
          >
            <el-input
              v-model="form.priceLabel"
              style="width: 370px;"
              :controls="false"
              placeholder="填写活动售价标签"
              @input="priceLabelInput"
            />
            <el-radio-group
              v-show="false"
              v-model="rg.radioPriceLabel"
              @change="radioPriceLabelChange"
            >
              <el-radio
                :label="1"
              >
                跟随主商品售价标签
              </el-radio>
              <el-radio
                :label="2"
              >
                默认标签
              </el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item
            label="活动商品库存"
            label-position="right"
            label-width="115px"
            required
          >
            <el-row>
              <el-input-number
                v-model="form.stock"
                :controls="false"
                placeholder="填写活动商品库存"
                @change="stockInputChange"
              />
            </el-row>

            <el-radio-group
              v-model="rg.radioStock"
              @change="radioStockChange"
            >
              <el-radio
                :label="1"
              >
                跟随主商品库存
              </el-radio>
            </el-radio-group>

          </el-form-item>
          <el-form-item
            label="已售基数"
            required
            label-position="right"
            label-width="115px"
          >

            <el-row>
              <el-input-number
                v-model="form.sales"
                :controls="false"
                placeholder="填写销售基数"
                @change="salesInputChange"
              />
            </el-row>
            <el-radio-group
              v-model="rg.radioSales"
              size="small"
              @change="radioSalesChange"
            >
              <el-radio
                :label="1"
              >
                不显示
              </el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item
            label="活动时间"
            required
            label-position="right"
            label-width="115px"
          >
            <el-date-picker
              v-model="form.timerange"
              value-format="yyyy-MM-dd HH:mm:ss"
              type="datetimerange"
              :default-time="['00:00:00', '23:59:59']"
              :picker-options="pickerOptions"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              align="right"
              @input="changeFormTimerange"
            />
          </el-form-item>
          <el-form-item
            label="活动商品权重"
            label-position="right"
            label-width="115px"
          >
            <el-input-number
              v-model="form.weight"
              :controls="false"
              placeholder="选填，数值越小越靠前展示"
              style="width: 370px;"
            />
          </el-form-item>
          <el-form-item
            label="投放站点"
            required
            label-position="right"
            label-width="115px"
          >
            <el-cascader
              v-model="form.areaGoodsInfoCodeArr"
              :options="saleSiteRegion"
              clearable
            />
          </el-form-item>
          <el-form-item label="">
            <el-button
              type="text"
              @click="crud.cancelCU"
            >取消
            </el-button>
            <el-button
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
        size="small"
        style="width: 100%;"
        @selection-change="crud.selectionChangeHandler"
      >
        <el-table-column
          type="selection"
          width="55"
        />
        <el-table-column prop="goodsName" label="商品名称" width="300">
          <template slot-scope="{row}">
            <div class="goods_des">
              <img :src="row.goodsImg" class="goods_image">
              <div>
                <div class="goods_name">{{ row.goodsName }}</div>
                <div class="goods_code">商品编号：{{ row.goodsInfoCode }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column
          prop="stock"
          label="活动库存"
          align="center"
        />
        <el-table-column
          prop="sales"
          label="活动销量"
          align="center"
        />
        <el-table-column
          prop="actualSales"
          label="实际销量"
          align="center"
        />
        <el-table-column prop="salePrice" label="活动预估售价" align="center">
          <template slot-scope="{row}">
            ¥{{ getforecastSalePrice( row.forecastWeight, row.salePrice) }}
          </template>
        </el-table-column>
        <el-table-column prop="salePrice" label="活动销售单价" align="center">
          <template slot-scope="{row}">
            ¥{{ row.salePrice }}
          </template>
        </el-table-column>

        <el-table-column prop="status" label="活动状态" align="center">
          <template slot-scope="scope">
            <span :style="activityStatus(scope.row)">●</span>
            {{ dict.label.activity_goods_info_status[scope.row.status] }}
          </template>
        </el-table-column>
        <el-table-column label="活动时间" width="150" align="center">
          <template slot-scope="{row}">
            {{ row.startTime }}
            <div>至</div>
            {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column
          prop="createTime"
          label="创建时间"
          align="center"
        />
        <el-table-column
          v-if="checkPer(['admin','activityGoodsInfo:edit','activityGoodsInfo:del'])"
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
import crudActivityGoodsInfo from '@/api/goods/activityGoodsInfo'
import crudGoodsInfo from '@/api/goods/goodsInfo'
import CRUD, { crud, form, header, presenter } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import udOperation from '@crud/UD.operation'
import pagination from '@crud/Pagination'
import shortcutsDateTime from '@/utils/shortcutsDateTime'
import saleSiteRegion from '@/utils/regions'
import _ from 'lodash'
import BigNumber from 'bignumber.js'

const defaultForm = {
  activityGoodsInfoId: null,
  activityGoodsInfoCode: null,
  activityId: null,
  goodsInfoCode: null,
  cityCode: null,
  salePrice: null,
  priceLabel: null,
  status: null,
  stock: null,
  sales: null,
  actualSales: null,
  startTime: null,
  endTime: null,
  weight: null,
  isDelete: null,
  createTime: null,
  updateTime: null
}
const defaultRg = {
  radioPriceLabel: 0,
  radioStock: 0,
  radioSales: 0
}

const defaultGoodsInfo = {
  actualSales: null,
  attribute: null,
  categoryId: null,
  cornerMark: null,
  costPrice: null,
  createTime: null,
  forecastWeight: null,
  goodsDescription: null,
  goodsDetail: null,
  goodsDetailImgs: null,
  goodsImg: null,
  goodsInfoCode: null,
  goodsInfoId: null,
  goodsName: null,
  indexCategoryId: null,
  isDelete: null,
  isRecommendShoppingCart: null,
  priceLabel: null,
  priceUnit: null,
  purchaseSpecification: null,
  salePrice: null,
  sales: null,
  sellUnit: null,
  specification: null,
  status: null,
  stock: null,
  tag: null,
  updateTime: null,
  weight: null
}

export default {
  name: 'ActivityGoodsInfo',
  components: { pagination, crudOperation, rrOperation, udOperation },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['activity_goods_info_status'],
  cruds() {
    return CRUD({
      title: '秒杀商品',
      url: 'api/activityGoodsInfo',
      idField: 'activityGoodsInfoId',
      sort: 'activityGoodsInfoId,desc',
      query: {
        salePrice: []
      },
      optShow: {
        add: true,
        edit: true,
        del: true,
        download: false,
        reset: true
      },
      crudMethod: { ...crudActivityGoodsInfo }
    })
  },
  data() {
    return {
      searchData: {
        goodsInfoChooseType: '1'
      },
      goodsInfoChooseTypeOptions: [
        { label: '商品名称', value: '1' },
        { label: '商品编号', value: '2' }
      ],
      ...CRUD,
      ...saleSiteRegion,
      currentBindGoodsInfos: [],
      goodsSearchLoad: false,
      remoteGoods: [],
      rg: _.cloneDeep(defaultRg),
      currentEditGoodsInfo: _.cloneDeep(defaultGoodsInfo),
      currentEditGoodsInfoOriginal: null,
      isAddDraw: true,
      pickerOptions: {
        shortcuts: shortcutsDateTime
      },
      permission: {
        add: ['admin', 'activityGoodsInfo:add'],
        edit: ['admin', 'activityGoodsInfo:edit'],
        del: ['admin', 'activityGoodsInfo:del']
      },
      rules: {},
      queryTypeOptions: [
        { key: 'activityGoodsInfoCode', display_name: '活动商品编码' },
        { key: 'goodsInfoCode', display_name: '商品编码' },
        { key: 'status', display_name: '活动状态' }
      ]
    }
  },
  created() {
  },
  methods: {
    // 预估售价
    getforecastSalePrice(forecastWeight, salePrice) {
      return new BigNumber(forecastWeight).times(salePrice).toString()
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      // 搜索参数格式化
      this.query.goodsName = this.searchData.goodsInfoChooseType === '1' ? this.query.goodsInfoChoose : '' // 商品名称
      this.query.goodsInfoCode = this.searchData.goodsInfoChooseType === '2' ? this.query.goodsInfoChoose : '' // 商品编号
      return true
    },
    // 时间变化
    changeFormTimerange(e) {
      this.$nextTick(() => {
        this.$forceUpdate()
      })
    },
    // 活动状态
    activityStatus(row) {
      switch (row.status) {
        case 1:
          return 'color: blue'
        case 2:
          return 'color: #FF7F18;'
        default:
          return 'color: #000000'
      }
    },
    formValidate() {
      const _self = this
      const form = _self.form
      if (_self.currentBindGoodsInfos === undefined ||
        _self.currentBindGoodsInfos === null ||
        _self.currentBindGoodsInfos.length === 0
      ) {
        _self.$message({
          message: '请输入商品编号/名称直接搜索添加商品',
          type: 'warning'
        })
        return false
      }
      if (form.salePrice === undefined ||
        form.salePrice === null ||
        form.salePrice === 0
      ) {
        _self.$message({
          message: '请填写活动销售单价',
          type: 'warning'
        })
        return false
      }
      if (form.priceLabel === undefined ||
        form.priceLabel === null ||
        form.priceLabel === ''
      ) {
        _self.$message({
          message: '请填写活动售价标签',
          type: 'warning'
        })
        return false
      }
      if (form.stock === undefined ||
        form.stock === null ||
        form.stock === 0
      ) {
        _self.$message({
          message: '请填写活动商品库存',
          type: 'warning'
        })
        return false
      }
      if (form.timerange === undefined ||
        form.timerange === null ||
        form.timerange.length !== 2
      ) {
        _self.$message({
          message: '请填写活动时间',
          type: 'warning'
        })
        return false
      }
      if (form.areaGoodsInfoCodeArr === undefined ||
        form.areaGoodsInfoCodeArr === null ||
        form.areaGoodsInfoCodeArr.length !== 2
      ) {
        _self.$message({
          message: '请选择投放站点',
          type: 'warning'
        })
        return false
      }
      return true
    },
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeSubmit](form) {
      const _self = this
      if (!_self.formValidate()) {
        return false
      }
      form.form.startTime = _self.form.timerange[0]
      form.form.endTime = _self.form.timerange[1]
      form.form.cityCode = _self.form.areaGoodsInfoCodeArr[1]
      return true
    },
    [CRUD.HOOK.beforeToAdd](form) {
      const _self = this
      _self.isAddDraw = true
    },
    [CRUD.HOOK.beforeToEdit](form) {
      const _self = this
      _self.isAddDraw = false
      crudGoodsInfo
        .detail({ goodsInfoId: form.form.goodsInfoId })
        .then(resolve => {
          _self.currentEditGoodsInfo = resolve
          _self.currentEditGoodsInfoOriginal = _.cloneDeep(resolve)
          _self.currentBindGoodsInfos.push(resolve)
          _self.remoteGoods.push(resolve)
        })
        .catch(e => {
          console.error(e)
        })
      if (_self.form.timerange === undefined) {
        _self.form.timerange = []
      }
      if (_self.form.areaGoodsInfoCodeArr === undefined) {
        _self.form.areaGoodsInfoCodeArr = []
      }
      _self.$set(_self.form, 'timerange', [form.form.startTime, form.form.endTime])
      // _self.form.timerange[0] = form.form.startTime
      // _self.form.timerange[1] = form.form.endTime
      // _self.form.areaGoodsInfoCodeArr[0] = 330000
      // _self.form.areaGoodsInfoCodeArr[1] = parseInt(form.form.cityCode)
      _self.$set(_self.form, 'areaGoodsInfoCodeArr', [710000, parseInt(form.form.cityCode)])
      return true
    },
    /**
     * 暂停
     */
    handleStop() {
      const _self = this
      _self.handleStart(2)
    },
    /**
     * 开始
     */
    handleStart(value) {
      const _self = this
      const title = value === 1 ? '开始' : '暂停'
      const title2 = value === 1 ? '' : '不'
      _self.$confirm(`${title}后，该商品将在活动时间${title2}内参与秒杀，是否确定？`, `${title}商品秒杀活动 ?`)
        .then(r => {
          const promises = []
          const length = _self.crud.selections.length
          for (let i = 0; i < length; i++) {
            promises[i] = new Promise((resolve, reject) => {
              const it = _self.crud.selections[i]
              const tmp = _.cloneDeep(it)
              tmp.status = value
              crudActivityGoodsInfo
                .edit(tmp)
                .then(r => {
                  it.status = value
                  resolve()
                })
                .catch(e => {
                  reject(e)
                })
            })
          }
          Promise.all(promises)
            .then(values => {
              _self.$message.success(`开始${values.length}活动成功`)
            })
            .catch(e => {
              _self.$message.error(`开始活动失败${e}`)
            })
        })
        .catch(e => {
        })
    },
    priceLabelInput(v) {
      console.log(v)
      const _self = this
      _self.rg.radioPriceLabel = 0
    },
    stockInputChange(currentValue, oldValue) {
      console.log('stockInputChange', currentValue, oldValue)
      const _self = this
      _self.rg.radioStock = 0
    },
    salesInputChange(currentValue, oldValue) {
      console.log('salesInputChange', currentValue, oldValue)
      const _self = this
      _self.rg.radioSales = 0
    },
    goodsSearchLoadRemoteMethod(query) {
      const _self = this
      if (query !== null) {
        _self.goodsSearchLoad = true
        const params = { size: 100000, page: 0 }
        if (/^\d+$/.test(query)) {
          params.goodsInfoCode = query
        } else {
          params.goodsName = query
        }
        crudGoodsInfo
          .get(params)
          .then(r => {
            console.log(r)
            _self.remoteGoods = r.content
          })
          .catch(e => {

          })
          .finally(() => {
            _self.goodsSearchLoad = false
          })
      } else {
        _self.remoteGoods = []
      }
    },
    formatPriceLabel(salePrice, forecastWeight, value) {
      return `约${salePrice * forecastWeight}元/${value}`
    },
    salePriceChange(currentValue, oldValue) {
      const _self = this
      console.log(currentValue, oldValue)
      _self.currentEditGoodsInfo.priceLabel = _self.formatPriceLabel(
        currentValue,
        _self.currentEditGoodsInfo.forecastWeight,
        _self.currentEditGoodsInfo.sellUnit
      )
    },
    drawerClose() {
      const _self = this
      _.keysIn(_self.currentEditGoodsInfoOriginal).forEach(it => {
        _self.currentEditGoodsInfoOriginal[it] = null
      })
      _.keysIn(_self.currentEditGoodsInfo).forEach(it => {
        _self.currentEditGoodsInfo[it] = null
      })
      _self.currentBindGoodsInfos = []
      _self.remoteGoods = []
      _.keysIn(_self.rg).forEach(it => {
        _self.rg[it] = 0
      })
    },
    currentBindGoodsInfosChange(e) {
      const _self = this
      console.log('currentBindGoodsInfosChange e', e)
      console.log('currentBindGoodsInfosChange _self.form', _self.form)
      const currentGoods = _.find(_self.remoteGoods, it => {
        return it.goodsInfoId === e[0]
      })
      if (currentGoods === undefined) {
        return
      }
      _.keysIn(_self.currentEditGoodsInfo).forEach(key => {
        _self.currentEditGoodsInfo[key] = currentGoods[key]
      })
      _.keysIn(_self.form).forEach(key => {
        _self.form[key] = currentGoods[key]
      })
    },
    radioPriceLabelChange(val) {
      console.log(val)
      const _self = this
      if (val === 1) {
        _self.crud.form.priceLabel = _self.currentEditGoodsInfoOriginal.priceLabel
      } else if (val === 2) {
        _self.crud.form.priceLabel = _self.currentEditGoodsInfoOriginal.salePrice
      }
    },
    radioStockChange(val) {
      const _self = this
      if (val === 1) {
        _self.crud.form.stock = _self.currentEditGoodsInfoOriginal.stock
      }
    },
    radioSalesChange(val) {
      const _self = this
      if (val === 1) {
        _self.crud.form.sales = -1
      }
    }
  }
}
</script>

<style scoped lang="scss">
.el-form-item--small .el-form-item__label {
  line-height: 32px;
  width: 115px;
}

// 商品描述样式
.goods_des {
  display: flex;
  text-align: left;
  .goods_image {
    width: 100px;
    height: 100px;
    margin-right: 10px;
  }
  .goods_name {
    word-break:break-all
  }
}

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

// 范围选择样式调整
.double-input {
  & ::v-deep .el-input__inner {
    border-radius: 0;
  }
  & ::v-deep > div:nth-child(2) input {
    border-right: 0;
  }
  & ::v-deep > div:nth-child(4) input {
    border-left: 0;
    border-top-right-radius: 4px;
    border-bottom-right-radius: 4px;
  }
  .search-data-item-label:nth-child(3)  {
    border-radius: 0 !important;
    border-left: 0 !important;
  }
}
</style>
