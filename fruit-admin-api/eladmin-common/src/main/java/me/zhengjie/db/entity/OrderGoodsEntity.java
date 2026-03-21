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
 * 订单商品表(OrderGoods)表实体类
 *
 * @author surjur
 * @since 2021-12-13 10:45:09
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("order_goods")
public class OrderGoodsEntity extends Model<OrderGoodsEntity> {
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Integer orderGoodsId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 门店编号
     */
    private String storeInfoCode;

    /**
     * 理货单编码
     */
    private String tallySheetCode;

    /**
     * 商品类型 area区域商品 activity活动商品
     */
    private String goodsType;

    /**
     * 区域/活动商品编号(area_goods_info/activity_goods_info)表里的code
     */
    private String goodsInfoCode;

    /**
     * goods_info表里的goods_info_code
     */
    private String goodsTempCode;

    /**
     * 商品名字
     */
    private String goodsName;

    /**
     * 商品主图
     */
    private String goodsImg;

    /**
     * 商品原始价格，目前针对活动商品
     */
    private BigDecimal originalSalePrice;

    /**
     * 销售单价
     */
    private BigDecimal salePrice;

    /**
     * 单价单位
     */
    private String priceUnit;

    /**
     * 售价单位
     */
    private String sellUnit;

    /**
     * 预估重量/数量
     */
    private BigDecimal forecastWeight;

    /**
     * 商品数量
     */
    private Integer goodsNum;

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
     * 商品规格
     */
    private String specification;

    /**
     * 售后编号
     */
    private String afterSaleCode;

    /**
     * 1正常 2已退款
     */
    private Integer status;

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
        return this.orderGoodsId;
    }
}
