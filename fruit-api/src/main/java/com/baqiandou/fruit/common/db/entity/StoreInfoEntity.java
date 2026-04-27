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
 * 门店表(StoreInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-17 10:26:28
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("store_info")
public class StoreInfoEntity extends Model<StoreInfoEntity> {
    /**
     * 店铺ID
     */
    @TableId(type = IdType.AUTO)
    private Integer storeInfoId;

    /**
     * 店铺名称
     */
    private String storeName;

    /**
     * 省
     */
    private String province;

    private String provinceCode;

    /**
     * 市
     */
    private String city;

    /**
     * 市code
     */
    private String cityCode;

    /**
     * 区
     */
    private String region;

    private String regionCode;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 店铺联系手机号
     */
    private String contactPhone;

    /**
     * 店铺联系人
     */
    private String contactName;

    /**
     * 店铺logo图
     */
    private String logo;

    /**
     * 店铺门头图
     */
    private String shopImage;

    /**
     * 1审核中 2审核通过 3审核失败
     */
    private Integer auditStatus;

    /**
     * 审核失败原因
     */
    private String auditReason;

    /**
     * 1已上线 2未上线
     */
    private Integer status;

    /**
     * 经度
     */
    private BigDecimal lon;

    /**
     * 纬度
     */
    private BigDecimal lat;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 申请单号
     */
    private String applyCode;

    /**
     * 申请时间
     */
    private Date applyTime;

    /**
     * 通过时间
     */
    private Date approvedTime;

    /**
     * 审核失败时间
     */
    private Date auditFailureTime;

    /**
     * 门店编码
     */
    private String storeInfoCode;

    /**
     * 商户编号
     */
    private String merchantInfoCode;

    /**
     * 门店类型（B2B门店助手授权返回）
     */
    private String storeType;

    /**
     * 企业名称（B2B门店助手授权返回）
     */
    private String businessName;

    /**
     * 营业执照注册号（B2B门店助手授权返回）
     */
    private String businessId;

    /**
     * B2B门店助手 openid（用于消息触达）
     */
    private String b2bOpenid;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.storeInfoId;
    }
}
