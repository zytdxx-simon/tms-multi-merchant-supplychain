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
package me.zhengjie.modules.supplier.domain;

import lombok.Data;
import cn.hutool.core.bean.BeanUtil;
import io.swagger.annotations.ApiModelProperty;
import cn.hutool.core.bean.copier.CopyOptions;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.io.Serializable;

/**
* @website https://el-admin.vip
* @description /
* @author zhangyt
* @date 2022-12-16
**/
@Entity
@Data
@Table(name="supplier_info")
public class SupplierInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "supplier_id")
    @ApiModelProperty(value = "供应商id")
    private Integer supplierId;

    @Column(name = "supplier_code",nullable = false)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    @Column(name = "supplier_name",nullable = false)
    @NotBlank
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    @Column(name = "supplier_address")
    @ApiModelProperty(value = "地址")
    private String supplierAddress;

    @Column(name = "supplier_linkman")
    @ApiModelProperty(value = "联系人")
    private String supplierLinkman;

    @Column(name = "supplier_linkmobile")
    @ApiModelProperty(value = "联系电话")
    private String supplierLinkmobile;

    @Column(name = "supplier_type")
    @ApiModelProperty(value = "供应商类型")
    private String supplierType;

    @Column(name = "supplier_fullname")
    @ApiModelProperty(value = "供应商全名")
    private String supplierFullname;

    public void copy(SupplierInfo source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}