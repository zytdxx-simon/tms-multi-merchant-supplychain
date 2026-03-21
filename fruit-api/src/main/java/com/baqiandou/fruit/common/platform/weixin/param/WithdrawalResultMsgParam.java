package com.baqiandou.fruit.common.platform.weixin.param;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class WithdrawalResultMsgParam {

    /**
     * 提现结果
     */
    private String result;

    /**
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 提现时间
     */
    private Date date;

    /**
     * 用户id
     */
    private Integer userId;
}
