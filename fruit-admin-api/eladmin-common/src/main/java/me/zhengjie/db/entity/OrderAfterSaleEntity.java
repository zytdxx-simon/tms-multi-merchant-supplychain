package me.zhengjie.db.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单售后表(OrderAfterSale)表实体类
 *
 * @author surjur
 * @since 2021-12-21 12:00:43
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("order_after_sale")
public class OrderAfterSaleEntity extends Model<OrderAfterSaleEntity> {
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("序号")
    private Integer orderAfterSaleId;

    /**
     * 订单售后编号
     */
    @ApiModelProperty("订单售后编号")
    private String orderAfterSaleCode;

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    private String orderNo;

    /**
     * 预估退款金额
     */
    @ApiModelProperty("预估退款金额")
    private BigDecimal forecastRefundMoney;

    /**
     * 商品预估售价 销售单价 * 预估重量
     */
    @ApiModelProperty("商品预估售价 销售单价 * 预估重量")
    private BigDecimal forecastSale;

    /**
     * 商品预估应付金额
     */
    @ApiModelProperty("商品预估应付金额")
    private BigDecimal forecastRealPayAmount;

    /**
     * 联系方式：收货人手机号
     */
    @ApiModelProperty("联系方式：收货人手机号")
    private String phone;

    /**
     * 退款方式 1仅退货 2仅退款 3退货退款
     */
    @ApiModelProperty("退款方式 1仅退货 2仅退款 3退货退款")
    private Integer type;

    /**
     * 退货数量
     */
    @ApiModelProperty("退货数量")
    private Integer refundNum;

    /**
     * 退款原因
     */
    @ApiModelProperty("退款原因")
    private String refundReason;

    /**
     * 图片
     */
    @ApiModelProperty("图片")
    private String refundImgs;

    /**
     * 商品名字
     */
    @ApiModelProperty("商品名字")
    private String goodsName;

    /**
     * 商品主图
     */
    @ApiModelProperty("商品主图")
    private String goodsImg;

    /**
     * 销售单价
     */
    @ApiModelProperty("销售单价")
    private BigDecimal salePrice;

    /**
     * 单价单位
     */
    @ApiModelProperty("单价单位")
    private String priceUnit;

    /**
     * 售价单位
     */
    @ApiModelProperty("售价单位")
    private String sellUnit;

    /**
     * 预估重量/数量
     */
    @ApiModelProperty("预估重量/数量")
    private BigDecimal forecastWeight;

    /**
     * 活动/区域商品编码
     */
    @ApiModelProperty("订单售后编号")
    private String goodsInfoCode;

    /**
     * 商品数量
     */
    @ApiModelProperty("订单售后编号")
    private Integer goodsNum;

    /**
     * 商品规格
     */
    @ApiModelProperty("订单售后编号")
    private String specification;

    /**
     * 售后状态 1售后中 2售后结束
     */
    @ApiModelProperty("订单售后编号")
    private Integer status;

    /**
     * 退款时间
     */
    @ApiModelProperty("订单售后编号")
    private Date refundTime;

    /**
     * 创建时间
     */
    @ApiModelProperty("订单售后编号")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("订单售后编号")
    private Date updateTime;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.orderAfterSaleId;
    }
}
