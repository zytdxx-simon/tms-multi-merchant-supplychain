package com.baqiandou.fruit.tool.service;

import com.baqiandou.fruit.tool.param.SendParam;

/**
 * @author surjur
 */
public interface SmsService {

    /**
     * 发送短信
     * @param sendParam
     */
    void send(SendParam sendParam);
}
