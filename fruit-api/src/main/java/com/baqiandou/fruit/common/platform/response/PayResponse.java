package com.baqiandou.fruit.common.platform.response;

import com.baqiandou.fruit.common.platform.weixin.response.WxJsapiCustomSignature;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@ToString
@Accessors(chain = true)
public class PayResponse {

    /**
     * 返回状态
     */
    private String code;

    /**
     * 返回子状态
     */
    private String subCode;

    /**
     * 返回消息
     */
    private String msg;

    /**
     * 返回子消息
     */
    private String subMsg;

    /**
     * 预支付交易会话标识
     */
    private String prepayId;

    /**
     * 二维码链接 <br/>
     * trade_type=NATIVE时有返回，此url用于生成支付二维码，然后提供给用户进行扫码支付。<br/>
     * 注意：code_url的值并非固定，使用时按照URL格式转成二维码即可。时效性为2小时
     */
    private String codeUrl;

    /**
     * chooseWXPay 支付参数
     */
    private WxJsapiCustomSignature wxJsapiCustomSignature;

    /**
     * 是否为B2B订单（用于前端判断使用哪种支付接口）
     */
    private Boolean isB2bOrder;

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

}
