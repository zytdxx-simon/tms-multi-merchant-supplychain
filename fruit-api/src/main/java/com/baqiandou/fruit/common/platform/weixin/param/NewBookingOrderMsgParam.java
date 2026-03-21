package com.baqiandou.fruit.common.platform.weixin.param;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class NewBookingOrderMsgParam {

    /**
     * 申请时间
     * 2015-08-16 18:36:05
     */
    private String date;

    /**
     * 用户id
     */
    private String userInfoCode;
}
