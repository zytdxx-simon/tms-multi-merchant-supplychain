package com.baqiandou.fruit.common.enumm;

import cn.hutool.core.util.StrUtil;
import com.baqiandou.fruit.common.exceptions.BizException;

/**
 * 渠道类型
 * @author surjur
 */

public enum Channel {

    /**
     * 微信公账号
     */
    WECHAT_PUBLIC_ACCOUNT("wechat_public_account"),

    /**
     * 微信公账号订阅
     */
    WECHAT_PUBLIC_ACCOUNT_SUBSCRIBE("wechat_public_account_subscribe"),

    /**
     * 微信小程序
     */
    WECHAT_MINI_PROGRAM("wechat_mini_program"),

    /**
     * 支付宝小程序
     */
    ALIPAY_MINI_PROGRAM("alipay_mini_program"),

    /**
     * 支付宝生活号
     */
    ALIPAY_LIFE_PROGRAM("alipay_life_program");


    private String value;

    Channel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static Channel getByValue(String value) {
        if (StrUtil.isEmpty(value)) {
            return null;
        }
        for (Channel channel : values()) {
            if (channel.getValue().equals(value)) {
                return channel;
            }
        }
        throw new BizException("不存在的渠道");
    }
}
