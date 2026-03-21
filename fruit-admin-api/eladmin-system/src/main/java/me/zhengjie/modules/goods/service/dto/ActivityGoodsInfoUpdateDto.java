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
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-09
**/
@Data
@Accessors(chain = true)
public class ActivityGoodsInfoUpdateDto implements Serializable {

    @ApiModelProperty(value = "活动商品序号")
    private Integer activityGoodsInfoId;

    @ApiModelProperty(value = "活动商品编码")
    private String activityGoodsInfoCode;

    @ApiModelProperty(value = "商品编码")
    private String goodsInfoCode;

    @ApiModelProperty(value = "城市编码")
    private String cityCode;

    @ApiModelProperty(value = "活动销售单价")
    private BigDecimal salePrice;

    @ApiModelProperty(value = "售价标签")
    private String priceLabel;

    @ApiModelProperty(value = "商品库存")
    private Integer stock;

    @ApiModelProperty(value = "销量，可进行更改 不显示传-1")
    private Integer sales;

    @ApiModelProperty(value = "活动状态 1开始 2暂停 [暂停/开始]")
    private Integer status;

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "权重")
    private Integer weight;
}