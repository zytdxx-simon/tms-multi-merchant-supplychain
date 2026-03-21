package com.baqiandou.fruit.marketing.enumm;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * banner状态
 * @author surjur
 */
@AllArgsConstructor
public enum BannerStatusEnum {

    /**
     * 正常
     */
    NORMAL(1),

    /**
     * 下架
     */
    OFFLINE(0);


    @Getter
    private Integer value;
}
