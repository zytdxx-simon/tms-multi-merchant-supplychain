package me.zhengjie.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.zhengjie.exception.BadRequestException;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum OrderAfterSaleTypeEnum {

    /**
     * 仅退货
     */
    ONLY_RETURN(1, "仅退货"),

    /**
     * 仅退款
     */
    ONLY_REFUND(2, "仅退款"),

    /**
     * 退货退款
     */
    RETURN_REFUND(3, "退货退款");

    @Getter
    private Integer value;

    @Getter
    private String typeChinese;


    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static OrderAfterSaleTypeEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (OrderAfterSaleTypeEnum orderAfterSaleTypeEnum : values()) {
            if (orderAfterSaleTypeEnum.getValue().equals(value)) {
                return orderAfterSaleTypeEnum;
            }
        }
        throw new BadRequestException("不存在的退货类型");
    }
}
