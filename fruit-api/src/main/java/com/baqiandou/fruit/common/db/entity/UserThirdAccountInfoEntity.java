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
 * 第三方账户表(UserThirdAccountInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-17 10:26:42
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("user_third_account_info")
public class UserThirdAccountInfoEntity extends Model<UserThirdAccountInfoEntity> {
    /**
     * 第三方账号序号
     */
    @TableId(type = IdType.AUTO)
    private Integer thirdAccountId;

    /**
     * 渠道类型
     */
    private String channel;

    /**
     * 第三方账号
     */
    private String thirdAccount;

    /**
     * 第三方账号uid
     */
    private String thirdAccountUid;

    /**
     * 第三方平台id，例如：third_account_uid是小程序的open_id, third_accout_platform_id是微信开放平台id
     */
    private String thirdAccountPlatformId;

    /**
     * 是否授权
     */
    private Integer isAuth;

    /**
     * 是否关注公众号
     */
    private Integer isAttention;

    /**
     * 状态 1正常 2冻结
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
     * 用户编码
     */
    private String userInfoCode;


    /**
     * 获取主键值
     *
     * @return 主键值
     */
    @Override
    protected Serializable pkVal() {
        return this.thirdAccountId;
    }
}
