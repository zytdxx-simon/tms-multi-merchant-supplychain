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
 * 商户表(MerchantInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-17 10:25:54
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("merchant_info")
public class MerchantInfoEntity extends Model<MerchantInfoEntity> {
    /**
     * 用户id
     */
    @TableId(type = IdType.AUTO)
    private Integer merchantInfoId;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    private String merchantInfoCode;

    /**
     * 登录账号
     */
    private String loginAccount;

    /**
     * 用户基表id
     */
    private String userInfoCode;

    /**
     * 商户名字
     */
    private String merchantName;

    /**
     * 商户联系电话
     */
    private String merchantPhone;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.merchantInfoId;
    }
}
