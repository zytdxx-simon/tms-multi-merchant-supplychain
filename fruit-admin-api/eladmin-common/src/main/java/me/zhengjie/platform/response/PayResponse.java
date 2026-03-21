package me.zhengjie.platform.response;

import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.zhengjie.platform.weixin.response.WxJsapiCustomSignature;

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
     * chooseWXPay 支付参数
     */
    private WxJsapiCustomSignature wxJsapiCustomSignature;

}
