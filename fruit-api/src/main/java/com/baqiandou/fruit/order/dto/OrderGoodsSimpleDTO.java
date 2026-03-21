package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单列表里展示的商品信息
 *
 * @author surjur
 * @since 2021-11-26 13:54:41
 */
@Data
@Accessors(chain = true)
public class OrderGoodsSimpleDTO {

    /**
     * 商品名字
     */
    private String goodsName;

    /**
     * 商品主图
     */
    private List<String> goodsImgList;

    /**
     * 销售单价
     */
    private BigDecimal salePrice;

    /**
     * 单价单位
     */
    private String priceUnit;

    /**
     * 售价单位
     */
    private String sellUnit;

    /**
     * 商品数量 指单个商品
     */
    private Integer goodsNum;

    /**
     * 商品件数 指这个订单包含几个商品
     */
    private Integer goodsCount;

    /**
     * 商品规格
     */
    private String specification;

    /**
     * 商品状态文案
     */
    private String goodsStatusCopy;
}
