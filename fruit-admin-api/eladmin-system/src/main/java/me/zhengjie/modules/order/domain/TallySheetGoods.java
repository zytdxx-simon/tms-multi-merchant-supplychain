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
@Table(name="tally_sheet_goods")
public class TallySheetGoods implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tally_sheet_goods_id")
    @ApiModelProperty(value = "序号")
    private Integer tallySheetGoodsId;

    @Column(name = "tall_sheet_code")
    @ApiModelProperty(value = "理货单编号")
    private String tallSheetCode;

    @Column(name = "related_order_no")
    @ApiModelProperty(value = "json数据")
    private String relatedOrderNo;

    @Column(name = "store_info_code")
    @ApiModelProperty(value = "门店编号")
    private String storeInfoCode;

    @Column(name = "goods_type")
    @ApiModelProperty(value = "商品类型 area区域商品 activity活动商品")
    private String goodsType;

    @Column(name = "goods_info_code")
    @ApiModelProperty(value = "商品编号")
    private String goodsInfoCode;

    @Column(name = "goods_name")
    @ApiModelProperty(value = "商品名字")
    private String goodsName;

    @Column(name = "goods_img")
    @ApiModelProperty(value = "商品主图")
    private String goodsImg;

    @Column(name = "original_sale_price")
    @ApiModelProperty(value = "商品原始价格，目前针对活动商品")
    private BigDecimal originalSalePrice;

    @Column(name = "sale_price")
    @ApiModelProperty(value = "销售单价")
    private BigDecimal salePrice;

    @Column(name = "price_unit")
    @ApiModelProperty(value = "单价单位")
    private String priceUnit;

    @Column(name = "sell_unit")
    @ApiModelProperty(value = "售价单位")
    private String sellUnit;

    @Column(name = "forecast_weight")
    @ApiModelProperty(value = "预估重量/数量")
    private BigDecimal forecastWeight;

    @Column(name = "actual_weight")
    @ApiModelProperty(value = "实际重量/数量")
    private BigDecimal actualWeight;

    @Column(name = "goods_num")
    @ApiModelProperty(value = "商品数量")
    private Integer goodsNum;

    @Column(name = "check_sale_price")
    @ApiModelProperty(value = "核验价格 实际重量数量 / 商品数量 * 销售单价")
    private BigDecimal checkSalePrice;

    @Column(name = "check_number")
    @ApiModelProperty("校核件数")
    private Integer checkNumber;

    @Column(name = "forecast_total_amount")
    @ApiModelProperty(value = "预估总金额")
    private BigDecimal forecastTotalAmount;

    @Column(name = "forecast_discount_amount")
    @ApiModelProperty(value = "预估优惠总金额")
    private BigDecimal forecastDiscountAmount;

    @Column(name = "forecast_real_pay_amount")
    @ApiModelProperty(value = "预估实付总金额")
    private BigDecimal forecastRealPayAmount;

    @Column(name = "actual_discount_amount")
    @ApiModelProperty(value = "实际优惠总金额")
    private BigDecimal actualDiscountAmount;

    @Column(name = "actual_real_pay_amount")
    @ApiModelProperty(value = "实际实付总金额")
    private BigDecimal actualRealPayAmount;

    @Column(name = "actual_total_amount")
    @ApiModelProperty(value = "实际总金额")
    private BigDecimal actualTotalAmount;

    @Column(name = "specification")
    @ApiModelProperty(value = "商品规格")
    private String specification;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public void copy(TallySheetGoods source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}