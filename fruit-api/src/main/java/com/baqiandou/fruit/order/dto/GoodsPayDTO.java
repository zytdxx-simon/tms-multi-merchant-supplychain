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
public class GoodsPayDTO {

    /**
     * 支付信息
     */
    private WxJsapiCustomSignature wxJsapiCustomSignature;

}
