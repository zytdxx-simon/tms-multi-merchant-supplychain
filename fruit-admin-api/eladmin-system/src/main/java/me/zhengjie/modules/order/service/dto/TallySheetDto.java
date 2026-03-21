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

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-10
**/
@Data
public class TallySheetDto implements Serializable {

    /** 序号 */
    private Integer tallySheetId;

    /** 理货单编码 */
    private String tallySheetCode;

    /** 商户编号 */
    private String merchantInfoCode;

    /** 门店编号 */
    private String storeInfoCode;

    /** 门店 */
    private String storeName;

    /** 联系人名字 */
    private String storeContactName;

    /** 联系人电话 */
    private String storeContactPhone;

    /** 送货地址 */
    private String deliveryAddress;

    /** 送货地址经度 */
    private BigDecimal deliveryAddressLon;

    /** 送货地址纬度 */
    private BigDecimal deliveryAddressLat;

    /** 送货人电话 */
    private String deliveryPhone;

    /** 送货人 */
    private String deliveryName;

    /** 支付类型 微信wechat 支付宝alipay 线下支付offline */
    private String payType;

    /**
     * 预估总金额
     */
    private BigDecimal forecastTotalAmount;

    /**
     * 预估优惠总金额
     */
    private BigDecimal forecastDiscountAmount;

    /**
     * 预估实付总金额
     */
    private BigDecimal forecastRealPayAmount;

    /**
     * 实际总金额
     */
    private BigDecimal actualTotalAmount;

    /**
     * 实际优惠总金额
     */
    private BigDecimal actualDiscountAmount;

    /**
     * 实际实付总金额
     */
    private BigDecimal actualRealPayAmount;


    /** 需收运费 */
    private BigDecimal needFreightAmount;

    /** 已退运费 */
    private BigDecimal refundFreightAmount;

    /** 实收运费 */
    private BigDecimal actualFreightAmount;

    /** 扩展信息 json格式 */
    private String ext;

    /** 备注 */
    private String remark;

    /**
     * 备注图片
     */
    private String remarkImg;

    /** 理货单状态 */
    private Integer status;

    /** 校验时间 */
    private Date checkTime;

    /** 送达时间 */
    private Date deliveryTime;

    /** 完成时间 */
    private Date completeTime;

    /** 生成时间 */
    private Date createTime;

    /** 生成日期 只包含年月日的，用于排序 yyyy-MM-dd */
    private String createDate;

    /** 更新时间 */
    private Date updateTime;

    /** 城市编码 */
    private String cityCode;

    /** 送货标志 */
    private String deliverMemo;

    /**
     * 理货单商品所有的总数
     */
    private Integer goodsAllCount;

    /**
     * 是否已退运费 1未退 2已退
     */
    private Integer refundFreightAmountStatus;
}