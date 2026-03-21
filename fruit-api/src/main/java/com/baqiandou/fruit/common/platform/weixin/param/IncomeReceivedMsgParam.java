package com.baqiandou.fruit.common.platform.weixin.param;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class IncomeReceivedMsgParam {

    /**
     * 收益金额
     */
    private String rebate;

    /**
     * 收益来源
     */
    private String source;

    /**
     * 到账时间
     */
    private String time;

    /**
     * 用户id
     */
    private String userInfoCode;
}
