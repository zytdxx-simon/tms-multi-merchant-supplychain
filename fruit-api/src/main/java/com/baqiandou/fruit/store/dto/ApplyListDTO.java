package com.baqiandou.fruit.store.dto;

import lombok.Data;

import java.util.Date;

/**
 * @author surjur
 */
@Data
public class ApplyListDTO {

    /**
     * 店铺名称
     */
    private String storeName;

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

    /**
     * 审核失败时间
     */
    private Date auditFailureTime;

    /**
     * 1审核中 2审核通过 3审核失败
     */
    private Integer auditStatus;

    /**
     * 审核失败原因
     */
    private String auditReason;
}
