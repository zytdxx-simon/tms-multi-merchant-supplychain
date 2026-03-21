package com.baqiandou.fruit.goods.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class GoodsCountChangeParam extends BaseParam {

    /**
     * 当前门店编码
     */
    @NotEmpty(message = "门店编码不能为空")
    private String storeInfoCode;

    /**
     * 商品编码
     */
    @NotEmpty(message = "商品编码不能为空")
    private String goodsInfoCode;

    /**
     * 数量
     * 如果是0，需要前端调用delGoods接口, 把该商品删了
     */
    private Integer count;

}
