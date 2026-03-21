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
package me.zhengjie.modules.goods.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import me.zhengjie.annotation.Query;

import java.sql.Timestamp;
import java.util.List;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-09
**/
@Data
public class CategoryQueryCriteria{

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("分类名称")
    private String name;

    /** 精确 */
    @Query
    @ApiModelProperty("分类位置 1普通分类 2首页分类")
    private String type;

    /** 精确 */
    @Query
    @ApiModelProperty("分类状态 1展示 2隐藏")
    private Integer status;

    @Query(type = Query.Type.BETWEEN)
    @ApiModelProperty("创建日期")
    private List<Timestamp> createTime;

    @Query(type = Query.Type.BETWEEN)
    @ApiModelProperty("分类权重")
    private List<Integer> weight;

    @Query
    private Integer isDelete = 0;
}