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
 * 商品信息表(GoodsInfo)表实体类
 *
 * @author surjur
 * @since 2021-12-16 17:17:23
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("goods_info")
public class GoodsInfoEntity extends Model<GoodsInfoEntity> {
    /**
     * 商品序号
     */
    @TableId(type = IdType.AUTO)
    private Integer goodsInfoId;

    /**
     * 商品编码
     */
    private String goodsInfoCode;

    /**
     * 分类序号
     */
    private Integer categoryId;

    /**
     * 首页分类序号
     */
    private Integer indexCategoryId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 商品描述，可填写商品卖点
     */
    private String goodsDescription;

    /**
     * 商品图片主图
     */
    private String goodsImg;

    /**
     * 商品详情图片、视频，json
     */
    private String goodsDetailImgs;

    /**
     * 商品详情
     */
    private String goodsDetail;

    /**
     * 购物须知
     */
    private String purchaseSpecification;

    /**
     * 成本单价
     */
    private BigDecimal costPrice;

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
     * 预估售价：销售单价 * 预估重量/数量
     */
    private BigDecimal forecastPrice;

    /**
     * 售价标签
     */
    private String priceLabel;

    /**
     * 属性，json格式
     */
    private String attribute;

    /**
     * 权重 数字越小越靠前
     */
    private Integer weight;

    /**
     * 商品状态(1上架 2下架)
     */
    private Integer status;

    /**
     * 商品角标 最多4个字
     */
    private String cornerMark;

    /**
     * 商品标签
     */
    private String tag;

    /**
     * 是否推荐到购物车
     */
    private Integer isRecommendShoppingCart;

    /**
     * 商品库存
     */
    private Integer stock;

    /**
     * 商品规格
     */
    private String specification;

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
        return this.goodsInfoId;
    }
}
