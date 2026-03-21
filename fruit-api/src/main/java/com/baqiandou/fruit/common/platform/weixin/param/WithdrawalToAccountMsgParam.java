package com.baqiandou.fruit.common.platform.weixin.param;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class WithdrawalToAccountMsgParam {

    /**
     * 申请时间
     * 2015/05/25 14:58
     */
    private String date;

    /**
     * 提现方式
     */
    private String way;

    /**
     * 提现金额
     */
    private String amount;

    /**
     * 手续费
     */
    private String poundage;

    /**
     * 到账金额
     */
    private String toAccountAmount;

    /**
     * 用户id
     */
    private String userInfoCode;
}
