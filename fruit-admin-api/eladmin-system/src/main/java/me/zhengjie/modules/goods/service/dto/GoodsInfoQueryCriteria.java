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

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-09
**/
@Data
public class GoodsInfoQueryCriteria{

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("商品编码")
    private String goodsInfoCode;

    /** 精确 */
    @Query
    @ApiModelProperty("分类ID")
    private Integer categoryId;

    /** 精确 */
    @Query
    @ApiModelProperty("首页分类ID")
    private Integer indexCategoryId;

    @Query
    @ApiModelProperty("是否在购物车商品 0不是 1是")
    private Integer isRecommendShoppingCart;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("商品名称")
    private String goodsName;

    /** 精确 */
    @Query
    @ApiModelProperty("商品状态 1已上架 2未上架 3已售罄")
    private Integer status;

    /** BETWEEN */
    @Query(type = Query.Type.BETWEEN)
    @ApiModelProperty("预估售价区间")
    private List<BigDecimal> forecastPrice;

    @ApiModelProperty("预估售价起")
    private BigDecimal forecastPriceStart;

    @ApiModelProperty("预估售价至")
    private BigDecimal forecastPriceEnd;

    /** BETWEEN */
    @Query(type = Query.Type.BETWEEN)
    @ApiModelProperty("销售单价区间")
    private List<BigDecimal> salePrice;

    @ApiModelProperty("销售单价起")
    private BigDecimal salePriceStart;

    @ApiModelProperty("销售单价至")
    private BigDecimal salePriceEnd;

    @Query(type = Query.Type.BETWEEN)
    @ApiModelProperty("实际销量区间")
    private List<Integer> actualSales;

    @ApiModelProperty("实际销量起")
    private Integer actualSalesStart;

    @ApiModelProperty("实际销量至")
    private Integer actualSalesEnd;

    /** BETWEEN */
    @Query(type = Query.Type.BETWEEN)
    @ApiModelProperty("创建日期区间")
    private List<Timestamp> createTime;

    @Query
    @ApiModelProperty(hidden = true)
    private Integer stock;

    @Query
    @ApiModelProperty(hidden = true)
    private Integer isDelete;
}