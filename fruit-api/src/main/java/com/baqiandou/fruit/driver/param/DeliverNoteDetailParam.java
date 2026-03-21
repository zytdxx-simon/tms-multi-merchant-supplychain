package com.baqiandou.fruit.driver.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */

@Data
@Accessors(chain = true)
public class DeliverNoteDetailParam extends BaseParam {

    /**
     * 收货单号
     */
    @NotEmpty(message = "送货单号不能为空")
    private String tallySheetCode;
}
