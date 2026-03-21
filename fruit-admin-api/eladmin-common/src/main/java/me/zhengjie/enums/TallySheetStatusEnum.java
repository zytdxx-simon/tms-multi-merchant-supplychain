package me.zhengjie.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.zhengjie.exception.BadRequestException;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum TallySheetStatusEnum {

    /**
     * 待校验
     */
    TO_CHECK(1, "待校验"),

    /**
     * 待送达
     */
    TO_MAKE_PAYMENT(2, "待送达"),

    /**
     * 待审查
     */
    TO_REVIEW(3, "待审查"),

    /**
     * 已完结
     */
    COMPLETED(4, "已完结"),

    /**
     * 已审查
     */
    HAD_REVIEW(5, "已审查"),

    /**
     * 已关闭
     */
    CLOSED(6, "已关闭");

    @Getter
    private Integer value;

    @Getter
    private String typeMsg;


    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static TallySheetStatusEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (TallySheetStatusEnum tallySheetStatusEnum : values()) {
            if (tallySheetStatusEnum.getValue().equals(value)) {
                return tallySheetStatusEnum;
            }
        }
        throw new BadRequestException("不存在的理货单状态");
    }
}
