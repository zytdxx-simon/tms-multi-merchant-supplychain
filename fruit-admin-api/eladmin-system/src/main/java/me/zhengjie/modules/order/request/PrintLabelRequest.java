package me.zhengjie.modules.order.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class PrintLabelRequest {

    @ApiModelProperty("理货单生成日期")
    private String generateDate;

    @ApiModelProperty("理货单编号")
    private String tallySheetCode;

    @ApiModelProperty("机器编码")
    private String machineCode;

}
