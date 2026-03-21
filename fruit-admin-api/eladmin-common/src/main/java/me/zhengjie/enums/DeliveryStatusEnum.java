package me.zhengjie.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.zhengjie.exception.BadRequestException;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum DeliveryStatusEnum {

    /**
     * 待配送
     */
    FOR_THE_SHIPPING(1, "待配送"),

    /**
     * 待送达
     */
    TO_BE_SERVED(2, "待送达"),

    /**
     * 已送达
     */
    HAD_DELIVERED(3, "已送达"),

    /**
     * 已取消
     */
    CANCEL(4, "已取消");

    @Getter
    private Integer value;

    @Getter
    private String typeMsg;


    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static DeliveryStatusEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (DeliveryStatusEnum deliveryStatusEnum : values()) {
            if (deliveryStatusEnum.getValue().equals(value)) {
                return deliveryStatusEnum;
            }
        }
        throw new BadRequestException("不存在的配送状态");
    }
}
