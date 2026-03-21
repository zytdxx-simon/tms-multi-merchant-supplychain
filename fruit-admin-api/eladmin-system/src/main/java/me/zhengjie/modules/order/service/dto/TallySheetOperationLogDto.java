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
package me.zhengjie.modules.order.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;

/**
* @website https://el-admin.vip
* @description /
* @author Surjur
* @date 2022-03-08
**/
@Data
public class TallySheetOperationLogDto implements Serializable {

    /** 理货单操作日志序号 */
    @ApiModelProperty("理货单操作日志序号")
    private Integer tallySheetOperationLogId;

    /** 商品类型 */
    @ApiModelProperty("商品类型 area普通商品 activity活动商品")
    private String goodsInfoType;

    /** 区域(活动)商品编号 */
    @ApiModelProperty("区域(活动)商品编号")
    private String goodsInfoCode;

    /** 操作人名字 */
    @ApiModelProperty("操作人名字")
    private String operationPersonName;

    /** 操作人联系号码 */
    @ApiModelProperty("操作人联系号码")
    private String operationPersonPhone;

    /** 动作 */
    @ApiModelProperty("动作")
    private String action;

    /** 操作内容 */
    @ApiModelProperty("操作内容")
    private String operationContent;

    /** 操作时间 */
    @ApiModelProperty("操作时间")
    private Timestamp createTime;

    /** 更新时间 */
    @ApiModelProperty("更新时间")
    private Timestamp updateTime;

    /** 理货单编号 */
    @ApiModelProperty("理货单编号")
    private String tallySheetCode;
}