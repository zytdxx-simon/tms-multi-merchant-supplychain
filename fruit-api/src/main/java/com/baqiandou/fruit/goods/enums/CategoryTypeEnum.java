package com.baqiandou.fruit.goods.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum CategoryTypeEnum {

    /**
     * 普通分类
     */
    NORMAL(1),

    /**
     * 首页分类
     */
    INDEX(2);

    @Getter
    private Integer value;
}
