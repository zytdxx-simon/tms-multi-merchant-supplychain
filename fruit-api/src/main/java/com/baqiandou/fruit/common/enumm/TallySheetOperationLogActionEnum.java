package com.baqiandou.fruit.common.enumm;

import com.baqiandou.fruit.common.exceptions.BizException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 送货单操作日志类型
 * @author surjur
 */
@AllArgsConstructor
public enum TallySheetOperationLogActionEnum {

    /**
     * 扫码校核
     */
    SCAN_CHECK("scan_check", "商家端扫码校核"),

    /**
     * 校核
     */
    CHECK("check", "商家端校核");

    @Getter
    private String value;

    @Getter
    private String msg;

    public static TallySheetOperationLogActionEnum getByValue(String value) {
        if (value == null) {
            return null;
        }
        for (TallySheetOperationLogActionEnum tallySheetOperationLogActionEnum : values()) {
            if (tallySheetOperationLogActionEnum.getValue().equals(value)) {
                return tallySheetOperationLogActionEnum;
            }
        }
        throw new BizException("不存在的日志类型");
    }

}
