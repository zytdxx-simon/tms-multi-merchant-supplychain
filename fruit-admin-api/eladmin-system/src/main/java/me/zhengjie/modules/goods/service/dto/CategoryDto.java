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

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-09
**/
@Data
public class CategoryDto implements Serializable {

    /** 分类id */
    private Integer categoryId;

    /** 分类名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 上级分类id */
    private Integer parentId;

    /** 分类位置 */
    private String type;

    /** 分类权重 */
    private Integer weight;

    /** 分类状态 */
    private Integer status;

    /** 分类图片 */
    private String catpic;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}