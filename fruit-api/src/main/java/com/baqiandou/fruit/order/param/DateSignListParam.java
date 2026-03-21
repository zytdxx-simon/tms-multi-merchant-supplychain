package com.baqiandou.fruit.order.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class DateSignListParam extends BaseParam {

    /**
     * 年和月 例如 2021-12
     */
    @NotEmpty(message = "日期不能为空")
    private String yearAndMonth;

    /**
     * 门店编码
     */
    @NotEmpty(message = "门店编码不能为空")
    private String storeInfoCode;
}
