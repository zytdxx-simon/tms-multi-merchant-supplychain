package com.baqiandou.fruit.user.enums;

import com.baqiandou.fruit.common.exceptions.BizException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 店铺状态
 * @author surjur
 */
@AllArgsConstructor
public enum AuditStatusEnum {

    /**
     * 审核中
     */
    AUDIT(1),

    /**
     * 审核成功
     */
    APPROVED(2),

    /**
     * 审核失败
     */
    FAIL(3);

    @Getter
    private Integer value;

    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static AuditStatusEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (AuditStatusEnum auditStatusEnum : values()) {
            if (auditStatusEnum.getValue().equals(value)) {
                return auditStatusEnum;
            }
        }
        throw new BizException("不存在的门店状态");
    }
}
