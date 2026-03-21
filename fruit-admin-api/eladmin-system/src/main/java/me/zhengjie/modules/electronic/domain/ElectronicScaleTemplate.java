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
package me.zhengjie.modules.electronic.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author Surjur
* @date 2022-03-07
**/
@Entity
@Data
@Table(name="electronic_scale_template")
public class ElectronicScaleTemplate implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "electronic_scale_template_id")
    @ApiModelProperty(value = "电子秤模板序号 [编辑]")
    private Integer electronicScaleTemplateId;

    @Column(name = "electronic_scale_code")
    @ApiModelProperty(value = "电子秤编号 [新增/编辑]")
    private String electronicScaleCode;

    @Column(name = "goods_info_id")
    @ApiModelProperty(value = "区域(活动)商品ID [新增/编辑]")
    private Integer goodsInfoId;

    @Column(name = "goods_info_name")
    @ApiModelProperty(value = "商品名称 [新增/编辑]")
    private String goodsInfoName;

    @Column(name = "goods_info_price_unit")
    @ApiModelProperty(value = "商品单价单位", hidden = true)
    private String goodsInfoPriceUnit;

    @Column(name = "goods_info_sale_price")
    @ApiModelProperty(value = "商品销售单价(按kg单位计算) [新增/编辑]")
    private BigDecimal goodsInfoSalePrice;

    @Column(name = "goods_info_type")
    @ApiModelProperty(value = "商品类型 1区域商品 2活动商品")
    private Integer goodsInfoType;

    @Column(name = "status")
    @ApiModelProperty(value = "状态", hidden = true)
    private Integer status;

    @Column(name = "is_delete")
    @ApiModelProperty(value = "是否已删除", hidden = true)
    private Integer isDelete;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间", hidden = true)
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间", hidden = true)
    private Date updateTime;

    public void copy(ElectronicScaleTemplate source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}