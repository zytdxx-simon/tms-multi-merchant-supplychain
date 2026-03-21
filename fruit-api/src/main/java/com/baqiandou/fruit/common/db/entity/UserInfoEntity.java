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
 * 用户基表(UserInfo)表实体类
 *
 * @author surjur
 * @since 2021-11-17 10:26:36
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@TableName("user_info")
public class UserInfoEntity extends Model<UserInfoEntity> {
    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 真名
     */
    private String realname;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 0未知 1男性 2女性 默认0
     */
    private Integer sex;

    /**
     * 密码hash值
     */
    private String passwordHash;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 电话号码
     */
    private String phone;

    /**
     * 上级ID
     */
    private Integer parentId;

    /**
     * 状态 1正常 2冻结
     */
    private Integer status;

    /**
     * c端用户member 商户merchant 司机driver business业务员
     */
    private String type;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 登录salt
     */
    private String loginSalt;

    /**
     * 用户id
     */
    @TableId(type = IdType.AUTO)
    private Integer userInfoId;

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
        return this.userInfoId;
    }
}
