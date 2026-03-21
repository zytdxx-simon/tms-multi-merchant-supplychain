package com.baqiandou.fruit.common.platform.weixin.request;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class MaGetAuthInfoRequest {

    /**
     * 微信openid
     */
    private String openId;

    /**
     * 授权code snsapi_userinfo获取的
     */
    private String code;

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
