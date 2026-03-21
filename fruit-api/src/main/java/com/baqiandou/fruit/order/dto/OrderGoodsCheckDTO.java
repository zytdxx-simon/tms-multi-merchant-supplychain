package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class OrderGoodsCheckDTO {

    /**
     * 商品列表
     */
    private List<OrderGoodsDTO> orderGoodsList;

    /**
     * 弹框文案
     */
    List<String> dialogList;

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
}
