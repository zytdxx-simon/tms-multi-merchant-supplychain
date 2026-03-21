package com.baqiandou.fruit.common.platform.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class PayeeInfoRequest {

    /**
     * 收款方信息 参与方的唯一标识
     */
    private String identity;

    /**
     * 收款方信息
     * 参与方的标识类型，目前支持如下类型：
     * 1、ALIPAY_USER_ID 支付宝的会员ID
     * 2、ALIPAY_LOGON_ID：支付宝登录号，支持邮箱和手机号格式
     */
    private String identityType = "ALIPAY_LOGON_ID";

    /**
     * 参与方真实姓名，如果非空，将校验收款支付宝账号姓名一致性。当identity_type=ALIPAY_LOGON_ID时，本字段必填。
     */
    private String name;
}
