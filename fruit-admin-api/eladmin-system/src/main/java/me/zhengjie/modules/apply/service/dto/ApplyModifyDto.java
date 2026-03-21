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
package me.zhengjie.modules.apply.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-07
**/
@Data
public class ApplyModifyDto implements Serializable {

    /** 店铺ID */
    @ApiModelProperty(value = "店铺ID/申请单ID")
    private Integer storeInfoId;

    /** 门店编码 */
    @ApiModelProperty(value = "门店编码")
    private String storeInfoCode;

    /** 申请状态 */
    @ApiModelProperty(value = "申请状态 1审核中 2审核通过 3审核失败")
    private Integer auditStatus;

    /** 审核失败原因 */
    @ApiModelProperty(value = "审核失败原因")
    private String auditReason;

    /** 审核通过时间 */
    @ApiModelProperty(value = "审核通过时间")
    private Date approvedTime;
}