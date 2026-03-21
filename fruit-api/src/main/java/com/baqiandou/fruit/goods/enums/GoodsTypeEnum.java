package com.baqiandou.fruit.goods.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum GoodsTypeEnum {

    /**
     * 区域商品
     */
    AREA("area"),

    /**
     * 区域活动商品
     */
    ACTIVITY("activity");

    @Getter
    private String value;
}
