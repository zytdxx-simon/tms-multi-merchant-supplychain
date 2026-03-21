package com.baqiandou.fruit.user.param;

import com.baqiandou.fruit.common.param.BaseParam;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class LoginParam extends BaseParam {


    /**
     * 登录方式
     * {@link com.baqiandou.fruit.user.enums.LoginTypeEnum}
     */
    @NotEmpty(message = "登录方式不能为空")
    private String loginType;

    /**
     * 用户类型
     * {@link com.baqiandou.fruit.user.enums.UserTypeEnum}
     */
    @NotEmpty(message = "用户类型不能为空")
    private String userType;

    /**
     * 需要绑定的手机号码
     */
    private String phone;

    /**
     * 手机验证码 h5页面需要用到
     */
    private String verifyCode;

    /**
     * openid
     */
    @NotEmpty(message = "openId不能为空")
    private String openId;

    /**
     * 不包括敏感信息的原始数据字符串，用于计算签名
     */
    private String rawData;

    /**
     * 使用 sha1( rawData + sessionkey ) 得到字符串，用于校验用户信息，详见 用户数据的签名验证和加解密
     */
    private String signature;

    /**
     * 包括敏感数据在内的完整用户信息的加密数据，详见 用户数据的签名验证和加解密
     */
    private String encryptedData;

    /**
     * 加密算法的初始向量，详见 用户数据的签名验证和加解密
     */
    private String iv;
}
