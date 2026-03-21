package com.baqiandou.fruit.order.enums;

import com.baqiandou.fruit.common.exceptions.BizException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum TallySheetDeliveryStatusEnum {

    /**
     * 待配送
     */
    FOR_SHIPPING(1, "待配送"),

    /**
     * 待送达
     */
    TO_BE_SERVED(2, "待送达"),

    /**
     * 已送达
     */
    HAS_BEEN_DELIVERED(3, "已送达"),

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
    public static TallySheetDeliveryStatusEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (TallySheetDeliveryStatusEnum tallySheetDeliveryStatusEnum : values()) {
            if (tallySheetDeliveryStatusEnum.getValue().equals(value)) {
                return tallySheetDeliveryStatusEnum;
            }
        }
        throw new BizException("不存在的理货单配送状态");
    }
}
