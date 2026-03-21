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
public class OrderInfoSimpleDTO {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 理货单编码
     */
    private String tallySheetCode;

    /**
     * 预估实付金额
     */
    private BigDecimal realPayAmount;

    /**
     * 状态 1待支付运费 2已支付运费 3已截单 4待送达 5已完成 6已取消
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 商品相关信息
     */
    private OrderGoodsSimpleDTO orderGoodsSimpleDTO;
}
