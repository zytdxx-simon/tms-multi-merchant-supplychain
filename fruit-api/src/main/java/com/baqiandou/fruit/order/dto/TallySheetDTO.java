package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 理货单(后台)/送货单(司机)/收货单(用户)(TallySheet)表实体类
 *
 * @author makejava
 * @since 2021-12-05 17:50:01
 */
@Data
@Accessors(chain = true)
public class TallySheetDTO {

    /**
     * 理货单编码
     */
    private String tallySheetCode;

    /**
     * 支付交易编号
     */
    private String outTradeNo;

    /**
     * 商户编号
     */
    private String merchantInfoCode;

    /**
     * 门店编号
     */
    private String storeInfoCode;

    /**
     * 收货门店名字
     */
    private String storeName;

    /**
     * 联系人名字
     */
    private String storeContactName;

    /**
     * 联系人电话
     */
    private String storeContactPhone;

    /**
     * 送货地址
     */
    private String deliveryAddress;

    /**
     * 送货地址经度
     */
    private BigDecimal deliveryAddressLon;

    /**
     * 送货地址纬度
     */
    private BigDecimal deliveryAddressLat;

    /**
     * 支付类型 微信wechat 支付宝alipay 线下支付offline
     */
    private String payType;

    /**
     * 预估总订单金额
     */
    private BigDecimal forecastOrderAmount;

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

    /**
     * 需收运费
     */
    private BigDecimal needFreightAmount;

    /**
     * 已退运费
     */
    private BigDecimal refundFreightAmount;

    /**
     * 实收运费
     */
    private BigDecimal actualFreightAmount;

    /**
     * 扩展信息 json格式
     */
    private String ext;

    /**
     * 备注
     */
    private String remark;

    /**
     * 完结备注
     */
    private String finishRemark;

    /**
     * 备注图片
     */
    private String remarkImg;

    /**
     * 状态 1待校验 2待支付货款 3待审查 4已完结 5已审查 6已关闭
     */
    private Integer status;

    /**
     * 分配司机时间
     */
    private Date allocateDriverTime;

    /**
     * 校验时间
     */
    private Date checkTime;

    /**
     * 送达时间
     */
    private Date deliveryTime;

    /**
     * 配送状态 1待配送 2待送达 3已送达 4已取消
     */
    private Integer deliveryStatus;

    /**
     * 完成时间
     */
    private Date completeTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 送货人电话
     */
    private String deliveryPhone;

    /**
     * 送货人
     */
    private String deliveryName;

    /**
     * 商品总数量
     */
    private Integer goodsTotalCount;

    /**
     * 按斤计算的总重量
     */
    private BigDecimal goodsTotalWeight;

    /**
     * 线下运费实收金额
     */
    private BigDecimal offlineFreightAmount;

}