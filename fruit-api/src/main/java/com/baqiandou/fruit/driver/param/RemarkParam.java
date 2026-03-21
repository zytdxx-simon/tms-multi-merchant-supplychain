package com.baqiandou.fruit.driver.param;

import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class RemarkParam {

    /**
     * 送货单号
     */
    @NotEmpty(message = "送货单号不能为空")
    private String tallySheetCode;

    /**
     * 完结备注
     */
    private String finishRemark;

    /**
     * 备注图片 图片佐证
     */
    private String remarkImg;
}
