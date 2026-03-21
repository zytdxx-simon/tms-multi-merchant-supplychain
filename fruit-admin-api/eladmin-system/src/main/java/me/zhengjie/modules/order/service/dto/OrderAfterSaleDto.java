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
package me.zhengjie.modules.order.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-10
**/
@Data
public class OrderAfterSaleDto implements Serializable {

    /** 序号 */
    @ApiModelProperty("序号")
    private Integer orderAfterSaleId;

    /** 订单售后编号 */
    @ApiModelProperty("订单售后编号")
    private String orderAfterSaleCode;

    /** 订单号 */
    @ApiModelProperty("订单号")
    private String orderNo;

    /** 预估退款金额 */
    @ApiModelProperty("预估退款金额")
    private BigDecimal forecastRefundMoney;

    /** 预估实付总金额 */
    @ApiModelProperty("预估实付总金额")
    private BigDecimal forecastRealPayAmount;

    /** 联系方式：收货人手机号 */
    @ApiModelProperty("联系方式：收货人手机号")
    private String phone;

    /** 退款方式 1仅退货 2仅退款 3退货退款 */
    @ApiModelProperty("退款方式 1仅退货 2仅退款 3退货退款")
    private Integer type;

    /** 退货数量 */
    @ApiModelProperty("退货数量")
    private Integer refundNum;

    /** 退款原因 */
    @ApiModelProperty("退款原因")
    private String refundReason;

    /** 图片 */
    @ApiModelProperty("图片")
    private String refundImgs;

    /** 商品名字 */
    @ApiModelProperty("商品名字")
    private String goodsName;

    /** 商品主图 */
    @ApiModelProperty("商品主图")
    private String goodsImg;

    /** 销售单价 */
    @ApiModelProperty("销售单价")
    private BigDecimal salePrice;

    /** 单价单位 */
    @ApiModelProperty("单价单位")
    private String priceUnit;

    /** 售价单位 */
    @ApiModelProperty("售价单位")
    private String sellUnit;

    /** 预估重量/数量 */
    @ApiModelProperty("预估重量/数量")
    private BigDecimal forecastRefundAmount;

    /** 商品数量 */
    @ApiModelProperty("商品数量")
    private Integer goodsNum;

    /** 商品规格 */
    @ApiModelProperty("商品规格")
    private String specification;

    /** 售后状态 */
    @ApiModelProperty("售后状态")
    private Integer status;

    /** 退款时间 */
    @ApiModelProperty("退款时间")
    private Date refundTime;

    /** 创建时间 */
    @ApiModelProperty("创建时间")
    private Date createTime;

    /** 更新时间 */
    @ApiModelProperty("更新时间")
    private Date updateTime;
}