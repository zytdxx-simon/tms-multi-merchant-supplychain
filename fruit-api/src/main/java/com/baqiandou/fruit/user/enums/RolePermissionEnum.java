package com.baqiandou.fruit.user.enums;

import com.baqiandou.fruit.common.exceptions.BizException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 一个角色的状态
 * @author surjur
 */
@AllArgsConstructor
public enum RolePermissionEnum {

    /**
     * merchant：没有门店
     */
    ZERO(0),

    /**
     * merchant：只有一家审核中门店
     */
    ONE(1),

    /**
     * merchant：只有一家审核失败门店
     */
    TWO(2),

    /**
     * merchant：有已审核过门店
     */
    THREE(3);

    @Getter
    private Integer value;

    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static RolePermissionEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (RolePermissionEnum rolePermissionEnum : values()) {
            if (rolePermissionEnum.getValue().equals(value)) {
                return rolePermissionEnum;
            }
        }
        throw new BizException("不存在的门店状态");
    }
}
