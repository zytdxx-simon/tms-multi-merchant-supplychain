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
import lombok.experimental.Accessors;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-09
**/
@Entity
@Data
@Accessors(chain = true)
@Table(name="area_goods_info")
public class AreaGoodsInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "area_goods_info_id")
    @ApiModelProperty(value = "区域商品序号 [编辑]")
    private Integer areaGoodsInfoId;

    @Column(name = "area_goods_info_code",unique = true)
    @ApiModelProperty(value = "区域商品编码 [编辑]")
    private String areaGoodsInfoCode;

    @Column(name = "goods_info_code")
    @ApiModelProperty(value = "商品编码")
    private String goodsInfoCode;

    @Column(name = "city_code")
    @ApiModelProperty(value = "城市编码")
    private String cityCode;

    @Column(name = "cost_price")
    @ApiModelProperty(value = "成本单价")
    private BigDecimal costPrice;

    @Column(name = "sale_price")
    @ApiModelProperty(value = "销售单价")
    private BigDecimal salePrice;

    @Column(name = "price_label")
    @ApiModelProperty(value = "售价标签")
    private String priceLabel;

    @Column(name = "status")
    @ApiModelProperty(value = "商品状态 1投放中 2已中止")
    private Integer status;

    @Column(name = "stock")
    @ApiModelProperty(value = "商品库存")
    private Integer stock;

    @Column(name = "sales")
    @ApiModelProperty(value = "销量，可进行更改", hidden = true)
    private Integer sales;

    @Column(name = "actual_sales")
    @ApiModelProperty(value = "销量")
    private Integer actualSales;

    @Column(name = "is_delete")
    @ApiModelProperty(value = "是否已删除", hidden = true)
    private Integer isDelete;

    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间", hidden = true)
    private Date updateTime;

    public void copy(AreaGoodsInfo source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}