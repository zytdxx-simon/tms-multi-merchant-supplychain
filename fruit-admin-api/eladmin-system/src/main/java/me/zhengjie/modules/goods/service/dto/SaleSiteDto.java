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

import java.io.Serializable;
import java.math.BigDecimal;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-09
**/
@Data
public class SaleSiteDto implements Serializable {

    @ApiModelProperty("销售站点")
    private String areaGoodsInfoCityCode;

    @ApiModelProperty("区域商品库存 如果是跟随主商品 直接把主商品库存放入该值")
    private Integer areaGoodsInfoStock;

    @ApiModelProperty("区域商品成本单价 如果是跟随主商品 直接把主商品成本单价放入该值")
    private BigDecimal areaGoodsInfoCostPrice;

    @ApiModelProperty("区域商品销售单价 如果是跟随主商品 直接把主商品销售单价放入该值")
    private BigDecimal areaGoodsInfoSalePrice;

    @ApiModelProperty("区域商品售价标签 如果是跟随主商品 直接把主商品售价标签放入该值,如果默认标签传空即可")
    private String areaGoodsInfoPriceLabel;
}