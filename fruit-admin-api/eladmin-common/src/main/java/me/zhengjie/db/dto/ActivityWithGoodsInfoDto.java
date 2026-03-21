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
package me.zhengjie.db.dto;

import lombok.Data;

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
public class ActivityWithGoodsInfoDto implements Serializable {

    /** 活动商品序号 */
    private Integer activityGoodsInfoId;

    /** 活动商品编码 */
    private String activityGoodsInfoCode;

    /** 活动id */
    private Integer activityId;

    /** 商品序号 */
    private Integer goodsInfoId;

    /** 商品编码 */
    private String goodsInfoCode;

    /** 城市编码 */
    private String cityCode;

    /** 活动销售单价 */
    private BigDecimal salePrice;

    /** 售价标签 */
    private String priceLabel;

    /** 活动状态 */
    private Integer status;

    /** 商品库存 */
    private Integer stock;

    /** 销量，可进行更改 */
    private Integer sales;

    /** 实际销量 */
    private Integer actualSales;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    /** 权重 */
    private Integer weight;

    /** 是否已删除 */
    private Integer isDelete;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /**
     * 商品名字
     */
    private String goodsName;

    /**
     * 商品主图
     */
    private String goodsImg;

    private BigDecimal forecastWeight;

}