package com.baqiandou.fruit.driver.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class DeliveryNoteCollectDTO {

    /**
     * 送货单号
     */
    private String tallySheetCode;

    /**
     * 收货地址
     */
    private String deliveryAddress;

    /**
     * 收货人
     */
    private String storeContactName;

    /**
     * 联系方式
     */
    private String storeContactPhone;
}
