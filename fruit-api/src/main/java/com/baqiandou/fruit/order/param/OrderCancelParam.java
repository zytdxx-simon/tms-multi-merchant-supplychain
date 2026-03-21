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
public class OrderCancelParam extends BaseParam {

    /**
     * 订单号
     */
    @NotEmpty(message = "订单号不能为空")
    private String orderNo;
}
