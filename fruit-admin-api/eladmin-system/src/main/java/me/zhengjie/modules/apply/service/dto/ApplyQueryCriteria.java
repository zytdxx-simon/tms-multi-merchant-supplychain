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
import me.zhengjie.annotation.Query;

import java.sql.Timestamp;
import java.util.List;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-07
**/
@Data
public class ApplyQueryCriteria {

    /**
     * 相等
     */
    @Query
    @ApiModelProperty(hidden = true)
    private Integer storeInfoId;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("申请单号")
    private String applyCode;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("门店名称")
    private String storeName;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("联系方式")
    private String contactPhone;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("联系人")
    private String contactName;

    /** 精确 */
    @Query
    @ApiModelProperty("申请状态")
    private Integer auditStatus;

    @Query
    @ApiModelProperty(value = "省code")
    private String provinceCode;

    @Query
    @ApiModelProperty(value = "市code")
    private String cityCode;

    @Query
    @ApiModelProperty(value = "区code")
    private String regionCode;

    /** BETWEEN */
    @Query(type = Query.Type.BETWEEN)
    @ApiModelProperty("申请日期")
    private List<Timestamp> applyTime;
}