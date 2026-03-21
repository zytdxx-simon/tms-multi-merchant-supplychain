package com.baqiandou.fruit.common.enumm;

/**
 * 短信渠道类型
 * @author surjur
 */

public enum SmsChildChannel {

    /**
     * 营销短信
     */
    YX("yx"),

    /**
     * 通知短信
     */
    TZ("tz"),

    /**
     * 验证码短信
     */
    YZM("yzm");


    private String value;

    SmsChildChannel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
