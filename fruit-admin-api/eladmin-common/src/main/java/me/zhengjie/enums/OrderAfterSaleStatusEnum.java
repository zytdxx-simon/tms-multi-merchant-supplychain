package me.zhengjie.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.zhengjie.exception.BadRequestException;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum OrderAfterSaleStatusEnum {

    /**
     * 售后中
     */
    IN_AFTER_SALE(1, "售后中"),

    /**
     * 售后结束
     */
    AFTER_END(2, "售后结束");

    @Getter
    private Integer value;

    @Getter
    private String typeChinese;


    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static OrderAfterSaleStatusEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (OrderAfterSaleStatusEnum orderAfterSaleTypeEnum : values()) {
            if (orderAfterSaleTypeEnum.getValue().equals(value)) {
                return orderAfterSaleTypeEnum;
            }
        }
        throw new BadRequestException("不存在的退货类型");
    }
}
