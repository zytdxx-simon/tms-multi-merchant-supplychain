<template>
  <div class="app-container">
    <!-- 头部标题 -->
    <div class="header-title">
      <div class="title-left-box">
        <h1 style="display:inline-block">理货单</h1>
        <span :style="statusColor">({{ dict.label.tally_sheet_status[tallySheetDetailInfo.status] }})</span>
      </div>
      <div class="title-right-box">
        <el-button
          v-if="tallySheetDetailInfo.status !== 4 && tallySheetDetailInfo.status !== 6 && tallySheetDetailInfo.deliveryStatus !== 4"
          type="danger"
          @click="handleCloseAll"
        >整单关闭</el-button>
        <el-button type="warning" @click="handleOperationRecord">操作记录</el-button>
        <el-button
          v-if="tallySheetDetailInfo.status < 3"
          type="primary"
          @click="dialogCompleteOrderVisible = true"
        >完结订单</el-button>
        <!-- <el-button
          type="primary"
          :disabled="tallySheetDetailInfo.status === 3 || tallySheetDetailInfo.status === 4"
          @click="dialogDeliveryVisible = true"
        >已发货</el-button> -->
        <el-button
          v-if="tallySheetDetailInfo.status === 1 || tallySheetDetailInfo.status === 3 || tallySheetDetailInfo.status === 5"
          type="primary"
          @click="dialogCheckTallySheetVisible = true"
        >{{ checkBtnText }}</el-button>
        <el-button
          v-if="tallySheetDetailInfo.status === 2"
          type="primary"
          @click="handleReturnOrder"
        >反核单</el-button>
        <el-button type="primary" @click="handleExportSingle">导出</el-button>
      </div>
    </div>
    <!-- 头部内容 -->
    <div class="header-content">
      <div class="left-content-box">
        <div class="spacing">理货单编号：{{ tallySheetDetailInfo.tallySheetCode }}</div>
        <div class="spacing">生成时间：{{ tallySheetDetailInfo.createTime }}</div>
        <div class="tally-sheet-remark spacing">理货单备注：{{ tallySheetDetailInfo.remark }}
          <el-button type="text" icon="el-icon-edit" @click="dialogTallySheetRemarkVisible = true" />
        </div>
      </div>
      <div class="right-content-box">
        <el-steps :active="getDeliveryStatus" align-center>
          <el-step v-if="tallySheetDetailInfo.status === 6" status="process" icon="el-icon-circle-close" title="交易关闭，取消配送" :description="tallySheetDetailInfo.updateTime" />
          <template v-else>
            <el-step title="分配司机" :description="tallySheetDetailInfo.allocateDriverTime" />
            <el-step title="司机取货核对" :description="tallySheetDetailInfo.deliveryTime" />
            <el-step title="司机送货" :description="tallySheetDetailInfo.checkTime" />
            <el-step :title="tallySheetDetailInfo.deliveryStatus === 3 ? '交易成功': '确认收货'" :description="tallySheetDetailInfo.completeTime" />
          </template>

        </el-steps>
      </div>
    </div>
    <!-- 中间内容 -->
    <div class="middle-content">
      <div class="middle-content-box">
        <div class="middle-content-title">收货人信息</div>
        <div class="label-item">收货门店：{{ tallySheetDetailInfo.storeName }}</div>
        <div class="label-item">联系人：{{ tallySheetDetailInfo.storeContactName }}</div>
        <div class="label-item">联系方式：{{ tallySheetDetailInfo.storeContactPhone }}</div>
        <div class="label-item">收货地址：{{ tallySheetDetailInfo.deliveryAddress }}</div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title">配送信息
          <el-button type="text" icon="el-icon-edit" @click="dialogDeliveryInfoVisible = true" />
        </div>
        <div class="label-item">送货人：{{ tallySheetDetailInfo.deliveryName }}</div>
        <div class="label-item">手机号：{{ tallySheetDetailInfo.deliveryPhone }}</div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title">付款信息</div>
        <div class="label-item">付款方式：{{ new Map([['wechat', '微信支付'], ['alipay', '支付宝'], ['offline', '线下支付']]).get(tallySheetDetailInfo.payType) }}</div>
        <div class="label-item">实付：¥{{ tallySheetDetailInfo.actualFreightAmount }}
          <span v-show="tallySheetDetailInfo.refundFreightAmount !== 0" style="color:red;">
            (已退款：¥{{ tallySheetDetailInfo.refundFreightAmount }})
          </span>
        </div>
        <div class="label-item">商品应付：¥{{ tallySheetDetailInfo.forecastRealPayAmount }}
         <!-- <span v-show="tallySheetDetailInfo.status !== 1" style="color:red;">
            (校核后：¥{{ tallySheetDetailInfo.actualRealPayAmount }})
          </span>-->
        </div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title">买家信息</div>
        <div class="label-item">登录账号：{{ tallySheetDetailInfo.loginAccount }}</div>
      </div>
    </div>
    <!-- 完结信息 -->
    <div v-if="tallySheetDetailInfo.status === 4" class="middle-content">
      <div class="middle-content-box">
        <div class="middle-content-title">完结信息</div>
        <div class="label-item">商品实收：¥{{ tallySheetDetailInfo.actualRealPayAmount }}</div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title" />
        <div class="label-item">线下实收：¥{{ tallySheetDetailInfo.offlineFreightAmount }}</div>
      </div>
      <div class="middle-content-box">
        <div class="middle-content-title" />
        <div class="label-item">完结备注：{{ tallySheetDetailInfo.finishRemark }}
          <el-button type="text" @click="getShowRemarkImage">点击查看图片</el-button>
        </div>
      </div>
    </div>
    <div v-if="showRemarkImage" class="remark_image">
      <div v-for="(item, index) in getRemarkImgList" :key="index">
        <img :src="item" alt="" style="width:100px;height:100px;">
      </div>
    </div>
    <!-- 打印不干胶 -->
    <el-button style="margin-bottom: 10px;" type="primary" @click="dialogPrintTimeVisible = true">打印不干胶</el-button>
    <!-- 表格 -->
    <el-table
      ref="table"
      :span-method="arraySpanMethod"
      :data="tallySheetDetailInfo.tallySheetGoodsList"
      size="small"
      style="width: 100%;margin-bottom: 20px;"
      border
    >
      <el-table-column prop="goodsName" label="商品名称" align="left" width="300">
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
      <el-table-column label="校核件数" align="center">

        <template slot-scope="{row}">
          <div v-if="row.priceUnit == '斤'">
            {{ row.checkNumber }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="校核总重量(总数量)" align="center">
        <template slot-scope="{row}">
          {{ row.actualTotalWeight }}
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
        <template>
          ¥{{ tallySheetDetailInfo.forecastRealPayAmount }}
        </template>
      </el-table-column>
      <el-table-column label="校核金额应付" align="center">
        <template>
          ¥{{ tallySheetDetailInfo.actualRealPayAmount }}
        </template>
      </el-table-column>
      <el-table-column label="配送状态" align="center">
        <template>
          {{ dict.label.delivery_status[tallySheetDetailInfo.deliveryStatus] }}
        </template>
      </el-table-column>
      <el-table-column prop="relatedOrderNo" label="关联订单" align="center" min-width="150">
        <template v-if="row.relatedOrderNo" slot-scope="{row}">
          <div v-for="(item, index) in JSON.parse(row.relatedOrderNo)" :key="index">
            <el-button type="text" @click="toOrderDetail(item.orderNo)">{{ item.orderNo }}</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
    <!-- 底部结算 -->
    <div class="bottom-content">
      <div class="goods-info">
        <div>商品总价：</div>
        <div>{{ '¥'+tallySheetDetailInfo.forecastTotalAmount }}</div>
        <!--<div v-show="tallySheetDetailInfo.status !== 1">校核后</div>
        <div v-show="tallySheetDetailInfo.status !== 1">
          {{ '¥'+tallySheetDetailInfo.actualTotalAmount }}
        </div>-->
      </div>
      <div class="goods-info" style="margin-bottom: 20px">
        <div>商品优惠：</div>
        <div style="color: red">{{ '¥'+tallySheetDetailInfo.forecastDiscountAmount }}</div>
        <!--<div v-show="tallySheetDetailInfo.status !== 1">校核后</div>
        <div v-show="tallySheetDetailInfo.status !== 1" style="color: red">
          {{ '¥'+tallySheetDetailInfo.actualDiscountAmount }}
        </div>-->
      </div>
      <div class="goods-info pay">
        <div>商品应付：</div>
        <div>{{ '¥'+tallySheetDetailInfo.forecastRealPayAmount }}</div>
        <!--<div v-show="tallySheetDetailInfo.status !== 1">校核后</div>
        <div v-show="tallySheetDetailInfo.status !== 1">
          {{ '¥'+tallySheetDetailInfo.actualRealPayAmount }}
        </div>-->
      </div>
      <!--<div v-if="tallySheetDetailInfo.status === 1" style="color:red">以上均为预估值，实际请以校正后的理货单为准</div>-->
      <hr>
      <div class="goods-info">
        <div>实付：</div>
        <div>{{ '¥'+tallySheetDetailInfo.forecastRealPayAmount }}</div>
       <!-- <div v-show="tallySheetDetailInfo.status !== 1">校核后</div>
        <div v-show="tallySheetDetailInfo.status !== 1">
          {{ '¥'+tallySheetDetailInfo.needFreightAmount }}
        </div>-->
      </div>
    </div>
    <div style="clear:both" />

    <!-- 理货单备注 -->
    <el-dialog title="理货单备注" :visible.sync="dialogTallySheetRemarkVisible">
      <el-form ref="form" :model="tallySheetDetailInfo" label-width="120px" :rules="rules">
        <el-form-item label="备注内容:" prop="remark">
          <el-input v-model="tallySheetDetailInfo.remark" placeholder="填写顾客线下提出的要求/备注" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancelTallySheetRemark">取 消</el-button>
        <el-button type="primary" @click="submitTallySheetRemark">确 定</el-button>
      </div>
    </el-dialog>
    <!-- 配送信息 -->
    <el-dialog title="配送信息" :visible.sync="dialogDeliveryInfoVisible">
      <el-form ref="DeliveryInfoForm" :model="tallySheetDetailInfo" label-width="120px" :rules="rules">
        <el-form-item label="司机姓名:" prop="deliveryName">
          <el-select
            ref="selectlabel"
            v-model="tallySheetDetailInfo.deliveryName"
            filterable
            remote
            reserve-keyword
            clearable
            :loading="selectDriverLoading"
            size="medium"
            placeholder="请输入并选择"
            :remote-method="driverRemoteMethod"
            @change="getLabel"
          >
            <el-option
              v-for="item in DriverOptions"
              :key="item.driverName"
              :label="item.driverName"
              :value="item.driverName"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号:" prop="deliveryPhone">
          <el-input v-model="tallySheetDetailInfo.deliveryPhone" disabled placeholder="填写司机的联系方式" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancelDeliveryInfo">取 消</el-button>
        <el-button type="primary" @click="submitDeliveryInfo">确 定</el-button>
      </div>
    </el-dialog>
    <!-- 完结订单 -->
    <el-dialog title="完结订单" :visible.sync="dialogCompleteOrderVisible" width="70%">
      <div v-if="tallySheetDetailInfo.status === 1"><i class="el-icon-warning" style="color: #FF7F18" /> 当前理货单还未校核，请校核后才可完结</div>
      <!-- <div v-else-if="tallySheetDetailInfo.status === 2"><i class="el-icon-warning" style="color: #FF7F18" /> 当前理货单还未支付货款，支付货款后才可完结</div> -->
      <div v-else>
        <el-form ref="formCompleteOrder" :model="tallySheetDetailInfo" label-width="120px" :rules="rules">
          <el-form-item label="商品实收:" prop="actualRealPayAmount">
            <el-input v-model="tallySheetDetailInfo.actualRealPayAmount" placeholder="输入金额">
              <template slot="append">元</template>
            </el-input>
          </el-form-item>
          <el-form-item label="线下实收:" prop="offlineFreightAmount">
            <el-input v-model="tallySheetDetailInfo.offlineFreightAmount" placeholder="若司机线下额外收取运费，建议填写对应金额">
              <template slot="append">元</template>
            </el-input>
          </el-form-item>
          <el-form-item label="完结备注:" prop="finishRemark">
            <el-input v-model="tallySheetDetailInfo.finishRemark" placeholder="若商品线下实收金额与校核总金额有差，建议填写" />
          </el-form-item>
          <el-form-item label="图片佐证(最多9张):" prop="remarkImg">
            <el-upload
              class="avatar-uploader"
              action
              :limit="9"
              :multiple="true"
              :on-success="handleMainPicUploadSuccess"
              :file-list="formFileList"
              list-type="picture-card"
              :http-request="handleUpload"
              :before-upload="beforeMainPicUpload"
            >
              <i slot="default" class="el-icon-plus" />
              <div
                slot="file"
                slot-scope="{file}"
              >
                <el-image
                  style="width: 146px;height: 146px"
                  class="el-upload-list__item-thumbnail"
                  :src="file.url"
                  alt=""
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
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="cancelCompleteOrder">取 消</el-button>
        <el-button type="primary" @click="handleCompleteOrder">确 定</el-button>
      </span>
    </el-dialog>
    <!-- 已发货 -->
    <el-dialog title="确认发货" :visible.sync="dialogDeliveryVisible" width="30%">
      <div v-if="tallySheetDetailInfo.status === 1"><i class="el-icon-warning" style="color: #FF7F18" /> 当前理货单还未校核，请校核后才确认已发货</div>
      <div v-if="tallySheetDetailInfo.deliveryName === '' || tallySheetDetailInfo.deliveryPhone === ''">
        <i class="el-icon-warning" style="color: #FF7F18" />
        当前订单还未分配司机，分配后才可确认已发货
      </div>
      <div v-if="tallySheetDetailInfo.status === 2">
        <i class="el-icon-warning" style="color: #FF7F18" />
        确定是否司机已出发送货？
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogDeliveryVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleDelivery">
          {{ tallySheetDetailInfo.status === 1
            ? '去校验'
            : tallySheetDetailInfo.deliveryName === '' || tallySheetDetailInfo.deliveryPhone === ''
              ? '立即分配'
              : '确定' }}
        </el-button>
      </span>
    </el-dialog>
    <!-- 校验理货单 -->
    <el-dialog class="check_tallysheet" :title="checkBtnText === '审查确认'?'审查理货单':'校验理货单(校核后自动生成收货单与送货单)'" :visible.sync="dialogCheckTallySheetVisible" width="90%">
      <el-button v-if="checkBtnText === '审查确认'" type="primary" @click="addTallySheetGoods">补单</el-button>
      <el-table :data="tallySheetDetailInfo.tallySheetGoodsList" style="width: 100%;" :cell-class-name="tableCellClassName">
        <el-table-column prop="goodsName" label="商品名称" align="left" width="250">
          <template slot-scope="{row}">
            <div class="goods_des">
              <img :src="row.goodsImg" class="goods_image">
              <div>
                <div class="goods_name">{{ row.goodsName }}</div>
                <div>{{ row.specification }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="goodsNum" :label="checkBtnText == '审查确认'?'数量':'校核件数'" align="center">
          <template slot-scope="scope">
            <!-- 校核 修改数量-->
            <div v-if="checkBtnText == '校核'">
              <div v-if="scope.row.priceUnit == '斤'">
                <el-input
                  v-if="scope.row.index === tabRowIndex && scope.column.index === tabColumnIndex"
                  v-model="scope.row.checkNumber"
                  style="width:50px;"
                  @blur="inputBlur"
                  @change="value => changeGoodsNum(value, scope.row)"
                />
                <span v-else>{{ scope.row.checkNumber }}</span>
                <el-button type="text" icon="el-icon-edit" @click="editGoodsNum(scope)" />
              </div>
            </div>
            <!-- 审查 修改数量-->
            <div v-else>
              <el-input
                v-if="scope.row.index === tabRowIndex && scope.column.index === tabColumnIndex"
                v-model="scope.row.goodsNum"
                style="width:50px;"
                @blur="inputBlur"
                @change="value => changeGoodsNum(value, scope.row)"
              />
              <span v-else>{{ scope.row.goodsNum }}</span>
              <el-button type="text" icon="el-icon-edit" @click="editGoodsNum(scope)" />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="forecastWeight" label="预估总重量" align="center">
          <template slot-scope="{row}">
            {{ row.forecastWeight * row.goodsNum }}
          </template>
        </el-table-column>
        <el-table-column prop="actualTotalWeight" label="校核总重量(总数量)" align="center">
          <template slot-scope="scope">
            <el-input
              v-if="scope.row.index === tabRowIndex && scope.column.index === tabColumnIndex"
              v-model="scope.row.actualTotalWeight"
              style="width:50px;"
              @blur="inputBlur"
              @change="value => changeTotalWeight(value, scope.row)"
            />
            <span v-else>{{ scope.row.actualTotalWeight }}</span>
            <el-button v-if="checkBtnText !== '审查确认'" type="text" icon="el-icon-edit" @click="editTotalWeight(scope)" />
          </template>
        </el-table-column>
        <el-table-column prop="salePrice" label="销售单价" align="center">
          <template slot-scope="{row}">
            ¥{{ row.salePrice }}
          </template>
        </el-table-column>
        <el-table-column prop="salePrice" label="预估售价" align="center">
          <template slot-scope="{row}">
            ¥{{ row.salePrice * row.forecastWeight }}
          </template>
        </el-table-column>
        <!-- <el-table-column prop="checkSalePrice" label="校核售价" align="center">
          <template slot-scope="{row}">
            ¥{{ row.checkSalePrice }}
          </template>
        </el-table-column> -->
        <el-table-column prop="forecastDiscountAmount" label="商品总优惠" align="center">
          <template slot-scope="{row}">
            ¥{{ row.forecastDiscountAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="actualDiscountAmount" label="实际商品总优惠" align="center">
          <template slot-scope="{row}">
            ¥{{ row.actualDiscountAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="goodsNum" label="商品小计" align="center">
          <template slot-scope="{row}">
            ¥{{ row.forecastRealPayAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="forecastTotalAmount" label="校核金额小计" align="center">
          <template slot-scope="{row}">
            ¥{{ row.actualRealPayAmount }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template />
        </el-table-column>
      </el-table>
      <!-- 补单表格 -->
      <el-table v-if="addTallySheetGoodsList.length !== 0" :data="addTallySheetGoodsList" style="width: 100%;" :show-header="false">
        <el-table-column label="商品名称" align="left" width="250">
          <template slot-scope="{row,$index}">
            <div v-if="row.goodsInfoName">{{ row.goodsInfoName }}</div>
            <el-button v-else type="primary" @click="chooseGoodsName($index)">点击选择商品名称</el-button>
          </template>
        </el-table-column>
        <el-table-column label="数量" align="center" />
        <el-table-column label="总重量" align="center" prop="forecastWeight" />
        <el-table-column label="校核总重量(总数量)" align="center" />
        <el-table-column label="销售单价" align="center">
          <template slot-scope="{row}">¥{{ row.salePrice }}</template>
        </el-table-column>
        <el-table-column label="预估售价" align="center" />
        <!-- <el-table-column label="校核售价" align="center" /> -->
        <el-table-column label="商品总优惠" align="center" />
        <el-table-column label="实际商品总优惠" align="center" />
        <el-table-column label="商品小计" align="center" />
        <el-table-column label="校核金额小计" align="center" />
        <el-table-column label="操作" align="center">
          <template slot-scope="{$index}">
            <el-button type="text" @click="saveAddTallySheetGoods($index)">保存</el-button>
            <el-button type="text" @click="deleteAddTallySheetGoods($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogCheckTallySheetVisible = false">取 消</el-button>
        <el-button type="primary" @click="checkTallySheet">{{ checkBtnText === '审查确认' ? '审查完成':'校核完成' }}</el-button>
      </span>
    </el-dialog>
    <!-- 选择商品 -->
    <el-dialog title="选择商品" :visible.sync="dialogChooseGoodsVisible" width="30%">
      <el-select
        v-model="addGoods.goodsType"
        size="medium"
        placeholder="请选择"
        style="width: 150px"
        @change="changeGoodsType"
      >
        <el-option
          v-for="item in goodsTypeOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
      <el-select
        v-model="addGoods.goodsInfoCode"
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
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogChooseGoodsVisible = false">取 消</el-button>
        <el-button type="primary" @click="checkAddGoods">确 定</el-button>
      </span>
    </el-dialog>
    <!-- 操作记录 -->
    <el-drawer title="操作记录" :visible.sync="dialogOperationRecordVisible" size="50%">
      <el-table :data="operationData" border style="width: 100%">
        <el-table-column prop="operationContent" label="操作记录" align="left" min-width="400" />
        <el-table-column prop="createTime" label="操作时间" align="center" />
        <el-table-column prop="action" label="操作方式" align="center" />
        <el-table-column prop="operationPersonName" label="操作人员" align="center" />
      </el-table>
      <el-pagination
        background
        layout="total, prev, pager, next, sizes"
        :page-size="oprateSize"
        :current-pagenc="opratePage"
        :total="totalOprationRecord"
        @size-change="sizeChangeHandler($event)"
        @current-change="pageChangeHandler"
      />
    </el-drawer>
    <!-- 打印不干胶机器选择 -->
    <el-dialog title="选择打印不干胶机器" :visible.sync="dialogPrintTimeVisible" width="20%">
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
        <el-button type="primary" @click="handlePrint">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import crudTallySheet from '@/api/order/tallySheet'
import crudDriverInfo from '@/api/driver/driverInfo'
import { downloadFile, isEmpty } from '@/utils/index'
import OssUploadModel from '@/utils/oss'
import getLodop from '@/utils/lodoputil'
import dayjs from 'dayjs'
const ossUploadModel = new OssUploadModel()
export default {
  name: 'TallySheetDetail',
  dicts: ['tally_sheet_status', 'delivery_status'],
  data() {
    return {
      machineCode: '', // 打印机器码
      dialogPrintTimeVisible: false, // 打印不干胶
      showRemarkImage: false, // 点击查看图片
      // 大图预览
      isPreview: false,
      disabled: false,
      formFileList: [],
      //  司机选择搜索
      selectDriverLoading: false,
      DriverOptions: [],
      //  商品选择搜索
      selectGoodsLoading: false,
      goodsOptions: [],
      chooseGoodsIndex: null, // 选择商品的索引
      addGoods: {
        goodsType: 'area',
        goodsInfoCode: null
      }, // 添加商品所需参数
      tallySheetDetailInfo: {}, // 理货单详情信息
      addTallySheetGoodsList: [], // 补单表格数据
      dialogChooseGoodsVisible: false, // 选择商品
      tabRowIndex: null, // 单元格横坐标
      tabColumnIndex: null, // 单元格纵坐标
      dialogDeliveryInfoVisible: false, // 配送信息
      dialogTallySheetRemarkVisible: false, // 备注
      dialogCompleteOrderVisible: false, // 完结订单
      dialogCheckTallySheetVisible: false, // 校验理货单
      dialogDeliveryVisible: false, // 已发货
      dialogOperationRecordVisible: false, // 操作记录
      operationData: [], // 操作记录表格
      totalOprationRecord: '', // 操作记录总数
      opratePage: 0, // 操作记录当前页
      oprateSize: 10, // 操作记录当前页大小
      goodsTypeOptions: [
        { label: '普通商品', value: 'area' },
        { label: '活动商品', value: 'activity' }
      ],
      LODOP: null, // 打印对象
      machineOptions: [
        { }
        // { label: '杭州站', value: 'KM118MW21430137' }
      ], // 本地打印机选择
      rules: {
        remark: [
          { required: true, message: '请填写备注内容', trigger: 'blur' }
        ],
        deliveryName: [
          { required: true, message: '请填写司机真实姓名', trigger: 'blur' }
        ],
        deliveryPhone: [
          { required: true, message: '请填写司机的联系方式', trigger: 'blur' }
        ],
        actualRealPayAmount: [
          { required: true, message: '请输入金额', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    statusColor() {
      switch (this.tallySheetDetailInfo.status) {
        case 1:
          return 'color: #FF7F18;'
        case 2:
          return 'color: #1890FF;'
        case 3:
          return 'color: #1842FF;'
        case 4:
          return 'color: #13CCA0;'
        default:
          return 'color: #333333;'
      }
    },
    // 配送状态
    getDeliveryStatus() {
      const info = this.tallySheetDetailInfo
      if (info.deliveryPhone && info.deliveryStatus !== 2 && info.status !== 2 && info.status !== 4) {
        return 1
      } else if (info.deliveryStatus === 2 && info.status !== 2 && info.status !== 4) {
        return 2
      } else if (info.status === 2) {
        return 3
      } else if (info.status === 4) {
        return 4
      } else {
        return 0
      }
    },
    // 审查操作按钮名称
    checkBtnText() {
      let rstr = ''
      if (this.tallySheetDetailInfo.status === 3) {
        rstr = '审查确认'
      } else if (this.tallySheetDetailInfo.status === 1 || this.tallySheetDetailInfo.status === 5) {
        rstr = '校核'
      }
      return rstr
    },
    // 完结图片
    getRemarkImgList() {
      return this.tallySheetDetailInfo.remarkImg.split(',')
    }
  },
  created() {
    this.getTallySheetDetail()
  },
  mounted() {
    this.getAllPrinters()
  },
  methods: {
    // 得到所有本地打印机列表
    getAllPrinters() {
      setTimeout(() => {
        this.LODOP = getLodop();
        if (this.LODOP) {
          const iPrinterCount = LODOP.GET_PRINTER_COUNT()
          for (let i = 0; i < iPrinterCount; i++) {
            const option = { 'label': LODOP.GET_PRINTER_NAME(i), 'value': i }
            this.machineOptions.push(option)
          }
        }
      }, 3000)
    },

    // 点击查看图片
    getShowRemarkImage() {
      this.showRemarkImage = true
    },

    beforeMainPicUpload(file) {
      console.log('before')
      return true
    },
    // 图片上传
    handleUpload(file) {
      console.log(file)
      ossUploadModel.uploadImage(file).then((res) => {
        file.url = res
        this.formFileList.push(file)
      })
    },
    // 上传成功
    handleMainPicUploadSuccess(response, file, fileList) {
      console.log(fileList, 'success_upload')
      this.formFileList = fileList
    },
    // 删除图片
    handlePicRemove(file) {
      const _self = this
      const fileList = _self.formFileList
      console.log(fileList, file)
      if (fileList !== null) {
        fileList.map((v, i) => {
          console.log(v.uid)
          if (v.uid === file.uid) {
            fileList.splice(i, 1)
          }
        })
      }
    },
    // 页数修改
    pageChangeHandler(e) {
      this.opratePage = e - 1
      this.handleOperationRecord()
    },
    // 页数大小修改
    sizeChangeHandler(e) {
      this.oprateSize = e
      this.handleOperationRecord()
    },
    // 司机搜索获取手机号
    getLabel(val) {
      if (val) {
        let obj = {}
        obj = this.DriverOptions.find(item => item.driverName == val)
        this.tallySheetDetailInfo.deliveryPhone = obj.driverPhone
      }
    },
    // 司机搜索
    async driverRemoteMethod(query) {
      if (query !== '') {
        this.selectDriverLoading = true
        const params = {
          driverName: query,
          page: 0,
          size: 10000,
          sort: 'driverInfoId,desc'
        }
        const listRes = await crudDriverInfo.getDriverList(params)
        if (!isEmpty(listRes)) {
          setTimeout(() => {
            this.selectDriverLoading = false
            this.DriverOptions = listRes.content
          }, 200)
        } else {
          this.selectDriverLoading = false
          this.DriverOptions = []
        }
      } else {
        this.selectDriverLoading = false
        this.DriverOptions = []
      }
    },
    // 操作记录
    async handleOperationRecord() {
      const params = {
        sort: ['tallySheetOperationLogId,desc'],
        page: this.opratePage,
        size: this.oprateSize,
        tallySheetCode: this.tallySheetDetailInfo.tallySheetCode
      }
      const res = await crudTallySheet.getOperationRecord(params)
      this.operationData = res.content
      this.totalOprationRecord = res.totalElements
      this.dialogOperationRecordVisible = true
    },
    // 整单关闭
    handleCloseAll() {
      this.$confirm(`请谨慎操作，关闭后，理货单将自动取消，若已经采购，或导致库存积压！`, '关闭理货单', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        crudTallySheet.getCloseAll(this.tallySheetDetailInfo.tallySheetCode).then(res => {
          this.$message({
            type: 'success',
            message: '关闭成功'
          })
          this.getTallySheetDetail()
        })
      })
    },
    // 返核单
    handleReturnOrder() {
      this.$confirm(`确认操作后，理货单状态将调整至“待校核”状态，支持增/删商品及其数量`, '反核单', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        crudTallySheet.getReturnOrder(this.tallySheetDetailInfo.tallySheetCode).then(res => {
          this.$message({
            type: 'success',
            message: '反核单成功'
          })
          this.getTallySheetDetail()
        })
      })
    },
    // 打印不干胶
    handlePrint() {
      const data = {
        machineCode: this.machineCode,
        tallySheetCode: this.tallySheetDetailInfo.tallySheetCode
      }
      LODOP.PRINT_INIT('jijicai')
      LODOP.SET_PRINT_STYLEA(0, 'QRCodeVersion', 5)
      var idx = this.machineCode
      console.log('idx=', idx)
      if (!idx) {
        idx = -1
      }
      LODOP.SET_PRINTER_INDEX(idx)
      // 循环 this.tallySheetDetailInfo里面的商品列表
      const goodsList = this.tallySheetDetailInfo.tallySheetGoodsList
      if (goodsList) {
        for (let m = 0; m < goodsList.length; m++) {
          const good = goodsList[m]
          const goodName = good.goodsName
          const goodNum = good.goodsNum;
          const today = dayjs(new Date()).format('YYYY-MM-DD')
          const qrcode = good.goodsType + '@' + good.goodsInfoCode + '@集采采商品@' + today
          for(let k=0;k<goodNum;k++){
              // 宽60mm，高40mm
              LODOP.NewPageA()
              LODOP.SET_PRINT_PAGESIZE(1, 600, 400, '')
              LODOP.ADD_PRINT_TEXT(4, 0, 300, 200, goodName)
              LODOP.SET_PRINT_STYLEA(0, 'Horient', 2) // 打印内容水平居中
              LODOP.SET_PRINT_STYLEA(0, 'Alignment', 2)// 打印文本在文本框里面居中
              LODOP.SET_PRINT_STYLEA(0, 'FontSize', 10)
              LODOP.SET_PRINT_STYLEA(0, 'Bold', 1)
              LODOP.ADD_PRINT_BARCODE(24, 60, 120, 120, 'QRCode', qrcode)
          }
        }
        LODOP.PRINT()
      }
    },
    // 商品类型改变
    changeGoodsType() {
      this.addGoods.goodsInfoCode = null
      this.goodsOptions = []
    },
    // 关联订单跳转订单详情
    toOrderDetail(orderNo) {
      this.$router.push({
        path: '/order/orderInfo/detail',
        query: {
          orderInfoCode: orderNo
        }
      })
    },
    //  商品搜索
    async goodsRemoteMethod(query) {
      if (query !== '') {
        this.selectGoodsLoading = true
        const params = {
          keywords: query,
          goodsType: this.addGoods.goodsType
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
        this.selectGoodsLoading = false
        this.goodsOptions = []
      }
    },
    // 理货单详情
    async getTallySheetDetail() {
      // 根据理货单编码
      this.$route.query.tallySheetCode && (this.tallySheetDetailInfo = await crudTallySheet.getTallySheetDetailByCode(this.$route.query.tallySheetCode))
      // 根据理货单ID
      this.$route.query.tallySheetId && (this.tallySheetDetailInfo = await crudTallySheet.getTallySheetDetail(this.$route.query.tallySheetId))
    },
    // 提交理货单备注
    submitTallySheetRemark() {
      this.$refs['form'].validate((valid) => {
        if (valid) {
          const data = {
            tallySheetCode: this.tallySheetDetailInfo.tallySheetCode,
            tallySheetId: this.tallySheetDetailInfo.tallySheetId,
            remark: this.tallySheetDetailInfo.remark
          }
          crudTallySheet.editTallySheet(data).then((res) => {
            this.$message({
              message: '备注成功',
              type: 'success'
            })
            this.dialogTallySheetRemarkVisible = false
            this.getTallySheetDetail()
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
    // 取消理货单备注
    cancelTallySheetRemark() {
      this.dialogTallySheetRemarkVisible = false
      this.getTallySheetDetail()
    },
    // 提交配送信息
    submitDeliveryInfo() {
      this.$refs['DeliveryInfoForm'].validate((valid) => {
        if (valid) {
          const data = {
            tallySheetCode: this.tallySheetDetailInfo.tallySheetCode,
            tallySheetId: this.tallySheetDetailInfo.tallySheetId,
            deliveryName: this.tallySheetDetailInfo.deliveryName,
            deliveryPhone: this.tallySheetDetailInfo.deliveryPhone
          }
          crudTallySheet.editTallySheet(data).then((res) => {
            this.$message({
              message: '配送信息填写成功',
              type: 'success'
            })
            this.dialogDeliveryInfoVisible = false
            this.getTallySheetDetail()
          })
        } else {
          return false
        }
      })
    },
    // 取消配送信息
    cancelDeliveryInfo() {
      this.dialogDeliveryInfoVisible = false
      this.getTallySheetDetail()
    },
    // 完结订单
    handleCompleteOrder() {
      if (this.tallySheetDetailInfo.status === 1) {
        this.dialogCompleteOrderVisible = false
      } else {
        this.$refs['formCompleteOrder'].validate((valid) => {
          if (valid) {
            const urlArray = []
            this.formFileList.map(value => urlArray.push(value.url))
            const data = {
              tallySheetCode: this.tallySheetDetailInfo.tallySheetCode,
              tallySheetId: this.tallySheetDetailInfo.tallySheetId,
              status: 4,
              actualRealPayAmount: this.tallySheetDetailInfo.actualRealPayAmount,
              finishRemark: this.tallySheetDetailInfo.finishRemark,
              offlineFreightAmount: this.tallySheetDetailInfo.offlineFreightAmount,
              completeTime: this.tallySheetDetailInfo.completeTime,
              remarkImg: urlArray.join(',')
            }
            crudTallySheet.editTallySheet(data).then((res) => {
              this.$message({
                message: '完结订单成功',
                type: 'success'
              })
              this.dialogCompleteOrderVisible = false
              this.getTallySheetDetail()
            })
          } else {
            return false
          }
        })
      }
    },
    // 取消完结订单
    cancelCompleteOrder() {
      this.dialogCompleteOrderVisible = false
      this.getTallySheetDetail()
    },
    // 单个理货单导出
    handleExportSingle() {
      const params = {
        tallSheetId: this.tallySheetDetailInfo.tallySheetId
      }
      const name = this.tallySheetDetailInfo.storeName
      crudTallySheet.singleTallySheetExport(params).then(res => {
        downloadFile(res, name, 'xlsx')
      })
    },
    // 已发货
    handleDelivery() {
      const info = this.tallySheetDetailInfo
      if (info.status === 1 && info.deliveryName !== '' && info.deliveryPhone !== '') {
        // 去校验
        this.dialogDeliveryVisible = false
        this.dialogCheckTallySheetVisible = true // 校验
      } else if (info.deliveryName === '' || info.deliveryPhone === '') {
        // 分配司机
        this.dialogDeliveryVisible = false
        this.dialogDeliveryInfoVisible = true // 分配司机
      } else if (info.status === 2) {
        // 发货
        const data = {
          tallySheetCode: info.tallySheetCode,
          tallySheetId: info.tallySheetId,
          status: info.status + 1
          // deliveryTime: this.tallySheetDetailInfo.deliveryTime
        }
        crudTallySheet.editTallySheet(data).then(() => {
          this.$message({
            message: '发货成功',
            type: 'success'
          })
          this.dialogDeliveryVisible = false
          this.getTallySheetDetail()
        })
      }
    },
    // 补单
    addTallySheetGoods() {
      const obj = {}
      this.addTallySheetGoodsList.push(obj)
    },
    // 保存补单(新增理货单商品)
    saveAddTallySheetGoods($index) {
      const data = {
        num: 0,
        isFinalValue: true,
        goodsInfoCode: this.addTallySheetGoodsList[$index].goodsInfoCode,
        goodsType: this.addTallySheetGoodsList[$index].goodsType,
        tallySheetCode: this.tallySheetDetailInfo.tallySheetCode,
        tallySheetId: this.tallySheetDetailInfo.tallySheetId
      }
      crudTallySheet.addTallySheetGoods(data).then(() => {
        this.$message({
          message: '保存成功',
          type: 'success'
        })
        this.getTallySheetDetail()
        this.addTallySheetGoodsList.splice($index, 1)
      })
    },
    // 删除补单
    deleteAddTallySheetGoods($index) {
      this.addTallySheetGoodsList.splice($index, 1)
    },
    // 校验理货单(提交核验完的理货单)
    checkTallySheet() {
      const data = {
        tallySheetCode: this.tallySheetDetailInfo.tallySheetCode
      }
      if (this.checkBtnText === '审查确认') {
        crudTallySheet.reviewSubmit(this.tallySheetDetailInfo.tallySheetCode).then(() => {
          this.$message({
            message: '审查成功',
            type: 'success'
          })
          this.dialogCheckTallySheetVisible = false
          this.getTallySheetDetail()
        })
      }
      if (this.checkBtnText === '校核') {
        crudTallySheet.submitTallySheet(data).then(() => {
          this.$message({
            message: '校核成功',
            type: 'success'
          })
          this.dialogCheckTallySheetVisible = false
          this.getTallySheetDetail()
        })
      }
    },
    // 选择商品
    chooseGoodsName($index) {
      this.dialogChooseGoodsVisible = true
      this.chooseGoodsIndex = $index // 选择商品的索引
      this.addGoods.goodsInfoCode = null // 清空选择内容
      this.goodsOptions = [] // 清空远程搜索选项
    },
    // 确定添加商品
    async checkAddGoods() {
      const params = {
        goodsInfoCode: this.addGoods.goodsInfoCode
      }
      if (this.addGoods.goodsType === 'area') {
        const res = await crudTallySheet.getAreaGoodsInfo(params)
        res.goodsType = 'area'
        this.$set(this.addTallySheetGoodsList, this.chooseGoodsIndex, res)
      }
      if (this.addGoods.goodsType === 'activity') {
        const res = await crudTallySheet.getActivityGoodsInfo(params)
        res.goodsType = 'activity'
        this.$set(this.addTallySheetGoodsList, this.chooseGoodsIndex, res)
      }
      this.dialogChooseGoodsVisible = false
    },
    // 数量修改
    editGoodsNum({ row, column }) {
      this.tabRowIndex = row.index
      this.tabColumnIndex = column.index
    },
    changeGoodsNum(value, row) {
      // 审查理货单
      if (this.checkBtnText === '审查确认') {
        const data = {
          num: value,
          isFinalValue: true,
          goodsType: row.goodsType,
          goodsInfoCode: row.goodsInfoCode,
          tallySheetCode: row.tallSheetCode,
          tallySheetGoodsId: row.tallySheetGoodsId
        }
        crudTallySheet.editTallySheetGoods(data).then(() => {
          this.$message({
            message: '修改成功',
            type: 'success'
          })
          this.getTallySheetDetail()
        })
      }
      // 校核理货单
      if (this.checkBtnText === '校核') {
        const data = {
          goodsNum: value,
          actualTotalWeight: row.actualTotalWeight,
          tallySheetGoodsId: row.tallySheetGoodsId
        }
        crudTallySheet.goodsCheck(data).then(() => {
          this.$message({
            message: '修改成功',
            type: 'success'
          })
          this.getTallySheetDetail()
        })
      }
    },
    // 重量修改
    editTotalWeight({ row, column }) {
      this.tabRowIndex = row.index
      this.tabColumnIndex = column.index
    },
    changeTotalWeight(value, row) {
      const data = {
        actualTotalWeight: value,
        goodsNum: row.checkNumber,
        tallySheetGoodsId: row.tallySheetGoodsId
      }
      crudTallySheet.goodsCheck(data).then(() => {
        this.$message({
          message: '修改成功',
          type: 'success'
        })
        this.getTallySheetDetail()
      })
    },
    // 表格单元格行列
    tableCellClassName({ row, column, rowIndex, columnIndex }) { // 注意这里是解构
      // 利用单元格的 className 的回调方法，给行列索引赋值
      row.index = rowIndex
      column.index = columnIndex
    },
    // 合并列
    arraySpanMethod({ row, column, rowIndex, columnIndex }) {
      const rowArray = [4, 5, 6]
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
    // 失去焦点
    inputBlur() {
      this.tabRowIndex = null
      this.tabColumnIndex = null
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
  flex-wrap: wrap;
  background-color: rgba(247, 247, 247, 1);
  padding: 20px;
  // margin-bottom: 20px;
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
.remark_image {
  display: flex;
  width: 100%;
  padding: 20px;
  background-color: rgba(247, 247, 247, 1);
  margin-bottom: 20px;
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
.check_tallysheet {
  .goods_image {
    width:60px;
    height:60px;
    margin-right:10px;
  }
}

// 商品名称
.goods_des {
  display: flex;
  text-align: left;
  .goods_image {
    width: 60px;
    height: 60px;
    margin-right: 5px;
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
    width: 148px;
    height: 148px;
    line-height: 148px !important;
    text-align: center;
  }
  .avatar {
    width: 148px;
    height: 148px;
    display: block;
  }
</style>
