package com.baqiandou.fruit.common.platform.weixin.response;

import lombok.Data;

/**
 * @author surjur
 */
@Data
public class WxJsapiCustomSignature {

    /**
     * 支付签名时间戳，注意微信jssdk中的所有使用timestamp字段均为小写。但最新版的支付后台生成签名使用的timeStamp字段名需大写其中的S字符
     */
    public Long timestamp;

    /**
     * 支付签名随机串，不长于 32 位
     */
    public String nonceStr;

    /**
     * 统一支付接口返回的prepay_id参数值，提交格式如：prepay_id=\*\*\*）
     */
    public String pkg;

    /**
     * 签名方式，默认为'SHA1'，使用新版支付需传入'MD5'
     */
    public String signType;

    /**
     * 支付签名
     */
    public String paySign;
}
