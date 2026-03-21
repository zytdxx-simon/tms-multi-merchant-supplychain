package com.baqiandou.fruit.user.enums;

import com.baqiandou.fruit.common.exceptions.BizException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 登录方式
 * @author surjur
 */
@AllArgsConstructor
public enum LoginTypeEnum {

    /**
     * 授权登录
     */
    AUTH("auth"),

    /**
     * 短信登录
     */
    SMS("sms");

    @Getter
    private String value;

    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static LoginTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (LoginTypeEnum loginTypeEnum : values()) {
            if (loginTypeEnum.getValue().equals(value)) {
                return loginTypeEnum;
            }
        }
        throw new BizException("不存在的登录方式");
    }
}
