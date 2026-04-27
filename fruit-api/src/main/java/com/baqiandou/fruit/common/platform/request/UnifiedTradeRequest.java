package com.baqiandou.fruit.common.platform.request;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class UnifiedTradeRequest {

    /**
     * 订单金额
     */
    private BigDecimal amount;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单标题
     */
    private String body;

    /**
     * 用户ip;
     */
    private String clientIp;

    /**
     * 用户平台id
     */
    private String thirdAccountId;

    /**
     * 平台类型
     */
    private String platform;

    /**
     * 支付回调地址
     */
    private String notifyUrl;

    /**
     * 交易类型
     */
    private String tradeType;

    /**
     * 是否为B2B订单（微信B2B门店认证用户）
     */
    private Boolean isB2bOrder;
}
