
package me.zhengjie.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.zhengjie.exception.BadRequestException;

/**
 * 用户类型
 * @author surjur
 */
@AllArgsConstructor
public enum UserInfoTypeEnum {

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
    public static UserInfoTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (UserInfoTypeEnum userTypeEnum : values()) {
            if (userTypeEnum.getValue().equals(value)) {
                return userTypeEnum;
            }
        }
        throw new BadRequestException("不存在的用户类型");
    }
}
