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
import java.util.Date;

/**
 * banner表(Banner)表实体类
 *
 * @author surjur
 * @since 2021-11-11 16:07:00
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("banner")
public class BannerEntity extends Model<BannerEntity> {
    /**
     * banner_id
     */
    @TableId(type = IdType.AUTO)
    private Integer bannerId;

    /**
     * 名字
     */
    private String title;

    /**
     * 类型 1h5链接 2普通商品详情页 3活动商品详情页
     */
    private Integer type;

    /**
     * 链接
     */
    private String url;

    /**
     * 商品编码
     */
    private String goodsInfoCode;

    /**
     * 图片地址
     */
    private String img;

    /**
     * 城市编码
     */
    private String cityCode;

    /**
     * 状态 1正常 2下架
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
        return this.bannerId;
    }
}
