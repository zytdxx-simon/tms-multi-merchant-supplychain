package com.baqiandou.fruit.store.dto;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 门店选择DTO
 *
 * @author surjur
 * @since 2021-11-09 14:25:17
 */
@Data
@Accessors(chain = true)
public class SwitchListDTO  {

    /**
     * 店铺ID
     */
    private String storeInfoCode;

    /**
     * 店铺名称
     */
    private String storeName;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 店铺门头图
     */
    private String shopImage;

    /**
     * 店铺联系手机号
     */
    private String contactPhone;

    /**
     * 店铺联系人
     */
    private String contactName;

    /**
     * 城市code
     */
    private String cityCode;
}
