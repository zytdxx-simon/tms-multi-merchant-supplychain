package com.baqiandou.fruit.goods.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class GoodsDetailParam extends BaseParam {

    /**
     * 区域商品编码
     */
    private String goodsInfoCode;

    /**
     * 城市码
     */
    private String cityCode;

    /**
     * 不用前端传
     */
    private String xAuthToken;
}
