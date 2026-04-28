package com.baqiandou.fruit.order.dto;

import com.baqiandou.fruit.common.platform.weixin.response.WxJsapiCustomSignature;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class PayFreightDTO {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单状态
     */
    private Integer status;

    /**
     * 订单状态
     */
    private WxJsapiCustomSignature wxJsapiCustomSignature;

    /**
     * B2B支付signData（JSON字符串）
     */
    private String signData;

    /**
     * B2B支付用户态签名signature
     */
    private String signature;

    /**
     * B2B支付签名paySig
     */
    private String paySig;

    /**
     * 是否为B2B订单
     */
    private Boolean isB2bOrder;

}
