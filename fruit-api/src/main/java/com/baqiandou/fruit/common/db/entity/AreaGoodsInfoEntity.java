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
 * 商品信息表(AreaGoodsInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-19 14:05:02
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("area_goods_info")
public class AreaGoodsInfoEntity extends Model<AreaGoodsInfoEntity> {
    /**
     * 区域商品序号
     */
    @TableId(type = IdType.AUTO)
    private Integer areaGoodsInfoId;

    /**
     * 区域商品编码
     */
    private String areaGoodsInfoCode;

    /**
     * 商品编码
     */
    private String goodsInfoCode;

    /**
     * 城市编码
     */
    private String cityCode;

    /**
     * 成本单价
     */
    private BigDecimal costPrice;

    /**
     * 销售单价
     */
    private BigDecimal salePrice;

    /**
     * 售价标签
     */
    private String priceLabel;

    /**
     * 商品状态(1上架 2下架)
     */
    private Integer status;

    /**
     * 商品库存
     */
    private Integer stock;

    /**
     * 销量，可进行更改
     */
    private Integer sales;

    /**
     * 实际销量
     */
    private Integer actualSales;

    /**
     * 是否已删除
     */
    private Integer isDelete;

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
        return this.areaGoodsInfoId;
    }
}
