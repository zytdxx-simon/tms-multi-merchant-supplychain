package com.baqiandou.fruit.order.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum FreightTemplateConditionEnum {

    /**
     * 大于
     */
    DAYU(">"),

    /**
     * 大于等于
     */
    DAYU_DENGYU(">="),

    /**
     * 已校验
     */
    XIAOYU("<"),

    /**
     * 已发货
     */
    XIAOYU_DENGYU("<=");

    @Getter
    private String value;
}
