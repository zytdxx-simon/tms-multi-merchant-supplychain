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

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-09
**/
@Data
public class OrderInfoWithGoodsInfoDto implements Serializable {

    /** 序号 */
    @ApiModelProperty("序号")
    private Integer orderInfoId;

    /** 订单号 */
    @ApiModelProperty("订单号")
    private String orderNo;

    /** 外部订单号 */
    @ApiModelProperty("外部订单号")
    private String outTradeNo;

    /** 商户编号 */
    @ApiModelProperty("商户编号")
    private String merchantInfoCode;

    /** 门店编号 */
    @ApiModelProperty("门店编号")
    private String storeInfoCode;

    /** 理货单编码 */
    @ApiModelProperty("理货单编码")
    private String tallySheetCode;

    /** 预估订单金额 */
    @ApiModelProperty("预估订单金额")
    private BigDecimal orderAmount;

    /** 预估优惠金额 */
    @ApiModelProperty("预估优惠金额")
    private BigDecimal discountAmount;

    /** 预估实付金额 */
    @ApiModelProperty("预估实付金额")
    private BigDecimal realPayAmount;

    /** 需收运费 */
    @ApiModelProperty("需收运费")
    private BigDecimal needFreightAmount;

    /** 实付运费 */
    @ApiModelProperty("实付运费")
    private BigDecimal freightAmount;

    /** 已退运费 */
    @ApiModelProperty("已退运费")
    private BigDecimal refundFreightAmount;

    /** 支付类型 微信wechat 支付宝alipay 线下支付offline */
    @ApiModelProperty("支付类型 微信wechat 支付宝alipay 线下支付offline")
    private String payType;

    /** 扩展信息 json格式 */
    @ApiModelProperty("扩展信息 json格式")
    private String ext;

    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;

    /** 后台备注 */
    @ApiModelProperty("后台备注")
    private String backgroundRemark;

    /** 订单状态 */
    @ApiModelProperty("订单状态 1待支付运费 2已支付运费 3已截单 4待送达 5已完成 6已取消 7已核验")
    private Integer status;

    /** 支付时间 */
    @ApiModelProperty("支付时间")
    private Date payTime;

    /** 截单时间 */
    @ApiModelProperty("截单时间")
    private Date cutOffTime;

    /** 送达时间 */
    @ApiModelProperty("送达时间")
    private Date deliveryTime;

    /** 完成时间 */
    @ApiModelProperty("完成时间")
    private Date completeTime;

    /** 下单时间 */
    @ApiModelProperty("下单时间")
    private Date createTime;

    /** 更新时间 */
    @ApiModelProperty("更新时间")
    private Date updateTime;

    /**
     * 门店名称
     */
    @ApiModelProperty("门店名称")
    private String storeInfoName;

    /**
     * 联系人
     */
    @ApiModelProperty("联系人")
    private String contactName;

    /**
     * 联系电话
     */
    @ApiModelProperty("联系电话")
    private String contactPhone;

    @ApiModelProperty("省")
    private String province;

    @ApiModelProperty("市")
    private String city;

    @ApiModelProperty("区")
    private String region;

    @ApiModelProperty("详细地址")
    private String address;

    /**
     * 送货人
     */
    @ApiModelProperty("送货人")
    private String deliveryName;

    /**
     * 送货人电话
     */
    @ApiModelProperty("送货人电话")
    private String deliveryPhone;

    /**
     * 登录账号
     */
    @ApiModelProperty("登录账号")
    private String loginAccount;

    /**
     * 分配司机时间
     * 也就是理货单分配司机时间
     */
    @ApiModelProperty("分配司机时间 也就是理货单分配司机时间")
    private Date allocateDriverTime;

    @ApiModelProperty("订单商品列表")
    List<OrderGoodsDto> goodsInfoList;
}