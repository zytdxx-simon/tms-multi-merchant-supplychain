package me.zhengjie.modules.order.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class CorrectTallySheetRequest {

    /**
     * 类型
     * false 指 num改变的数量 可以为负数 也可能为正数
     * true 指 num的最终值 >=0
     */
    @ApiModelProperty("false指num改变的数量，可以为负数，也可能为正数;true指num的最终值>=0 前端只需传true [修改理货单商品/新增理货单商品]")
    private Boolean isFinalValue;

    @ApiModelProperty("根据isFinalValue情况，意义不同 前端只需传num的最终值 [修改理货单商品/新增理货单商品]")
    private Integer num;

    /**
     * 理货单编号
     */
    @ApiModelProperty("理货单编号 [修改理货单商品/新增理货单商品]")
    private String tallySheetCode;

    @ApiModelProperty("商品类型 area/activity [修改理货单商品/新增理货单商品]")
    private String goodsType;

    /**
     * 商品编码
     */
    @ApiModelProperty("区域/活动商品编码 [修改理货单商品/新增理货单商品]")
    private String goodsInfoCode;

    /**
     * 理货单商品ID
     */
    @ApiModelProperty("理货单商品ID [修改理货单商品]")
    private Integer tallySheetGoodsId;
}
