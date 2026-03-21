package com.baqiandou.fruit.common.enumm;

/**
 * 短信渠道类型
 * @author surjur
 */

public enum SmsChannel {

    /**
     * 光云
     */
    GUANGYUN("guangyun"),

    /**
     * 阿里大于
     */
    ALI_DAYU("ali_dayu");


    private String value;

    SmsChannel(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
