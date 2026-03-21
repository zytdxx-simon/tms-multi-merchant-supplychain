package com.baqiandou.fruit.common.enumm;

/**
 * 公共状态枚举
 * @author surjur
 */

public enum IsDeleteEnum {

    /**
     * 0 正常
     */
    NORMAL(0),

    /**
     * 1 已删除
     */
    DELETE(1);


    private Integer value;

    IsDeleteEnum(Integer value) {
        this.value = value;
    }

    public Integer getValue() {
        return value;
    }
}
