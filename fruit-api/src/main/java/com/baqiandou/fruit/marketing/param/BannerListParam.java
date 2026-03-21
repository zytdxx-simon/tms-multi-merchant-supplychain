package com.baqiandou.fruit.marketing.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class BannerListParam extends BaseParam {

    /**
     * 城市编码
     */
    private String cityCode;
}
