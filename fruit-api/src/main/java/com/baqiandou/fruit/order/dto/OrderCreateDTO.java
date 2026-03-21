package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class OrderCreateDTO {

    /**
     * 弹框文案
     */
    List<String> dialogList;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 收货单编码
     */
    private String tallySheetCode;

    /**
     * 订单状态
     */
    private Integer status;
}
