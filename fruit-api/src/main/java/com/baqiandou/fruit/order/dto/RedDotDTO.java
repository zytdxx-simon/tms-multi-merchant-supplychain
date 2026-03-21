package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class RedDotDTO {

    /**
     * 待配送红点
     */
    private Integer forShipping;

    /**
     * 待收货红点
     */
    private Integer toBeServed;

}
