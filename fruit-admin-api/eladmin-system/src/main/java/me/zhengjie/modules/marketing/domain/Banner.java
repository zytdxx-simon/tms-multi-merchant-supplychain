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
package me.zhengjie.modules.marketing.domain;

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
* @date 2022-03-23
**/
@Entity
@Data
@Table(name="banner")
public class Banner implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "banner_id")
    @ApiModelProperty(value = "bannerID，[新增/编辑]")
    private Integer bannerId;

    @Column(name = "title")
    @ApiModelProperty(value = "名字 [新增/编辑]")
    private String title;

    @Column(name = "type")
    @ApiModelProperty(value = "跳转类型 [新增/编辑]")
    private Integer type;

    @Column(name = "url")
    @ApiModelProperty(value = "链接 [新增/编辑]")
    private String url;

    @Column(name = "goods_info_code")
    @ApiModelProperty(value = "区域/活动商品编码，跟理货单补单搜索获取商品一样，然后填入goods_info_code字段即可 [新增/编辑]")
    private String goodsInfoCode;

    @Column(name = "img")
    @ApiModelProperty(value = "图片 [新增/编辑]")
    private String img;

    @Column(name = "city_code")
    @ApiModelProperty(value = "投放城市 [新增/编辑]")
    private String cityCode;

    @Column(name = "status")
    @ApiModelProperty(value = "状态 [新增/编辑]")
    private Integer status;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间", hidden = true)
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间", hidden = true)
    private Date updateTime;

    public void copy(Banner source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}