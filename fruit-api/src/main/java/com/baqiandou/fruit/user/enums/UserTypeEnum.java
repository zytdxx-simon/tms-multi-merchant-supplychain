package com.baqiandou.fruit.user.enums;

import com.baqiandou.fruit.common.exceptions.BizException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户类型
 * @author surjur
 */
@AllArgsConstructor
public enum UserTypeEnum {

    /**
     * c端用户
     */
    MEMBER("member"),

    /**
     * 商户
     */
    MERCHANT("merchant"),

    /**
     * 司机
     */
    DRIVER("driver"),

    /**
     * 业务员
     */
    BUSINESS("business");

    @Getter
    private String value;

    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static UserTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (UserTypeEnum userTypeEnum : values()) {
            if (userTypeEnum.getValue().equals(value)) {
                return userTypeEnum;
            }
        }
        throw new BizException("不存在的用户类型");
    }
}
