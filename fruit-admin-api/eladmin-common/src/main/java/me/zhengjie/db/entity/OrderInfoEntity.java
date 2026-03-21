package me.zhengjie.db.entity;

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
 * 订单信息表(OrderInfo)表实体类
 *
 * @author surjur
 * @since 2021-12-13 09:55:45
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("order_info")
public class OrderInfoEntity extends Model<OrderInfoEntity> {
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Integer orderInfoId;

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
     * 需收运费
     */
    private BigDecimal needFreightAmount;

    /**
     * 实付运费
     */
    private BigDecimal freightAmount;

    /**
     * 已退运费
     */
    private BigDecimal refundFreightAmount;


    /**
     * 需要预付金额
     */
    private BigDecimal needForePayAmount;

    /**
     * 支付类型 微信wechat 支付宝alipay 线下支付offline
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
     * 后台备注
     */
    private String backgroundRemark;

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

    /**
     * 更新时间
     */
    private Date updateTime;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.orderInfoId;
    }
}
