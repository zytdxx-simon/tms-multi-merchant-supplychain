package com.baqiandou.fruit.store.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 门店表(StoreInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-17 10:26:28
 */
@Data
@Accessors(chain = true)
public class StoreInfoDTO {

    /**
     * 店铺名称
     */
    private String storeName;

    /**
     * 省
     */
    private String province;

    private String provinceCode;

    /**
     * 市
     */
    private String city;

    /**
     * 市code
     */
    private String cityCode;

    /**
     * 区
     */
    private String region;

    private String regionCode;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 店铺联系手机号
     */
    private String contactPhone;

    /**
     * 店铺联系人
     */
    private String contactName;

    /**
     * 店铺logo图
     */
    private String logo;

    /**
     * 店铺门头图
     */
    private String shopImage;

    /**
     * 经度
     */
    private BigDecimal lon;

    /**
     * 纬度
     */
    private BigDecimal lat;

    /**
     * 门店编码
     */
    private String storeInfoCode;

    /**
     * 商户编号
     */
    private String merchantInfoCode;
}
