package com.baqiandou.fruit.driver.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class DeliveryNoteListDTO {

    /**
     * 送货单号
     */
    private String tallySheetCode;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 配送状态
     */
    private Integer deliveryStatus;

    /**
     * 配送地址
     */
    private String deliveryAddress;

    /**
     * 配送地址经度
     */
    private BigDecimal deliveryAddressLon;

    /**
     * 配送地址纬度
     */
    private BigDecimal deliveryAddressLat;

    /**
     * 联系人名字
     */
    private String storeContactName;

    /**
     * 联系人电话
     */
    private String storeContactPhone;

    /**
     * 收货门店名字
     */
    private String storeName;

    /**
     * 预计送达时间<br/>
     * 没送到之前都是预计12:00，司机点了校核提交之后，送达时间就改成校核提交的时间
     */
    private Date expectDeliveryTime;
}
