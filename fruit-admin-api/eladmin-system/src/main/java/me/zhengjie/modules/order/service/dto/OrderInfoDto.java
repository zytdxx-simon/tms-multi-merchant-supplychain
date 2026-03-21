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
public class OrderInfoDto implements Serializable {

    /** 序号 */
    private Integer orderInfoId;

    /** 订单号 */
    private String orderNo;

    /** 外部订单号 */
    private String outTradeNo;

    /** 商户编号 */
    private String merchantInfoCode;

    /** 门店编号 */
    private String storeInfoCode;

    /** 理货单编码 */
    private String tallySheetCode;

    /** 预估订单金额 */
    private BigDecimal orderAmount;

    /** 预估优惠金额 */
    private BigDecimal discountAmount;

    /** 预估实付金额 */
    private BigDecimal realPayAmount;

    /** 需收运费 */
    private BigDecimal needFreightAmount;

    /** 实付运费 */
    private BigDecimal freightAmount;

    /** 已退运费 */
    private BigDecimal refundFreightAmount;

    /** 需要预付的金额 ---此系统是订单总金额*/
    private BigDecimal needForePayAmount;


    /** 支付类型 微信wechat 支付宝alipay 线下支付offline */
    private String payType;

    /** 扩展信息 json格式 */
    private String ext;

    /** 备注 */
    private String remark;

    /** 订单状态 */
    private Integer status;

    /** 支付时间 */
    private Date payTime;

    /** 截单时间 */
    private Date cutOffTime;

    /** 送达时间 */
    private Date deliveryTime;

    /** 完成时间 */
    private Date completeTime;

    /** 下单时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}