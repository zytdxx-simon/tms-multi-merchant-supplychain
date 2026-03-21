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
package me.zhengjie.modules.goods.service.dto;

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
public class GoodsInfoDto implements Serializable {

    /** 商品序号 */
    private Integer goodsInfoId;

    /** 商品编码 */
    private String goodsInfoCode;

    /** 分类序号 */
    private Integer categoryId;

    /** 首页分类序号 */
    private Integer indexCategoryId;

    /** 商品名称 */
    private String goodsName;

    /** 商品描述，可填写商品卖点 */
    private String goodsDescription;

    /** 商品图片主图 */
    private String goodsImg;

    /** 商品详情图片、视频，json */
    private String goodsDetailImgs;

    /** 商品详情 */
    private String goodsDetail;

    /**
     * 购物须知
     */
    private String purchaseSpecification;

    /** 成本单价 */
    private BigDecimal costPrice;

    /** 销售单价 */
    private BigDecimal salePrice;

    /** 单价单位 */
    private String priceUnit;

    /** 售价单位 */
    private String sellUnit;

    /** 预估重量/数量 */
    private BigDecimal forecastWeight;

    /** 预估售价 */
    private BigDecimal forecastPrice;

    /** 售价标签 */
    private String priceLabel;

    /** 属性，json格式 */
    private String attribute;

    /** 权重 数字越小越靠前 */
    private Integer weight;

    /** 商品状态 */
    private Integer status;

    /** 商品角标 最多4个字 */
    private String cornerMark;

    /** 商品标签 */
    private String tag;

    /** 是否推荐到购物车 */
    private Integer isRecommendShoppingCart;

    /** 商品库存 */
    private Integer stock;

    /** 商品规格 */
    private String specification;

    /** 销量，可进行更改 */
    private Integer sales;

    /** 实际销量 */
    private Integer actualSales;

    /** 是否已删除 */
    private Integer isDelete;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 服务费 */
    private BigDecimal serviceFee;

    /** 供应商编码 */
    private String supplierCode;
}