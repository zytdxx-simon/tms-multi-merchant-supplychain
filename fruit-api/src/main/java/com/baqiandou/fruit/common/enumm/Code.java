package com.baqiandou.fruit.common.enumm;

/**
 * code 枚举类
 * @author surjur
 */
public enum Code {

    /**
     * 成功
     */
    SUCCESS(0, "成功"),


    /**
     * 失败
     */
    FAIL(-1, "失败"),

    /**
     * 鉴权失败
     */
    NON_AUTHORITATIVE_INFORMATION(203, "登录已过期"),

    /**
     * 账号被冻结
     */
    FREEZE(403, "账号被冻结"),

    /**
     * 频繁点击
     */
    FREQUENT_CLICK(409, "请不要频繁点击"),

    /**
     * 系统错误
     */
    SYSTEM_ERROR(500, "系统错误");

    /**
     * value
     */
    private int value;

    /**
     * 报错内容
     */
    private String msg;

    Code(int code, String msg) {
        this.value = code;
        this.msg = msg;
    }

    public int getValue() {
        return this.value;
    }

    public String getMsg() {
        return this.msg;
    }
}
