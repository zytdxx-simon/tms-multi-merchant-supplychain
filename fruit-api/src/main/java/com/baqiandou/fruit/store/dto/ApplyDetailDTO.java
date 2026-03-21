package com.baqiandou.fruit.store.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 门店表(StoreInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-09 14:25:17
 */
@Data
@Accessors(chain = true)
public class ApplyDetailDTO {

    /**
     * 店铺名称
     */
    private String storeName;

    /**
     * 商户id
     */
    private Long merchantInfoId;

    /**
     * 省
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 区
     */
    private String region;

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
     * 1审核中 2审核通过 3审核失败
     */
    private Integer auditStatus;

    /**
     * 审核失败原因
     */
    private String auditReason;

    /**
     * 经度
     */
    private Double lon;

    /**
     * 纬度
     */
    private Double lat;

    /**
     * 备注
     */
    private String remark;

    /**
     * 申请单号
     */
    private String applyCode;

    /**
     * 申请时间
     */
    private Date applyTime;

    /**
     * 通过时间
     */
    private Date approvedTime;
}
