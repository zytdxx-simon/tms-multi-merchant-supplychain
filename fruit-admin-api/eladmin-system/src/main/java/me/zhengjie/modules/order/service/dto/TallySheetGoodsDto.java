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
public class TallySheetGoodsDto implements Serializable {

    /** 序号 */
    private Integer tallySheetGoodsId;

    /** 理货单编号 */
    private String tallSheetCode;

    /** json数据：{"orderNo":"123","remark":"123"} */
    private String relatedOrderNo;

    /** 门店编号 */
    private String storeInfoCode;

    /** 商品类型 area区域商品 activity活动商品 */
    private String goodsType;

    /** 商品编号 */
    private String goodsInfoCode;

    /** 商品名字 */
    private String goodsName;

    /** 商品主图 */
    private String goodsImg;

    /** 商品原始价格，目前针对活动商品 */
    private BigDecimal originalSalePrice;

    /** 销售单价 */
    private BigDecimal salePrice;

    /** 单价单位 */
    private BigDecimal priceUnit;

    /** 售价单位 */
    private BigDecimal sellUnit;

    /** 预估重量/数量 */
    private BigDecimal forecastWeight;

    /** 实际重量/数量 */
    private BigDecimal actualWeight;

    /** 商品数量 */
    private Integer goodsNum;

    /** 预估总金额 */
    private BigDecimal forecastTotalAmount;

    /** 预估优惠总金额 */
    private BigDecimal forecastDiscountAmount;

    /** 预估实付总金额 */
    private BigDecimal forecastRealPayAmount;

    /** 实际优惠总金额 */
    private BigDecimal actualDiscountAmount;

    /** 实际实付总金额 */
    private BigDecimal actualRealPayAmount;

    /** 实际总金额 */
    private BigDecimal actualTotalAmount;

    /** 商品规格 */
    private String specification;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /**
     * 校核件数
     */
    private Integer checkNumber;
}