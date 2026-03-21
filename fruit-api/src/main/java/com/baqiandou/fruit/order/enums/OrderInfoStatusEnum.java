package com.baqiandou.fruit.order.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum OrderInfoStatusEnum {

    /**
     * 待支付
     */
    TO_PAY_FREIGHT(1),

    /**
     * 已支付
     */
    HAD_TO_PAY_FREIGHT(2),

    /**
     * 已截单
     */
    HAD_CUT_SHEET(3),

    /**
     * 待送达
     */
    TO_BE_SERVED(4),

    /**
     * 已完成
     */
    COMPLETED(5),

    /**
     * 已取消
     */
    CANCEL(6);

    @Getter
    private Integer value;
}
