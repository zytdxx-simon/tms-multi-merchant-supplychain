package com.baqiandou.fruit.common.platform.request;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class TransferRequest {

    /**
     * 商家侧唯一订单号，由商家自定义。对于不同转账请求，商家需保证该订单号在自身系统唯一。
     */
    private String outBizNo;

    /**
     * 订单总金额，单位为元，精确到小数点后两位，STD_RED_PACKET产品取值范围[0.01,100000000]；
     * TRANS_ACCOUNT_NO_PWD产品取值范围[0.1,100000000]
     */
    private BigDecimal transAmount;

    /**
     * 业务产品码，
     * 单笔无密转账到支付宝账户固定为:
     * TRANS_ACCOUNT_NO_PWD；
     * 收发现金红包固定为:
     * STD_RED_PACKET；
     */
    private String productCode = "TRANS_ACCOUNT_NO_PWD";

    /**
     * 描述特定的业务场景，可传的参数如下：
     * DIRECT_TRANSFER：单笔无密转账到支付宝，B2C现金红包;
     * PERSONAL_COLLECTION：C2C现金红包-领红包
     */
    private String bizScene = "DIRECT_TRANSFER";

    /**
     * 转账业务的标题，用于在支付宝用户的账单里显示
     */
    private String orderTitle;

    /**
     * 收款方信息
     */
    private PayeeInfoRequest payeeInfo;

    /**
     * appid
     */
    private String appId;
}
