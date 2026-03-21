package com.baqiandou.fruit.goods.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 已登录商品列表DTO
 *
 * @author surjur
 * @since 2021-11-18 11:21:26
 */
@Data
@Accessors(chain = true)
public class GoodsInfoListDTO {

    /**
     * 商品编码
     */
    private String goodsInfoCode;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 商品图片主图
     */
    private String goodsImg;

    /**
     * 销售单价
     */
    private BigDecimal salePrice;

    /**
     * 单价单位
     */
    private String priceUnit;

    /**
     * 售价标签
     */
    private String priceLabel;

    /**
     * 商品角标 最多4个字
     */
    private String cornerMark;

    /**
     * 商品标签
     */
    private String tag;

    /**
     * 商品库存
     */
    private Integer stock;

    /**
     * 商品规格
     */
    private String specification;

    private Date startTime;

    private Date endTime;
}
