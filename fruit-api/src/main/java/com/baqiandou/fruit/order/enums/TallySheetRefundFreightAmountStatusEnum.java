package com.baqiandou.fruit.order.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum TallySheetRefundFreightAmountStatusEnum {

    /**
     * 未退
     */
    NO_REFUND(1),

    /**
     * 已退
     */
    HAD_REFUND(2);

    @Getter
    private Integer value;
}
