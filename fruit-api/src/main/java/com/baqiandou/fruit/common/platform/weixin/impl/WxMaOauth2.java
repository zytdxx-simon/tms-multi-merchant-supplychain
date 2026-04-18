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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author surjur
 */
@Service
@Slf4j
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
        log.info("【WxMaOauth2.getPhoneInfo】开始执行");
        log.info("openId: {}", maGetPhoneInfoRequest.getOpenId());
        
        String redisKey = RedisKey.SESSION_KEY_PREFIX.getValue() + maGetPhoneInfoRequest.getOpenId();
        log.info("Redis Key: {}", redisKey);
        
        String sessionKey = redisTemplate.opsForValue().get(redisKey);
        
        if (sessionKey == null) {
            log.error("sessionKey不存在，可能已过期");
            throw new BizException("登录会话已过期，请重新登录");
        }
        
        log.info("sessionKey获取成功: {}", sessionKey != null ? "****" : "null");
        log.info("encryptedData: {}", maGetPhoneInfoRequest.getEncryptedData() != null ? "****" : "null");
        log.info("iv: {}", maGetPhoneInfoRequest.getIv());

        // 解密
        try {
            log.info("开始解密手机号");
            WxMaPhoneNumberInfo phoneInfo = wxMaService.getUserService().getPhoneNoInfo(
                sessionKey, 
                maGetPhoneInfoRequest.getEncryptedData(), 
                maGetPhoneInfoRequest.getIv()
            );
            
            if (phoneInfo != null) {
                log.info("手机号解密成功: {}", phoneInfo.getPhoneNumber());
            } else {
                log.error("手机号解密返回null");
            }
            
            return phoneInfo;
        } catch (Exception e) {
            log.error("手机号解密失败", e);
            log.error("错误类型: {}", e.getClass().getName());
            log.error("错误信息: {}", e.getMessage());
            throw new BizException("手机号解密失败: " + e.getMessage());
        }
    }

}
