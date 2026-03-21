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
public class TallySheetWithGoodsInfoDto implements Serializable {


    /**
     * 序号
     */
    @ApiModelProperty("序号")
    private Integer tallySheetId;

    /**
     * 理货单编码
     */
    @ApiModelProperty("理货单编码")
    private String tallySheetCode;

    /**
     * 商户编号
     */
    @ApiModelProperty("商户编号")
    private String merchantInfoCode;

    /**
     * 门店编号
     */
    @ApiModelProperty("门店编号")
    private String storeInfoCode;

    /**
     * 收货门店名字
     */
    @ApiModelProperty("收货门店名字")
    private String storeName;

    /**
     * 城市code
     */
    @ApiModelProperty("城市code")
    private String cityCode;

    /**
     * 联系人名字
     */
    @ApiModelProperty("联系人名字")
    private String storeContactName;

    /**
     * 联系人电话
     */
    @ApiModelProperty("联系人电话")
    private String storeContactPhone;

    /**
     * 送货地址
     */
    @ApiModelProperty("送货地址")
    private String deliveryAddress;

    /**
     * 送货地址经度
     */
    @ApiModelProperty("送货地址经度")
    private BigDecimal deliveryAddressLon;

    /**
     * 送货地址纬度
     */
    @ApiModelProperty("送货地址纬度")
    private BigDecimal deliveryAddressLat;

    /**
     * 配送状态 1待配送 2待送达 3已送达 4已取消
     */
    @ApiModelProperty("配送状态 1待配送 2待送达 3已送达 4已取消")
    private Integer deliveryStatus;

    /**
     * 支付类型 微信wechat 支付宝alipay 线下支付offline
     */
    @ApiModelProperty("支付类型 微信wechat 支付宝alipay 线下支付offline")
    private String payType;

    /**
     * 预估总金额
     */
    @ApiModelProperty("预估总金额")
    private BigDecimal forecastTotalAmount;

    /**
     * 预估优惠总金额
     */
    @ApiModelProperty("预估优惠总金额")
    private BigDecimal forecastDiscountAmount;

    /**
     * 预估实付总金额
     */
    @ApiModelProperty("预估实付总金额")
    private BigDecimal forecastRealPayAmount;

    /**
     * 实际总金额
     */
    @ApiModelProperty("实际总金额")
    private BigDecimal actualTotalAmount;

    /**
     * 实际优惠总金额
     */
    @ApiModelProperty("实际优惠总金额")
    private BigDecimal actualDiscountAmount;

    /**
     * 实际实付总金额
     */
    @ApiModelProperty("实际实付总金额")
    private BigDecimal actualRealPayAmount;

    /**
     * 需收运费 这个是理货单的需收运费(针对所有订单) 跟订单的需收运费不同(针对一个订单)
     */
    @ApiModelProperty("需收运费 这个是理货单的需收运费(针对所有订单) 跟订单的需收运费不同(针对一个订单)")
    private BigDecimal needFreightAmount;

    /**
     * 已退运费
     */
    @ApiModelProperty("已退运费")
    private BigDecimal refundFreightAmount;

    /**
     * 实收运费
     */
    @ApiModelProperty("实收运费")
    private BigDecimal actualFreightAmount;

    /**
     * 付运费的订单号
     */
    @ApiModelProperty("付运费的订单号")
    private String paidFreightOrderNo;

    /**
     * 线下运费实收金额
     */
    @ApiModelProperty("线下运费实收金额")
    private BigDecimal offlineFreightAmount;

    /**
     * 扩展信息 json格式
     */
    @ApiModelProperty("扩展信息 json格式")
    private String ext;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 备注
     */
    @ApiModelProperty("备注图片")
    private String remarkImg;

    /**
     * 完结备注
     */
    @ApiModelProperty("完结备注")
    private String finishRemark;

    /**
     * 状态 1待校验 2待送达 3待审查 4已完成 5已审查 6已关闭
     */
    @ApiModelProperty("状态 1待校验 2待送达 3待审查 4已完结 5已审查 6已关闭")
    private Integer status;

    /**
     * 校验时间
     */
    @ApiModelProperty("校验时间")
    private Date checkTime;

    /**
     * 分配司机时间
     */
    @ApiModelProperty("分配司机时间")
    private Date allocateDriverTime;

    /**
     * 司机送货时间
     */
    @ApiModelProperty("司机送货时间")
    private Date deliveryTime;

    /**
     * 完成时间
     */
    @ApiModelProperty("完成时间")
    private Date completeTime;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date updateTime;

    /**
     * 送货人电话
     */
    @ApiModelProperty("送货人电话")
    private String deliveryPhone;

    /**
     * 送货人
     */
    @ApiModelProperty("送货人")
    private String deliveryName;

    /**
     * 是否已退运费 1未退 2已退
     */
    @ApiModelProperty("是否已退运费 1未退 2已退")
    private Integer refundFreightAmountStatus;

    /**
     * 登录账号
     */
    @ApiModelProperty("登录账号")
    private String loginAccount;

    @ApiModelProperty("理货单商品列表")
    List<TallySheetGoodsDto> tallySheetGoodsList;
}