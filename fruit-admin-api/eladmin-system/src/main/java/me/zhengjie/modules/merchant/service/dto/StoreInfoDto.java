/*
*  Copyright 2019-2020 Zheng Jie
*
*  Licensed under the Apache License, Version 2.0 (the "License");
*  you may not use this file except in compliance with the License.
*  You may obtain a copy of the License at
*
*  http://www.apache.org/licenses/LICENSE-2.0
*
*  Unless required by applicable law or agreed to in writing, software
*  distributed under the License is distributed on an "AS IS" BASIS,
*  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
*  See the License for the specific language governing permissions and
*  limitations under the License.
*/
package me.zhengjie.modules.merchant.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-08
**/
@Data
public class StoreInfoDto implements Serializable {

    /** 店铺ID */
    private Integer storeInfoId;

    /** 门店编码 */
    private String storeInfoCode;

    /** 申请单号 */
    private String applyCode;

    /** 门店名称 */
    private String storeName;

    /** 商户编号 */
    private String merchantInfoCode;

    /** 省 */
    private String province;

    /** 省code */
    private String provinceCode;

    /** 市 */
    private String city;

    /** 市code */
    private String cityCode;

    /** 区 */
    private String region;

    /** 区 */
    private String regionCode;

    /** 详细地址 */
    private String address;

    /** 店铺联系手机号 */
    private String contactPhone;

    /** 店铺联系人 */
    private String contactName;

    /** 店铺logo图 */
    private String logo;

    /** 店铺门头图 */
    private String shopImage;

    /** 申请状态 */
    private Integer auditStatus;

    /** 审核失败原因 */
    private String auditReason;

    /**  1已上线 2未上线 */
    private Integer status;

    /** 经度 */
    private BigDecimal lon;

    /** 纬度 */
    private BigDecimal lat;

    /** 备注 */
    private String remark;

    /** 提交申请时间 */
    private Date applyTime;

    /** 通过时间 */
    private Date approvedTime;

    /**
     * 审核失败时间
     */
    private Date auditFailureTime;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 送货标识*/
    private String deliverMemo;
}