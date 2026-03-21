package me.zhengjie.utils.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.zhengjie.exception.BadRequestException;

/**
 * 支付客户端
 * @author surjur
 */
@AllArgsConstructor
public enum PayTypeEnum {

    /**
     * 微信
     */
    WECHAT("wechat"),

    /**
     * 支付宝
     */
    ALIPAY("alipay"),

    /**
     * 线下
     */
    OFFLINE("offline");

    @Getter
    private String value;

    public static PayTypeEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (PayTypeEnum payTypeEnum : values()) {
            if (payTypeEnum.getValue().equals(value)) {
                return payTypeEnum;
            }
        }
        throw new BadRequestException("不存在的支付客户端");
    }
}
