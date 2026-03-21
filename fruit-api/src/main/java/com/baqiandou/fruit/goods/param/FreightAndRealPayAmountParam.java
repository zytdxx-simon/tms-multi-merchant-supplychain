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
public class FreightAndRealPayAmountParam extends BaseParam {

    /**
     * 当前门店编码
     */
    @NotEmpty(message = "门店编码不能为空")
    private String storeInfoCode;

}
