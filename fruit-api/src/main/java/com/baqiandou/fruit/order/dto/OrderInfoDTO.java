package com.baqiandou.fruit.order.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单信息表(OrderInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-26 14:26:22
 */
@Data
@Accessors(chain = true)
public class OrderInfoDTO {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 外部订单号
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
     * 理货单编码
     */
    private String tallySheetCode;

    /**
     * 预估订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 预估优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 预估实付金额
     */
    private BigDecimal realPayAmount;

    /**
     * 实付运费
     */
    private BigDecimal freightAmount;

    /**
     * 已退运费
     */
    private BigDecimal refundFreightAmount;

    /**
     * 货款支付类型 微信wechat 支付宝alipay 线下支付offline
     */
    private String payType;

    /**
     * 扩展信息 json格式
     */
    private String ext;

    /**
     * 备注
     */
    private String remark;

    /**
     * 状态 1待支付运费 2已支付运费 3已截单 4待送达 5已完成 6已取消
     */
    private Integer status;

    /**
     * 支付时间
     */
    private Date payTime;

    /**
     * 截单时间
     */
    private Date cutOffTime;

    /**
     * 送达时间
     */
    private Date deliveryTime;

    /**
     * 完成时间
     */
    private Date completeTime;

    /**
     * 创建时间
     */
    private Date createTime;
}
