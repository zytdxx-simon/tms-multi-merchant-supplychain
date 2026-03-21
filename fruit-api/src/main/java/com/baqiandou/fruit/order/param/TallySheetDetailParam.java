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
public class TallySheetDetailParam extends BaseParam {

    /**
     * 收货单编码
     */
    @NotEmpty(message = "收货单编码不能为空")
    private String tallySheetCode;
}
