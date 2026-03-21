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
import java.util.Date;
import java.util.List;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-09
**/
@Data
public class ActivityGoodsInfoQueryCriteria{

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty(hidden = true)
    private String activityGoodsInfoCode;

    /** 模糊 */
    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("商品编码")
    private String goodsInfoCode;

    @Query
    @ApiModelProperty("城市编码")
    private String cityCode;

    @Query(type = Query.Type.INNER_LIKE)
    @ApiModelProperty("商品名称")
    private String goodsName;

    @Query
    @ApiModelProperty("活动状态 1进行中 2已暂停 3待开始 4已结束")
    private Integer status;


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

    @ApiModelProperty("活动预估售价起")
    private BigDecimal forecastPriceStart;

    @ApiModelProperty("活动预估售价至")
    private BigDecimal forecastPriceEnd;

    @ApiModelProperty("活动销售单价起")
    private BigDecimal salePriceStart;

    @ApiModelProperty("活动销售单价至")
    private BigDecimal salePriceEnd;

    @ApiModelProperty(hidden = true)
    private Date startTime;

    @ApiModelProperty(hidden = true)
    private Date endTime;

    @ApiModelProperty("创建日期区间")
    private List<Timestamp> createTime;

    /** BETWEEN */
    @ApiModelProperty(value = "创建日期起", hidden = true)
    private Date createTimeStart;

    @ApiModelProperty(value = "创建日期至", hidden = true)
    private Date createTimeEnd;

    @ApiModelProperty("活动销量起")
    private Integer actualSalesStart;

    @ApiModelProperty("活动销量至")
    private Integer actualSalesEnd;
}