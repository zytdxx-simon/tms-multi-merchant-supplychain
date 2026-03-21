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
package me.zhengjie.modules.order.domain;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
* @website https://el-admin.vip
* @description /
* @author surjur
* @date 2021-12-10
**/
@Entity
@Data
@Table(name="tally_sheet")
public class TallySheet implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tally_sheet_id")
    @ApiModelProperty(value = "序号 [分配司机/完结订单/备注]")
    private Integer tallySheetId;

    @Column(name = "tally_sheet_code",unique = true)
    @ApiModelProperty(value = "理货单编码 [分配司机/完结订单/备注]")
    private String tallySheetCode;

    @Column(name = "merchant_info_code")
    @ApiModelProperty(value = "商户编号", hidden = true)
    private String merchantInfoCode;

    @Column(name = "store_info_code")
    @ApiModelProperty(value = "门店编号", hidden = true)
    private String storeInfoCode;

    @Column(name = "store_name")
    @ApiModelProperty(value = "门店", hidden = true)
    private String storeName;

    @Column(name = "store_contact_name")
    @ApiModelProperty(value = "联系人名字", hidden = true)
    private String storeContactName;

    @Column(name = "store_contact_phone")
    @ApiModelProperty(value = "联系人电话", hidden = true)
    private String storeContactPhone;

    @Column(name = "delivery_address")
    @ApiModelProperty(value = "送货地址", hidden = true)
    private String deliveryAddress;

    @Column(name = "delivery_address_lon")
    @ApiModelProperty(value = "送货地址经度", hidden = true)
    private BigDecimal deliveryAddressLon;

    @Column(name = "delivery_address_lat")
    @ApiModelProperty(value = "送货地址纬度", hidden = true)
    private BigDecimal deliveryAddressLat;

    @Column(name = "delivery_phone")
    @ApiModelProperty(value = "送货人电话 [分配司机]")
    private String deliveryPhone;

    @Column(name = "delivery_name")
    @ApiModelProperty(value = "送货人 [分配司机]")
    private String deliveryName;

    @Column(name = "pay_type")
    @ApiModelProperty(value = "货款支付类型 微信wechat 支付宝alipay 线下支付offline", hidden = true)
    private String payType;

    @Column(name = "forecast_total_amount")
    @ApiModelProperty(value = "预估总金额", hidden = true)
    private BigDecimal forecastTotalAmount;

    @Column(name = "forecast_discount_amount")
    @ApiModelProperty(value = "优惠金额", hidden = true)
    private BigDecimal forecastDiscountAmount;

    @Column(name = "forecast_real_pay_amount")
    @ApiModelProperty(value = "预估实付总金额", hidden = true)
    private BigDecimal forecastRealPayAmount;

    @Column(name = "actual_total_amount")
    @ApiModelProperty(value = "实际总金额", hidden = true)
    private BigDecimal actualTotalAmount;

    @Column(name = "actual_discount_amount")
    @ApiModelProperty(value = "实际优惠总金额", hidden = true)
    private BigDecimal actualDiscountAmount;

    @Column(name = "actual_real_pay_amount")
    @ApiModelProperty(value = "实际实付总金额 [完结订单]" )
    private BigDecimal actualRealPayAmount;

    @Column(name = "paid_freight_order_no")
    @ApiModelProperty(value = "付运费的订单号", hidden = true)
    private String paidFreightOrderNo;

    @Column(name = "need_freight_amount")
    @ApiModelProperty(value = "需收运费", hidden = true)
    private BigDecimal needFreightAmount;

    @Column(name = "refund_freight_amount")
    @ApiModelProperty(value = "已退运费", hidden = true)
    private BigDecimal refundFreightAmount;

    @Column(name = "actual_freight_amount")
    @ApiModelProperty(value = "实收运费", hidden = true)
    private BigDecimal actualFreightAmount;

    @Column(name = "offline_freight_amount")
    @ApiModelProperty(value = "线下运费实收金额 [完结订单]")
    private BigDecimal offlineFreightAmount;

    @Column(name = "ext")
    @ApiModelProperty(value = "扩展信息 json格式", hidden = true)
    private String ext;

    @Column(name = "remark")
    @ApiModelProperty(value = "备注 [理货单备注]" )
    private String remark;

    @Column(name = "remark_img")
    @ApiModelProperty(value = "备注图片 图片佐证 [完结订单]")
    private String remarkImg;

    @Column(name = "finish_remark")
    @ApiModelProperty(value = "完结备注 [完结订单]")
    private String finishRemark;

    @Column(name = "status")
    @ApiModelProperty(value = "理货单状态 1待校验 2已校验 3已发货 4已完成 [分配司机-传1/完结订单-传4]")
    private Integer status;

    /**
     * 分配司机时间
     */
    @Column(name = "allocate_driver_time")
    @ApiModelProperty(value = "分配司机时间 [分配司机]")
    private Date allocateDriverTime;

    @Column(name = "check_time")
    @ApiModelProperty(value = "校验时间")
    private Date checkTime;

    @Column(name = "delivery_time")
    @ApiModelProperty(value = "司机送货时间")
    private Date deliveryTime;

    @Column(name = "complete_time")
    @ApiModelProperty(value = "完成时间 [完结订单]")
    private Date completeTime;

    @Column(name = "create_time")
    @ApiModelProperty(value = "生成时间", hidden = true)
    private Date createTime;

    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间", hidden = true)
    private Date updateTime;

    @Column(name = "city_code")
    @ApiModelProperty(value = "城市编码", hidden = true)
    private String cityCode;

    @Column(name = "deliver_memo")
    @ApiModelProperty(value = "送货标志", hidden = true)
    private String deliverMemo;

    public void copy(TallySheet source){
        BeanUtil.copyProperties(source,this, CopyOptions.create().setIgnoreNullValue(true));
    }
}