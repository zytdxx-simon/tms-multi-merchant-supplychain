package com.baqiandou.fruit.common.db.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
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
@AllArgsConstructor
@NoArgsConstructor
@TableName("tally_sheet")
public class TallySheetEntity extends Model<TallySheetEntity> {
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Integer tallySheetId;

    /**
     * 理货单编码
     */
    private String tallySheetCode;

    /**
     * 司机端货款订单号
     */
    private String driverOrderNo;

    /**
     * 用户端货款订单号
     */
    private String userOrderNo;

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
     * 城市code
     */
    private String cityCode;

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
     * 需收运费 这个是理货单的需收运费(针对所有订单) 跟订单的需收运费不同(针对一个订单)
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
     * 付运费的订单号
     */
    private String paidFreightOrderNo;

    /**
     * 线下运费实收金额
     */
    private BigDecimal offlineFreightAmount;

    /**
     * 扩展信息 json格式
     */
    private String ext;

    /**
     * 备注
     */
    private String remark;

    /**
     * 备注图片
     */
    private String remarkImg;

    /**
     * 完结备注
     */
    private String finishRemark;

    /**
     * 状态 1待校验 2待支付货款 3待审查 4已完结 5已审查 6已关闭
     */
    private Integer status;

    /**
     * 分配司机时间
     */
    private Date allocateDriverTime;

    /**
     * 校核提交时间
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
     * 更新时间
     */
    private Date updateTime;

    /**
     * 送货人电话
     */
    private String deliveryPhone;

    /**
     * 送货人
     */
    private String deliveryName;

    /**
     * 是否已退运费 1未退 2已退
     */
    private Integer refundFreightAmountStatus;

    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.tallySheetId;
    }
}