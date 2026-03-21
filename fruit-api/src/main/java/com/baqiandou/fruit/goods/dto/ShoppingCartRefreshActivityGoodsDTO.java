package com.baqiandou.fruit.goods.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品信息表(AreaGoodsInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-19 14:05:02
 */
@Data
@Accessors(chain = true)
public class ShoppingCartRefreshActivityGoodsDTO {

    /**
     * 活动商品编码
     */
    private String goodsInfoCode;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 商品主图
     */
    private String goodsImg;

    /**
     * 销售单价
     */
    private BigDecimal salePrice;

    /**
     * 原价销售单价
     */
    private BigDecimal originalSalePrice;

    /**
     * 预估重量/数量
     */
    private Integer forecastWeight;

    /**
     * 售价标签
     */
    private String priceLabel;

    /**
     * 商品状态(1上架 2下架)
     */
    private Integer status;

    /**
     * 商品库存
     */
    private Integer stock;

    /**
     * 是否删除
     */
    private Integer isDelete;

    /**
     * 单价单位
     */
    private String priceUnit;

    /**
     * 售价单位
     */
    private String sellUnit;

    /**
     * 商品规格
     */
    private String specification;

    /**
     * 活动开始时间
     */
    private Date startTime;

    /**
     * 活动结束时间
     */
    private Date endTime;
}
