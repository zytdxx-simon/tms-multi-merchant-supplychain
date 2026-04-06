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
package me.zhengjie.modules.goods.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-09
**/
@Entity
@Data
@Table(name="category")
public class Category implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    @ApiModelProperty(value = "分类id [编辑]")
    private Integer categoryId;

    @Column(name = "name")
    @ApiModelProperty(value = "分类名称")
    private String name;

    @Column(name = "description")
    @ApiModelProperty(value = "描述")
    private String description;

    @Column(name = "parent_id")
    @ApiModelProperty(value = "上级分类id")
    private Integer parentId = 0;

    @Column(name = "type")
    @ApiModelProperty(value = "分类位置 1普通分类 2首页分类")
    private String type;

    @Column(name = "weight")
    @ApiModelProperty(value = "分类权重")
    private Integer weight;

    @Column(name = "status")
    @ApiModelProperty(value = "分类状态 1展示 2隐藏 [展示/隐藏]")
    private Integer status;

    @Column(name = "is_delete")
    @ApiModelProperty(value = "是否已删除 0未删除 1已删除", hidden = true)
    private Integer isDelete = 0;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    @Column(name = "catpic")
    @ApiModelProperty(value = "分类图片")
    private String catpic;

    public void copy(Category source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}