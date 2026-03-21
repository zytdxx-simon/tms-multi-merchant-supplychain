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
 * 活动商品信息表(ActivityGoodsInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-18 13:58:01
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("activity_goods_info")
public class ActivityGoodsInfoEntity extends Model<ActivityGoodsInfoEntity> {
    /**
     * 活动商品序号
     */
    @TableId(type = IdType.AUTO)
    private Integer activityGoodsInfoId;

    /**
     * 区域商品编码
     */
    private String activityGoodsInfoCode;

    /**
     * 活动id
     */
    private Integer activityId;

    /**
     * 商品编码
     */
    private String goodsInfoCode;

    /**
     * 城市编码
     */
    private String cityCode;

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
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间
     */
    private Date endTime;

    /**
     * 权重
     */
    private Integer weight;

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
        return this.activityGoodsInfoId;
    }
}
