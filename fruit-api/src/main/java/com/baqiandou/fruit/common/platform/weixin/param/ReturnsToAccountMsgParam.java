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
public class ReturnsToAccountMsgParam {

    /**
     * 订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 收益金额
     */
    private BigDecimal rebate;

    /**
     * 到账时间
     */
    private Date date;

    /**
     * 收益来源
     */
    private String source;

    /**
     * 累计收益
     */
    private BigDecimal totalRebate;

    /**
     * 用户id
     */
    private Integer userId;
}
