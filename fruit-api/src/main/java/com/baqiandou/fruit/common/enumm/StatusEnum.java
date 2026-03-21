package com.baqiandou.fruit.common.enumm;

/**
 * 公共状态枚举
 * @author surjur
 */

public enum StatusEnum {

    /**
     * 1 正常
     */
    NORMAL(1),

    /**
     * 2 冻结/下架/不启用/退款
     */
    FREEZE(2);


    private Integer value;

    StatusEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
