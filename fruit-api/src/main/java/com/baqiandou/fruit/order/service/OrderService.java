package com.baqiandou.fruit.order.service;

import com.baqiandou.fruit.common.vo.GnPage;
import com.baqiandou.fruit.order.dto.*;
import com.baqiandou.fruit.order.param.*;

import java.math.BigDecimal;

/**
 * @author surjur
 */
public interface OrderService {

    /**
     * 订单确认
     * @param orderConfirmParam
     * @return
     */
    OrderConfirmDTO confirm(OrderConfirmParam orderConfirmParam);

    /**
     * 订单创建
     * @param orderCreateParam
     * @return
     */
    OrderCreateDTO create(OrderCreateParam orderCreateParam);

    /**
     * 支付运费
     * @param payFreightParam
     * @return
     */
    PayFreightDTO payFreight(PayFreightParam payFreightParam);

    /**
     * 订单取消
     * @param orderCancelParam
     * @return
     */
    OrderCancelDTO cancel(OrderCancelParam orderCancelParam);

    /**
     * 订单列表
     * @param orderListParam
     * @return
     */
    GnPage<OrderInfoSimpleDTO> list(OrderListParam orderListParam);

    /**
     * 订单详情
     * @param orderDetailParam
     * @return
     */
    OrderDetailDTO detail(OrderDetailParam orderDetailParam);

    /**
     * 商品库存释放和销量扣减
     * @param orderNo
     */
    void goodsStockFreeAndSaleSub(String orderNo);

    /**
     * 计算运费
     * @param forecastTotalAmount 需要支付金额
     * @return
     */
    BigDecimal calculateFreight(BigDecimal forecastTotalAmount);

    /**
     * 红点
     * @return
     */
    RedDotDTO redDot();

    /**
     * B2B支付成功后更新订单状态（由前端支付成功回调调用）
     * @param orderNo 订单号
     */
    void updateB2bPaySuccess(String orderNo);

}
