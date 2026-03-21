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
 * 门店表(StoreInfo)表实体类
 *
 * @author surjur
 * @since 2021-12-13 15:56:08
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

    /**
     * 省code
     */
    private String provinceCode;

    /**
     * 市
     */
    private String city;

    /**
     * 区
     */
    private String region;

    /**
     * 区code
     */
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
     * 门店编码
     */
    private String storeInfoCode;

    /**
     * 申请单号
     */
    private String applyCode;

    /**
     * 商户编号
     */
    private String merchantInfoCode;

    /**
     * 市code
     */
    private String cityCode;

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
     * 送货标识
     */
    private String deliverMemo;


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
