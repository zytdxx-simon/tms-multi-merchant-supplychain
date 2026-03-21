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
 * 收货单商品表(TallySheetGoods)表实体类
 *
 * @author surjur
 * @since 2021-12-13 13:49:54
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("tally_sheet_goods")
public class TallySheetGoodsEntity extends Model<TallySheetGoodsEntity> {
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Integer tallySheetGoodsId;

    /**
     * 理货单编号
     */
    private String tallSheetCode;

    /**
     * json数据：{"orderNo":"123","remark":"123"}
     */
    private String relatedOrderNo;

    /**
     * 门店编号
     */
    private String storeInfoCode;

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
     * 这个是用来计算销售价格的(预估重量/数量[forecastWeight] * 销售单价[salePrice]) ； 小计就是 销售价格 * 商品数量[goodsNum]',
     */
    private BigDecimal forecastWeight;

    /**
     * 实际总重量/数量
     */
    private BigDecimal actualTotalWeight;

    /**
     * 商品数量
     */
    private Integer goodsNum;

    /**
     * 核验价格 实际总重量\数量 / 商品数量 * 销售单价
     * 平均值，没什么实际意义，只是个参考价值
     */
    private BigDecimal checkSalePrice;

    /**
     * 校核件数
     */
    private Integer checkNumber;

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
     * 实际优惠总金额
     */
    private BigDecimal actualDiscountAmount;

    /**
     * 实际实付总金额
     */
    private BigDecimal actualRealPayAmount;

    /**
     * 实际总金额
     */
    private BigDecimal actualTotalAmount;

    /**
     * 商品规格
     */
    private String specification;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;


    /**
     * 单个商品对应的服务费
     */
    private BigDecimal goodsServiceFee;

    /**
     * 单个商品对应的供应商code
     */
    private String goodsSupplierCode;

    /**
     * 单个商品对应的供应商名称
     */
    private String supplierName;



    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.tallySheetGoodsId;
    }
}
