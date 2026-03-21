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

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import me.zhengjie.annotation.Query;

/**
* @website https://el-admin.vip
* @author Surjur
* @date 2022-03-07
**/
@Data
public class ElectronicScaleTemplateQueryCriteria{

    /** 精确 */
    @Query
    @ApiModelProperty("电子秤编号")
    private String electronicScaleCode;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("商品名字")
    private String goodsInfoName;

    @Query
    @ApiModelProperty(hidden = true)
    private Integer isDelete = 0;

    @Query
    @ApiModelProperty(hidden = true)
    private Integer status = 1;
}