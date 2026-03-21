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

}
