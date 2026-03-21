package me.zhengjie.modules.order.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class GoodsCheckRequest {

    /**
     * 理货单商品ID
     */
    @ApiModelProperty("理货单商品ID")
    private Integer tallySheetGoodsId;

    @ApiModelProperty("实际总重量/总数量")
    private BigDecimal actualTotalWeight;

    @ApiModelProperty("商品数量")
    private Integer goodsNum;
}
