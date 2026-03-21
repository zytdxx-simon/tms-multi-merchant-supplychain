package me.zhengjie.modules.order.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class GoodsSearchRequest {

    @ApiModelProperty("商品类型 area普通商品 activity活动商品")
    private String goodsType;

    @ApiModelProperty("关键字")
    private String keywords;
}
