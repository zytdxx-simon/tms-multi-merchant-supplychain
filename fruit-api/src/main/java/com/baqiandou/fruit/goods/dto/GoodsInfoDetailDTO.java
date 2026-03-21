package com.baqiandou.fruit.goods.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 商品信息表详情DTO
 *
 * @author surjur
 * @since 2021-11-18 11:21:26
 */
@Data
@Accessors(chain = true)
public class GoodsInfoDetailDTO {

    /**
     * 商品编码
     */
    protected String goodsInfoCode;

    /**
     * 商品名称
     */
    protected String goodsName;

    /**
     * 商品描述，可填写商品卖点
     */
    protected String goodsDescription;

    /**
     * 商品图片主图
     */
    protected String goodsImg;

    /**
     * 商品详情图片、视频，json
     */
    protected String goodsDetailImgs;

    /**
     * 商品详情
     */
    protected String goodsDetail;

    /**
     * 购物须知
     */
    protected String purchaseSpecification;

    /**
     * 销售单价
     */
    protected BigDecimal salePrice;

    /**
     * 单价单位
     */
    protected String priceUnit;

    /**
     * 售价标签
     */
    protected String priceLabel;

    /**
     * 属性，json格式
     */
    protected String attribute;

    /**
     * 商品角标 最多4个字
     */
    protected String cornerMark;

    /**
     * 商品标签
     */
    protected String tag;

    /**
     * 商品库存
     */
    protected Integer stock;

    /**
     * 商品规格
     */
    protected String specification;

    /**
     * 销量，可进行更改
     */
    protected Integer sales;

    /**
     *
     */
}
