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
public class ActivityGoodsDetailParam extends BaseParam {

    /**
     * 活动商品编码
     */
    @NotEmpty(message = "商品编码不能为空")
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
