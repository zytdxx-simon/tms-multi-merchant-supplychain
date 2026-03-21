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
package me.zhengjie.modules.order.service.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

/**
* @website https://el-admin.vip
* @author surjur
* @date 2021-12-10
**/
@Data
@Accessors(chain = true)
public class OrderAfterSaleQueryCriteria{

    /**
     * 订单号
     */
    @ApiModelProperty("订单编号")
    private String orderNo;

    /**
     * 外部订单号
     */
    @ApiModelProperty("售后编号")
    private String outTradeNo;

    @ApiModelProperty("商品名称")
    private String goodsInfoName;

    @ApiModelProperty("商品编号")
    private String goodsInfoCode;

    @ApiModelProperty("退款时间")
    private List<Timestamp> createTime;

    @ApiModelProperty(value = "退款时间起", hidden = true)
    private Date createTimeStart;

    @ApiModelProperty(value = "退款时间至", hidden = true)
    private Date createTimeEnd;

    @ApiModelProperty("门店名称")
    private String storeInfoName;

    @ApiModelProperty("门店编码")
    private String storeInfoCode;

    @ApiModelProperty("登录账号")
    private String loginAccount;

    @ApiModelProperty("商户编号")
    private String merchantInfoCode;

    /**
     * 店铺联系人
     */
    @ApiModelProperty("收货人姓名")
    private String contactName;

    /**
     * 店铺联系手机号
     */
    @ApiModelProperty("收货人联系方式")
    private String contactPhone;

    @ApiModelProperty("销售站点")
    private String cityCode;

    @ApiModelProperty("售后状态")
    private Integer status;

    @ApiModelProperty("售后方式")
    private Integer type;
}