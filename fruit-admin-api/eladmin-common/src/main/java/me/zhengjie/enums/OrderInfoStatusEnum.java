package me.zhengjie.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.zhengjie.exception.BadRequestException;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum OrderInfoStatusEnum {

    /**
     * 待支付运费
     */
    TO_PAY_FREIGHT(1, "待支付运费"),

    /**
     * 已支付运费
     */
    HAD_TO_PAY_FREIGHT(2, "已支付运费"),

    /**
     * 已截单
     */
    HAD_CUT_SHEET(3, "已截单"),

    /**
     * 待送达
     */
    TO_BE_SERVED(4, "待送达"),

    /**
     * 已完成
     */
    COMPLETED(5, "已完成"),

    /**
     * 已取消
     */
    CANCEL(6, "已取消");

    @Getter
    private Integer value;

    @Getter
    private String statusChinese;


    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static OrderInfoStatusEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (OrderInfoStatusEnum orderInfoStatusEnum : values()) {
            if (orderInfoStatusEnum.getValue().equals(value)) {
                return orderInfoStatusEnum;
            }
        }
        throw new BadRequestException("不存在的用户类型");
    }
}
