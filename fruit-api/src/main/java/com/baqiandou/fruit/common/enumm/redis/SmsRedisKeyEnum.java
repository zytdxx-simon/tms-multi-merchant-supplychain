package com.baqiandou.fruit.common.enumm.redis;

/**
 * @author surjur
 */

public enum SmsRedisKeyEnum {
    /**
     * 绑定短信验证码
     */
    LOGIN_PHONE_VERIFY_CODE("login_phone_verify_code:"),

    /**
     * 绑定短信一天只能收到5条
     */
    LOGIN_PHONE_DAY_LIMIT("login_phone_day_limit:"),

    /**
     * 绑定短信每30秒只能发1条
     */
    LOGIN_PHONE_SECOND_LIMIT("login_phone_second_limit:");

    /**
     * value
     */
    private String value;

    public String getValue() {
        return value;
    }

    private SmsRedisKeyEnum(String value) {
        this.value = value;
    }
}
