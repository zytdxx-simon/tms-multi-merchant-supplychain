package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class OrderCancelDTO {

    /**
     * 弹框文案
     */
    List<String> dialogList;
}
