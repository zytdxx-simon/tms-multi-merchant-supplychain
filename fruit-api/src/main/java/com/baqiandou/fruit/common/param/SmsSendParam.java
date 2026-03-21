package com.baqiandou.fruit.common.param;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * 短信发送参数
 * @author surjur
 */
@Data
@Accessors(chain = true)
public class SmsSendParam {

    private String smsChannel;

    private String childSmsChannel;

    private String phone;

    private String sign;

    private Map<String, Object> contentParam;

    private String content;

    private String templateCode;
}
