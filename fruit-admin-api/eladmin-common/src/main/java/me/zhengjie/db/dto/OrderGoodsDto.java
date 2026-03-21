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
package me.zhengjie.db.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-09
**/
@Data
public class OrderGoodsDto implements Serializable {

    /** 序号 */
    @ApiModelProperty("序号")
    private Integer orderGoodsId;

    /** 订单号 */
    @ApiModelProperty("订单号")
    private String orderNo;

    /** 门店编号 */
    @ApiModelProperty("门店编号")
    private String storeInfoCode;

    /** 理货单编码 */
    @ApiModelProperty("理货单编码")
    private String tallySheetCode;

    /** 商品类型 area区域商品 activity活动商品 */
    @ApiModelProperty("商品类型 area区域商品 activity活动商品")
    private String goodsType;

    /** 区域/活动商品编号(area_goods_info/activity_goods_info)表里的code */
    @ApiModelProperty("区域/活动商品编号(area_goods_info/activity_goods_info)表里的code")
    private String goodsInfoCode;

    /** goods_info表里的goods_info_code */
    @ApiModelProperty("goods_info表里的goods_info_code")
    private String goodsTempCode;

    /** 商品名字 */
    @ApiModelProperty("商品名字")
    private String goodsName;

    /** 商品主图 */
    @ApiModelProperty("商品主图")
    private String goodsImg;

    /** 商品原始价格，目前针对活动商品 */
    @ApiModelProperty("商品原始价格，目前针对活动商品")
    private BigDecimal originalSalePrice;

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
    private BigDecimal forecastWeight;

    /** 商品数量 */
    @ApiModelProperty("商品数量")
    private Integer goodsNum;

    /** 预估总金额 */
    @ApiModelProperty("预估总金额")
    private BigDecimal forecastTotalAmount;

    /** 预估优惠总金额 */
    @ApiModelProperty("预估优惠总金额")
    private BigDecimal forecastDiscountAmount;

    /** 预估实付总金额 */
    @ApiModelProperty("预估实付总金额")
    private BigDecimal forecastRealPayAmount;

    /** 商品规格 */
    @ApiModelProperty("商品规格")
    private String specification;

    /** 1正常 2已退款 */
    @ApiModelProperty("1正常 2已退款")
    private Integer status;

    /** 创建时间 */
    @ApiModelProperty("创建时间")
    private Date createTime;

    /** 更新时间 */
    @ApiModelProperty("更新时间")
    private Date updateTime;
}