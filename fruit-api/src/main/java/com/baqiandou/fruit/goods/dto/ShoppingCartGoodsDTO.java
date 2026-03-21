package com.baqiandou.fruit.goods.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class ShoppingCartGoodsDTO {

    /**
     * 商品类型
     * {@link com.baqiandou.fruit.goods.enums.GoodsTypeEnum}
     */
    protected String goodsType;

    /**
     * 商品编码
     */
    protected String goodsInfoCode;

    /**
     * 商品数量
     */
    protected Integer goodsNum;

    /**
     * 结束时间
     */
    protected Date endTime;

    /**
     * 原因
     */
    protected String reason;

    /**
     * 商品添加到购物车时间
     */
    protected Date addTime;

    /**
     * 商品失效时间
     */
    protected Date failureTime;
}
