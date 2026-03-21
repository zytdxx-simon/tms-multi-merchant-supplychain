package com.baqiandou.fruit.common.platform.weixin.impl;

import com.baqiandou.fruit.common.exceptions.BizException;
import me.chanjar.weixin.common.bean.WxJsapiSignature;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author surjur
 */
@Service
public class WxMpOauth2 {

    @Autowired
    private WxMpService wxMpService;

    /**
     * 创建调用jsapi时所需要的签名.
     * @param url
     * @return
     */
    public WxJsapiSignature jsApiConfig(String url) {
        try {
            WxJsapiSignature wxJsapiSignature = wxMpService.createJsapiSignature(url);
            return wxJsapiSignature;
        } catch (Exception e) {
            throw new BizException("jsApiConfig: " + e.getMessage());
        }
    }

    /**
     * 获取openid snsapi_base
     * @param code
     * @return
     */
    public WxOAuth2AccessToken getAccessToken(String code) {
        try {
            return wxMpService.getOAuth2Service().getAccessToken(code);
        } catch (WxErrorException e) {
            throw new BizException("getOpenId获取微信公众号openId失败: " + e.getMessage());
        }
    }
}
