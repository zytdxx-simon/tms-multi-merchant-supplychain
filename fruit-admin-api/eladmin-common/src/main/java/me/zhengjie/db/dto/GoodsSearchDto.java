package me.zhengjie.db.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class GoodsSearchDto {

    @ApiModelProperty("商品名字")
    private String goodsInfoName;

    @ApiModelProperty("区域/活动商品编码")
    private String goodsInfoCode;

    @ApiModelProperty("城市编码")
    private String cityCode;

    @ApiModelProperty("区域/活动商品ID")
    private Integer goodsInfoId;
}
