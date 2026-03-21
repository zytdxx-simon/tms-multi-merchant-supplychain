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
package me.zhengjie.modules.merchant.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-08
**/
@Entity
@Data
@Table(name="store_info")
public class StoreInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_info_id")
    @ApiModelProperty(value = "店铺ID/申请单ID")
    private Integer storeInfoId;

    @Column(name = "store_info_code",unique = true)
    @ApiModelProperty(value = "门店编码")
    private String storeInfoCode;

    @Column(name = "apply_code")
    @ApiModelProperty(value = "申请单号", hidden = true)
    private String applyCode;

    @Column(name = "store_name")
    @ApiModelProperty(value = "门店名称")
    private String storeName;

    @Column(name = "merchant_info_code")
    @ApiModelProperty(value = "商户编号", hidden = true)
    private String merchantInfoCode;

    @Column(name = "province")
    @ApiModelProperty(value = "省")
    private String province;

    @Column(name = "province_code")
    @ApiModelProperty(value = "省code")
    private String provinceCode;

    @Column(name = "city")
    @ApiModelProperty(value = "市")
    private String city;

    @Column(name = "city_code")
    @ApiModelProperty(value = "市code")
    private String cityCode;

    @Column(name = "region")
    @ApiModelProperty(value = "区")
    private String region;

    @Column(name = "region_code")
    @ApiModelProperty(value = "区code")
    private String regionCode;

    @Column(name = "address")
    @ApiModelProperty(value = "详细地址")
    private String address;

    @Column(name = "contact_phone")
    @ApiModelProperty(value = "联系方式")
    private String contactPhone;

    @Column(name = "contact_name")
    @ApiModelProperty(value = "联系人")
    private String contactName;

    @Column(name = "logo")
    @ApiModelProperty(value = "店铺logo图", hidden = true)
    private String logo;

    @Column(name = "shop_image")
    @ApiModelProperty(value = "店铺门头图", hidden = true)
    private String shopImage;

    @Column(name = "audit_status")
    @ApiModelProperty(value = "申请状态 1审核中 2审核通过 3审核失败", hidden = true)
    private Integer auditStatus;

    @Column(name = "audit_reason")
    @ApiModelProperty(value = "审核失败原因", hidden = true)
    private String auditReason;

    @Column(name = "status")
    @ApiModelProperty(value = " 1已上线 2未上线", hidden = true)
    private Integer status;

    @Column(name = "lon")
    @ApiModelProperty(value = "经度")
    private BigDecimal lon;

    @Column(name = "lat")
    @ApiModelProperty(value = "纬度")
    private BigDecimal lat;

    @Column(name = "remark")
    @ApiModelProperty(value = "备注", hidden = true)
    private String remark;

    @Column(name = "deliver_memo")
    @ApiModelProperty(value = "送货标识")
    private String deliverMemo;


    @Column(name = "apply_time")
    @ApiModelProperty(value = "提交申请时间", hidden = true)
    private Date applyTime;

    @Column(name = "approved_time")
    @ApiModelProperty(value = "通过时间", hidden = true)
    private Date approvedTime;

    /**
     * 审核失败时间
     */
    @Column(name = "audit_failure_time")
    @ApiModelProperty(value = "审核失败时间")
    private Date auditFailureTime;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间", hidden = true)
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间", hidden = true)
    private Date updateTime;

    public void copy(StoreInfo source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}