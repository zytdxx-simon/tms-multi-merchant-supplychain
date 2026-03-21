package com.baqiandou.fruit.common.platform.weixin.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.bean.WxMaUserInfo;
import com.baqiandou.fruit.common.enumm.redis.RedisKey;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.platform.weixin.request.MaGetAuthInfoRequest;
import com.baqiandou.fruit.common.platform.weixin.request.MaGetPhoneInfoRequest;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author surjur
 */
@Service
public class WxMaOauth2 {

    @Resource
    private WxMaService wxMaService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public WxMaJscode2SessionResult getSessionData(String code) {
        try {
            return wxMaService.getUserService().getSessionInfo(code);
        } catch (WxErrorException e) {
            throw new BizException("微信小程序获取sessionData失败：" + e.getMessage());
        }
    }

    public WxMaUserInfo getAuthInfo(MaGetAuthInfoRequest maGetAuthInfoRequest) {
        String sessionKey = redisTemplate.opsForValue().get(RedisKey.SESSION_KEY_PREFIX.getValue() + maGetAuthInfoRequest.getOpenId());

        if (!wxMaService.getUserService().checkUserInfo(sessionKey, maGetAuthInfoRequest.getRawData(), maGetAuthInfoRequest.getSignature())) {
            throw new BizException("getAuthInfo: 校验用户加密信息失败");
        }

        return wxMaService.getUserService().getUserInfo(sessionKey, maGetAuthInfoRequest.getEncryptedData(), maGetAuthInfoRequest.getIv());
    }

    public WxMaPhoneNumberInfo getPhoneInfo(MaGetPhoneInfoRequest maGetPhoneInfoRequest) {
        String sessionKey = redisTemplate.opsForValue().get(RedisKey.SESSION_KEY_PREFIX.getValue() + maGetPhoneInfoRequest.getOpenId());

        // 用户信息校验
//        if (!wxMaService.getUserService().checkUserInfo(sessionKey, bindPhoneParam.getRawData(), bindPhoneParam.getSignature())) {
//            throw new BizException("getPhoneInfo: 校验用户加密信息失败");
//        }

        // 解密
        return wxMaService.getUserService().getPhoneNoInfo(sessionKey, maGetPhoneInfoRequest.getEncryptedData(), maGetPhoneInfoRequest.getIv());
    }

}
