package me.zhengjie.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import me.zhengjie.exception.BadRequestException;

/**
 * @author surjur
 */
@AllArgsConstructor
public enum CityCodeEnum {

    /**
     * 西安市
     */
    XIAN("710000", "西安市"),

    /**
     * 咸阳市
     */
    ACTIVITY("712000", "咸阳市");

    @Getter
    private String code;

    @Getter
    private String name;


    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param code
     * @return
     */
    public static CityCodeEnum getByName(String code) {
        if (code == null) {
            return null;
        }
        for (CityCodeEnum cityCodeEnum : values()) {
            if (cityCodeEnum.getCode().equals(code)) {
                return cityCodeEnum;
            }
        }
        throw new BadRequestException("不存在的城市编码");
    }
}
