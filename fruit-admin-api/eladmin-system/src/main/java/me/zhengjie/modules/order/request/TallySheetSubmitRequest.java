package me.zhengjie.modules.order.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class TallySheetSubmitRequest {

    /**
     * 理货单编号
     */
    @ApiModelProperty("理货单编号")
    private String tallySheetCode;
}
