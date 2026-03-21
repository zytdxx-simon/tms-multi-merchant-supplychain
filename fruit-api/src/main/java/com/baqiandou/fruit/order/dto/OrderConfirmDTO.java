package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class OrderConfirmDTO {

    /**
     * 收货单编码
     */
    private String tallySheetCode;

    /**
     * 弹框文案
     */
    List<String> dialogList;

    /**
     * 商品列表
     */
    private List<OrderGoodsDTO> orderGoodsList;

    /**
     * 订单预估总金额
     */
    private BigDecimal orderForecastTotalAmount;

    /**
     * 订单预估实付总金额
     */
    private BigDecimal orderForecastRealPayAmount;

    /**
     * 订单预估优惠总金额
     */
    private BigDecimal orderForecastDiscountAmount;

    /**
     * 需付运费
     */
    private BigDecimal freightAmount;

    /**
     * 需退运费
     */
    private BigDecimal needRefundFreight;

    /**
     * 之前支付的订单总金额 + 当前的订单总金额
     */
    private BigDecimal totalOrderAmount;
}
