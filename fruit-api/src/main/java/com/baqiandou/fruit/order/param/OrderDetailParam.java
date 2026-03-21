package com.baqiandou.fruit.order.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class OrderDetailParam extends BaseParam {

    /**
     * 门店编码
     */
    @NotEmpty(message = "订单号不能为空")
    private String orderNo;
}
