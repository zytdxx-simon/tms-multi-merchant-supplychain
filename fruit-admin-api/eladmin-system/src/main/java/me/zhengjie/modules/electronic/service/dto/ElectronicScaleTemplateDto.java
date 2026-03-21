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
package me.zhengjie.modules.electronic.service.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
* @website https://el-admin.vip
* @description /
* @author Surjur
* @date 2022-03-07
**/
@Data
public class ElectronicScaleTemplateDto implements Serializable {

    /** 电子秤模板序号 */
    private Integer electronicScaleTemplateId;

    /** 电子秤编号 */
    private String electronicScaleCode;

    /** 区域(活动)商品ID */
    private Integer goodsInfoId;

    /** 商品名称 */
    private String goodsInfoName;

    /** 商品单价单位 */
    private String goodsInfoPriceUnit;

    /** 商品销售单价(按kg单位计算) */
    private BigDecimal goodsInfoSalePrice;

    /** 商品类型 */
    private Integer goodsInfoType;

    /** 状态 */
    private Integer status;

    /** 是否已删除 */
    private Integer isDelete;

    /** 创建时间 */
    private Timestamp createTime;

    /** 更新时间 */
    private Timestamp updateTime;
}