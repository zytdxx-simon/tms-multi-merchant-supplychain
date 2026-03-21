package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class DateSignDTO {

    /**
     * 日期
     */
    private String date;

    /**
     * 理货单编号
     */
    private String tallySheetCode;

    /**
     * 理货单状态
     */
    private Integer status;

}
