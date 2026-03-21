package com.baqiandou.fruit.user.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 用户类
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class UserDTO {

    /**
     * 用户id
     */
    private Integer userInfoId;

    /**
     * 用户编码
     */
    private String userInfoCode;

    /**
     * 用户名
     */
    private String username;

    /**
     * 用户类型
     * {@link com.baqiandou.fruit.user.enums.UserTypeEnum}
     */
    private String type;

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
     * 用户状态
     */
    private Integer status;

    /**
     * 角色权限
     * type: merchant <br/>
     * permission: <br/>
     * 0没有已审核门店<br/>
     * 1只有一家审核中门店
     * 2只有一家审核失败门店<br/>
     * 3有已审核过门店<br/>
     */
    private Integer rolePermission;

    /**
     * 用户密码
     */
    private String passwordHash;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 修改时间
     */
    private Date updateTime;

    /**
     * 用户第三方uid
     */
    private String thirdAccountUid;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * jwt token
     */
    private String token;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 加密salt
     */
    private String loginSalt;

    /**
     * 性别
     */
    private Integer sex;

    /**
     * 是否授权
     */
    private Integer isAuth;

    /**
     * 是否关注公众号
     */
    private Integer isAttention;

}
