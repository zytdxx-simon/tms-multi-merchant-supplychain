package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单商品表(OrderGoods)表实体类
 *
 * @author surjur
 * @since 2021-11-26 13:54:41
 */
@Data
@Accessors(chain = true)
public class OrderGoodsDTO {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 门店编号
     */
    private String storeInfoCode;

    /**
     * 理货单编码
     */
    private String tallySheetCode;

    /**
     * 商品类型 area区域商品 activity活动商品
     */
    private String goodsType;

    /**
     * 区域/活动商品编号(area_goods_info/activity_goods_info)表里的code
     */
    private String goodsInfoCode;

    /**
     * goods_info表里的goods_info_code
     */
    private String goodsTempCode;

    /**
     * 商品名字
     */
    private String goodsName;

    /**
     * 商品主图
     */
    private String goodsImg;

    /**
     * 商品原始价格，目前针对活动商品
     */
    private BigDecimal originalSalePrice;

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
     * 预估重量/数量
     */
    private BigDecimal forecastWeight;

    /**
     * 商品数量
     */
    private Integer goodsNum;

    /**
     * 预估总金额
     */
    private BigDecimal forecastTotalAmount;

    /**
     * 预估实付总金额
     */
    private BigDecimal forecastRealPayAmount;

    /**
     * 预估优惠总金额
     */
    private BigDecimal forecastDiscountAmount;

    /**
     * 商品规格
     */
    private String specification;

    /**
     * 商品状态
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
