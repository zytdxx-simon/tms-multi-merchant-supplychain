/*
*  Copyright 2019-2020 Zheng Jie
*
*  Licensed under the Apache License, Version 2.0 (the "License");
*  you may not use this file except in compliance with the License.
*  You may obtain a copy of the License at
*
*  http://www.apache.org/licenses/LICENSE-2.0
*
*  Unless required by applicable law or agreed to in writing, software
*  distributed under the License is distributed on an "AS IS" BASIS,
*  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
*  See the License for the specific language governing permissions and
*  limitations under the License.
*/
package me.zhengjie.modules.order.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-09
**/
@Entity
@Data
@Table(name="order_info")
public class OrderInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_info_id")
    @ApiModelProperty(value = "序号 [订单备注]")
    private Integer orderInfoId;

    @Column(name = "order_no",unique = true)
    @ApiModelProperty(value = "订单号 [订单备注]")
    private String orderNo;

    @Column(name = "out_trade_no")
    @ApiModelProperty(value = "外部订单号")
    private String outTradeNo;

    @Column(name = "merchant_info_code")
    @ApiModelProperty(value = "商户编号")
    private String merchantInfoCode;

    @Column(name = "store_info_code")
    @ApiModelProperty(value = "门店编号")
    private String storeInfoCode;

    @Column(name = "tally_sheet_code")
    @ApiModelProperty(value = "理货单编码")
    private String tallySheetCode;

    @Column(name = "order_amount")
    @ApiModelProperty(value = "预估订单金额")
    private BigDecimal orderAmount;

    @Column(name = "discount_amount")
    @ApiModelProperty(value = "预估优惠金额")
    private BigDecimal discountAmount;

    @Column(name = "real_pay_amount")
    @ApiModelProperty(value = "预估实付金额")
    private BigDecimal realPayAmount;

    @Column(name = "need_freight_amount")
    @ApiModelProperty(value = "需收")
    private BigDecimal needFreightAmount;

    @Column(name = "freight_amount")
    @ApiModelProperty(value = "实付")
    private BigDecimal freightAmount;

    @Column(name = "refund_freight_amount")
    @ApiModelProperty(value = "已退")
    private BigDecimal refundFreightAmount;

    @Column(name = "pay_type")
    @ApiModelProperty(value = "支付类型 微信wechat 支付宝alipay 线下支付offline")
    private String payType;

    @Column(name = "ext")
    @ApiModelProperty(value = "扩展信息 json格式")
    private String ext;

    @Column(name = "remark")
    @ApiModelProperty(value = "备注")
    private String remark;

    @Column(name = "need_fore_pay_amount")
    @ApiModelProperty(value = "需要预付金额")
    private BigDecimal needForePayAmount;


    /**
     * 后台备注
     */
    @Column(name = "background_remark")
    @ApiModelProperty(value = "后台备注 [订单备注]")
    private String backgroundRemark;

    @Column(name = "status")
    @ApiModelProperty(value = "订单状态")
    private Integer status;

    @Column(name = "pay_time")
    @ApiModelProperty(value = "支付时间")
    private Date payTime;

    @Column(name = "cut_off_time")
    @ApiModelProperty(value = "截单时间")
    private Date cutOffTime;

    @Column(name = "delivery_time")
    @ApiModelProperty(value = "送达时间")
    private Date deliveryTime;

    @Column(name = "complete_time")
    @ApiModelProperty(value = "完成时间")
    private Date completeTime;

    @Column(name = "create_time")
    @ApiModelProperty(value = "下单时间")
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public void copy(OrderInfo source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}