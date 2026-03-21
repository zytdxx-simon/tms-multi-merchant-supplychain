<template>
  <div class="app-container">
    <!-- 头部标题 -->
    <div class="header-title">
      <h1 style="display:inline-block">售后详情</h1>
      <span style="color: #1890FF;">({{ dict.label.order_after_sale_status[orderAfterSaleDetailInfo.status] }})</span>
    </div>
    <!-- 头部内容 -->
    <div class="header-content">
      <div class="left-content-box">
        <div class="spacing">售后编号：{{ orderAfterSaleDetailInfo.orderAfterSaleCode }}</div>
        <div class="spacing">预估退款金额：¥{{ orderAfterSaleDetailInfo.forecastRefundMoney }}</div>
        <div class="tally-sheet-remark spacing">退款原因：{{ orderAfterSaleDetailInfo.refundReason }}</div>
      </div>
      <div class="right-content-box">
        <div class="spacing">图片佐证：
          <img :src="orderAfterSaleDetailInfo.refundImgs" class="goods_image">
        </div>
      </div>
    </div>
    <!-- 中间内容 -->
    <div class="middle-content">
      <div class="middle-content-box">
        <div class="middle-content-title">售后商品</div>
        <div class="label-item" style="display:flex;">
          <img :src="orderAfterSaleDetailInfo.goodsImg" class="goods_image">
          <div>
            <div>{{ orderAfterSaleDetailInfo.goodsName }}</div>
            <div>{{ orderAfterSaleDetailInfo.specification }}</div>
          </div>
        </div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title">售后信息</div>
        <div class="label-item">售后方式：{{ dict.label.order_after_sale_type[orderAfterSaleDetailInfo.type] }}</div>
        <div class="label-item">预估退款金额：
          <span style="color:red;">¥{{ orderAfterSaleDetailInfo.forecastRefundMoney }}</span>
        </div>
        <div class="label-item">联系方式：{{ orderAfterSaleDetailInfo.phone }}</div>
        <div class="label-item">退款时间：{{ orderAfterSaleDetailInfo.refundTime }}</div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title">购买信息</div>
        <div class="label-item">商品预估售价：
          <span style="color:red;">¥{{ orderAfterSaleDetailInfo.salePrice + ' x' + orderAfterSaleDetailInfo.goodsNum + orderAfterSaleDetailInfo.sellUnit }}</span>
        </div>
        <div class="label-item">商品预估应付：
          <span style="color:red;">¥{{ orderAfterSaleDetailInfo.forecastRealPayAmount }}</span>
        </div>
        <div class="label-item">订单编号：
          <el-button type="text">{{ orderAfterSaleDetailInfo.orderNo }}</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import crudOrderAfterSale from '@/api/order/orderAfterSale'
export default {
  name: 'OrderAfterSaleDetail',
  dicts: ['order_after_sale_type', 'order_after_sale_status'],
  data() {
    return {
      orderAfterSaleDetailInfo: {}// 售后详情
    }
  },
  created() {
    this.getorderAfterSale()
  },
  methods: {
    // 售后详情
    async getorderAfterSale() {
      const params = {
        orderAfterSaleId: this.$route.query.orderAfterSaleId
      }
      this.orderAfterSaleDetailInfo = await crudOrderAfterSale.getorderAfterSale(params)
    }
  }
}
</script>

<style lang="scss" scoped>
.header-content {
  display: flex;
  color: #333333;
  font-weight: 400;
  font-style: normal;
  font-size: 14px;
  margin-bottom: 20px;
  .left-content-box {
    flex: 1;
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
.goods_image {
  width: 100px;
  height: 100px;
  vertical-align: text-top;
  margin-right: 10px;
}
</style>
