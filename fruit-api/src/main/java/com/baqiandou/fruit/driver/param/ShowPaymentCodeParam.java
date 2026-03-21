package com.baqiandou.fruit.driver.param;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class ShowPaymentCodeParam {

    /**
     * 送货单号
     */
    @NotEmpty(message = "送货单号不能为空")
    private String tallySheetCode;

    /**
     * 不用前端传
     */
    private String clientIp;
}
