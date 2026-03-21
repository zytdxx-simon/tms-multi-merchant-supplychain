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
package me.zhengjie.modules.goods.domain;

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
@Table(name="goods_info")
public class GoodsInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goods_info_id")
    @ApiModelProperty(value = "商品序号 [编辑]")
    private Integer goodsInfoId;

    @Column(name = "goods_info_code",unique = true)
    @ApiModelProperty(value = "商品编码 [编辑]")
    private String goodsInfoCode;

    @Column(name = "category_id")
    @ApiModelProperty(value = "分类序号 [编辑/改分类]")
    private Integer categoryId;

    @Column(name = "index_category_id")
    @ApiModelProperty(value = "首页分类序号 [编辑/改分类]")
    private Integer indexCategoryId;

    @Column(name = "goods_name")
    @ApiModelProperty(value = "商品名称")
    private String goodsName;

    @Column(name = "goods_description")
    @ApiModelProperty(value = "商品描述，可填写商品卖点")
    private String goodsDescription;

    @Column(name = "goods_img")
    @ApiModelProperty(value = "商品图片主图")
    private String goodsImg;

    @Column(name = "goods_detail_imgs")
    @ApiModelProperty(value = "商品详情图片、视频，数组 例如 http://123,http://456")
    private String goodsDetailImgs;

    @Column(name = "goods_detail")
    @ApiModelProperty(value = "商品详情")
    private String goodsDetail;

    @Column(name = "purchase_specification")
    @ApiModelProperty(value = "购物须知")
    private String purchaseSpecification;

    @Column(name = "cost_price")
    @ApiModelProperty(value = "成本单价")
    private BigDecimal costPrice;

    @Column(name = "sale_price")
    @ApiModelProperty(value = "销售单价")
    private BigDecimal salePrice;

    @Column(name = "service_fee")
    @ApiModelProperty(value = "服务费")
    private BigDecimal serviceFee;

    @Column(name = "supplier_code")
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    @Column(name = "price_unit")
    @ApiModelProperty(value = "单价单位")
    private String priceUnit;

    @Column(name = "sell_unit")
    @ApiModelProperty(value = "售价单位")
    private String sellUnit;

    @Column(name = "forecast_weight")
    @ApiModelProperty(value = "预估重量/数量")
    private BigDecimal forecastWeight;

    @Column(name = "forecast_price")
    @ApiModelProperty(value = "预估售价：销售单价 * 预估重量/数量")
    private BigDecimal forecastPrice;

    @Column(name = "price_label")
    @ApiModelProperty(value = "售价标签")
    private String priceLabel;

    @Column(name = "attribute")
    @ApiModelProperty(value = "属性，json格式")
    private String attribute;

    @Column(name = "weight")
    @ApiModelProperty(value = "权重 数字越小越靠前")
    private Integer weight;

    @Column(name = "status")
    @ApiModelProperty(value = "商品状态 1上架 2下架 [编辑/上下架]")
    private Integer status;

    @Column(name = "corner_mark")
    @ApiModelProperty(value = "商品角标 最多4个字")
    private String cornerMark;

    @Column(name = "tag")
    @ApiModelProperty(value = "商品标签")
    private String tag;

    @Column(name = "is_recommend_shopping_cart")
    @ApiModelProperty(value = "是否推荐到购物车 0不推荐 1推荐 [编辑/改分类]")
    private Integer isRecommendShoppingCart;

    @Column(name = "stock")
    @ApiModelProperty(value = "商品库存")
    private Integer stock;

    @Column(name = "specification")
    @ApiModelProperty(value = "商品规格")
    private String specification;

    @Column(name = "sales")
    @ApiModelProperty(value = "销量，可进行更改")
    private Integer sales;

    @Column(name = "actual_sales")
    @ApiModelProperty(value = "实际销量")
    private Integer actualSales;

    @Column(name = "is_delete")
    @ApiModelProperty(value = "是否已删除")
    private Integer isDelete;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    public void copy(GoodsInfo source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}