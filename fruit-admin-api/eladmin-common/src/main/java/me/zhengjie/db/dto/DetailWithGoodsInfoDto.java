package me.zhengjie.db.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author surjur
 */
@Data
public class DetailWithGoodsInfoDto {

    @ApiModelProperty("区域/秒杀商品编码")
    private String goodsInfoCode;

    @ApiModelProperty("区域/秒杀商品销售单价")
    private BigDecimal salePrice;

    @ApiModelProperty("商品名称")
    private String goodsInfoName;

    @ApiModelProperty("预估重量/数量")
    private BigDecimal forecastWeight;

    @ApiModelProperty("售价单位")
    private String sellUnit;
}
