package com.baqiandou.fruit.goods.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 *
 * @author surjur
 * @since 2021-11-16 15:24:07
 */
@Data
@Accessors(chain = true)
public class FreightAndRealPayAmountDTO {

    /**
     * 运费
     */
    private BigDecimal freight;

    /**
     * 订单总金额
     */
    private BigDecimal realPayAmount;

}
