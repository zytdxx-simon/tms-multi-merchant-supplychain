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
package me.zhengjie.modules.supplier.service.dto;

import lombok.Data;
import java.io.Serializable;

/**
* @website https://el-admin.vip
* @description /
* @author zhangyt
* @date 2022-12-16
**/
@Data
public class SupplierInfoDto implements Serializable {

    /** 供应商id */
    private Integer supplierId;

    /** 供应商编码 */
    private String supplierCode;

    /** 供应商名称 */
    private String supplierName;

    /** 地址 */
    private String supplierAddress;

    /** 联系人 */
    private String supplierLinkman;

    /** 联系电话 */
    private String supplierLinkmobile;

    /** 供应商类型 */
    private String supplierType;

    /** 供应商全名 */
    private String supplierFullname;
}