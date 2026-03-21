package com.baqiandou.fruit.store.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class ModifyAddressParam extends BaseParam {

    /**
     * 门店编码
     */
    @NotEmpty(message = "门店编号不能为空")
    private String storeInfoCode;

    /**
     * 详细地址
     */
    @NotEmpty(message = "详细地址不能为空")
    private String address;

    /**
     * 经度
     */
    private BigDecimal lon;

    /**
     * 纬度
     */
    private BigDecimal lat;

}
