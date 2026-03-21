<template>
  <div class="app-container">
    <!--工具栏-->
    <div class="head-container">
      <div v-if="crud.props.searchToggle">
        <!-- 搜索 -->
        <div class="search-data">
          <div class="search-data-item">
            <el-input
              v-model="query.orderNumber"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.orderType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in orderTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item">
            <el-input
              v-model="query.goodsInfo"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.goodsInfoType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in goodsInfoTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">生成时间</div>
            <date-range-picker
              v-model="query.createTime"
              size="medium"
              class="date-picker"
              type="datetimerange"
              value-format="yyyy-MM-dd HH:mm:ss"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
            />
          </div>
          <div class="search-data-item">
            <el-input
              v-model="query.storeInfo"
              size="medium"
              placeholder="请输入"
              clearable
              @keyup.enter.native="crud.toQuery"
            >
              <el-select
                slot="prepend"
                v-model="searchData.storeType"
                size="medium"
                placeholder="请选择"
                style="width: 120px"
              >
                <el-option
                  v-for="item in storeTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-input>
          </div>

          <div class="search-data-item cp-item">
            <div class="search-data-item-label">理货单状态</div>
            <el-select
              v-model="query.status"
              clearable
              size="medium"
              placeholder="请选择"
              style="width: 150px"
            >
              <el-option
                v-for="item in dict.tally_sheet_status"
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
        <template slot="right">
         <!-- <el-button
            size="mini"
            type="primary"
            class="filter-item"
            @click="dialogDownLoadVisible = true"
          >导出</el-button>-->
         <!-- <el-button
            size="mini"
            type="primary"
            class="filter-item"
            :disabled="crud.selections.length === 0"
            @click="batchDelivery"
          >批量发货</el-button>-->
          <el-button
            size="mini"
            type="primary"
            class="filter-item"
            @click="dialogDatePickerVisible = true"
          >采购单导出</el-button>
          <el-button
            size="mini"
            type="primary"
            class="filter-item"
            @click="dialogJisuanDatePickerVisible = true"
          >结算单导出</el-button>
          <el-button
            size="mini"
            type="primary"
            class="filter-item"
            @click="dialogZhuangcheDatePickerVisible = true"
          >装车单导出</el-button>
          <el-button
            size="mini"
            type="primary"
            class="filter-item"
            @click="dialogGongyingshangDatePickerVisible = true"
          >供应商销售清单</el-button>
          <el-button
            size="mini"
            type="primary"
            class="filter-item"
            @click="dialogShopSheetDatePickerVisible = true"
          >门店采购清单</el-button>
          <!--<el-button
            size="mini"
            type="primary"
            class="filter-item"
            @click="dialogPrintTimeVisible = true"
          >打印不干胶</el-button>-->
        </template>
      </crudOperation>
      <!--表格渲染-->
      <el-table ref="table" v-loading="crud.loading" :data="crud.data" size="small" style="width: 100%;" @selection-change="crud.selectionChangeHandler">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="tallySheetCode" label="理货单编码" align="center" />
        <el-table-column prop="goodsAllCount" label="商品数量" align="center" />
        <el-table-column label="配送信息" width="120" align="center">
          <template slot-scope="{row}">
            {{ row.deliveryName }}<br>
            {{ row.deliveryPhone }}
          </template>
        </el-table-column>
        <el-table-column label="门店/联系人" width="120" align="center">
          <template slot-scope="{row}">
            {{ row.storeName }}<br>
            {{ row.storeContactName }}<br>
            {{ row.storeContactPhone }}
          </template>
        </el-table-column>
        <el-table-column prop="deliverMemo" label="送货标识" align="center" >
          <template slot-scope="{row}">
            {{ row.deliverMemo }}
          </template>
        </el-table-column>
        <el-table-column prop="forecastRealPayAmount" label="商品已付" align="center">
          <template slot-scope="{row}">
            ¥{{ row.forecastRealPayAmount }}
          </template>
        </el-table-column>
       <!-- <el-table-column prop="actualRealPayAmount" label="商品实付" align="center">
          <template slot-scope="{row}">
            ¥{{ row.actualRealPayAmount }}
          </template>
        </el-table-column>-->
        <el-table-column prop="status" label="理货单状态" align="center">
          <template slot-scope="scope">
            {{ dict.label.tally_sheet_status[scope.row.status] }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="生成时间" align="center" />
        <el-table-column v-if="checkPer(['admin','tallySheet:edit','tallySheet:del'])" label="操作" width="150px" align="center">
          <template slot-scope="{row}">
            <el-button type="text" @click="detail(row)">详情</el-button>
           <!-- <el-button
              v-if="(row.status === 4 || row.status === 6 ) && (row.actualFreightAmount > row.needFreightAmount)&&(row.refundFreightAmountStatus === 1)"
              type="text"
              @click="refundFreight(row)"
            >退运费</el-button>-->
          </template>
        </el-table-column>
      </el-table>
      <!--分页组件-->
      <pagination />
      <!-- 采购单导出日期选择 -->
      <el-dialog title="选择采购单的日期" :visible.sync="dialogDatePickerVisible" width="20%">
        <el-date-picker
          v-model="exportTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择日期"
        />
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogDatePickerVisible = false">取 消</el-button>
          <el-button type="primary" :disabled="exportTime === ''" @click="exportPurchaseOrder">确 定</el-button>
        </div>
      </el-dialog>
      <el-dialog title="选择结算单的日期" :visible.sync="dialogJisuanDatePickerVisible" width="20%">
        <el-date-picker
          v-model="exportTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择日期"
        />
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogJisuanDatePickerVisible = false">取 消</el-button>
          <el-button type="primary" :disabled="exportTime === ''" @click="exportJiSuanPurchaseOrder">确 定</el-button>
        </div>
      </el-dialog>
      <!-- 装车单日期选择 -->
      <el-dialog title="选择装车单的日期" :visible.sync="dialogZhuangcheDatePickerVisible" width="20%">
        <el-form >
        <el-form-item label="装车单日期：" >
          <el-date-picker
            v-model="exportTime"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
          />
        </el-form-item>
        <el-form-item label="包含的送货标识" >
          <el-input
            v-model="deliverMemo"
            size="medium"
            placeholder="请输入包含的送货标识"
            clearable
          />
        </el-form-item>
        </el-form>

        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogZhuangcheDatePickerVisible = false">取 消</el-button>
          <el-button type="primary" :disabled="exportTime === ''" @click="exportZhuangcheOrder">确 定</el-button>
        </div>
      </el-dialog>
      <!-- 供应商清单选择 -->
      <el-dialog title="选择查询的日期起止" :visible.sync="dialogGongyingshangDatePickerVisible" width="35%">
        <el-form >
          <div class="search-data-item cp-item">
            <div class="search-data-item-label">查询时间</div>
            <date-range-picker
              v-model="exportTime"
              size="medium"
              class="date-picker"
              type="datetimerange"
              value-format="yyyy-MM-dd HH:mm:ss"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
            />
          </div>
          <el-form-item
            label="供应商"
            required
          >
            <el-select
              v-model="supplierCodeInfo"
              ref = "supSelected"
              style="width: 370px;"
              clearable
              filterable
              placeholder="请选择"
              @change="selectSupplier"
            >
              <el-option
                v-for="item in supplierCode"
                :key="item.supplierCode"
                :label="item.supplierName"
                :value="item.supplierCode"
              />
            </el-select>
          </el-form-item>
        </el-form>

        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogGongyingshangDatePickerVisible = false">取 消</el-button>
          <el-button type="primary" :disabled="exportTime === ''" @click="exportSupplierSheet">确 定</el-button>
        </div>
      </el-dialog>
      <!--门店采购订单查询 -->
      <el-dialog title="选择查询的日期起止" :visible.sync="dialogShopSheetDatePickerVisible" width="35%">
        <el-form >
          <div class="search-data-item cp-item">
            <el-form-item
              label="查询时间"
              required
            >
            <date-range-picker
              v-model="exportTime"
              style="width: 370px;"
              class="date-picker"
              type="datetimerange"
              value-format="yyyy-MM-dd HH:mm:ss"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
            />
            </el-form-item>
          </div>
          <el-form-item
            label="门店名称"
          >
            <el-select
              v-model="storeInfoCode"
              ref = "supSelected"
              style="width: 370px;"
              clearable
              filterable
              placeholder="请选择"
              @change="selectSupplier"
            >
              <el-option
                v-for="item in storeInfoList"
                :key="item.storeInfoCode"
                :label="item.storeName"
                :value="item.storeInfoCode"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="线路标识" >
            <el-input
              style="width: 370px;"
              v-model="deliverMemo"
              placeholder="请输入线路标识"
              clearable
            />
          </el-form-item>
        </el-form>

        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogShopSheetDatePickerVisible = false">取 消</el-button>
          <el-button type="primary" :disabled="exportTime === ''" @click="exportShopSheet">确 定</el-button>
        </div>
      </el-dialog>
      <!-- 打印不干胶出日期选择 -->
      <el-dialog title="选择打印不干胶日期" :visible.sync="dialogPrintTimeVisible" width="20%">
        <el-date-picker
          v-model="printTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择日期"
        />
        <el-select
          v-model="machineCode"
          clearable
          placeholder="请选择机器"
          style="width: 220px;margin-top: 20px;"
        >
          <el-option
            v-for="item in machineOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogPrintTimeVisible = false">取 消</el-button>
          <el-button type="primary" :disabled="printTime === ''" @click="handlePrint">确 定</el-button>
        </div>
      </el-dialog>
      <!-- 导出zip文件 -->
      <el-dialog title="选择日期" :visible.sync="dialogDownLoadVisible" width="20%">
        <el-date-picker
          v-model="downloadTime"
          type="date"
          value-format="yyyy-MM-dd"
          placeholder="选择日期"
        />
        <div slot="footer" class="dialog-footer">
          <el-button @click="dialogDownLoadVisible = false">取 消</el-button>
          <el-button type="primary" :disabled="downloadTime === ''" @click="downloadOrder">确 定</el-button>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script>
import { downloadFile, downloadFileAndName } from '@/utils/index'
import crudOrderInfo from '@/api/order/orderInfo'
import crudTallySheet from '@/api/order/tallySheet'
import CRUD, { presenter, header, form, crud } from '@crud/crud'
import rrOperation from '@crud/RR.operation'
import crudOperation from '@crud/CRUD.operation'
import pagination from '@crud/Pagination'
import crudSupplier from '@/api/supplierInfo'
import crudShop from '@/api/store/storeInfo'
import DateRangePicker from '@/components/DateRangePicker'
import supplierInfo from "../../../api/supplierInfo";

const defaultForm = { tallySheetId: null, tallySheetCode: null, merchantInfoCode: null, storeInfoCode: null, storeName: null, storeContactName: null, storeContactPhone: null, deliveryAddress: null, deliveryAddressLon: null, deliveryAddressLat: null, deliveryPhone: null, deliveryName: null, payType: null, forecastOrderAmount: null, needOrderAmount: null, actualOrderAmount: null, forecastDiscountAmount: null, actualDiscountAmount: null, needFreightAmount: null, refundFreightAmount: null, actualFreightAmount: null, ext: null, remark: null, status: null, checkTime: null, deliveryTime: null, completeTime: null, createTime: null, updateTime: null, cityCode: null }
export default {
  name: 'TallySheet',
  components: { pagination, crudOperation, rrOperation, DateRangePicker },
  mixins: [presenter(), header(), form(defaultForm), crud()],
  dicts: ['tally_sheet_status'],
  cruds() {
    //下面的sort tallySheetId,desc 不起作用，是在服务器端直接排序好的。
    return CRUD({ title: '理货单', url: 'api/tallySheet', idField: 'tallySheetId', sort: 'tallySheetId,desc', crudMethod: { ...crudTallySheet },
      optShow: {
        add: false,
        edit: false,
        del: false,
        download: false,
        reset: true
      }
    })
  },
  data() {
    return {
      dialogDownLoadVisible: false, // 导出
      downloadTime: '', // 导出日期
      dialogDatePickerVisible: false, // 采购单日期选择
      dialogJisuanDatePickerVisible: false, // 采购单日期选择
      dialogZhuangcheDatePickerVisible: false, // 采购单日期选择
      dialogGongyingshangDatePickerVisible: false, // 供应商日期选择
      dialogShopSheetDatePickerVisible: false, // 门店采购清单
      exportTime: '', // 采购单日期
      deliverMemo:'', //送货标识
      machineCode: '', // 采购单机器
      dialogPrintTimeVisible: false, // 打印不干胶
      printTime: '', // 打印不干胶日期
      searchData: {
        orderType: '1',
        goodsInfoType: '1',
        storeType: '1',
        userInfoType: '1',
        driverInfoType: '1'
      },
      supplierCodeInfo:'',
      supplierCode: [

      ],
      storeInfoCode:'',
      storeInfoList: [

      ],
      machineOptions: [
        { label: '西安站', value: 'KM118MW22450039' }
        //{ label: '咸阳站', value: 'KM118MW21430137' }
      ], // 机器选择
      cityOptions: [
        { label: this.GLOBAL.defaultSecondCityName, value: this.GLOBAL.defaultSecondCityCode },
        { label: this.GLOBAL.defaultFirstCityName, value: this.GLOBAL.defaultFirstCityCode }
      ],
      orderTypeOptions: [
        { label: '订单编号', value: '1' },
        { label: '理货单编号', value: '2' }
      ],
      goodsInfoTypeOptions: [
        { label: '商品名称', value: '1' },
        { label: '商品编号', value: '2' }
      ],
      storeTypeOptions: [
        { label: '门店名称', value: '1' },
        { label: '门店编号', value: '2' }
      ],
      userInfoTypeOptions: [
        { label: '登录账号', value: '1' },
        { label: '商户编号', value: '2' },
        { label: '用户编号', value: '3' },
        { label: '收货人姓名', value: '4' },
        { label: '收货人联系方式', value: '5' }
      ],
      driverInfoTypeOptions: [
        { label: '司机姓名', value: '1' },
        { label: '司机手机号', value: '2' }
      ],
      permission: {
        add: ['admin', 'tallySheet:add'],
        edit: ['admin', 'tallySheet:edit'],
        del: ['admin', 'tallySheet:del']
      },
      rules: {
      },
      queryTypeOptions: [
        { key: 'tallySheetCode', display_name: '理货单编码' },
        { key: 'merchantInfoCode', display_name: '商户编号' },
        { key: 'storeInfoCode', display_name: '门店编号' },
        { key: 'storeName', display_name: '门店' },
        { key: 'storeContactName', display_name: '联系人名字' },
        { key: 'storeContactPhone', display_name: '联系人电话' },
        { key: 'deliveryPhone', display_name: '送货人电话' },
        { key: 'deliveryName', display_name: '送货人' },
        { key: 'status', display_name: '理货单状态' }
      ]
    }
  },
  created() {
        const _self = this
        _self.loadSupplierList();
        _self.loadStoreInfoList();
  },
  methods: {
    // 钩子：在获取表格数据之前执行，false 则代表不获取数据
    [CRUD.HOOK.beforeRefresh]() {
      this.query.orderNo = this.searchData.orderType === '1' ? this.query.orderNumber : '' // 订单编号
      this.query.tallySheetCode = this.searchData.orderType === '2' ? this.query.orderNumber : '' // 理货单编号
      this.query.goodsInfoName = this.searchData.goodsInfoType === '1' ? this.query.goodsInfo : '' // 商品名称
      this.query.goodsInfoCode = this.searchData.goodsInfoType === '2' ? this.query.goodsInfo : '' // 商品编号
      this.query.storeInfoName = this.searchData.storeType === '1' ? this.query.storeInfo : '' // 门店名称
      this.query.storeInfoCode = this.searchData.storeType === '2' ? this.query.storeInfo : '' // 门店编号
      this.query.loginAccount = this.searchData.userInfoType === '1' ? this.query.userInfo : '' // 登录账号
      this.query.merchantInfoCode = this.searchData.userInfoType === '2' ? this.query.userInfo : '' // 商户编号
      this.query.merchantInfoCode = this.searchData.userInfoType === '3' ? this.query.userInfo : '' // 用户编号
      this.query.contactName = this.searchData.userInfoType === '4' ? this.query.userInfo : '' // 收货人姓名
      this.query.contactPhone = this.searchData.userInfoType === '5' ? this.query.userInfo : '' // 收货人联系方式
      this.query.deliveryName = this.searchData.driverInfoType === '1' ? this.query.driverInfo : '' // 司机姓名
      this.query.deliveryPhone = this.searchData.driverInfoType === '2' ? this.query.driverInfo : '' // 司机手机号
      return true
    },
    // 批量发货
    batchDelivery() {
      this.$confirm('只可批量操作已校核的理货单，是否确认将已校核的理货单调整为批量发货？', '批量发货', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        const shelfStatus = this.crud.selections.every(val => val.status === 2)
        if (shelfStatus) {
          const ids = []
          this.crud.selections.forEach(val => ids.push(val.tallySheetId))
          crudTallySheet.batchDelivery(ids).then(() => {
            this.$message({
              type: 'success',
              message: '批量发货成功'
            })
            this.crud.toQuery()
          })
        } else {
          this.$message({
            type: 'error',
            message: '要全为已校核的理货单才可批量发货'
          })
        }
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消发货'
        })
      })
    },
   selectSupplier(value){
     this.$forceUpdate();
    // console.log("value=",value);
     this.supplierCodeInfo = value;
   },
    // 采购单导出
    exportPurchaseOrder() {
      const params = {
        exportTime: this.exportTime
      }
      crudOrderInfo.exportPurchaseOrder(params).then((res) => {
        downloadFileAndName(res, this.exportTime + '-采购单', 'xlsx')
      }).catch(() => {})
    },
    // 结算单导出
    exportJiSuanPurchaseOrder() {
      const params = {
        exportTime: this.exportTime
      }
      crudOrderInfo.exportJiSuanPurchaseOrder(params).then((res) => {
        downloadFileAndName(res, this.exportTime + '-结算单', 'xlsx')
      }).catch(() => {})
    },

    // 装车单导出
    exportZhuangcheOrder() {
      const params = {
        exportTime: this.exportTime,
        deliverMemo: this.deliverMemo
      }
      crudOrderInfo.exportZhuangcheOrder(params).then((res) => {
        downloadFileAndName(res, this.exportTime + '-装车单', 'xlsx')
      }).catch(() => {})
    },
     // 供应商清单导出
     exportSupplierSheet() {
        const params = {
            exportTime: this.exportTime,
            supplierCodeInfo: this.supplierCodeInfo
        }
        console.log("params",params);
        crudOrderInfo.exportSupplierSheet(params).then((res) => {
            downloadFileAndName(res, '供应商清单', 'xlsx')
        }).catch(() => {})
    },
    // 门店采购清单导出
    exportShopSheet() {
        const params = {
            exportTime: this.exportTime,
            storeInfoCode: this.storeInfoCode,
            deliverMemo: this.deliverMemo
        }
        console.log("params",params);
        crudOrderInfo.exportShopSheet(params).then((res) => {
            downloadFileAndName(res, '门店采购清单', 'xlsx')
        }).catch(() => {})
    },
    /**
       * 请求接口供应商列表
       */
    loadSupplierList() {
         const _self = this;
        //console.log("_self",_self);
         crudSupplier.allList().then(res => {
         _self.supplierCode = res.content;
           // console.log("here supplierCode= ",_self.supplierCode);
          })
    },
    /**
     * 请求接口供应商列表
     */
    loadStoreInfoList() {
        const _self = this;
        //console.log("_self",_self);
        crudShop.allList().then(res => {
            _self.storeInfoList = res.content;
             console.log("here storeInfoList= ",_self.storeInfoList);
        })
    },
    // 打印不干胶
    handlePrint() {
      const data = {
        generateDate: this.printTime,
        machineCode: this.machineCode
      }
      crudTallySheet.getPrint(data).then(res => {
        this.$message({
          type: 'success',
          message: '打印成功'
        })
        this.dialogPrintTimeVisible = false
      })
    },
    // 导出
    downloadOrder() {
      const params = {
        exportTime: this.downloadTime
      }
      crudTallySheet.tallySheetPackageExport(params).then((res) => {
        downloadFile(res, '理货单', 'zip')
      }).catch(() => {})
    },
    // 详情
    detail(row) {
      this.$router.push({
        path: '/order/tallySheet/detail',
        query: {
          tallySheetId: row.tallySheetId
        }
      })
    },
    // 退运费
    refundFreight(row) {
      const freightAmount = row.actualFreightAmount - row.needFreightAmount
      this.$confirm(`当前可退¥${freightAmount}运费，是否确认退回`, '退运费', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        crudTallySheet.refundFreight(row.tallySheetId).then(() => {
          this.$message({
            type: 'success',
            message: '退除运费成功'
          })
        })
      }).catch(() => {
        this.$message({
          type: 'info',
          message: '已取消退运费'
        })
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
