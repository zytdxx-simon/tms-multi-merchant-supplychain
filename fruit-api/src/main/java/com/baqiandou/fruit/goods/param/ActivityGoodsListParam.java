package com.baqiandou.fruit.goods.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class ActivityGoodsListParam extends BaseParam {

    /**
     * 城市码
     */
    private String cityCode;

    /**
     * 活动id, 不用前端传
     */
    private Integer activityId;

    /**
     * 不用前端传
     */
    private String xAuthToken;
}
