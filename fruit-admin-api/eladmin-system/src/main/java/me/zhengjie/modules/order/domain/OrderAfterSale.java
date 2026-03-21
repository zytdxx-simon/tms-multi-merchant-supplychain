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
* @date 2021-12-10
**/
@Entity
@Data
@Table(name="order_after_sale")
public class OrderAfterSale implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_after_sale_id")
    @ApiModelProperty(value = "序号")
    private Integer orderAfterSaleId;

    @Column(name = "order_after_sale_code")
    @ApiModelProperty(value = "订单售后编号")
    private String orderAfterSaleCode;

    @Column(name = "order_no")
    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @Column(name = "forecast_refund_money")
    @ApiModelProperty(value = "预估退款金额")
    private BigDecimal forecastRefundMoney;

    @Column(name = "forecast_real_pay_amount")
    @ApiModelProperty(value = "预估实付总金额")
    private BigDecimal forecastRealPayAmount;

    @Column(name = "phone")
    @ApiModelProperty(value = "联系方式：收货人手机号")
    private String phone;

    @Column(name = "type")
    @ApiModelProperty(value = "退款方式 1仅退货 2仅退款 3退货退款")
    private Integer type;

    @Column(name = "refund_num")
    @ApiModelProperty(value = "退货数量")
    private Integer refundNum;

    @Column(name = "refund_reason")
    @ApiModelProperty(value = "退款原因")
    private String refundReason;

    @Column(name = "refund_imgs")
    @ApiModelProperty(value = "图片")
    private String refundImgs;

    @Column(name = "goods_info_code")
    @ApiModelProperty(value = "区域/活动商品编码")
    private String goodsInfoCode;

    @Column(name = "goods_name")
    @ApiModelProperty(value = "商品名字")
    private String goodsName;

    @Column(name = "goods_img")
    @ApiModelProperty(value = "商品主图")
    private String goodsImg;

    @Column(name = "sale_price")
    @ApiModelProperty(value = "销售单价")
    private BigDecimal salePrice;

    @Column(name = "price_unit")
    @ApiModelProperty(value = "单价单位")
    private String priceUnit;

    @Column(name = "sell_unit")
    @ApiModelProperty(value = "售价单位")
    private String sellUnit;

    @Column(name = "forecast_refund_amount")
    @ApiModelProperty(value = "预估重量/数量")
    private BigDecimal forecastRefundAmount;

    @Column(name = "goods_num")
    @ApiModelProperty(value = "商品数量")
    private Integer goodsNum;

    @Column(name = "specification")
    @ApiModelProperty(value = "商品规格")
    private String specification;

    @Column(name = "status")
    @ApiModelProperty(value = "售后状态")
    private Integer status;

    @Column(name = "refund_time")
    @ApiModelProperty(value = "退款时间")
    private Date refundTime;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public void copy(OrderAfterSale source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}