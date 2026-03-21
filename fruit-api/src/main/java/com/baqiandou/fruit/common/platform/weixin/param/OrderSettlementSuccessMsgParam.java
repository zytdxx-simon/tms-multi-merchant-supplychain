package com.baqiandou.fruit.common.platform.weixin.param;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class OrderSettlementSuccessMsgParam {

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 订单时间
     * 2021-07-05 12:01:00
     */
    private String createTime;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 返利金额
     */
    private String rebate;

    /**
     * 当前余额
     */
    private String balance;

    /**
     * 用户id
     */
    private String UserinfoCode;
}
