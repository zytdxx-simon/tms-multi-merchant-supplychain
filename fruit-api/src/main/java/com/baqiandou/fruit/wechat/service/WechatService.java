package com.baqiandou.fruit.wechat.service;

import com.baqiandou.fruit.wechat.param.LoginParam;

/**
 * @author surjur
 */
public interface WechatService {

    /**
     * 微信登录
     * @param loginParam
     * @return
     */
    String login(LoginParam loginParam);

    /**
     * 微信运费支付通知
     * @param message
     */
    void notify(String message);


    /**
     * 微信货款支付通知
     * @param message
     */
    void goodsNotify(String message);

    /**
     * 微信退款通知
     * @param message
     */
    void refundNotify(String message);

    /**
     * 微信理货单退款通知
     * @param message
     */
    void tallySheetRefundNotify(String message);
}
