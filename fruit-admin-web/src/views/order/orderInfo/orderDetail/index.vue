<template>
  <div class="app-container">
    <!-- 头部标题 -->
    <div class="header-title">
      <div class="title-left-box">
        <h1 style="display:inline-block">订单详情</h1>
        <span :style="statusColor">({{ dict.label.order_info_status[orderDetailInfo.status] }})</span>
      </div>
      <div class="title-right-box">
        <el-button v-if="orderDetailInfo.tallySheetCode !== ''" type="primary" @click="goTallySheetDetail">理货单</el-button>
      </div>
    </div>
    <!-- 头部内容 -->
    <div class="header-content">
      <div class="left-content-box">
        <div class="spacing">订单编号：{{ orderDetailInfo.orderNo }}
          <el-tooltip class="item" effect="dark" placement="top">
            <el-button type="text">更多</el-button>
            <div slot="content">交易单号：{{ orderDetailInfo.outTradeNo }}<br>门店编号：{{ orderDetailInfo.storeInfoCode }}</div>
          </el-tooltip>
        </div>
        <div class="spacing">下单时间：{{ orderDetailInfo.createTime }}</div>
        <div class="tally-sheet-remark spacing">订单备注：
          {{ orderDetailInfo.backgroundRemark }}
          <el-button type="text" icon="el-icon-edit" @click="dialogFormRemarkVisible = true" />
        </div>
      </div>
      <div class="right-content-box">
        <el-steps :active="activeStatus" align-center>
          <el-step title="买家下单" :description="orderDetailInfo.allocateDriverTime" />
          <el-step v-if="orderDetailInfo.status === 6" title="已取消" />
          <template v-else>
            <el-step title="分配司机" :description="orderDetailInfo.checkTime" />
            <el-step title="司机送货" :description="orderDetailInfo.deliveryTime" />
            <el-step title="交易成功" :description="orderDetailInfo.completeTime" />
          </template>

        </el-steps>
      </div>
    </div>
    <!-- 中间内容 -->
    <div class="middle-content">
      <div class="middle-content-box">
        <div class="middle-content-title">收货人信息</div>
        <div class="label-item">收货门店：{{ orderDetailInfo.storeInfoName }}</div>
        <div class="label-item">联系人：{{ orderDetailInfo.contactName }}</div>
        <div class="label-item">联系方式：{{ orderDetailInfo.contactPhone }}</div>
        <div class="label-item">收货地址：
          {{ orderDetailInfo.province + orderDetailInfo.city+ orderDetailInfo.region + orderDetailInfo.address }}
        </div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title">配送信息</div>
        <div class="label-item">送货人：{{ orderDetailInfo.deliveryName }}</div>
        <div class="label-item">手机号：{{ orderDetailInfo.deliveryPhone }}</div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title">付款信息</div>
        <div class="label-item">付款方式：{{ new Map([['wechat', '微信支付'], ['alipay', '支付宝'], ['offline', '线下支付']]).get(orderDetailInfo.payType) }}</div>
        <div class="label-item">实付：¥{{ orderDetailInfo.freightAmount }}</div>
        <div class="label-item">支付时间：{{ orderDetailInfo.payTime }}</div>
        <div class="label-item">商品应付：¥{{ orderDetailInfo.realPayAmount }}</div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title">买家信息</div>
        <div class="label-item">登录账号：{{ orderDetailInfo.loginAccount }}</div>
        <div class="label-item">买家备注：{{ orderDetailInfo.remark }}</div>
      </div>
    </div>
    <!-- 表格 -->
    <el-table
      ref="table"
      border
      size="small"
      :data="orderDetailInfo.goodsInfoList"
      style="width: 100%;margin-bottom: 20px;"
      :span-method="arraySpanMethod"
    >
      <el-table-column label="商品名称" align="left" width="300">
        <template slot-scope="{row}">
          <div class="goods_des">
            <img :src="row.goodsImg" class="goods_image">
            <div>
              <div class="goods_name">{{ row.goodsName }}</div>
              <div class="goods_weight">{{ row.specification }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="数量" align="center">
        <template slot-scope="{row}">
          {{ row.goodsNum + row.sellUnit }}
        </template>
      </el-table-column>
      <el-table-column label="售价小计" align="center">
        <template slot-scope="{row}">
          ¥{{ row.forecastTotalAmount }}
        </template>
      </el-table-column>
      <el-table-column label="商品优惠" align="center">
        <template slot-scope="{row}">
          ¥{{ row.forecastDiscountAmount }}
        </template>
      </el-table-column>
      <el-table-column label="商品应付" align="center">
        ¥{{ orderDetailInfo.realPayAmount }}
      </el-table-column>
      <el-table-column label="配送状态" align="center">
        {{ dict.label.order_info_status[orderDetailInfo.status] }}
      </el-table-column>
      <el-table-column label="售后" align="center">
        <template slot-scope="{row}">
          <el-button type="text" @click="activeRefund(row)">售后退款</el-button>
        </template>
      </el-table-column>
    </el-table>
    <!-- 底部结算 -->
    <div class="bottom-content">
      <div class="goods-info">
        <div>商品总价：</div>
        <div>{{ '¥'+ orderDetailInfo.orderAmount }}</div>
      </div>
      <div class="goods-info" style="margin-bottom: 20px">
        <div>商品优惠：</div>
        <div style="color: red">{{ '¥' + orderDetailInfo.discountAmount }}</div>
      </div>
      <div class="goods-info pay">
        <div>商品应付：</div>
        <div>{{ '¥' + orderDetailInfo.realPayAmount }}</div>
      </div>
      <!--<div style="color:red">以上均为预估值，实际请以校正后的理货单为准</div>-->
      <hr>
      <div class="goods-info">
        <div>实付：</div>
        <div>{{ '¥' + orderDetailInfo.realPayAmount }}</div>
      </div>
    </div>
    <div style="clear:both" />
    <!-- 订单备注 -->
    <el-dialog title="订单备注" :visible.sync="dialogFormRemarkVisible">
      <el-form ref="form" :model="orderDetailInfo" label-width="120px" :rules="rules">
        <el-form-item label="备注内容:" prop="backgroundRemark">
          <el-input v-model="orderDetailInfo.backgroundRemark" placeholder="填写顾客线下提出的要求/备注" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancelOrderRemark">取 消</el-button>
        <el-button type="primary" @click="submitOrderRemark">确 定</el-button>
      </div>
    </el-dialog>
    <!-- 售后退款 -->
    <el-dialog title="售后退款" :visible.sync="dialogActiveRefundVisible" width="60%">
      <el-form ref="formActiveRefund" :model="activeRefundItem" label-width="120px" :rules="rulesActiveRefund">
        <el-form-item label="商品名称:">
          <div>{{ activeRefundItem.goodsName }}</div>
        </el-form-item>
        <el-form-item label="退货数量:" prop="goodsNum">
          <el-input-number v-model="activeRefundItem.goodsNum" :min=1 :max=maxRefundGoodsNum >
            <template slot="append">{{ activeRefundItem.sellUnit }}</template>
          </el-input-number>
        </el-form-item>
        <el-form-item label="预估商品合计:">
          <div>{{ activeRefundItem.salePrice+'元/' + activeRefundItem.sellUnit }}</div>
        </el-form-item>
        <el-form-item label="售后方式:" prop="type">
          <el-select v-model="activeRefundItem.type" placeholder="请选择">
            <el-option
              v-for="item in dict.order_after_sale_type"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="退款原因:" prop="refundReason">
          <el-input v-model="activeRefundItem.refundReason" placeholder="请输入退款原因" />
        </el-form-item>
        <el-form-item label="图片信息(最多3张):">
          <el-upload
            ref="upload"
            action
            :limit="3"
            accept="image/jpeg,image/png"
            list-type="picture-card"
            :http-request="handlePicUpload"
          >
            <i slot="default" class="el-icon-plus" />
            <div slot="file" slot-scope="{file}">
              <el-image
                style="width: 146px;height: 146px"
                class="el-upload-list__item-thumbnail"
                :src="file.url"
              />
              <span class="el-upload-list__item-actions">
                <span
                  v-if="!disabled"
                  class="el-upload-list__item-delete"
                  @click="handlePicRemove(file)"
                >
                  <i class="el-icon-delete" />
                </span>
              </span>
            </div>
          </el-upload>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogActiveRefundVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitActiveRefund">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import crudOrderInfo from '@/api/order/orderInfo'
import { uploadImageToLocal } from '@/api/oss/ossApi'
export default {
  name: 'OrderDetail',
  dicts: ['order_info_status', 'order_after_sale_type'],
  data() {
    return {
      disabled: false,
      maxRefundGoodsNum:0,
      formFileUrlList: [], // 上传图片地址列表
      dialogFormRemarkVisible: false, // 订单备注
      dialogActiveRefundVisible: false, // 售后退款
      activeRefundItem: {}, // 售后退款商品
      orderDetailInfo: {}, // 订单详情
      dataform: {},
      rules: {
        remark: [
          { required: true, message: '请填写备注内容', trigger: 'blur' }
        ]
      },
      rulesActiveRefund: {
        goodsNum: [
          { required: true, message: '请填写退货数量', trigger: 'blur' }
        ],
        type: [
          { required: true, message: '请填选择售后方式', trigger: 'blur' }
        ],
        refundReason: [
          { required: true, message: '请填写退款原因', trigger: 'blur' }
        ]

      }
    }
  },
  computed: {
    statusColor() {
      switch (this.orderDetailInfo.status) {
        case 1:
          return 'color: #FF7F18;'
        case 2:
          return 'color: #1890FF;'
        case 3:
          return 'color: #1842FF;'
        case 4:
          return 'color: #13CCA0;'
        case 5:
          return 'color: #13CCA0;'
        case 6:
          return 'color: #FF0000'
        default:
          return 'color: #333333;'
      }
    },
    activeStatus() {
      switch (this.orderDetailInfo.status) {
        case 1:
          return 1
        case 2:
          return 1
        case 3:
          return 1
        case 4:
          return 2
        case 5:
          return 4
        case 6:
          return 2
        case 7:
          return 2
        case 8:
          return 3
        default:
          return 1
      }
    }
  },
  created() {
    this.getOrderDetail()
  },
  methods: {
    // 图片上传到本地
    handlePicUpload(file) {
      uploadImageToLocal(file.file).then(res => {
        this.formFileUrlList.push(res)
        this.activeRefundItem.refundImgs = this.formFileUrlList.join(',')
      }).catch(e => {
        console.error(e)
      })
    },
    // 移除图片
    handlePicRemove(file) {
      const uploadFiles = this.$refs['upload'].uploadFiles
      if (uploadFiles !== null) {
        uploadFiles.map((v, i) => {
          if (v.uid === file.uid) {
            uploadFiles.splice(i, 1)
          }
        })
      }
    },
    // 合并列
    arraySpanMethod({ row, column, rowIndex, columnIndex }) {
      const rowArray = [4, 5]
      if (rowIndex === 0) {
        if (rowArray.includes(columnIndex)) {
          return [20, 1]
        }
      } else {
        if (rowArray.includes(columnIndex)) {
          return [0, 0]
        }
      }
    },
    // 订单详情数据
    async getOrderDetail() {
      // id跳转
      this.$route.query.orderInfoId && (this.orderDetailInfo = await crudOrderInfo.getOrderDetail({
        orderInfoId: this.$route.query.orderInfoId
      }))
      // code跳转
      this.$route.query.orderInfoCode && (this.orderDetailInfo = await crudOrderInfo.getDetailByCode({
        orderInfoCode: this.$route.query.orderInfoCode
      }))
    },
    // 理货单跳转
    goTallySheetDetail() {
      this.$router.push({
        path: '/order/tallySheet/detail',
        query: {
          tallySheetCode: this.orderDetailInfo.tallySheetCode
        }
      })
    },
    // 订单备注
    submitOrderRemark() {
      this.$refs['form'].validate((valid) => {
        if (valid) {
          const data = {
            orderNo: this.orderDetailInfo.orderNo,
            orderInfoId: this.orderDetailInfo.orderInfoId,
            backgroundRemark: this.orderDetailInfo.backgroundRemark
          }
          crudOrderInfo.putOrderRemark(data).then((res) => {
            this.$message({
              message: '备注成功',
              type: 'success'
            })
            this.dialogFormRemarkVisible = false
            this.getOrderDetail()
          })
        } else {
          this.$message({
            message: '请填写备注内容',
            type: 'warning'
          })
          return false
        }
      })
    },
    // 取消订单备注
    cancelOrderRemark() {
      this.dialogFormRemarkVisible = false
      this.getOrderDetail()
    },
    // 售后退款
    activeRefund(row) {
      this.dialogActiveRefundVisible = true
      this.activeRefundItem = row
      this.maxRefundGoodsNum = row.goodsNum;
      this.$set(this.activeRefundItem, 'refundImgs', '')
      this.$set(this.activeRefundItem, 'type', null)
      this.$set(this.activeRefundItem, 'refundReason', '')
    },
    // 提交售后退款
    submitActiveRefund() {
      const data = {
        goodsInfoCode: this.activeRefundItem.goodsInfoCode,
        orderGoodsId: this.activeRefundItem.orderGoodsId,
        orderNo: this.activeRefundItem.orderNo,
        refundNum: this.activeRefundItem.goodsNum,

        refundImgs: this.activeRefundItem.refundImgs,
        type: this.activeRefundItem.type,
        refundReason: this.activeRefundItem.refundReason
      }
      crudOrderInfo.activeRefund(data).then(res => {
        this.$message({
          message: '退款成功',
          type: 'success'
        })
        this.dialogActiveRefundVisible = false;
        this.getOrderDetail()
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.header-title {
  display: flex;
  .title-left-box {
    flex: 1;
  }
  .title-right-box {
    flex: 1;
    display: flex;
    justify-content: flex-end;
    align-items: center;
  }
}
.header-content {
  display: flex;
  color: #333333;
  font-weight: 400;
  font-style: normal;
  font-size: 14px;
  margin-bottom: 20px;
  .left-content-box {
    flex: 1;
    border-right: 1px solid #f2f2f2;
    border-bottom: 1px solid #f2f2f2;
    .spacing {
      margin-bottom: 20px;
    }
  }
  .right-content-box {
    flex: 1;
    border-bottom: 1px solid #f2f2f2;
  }
}
.middle-content {
  display: flex;
  background-color: rgba(247, 247, 247, 1);
  padding: 20px;
  margin-bottom: 20px;
  .middle-content-box {
    flex: 1;
    .middle-content-title {
      font-weight: 500;
      font-size: 18px;
      margin-bottom: 20px;
      height: 20px;
    }
    .label-item {
      font-weight: 400;
      font-size: 14px;
      margin-bottom: 10px;
    }
  }
}
.bottom-content {
  float: right;
  font-weight: 400;
  font-size: 14px;
  width: 300px;
  .goods-info {
    display: flex;
    justify-content: space-between;
    margin-bottom: 15px;
  }
  .pay {
    font-weight: 500;
  }
}

// 商品名称
.goods_des {
  display: flex;
  .goods_image {
    width: 60px;
    height: 60px;
    margin-right: 5px;
  }
}
</style>
