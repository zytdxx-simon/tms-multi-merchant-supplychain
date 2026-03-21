package com.baqiandou.fruit.common.param;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author surjur
 * 文档地址：https://www.yuque.com/docs/share/88717b83-d325-492e-9a69-18e9e050b831?#%20%E3%80%8A%E3%80%8A%E9%80%9A%E8%BF%87%E7%9F%AD%E4%BF%A1%E6%9C%8D%E5%8A%A1API%E5%8F%91%E9%80%81%E8%90%A5%E9%94%80/%E9%80%9A%E7%9F%A5%E7%9F%AD%E4%BF%A1%E3%80%8B%E3%80%8B
 */
@Data
@Accessors(chain = true)
public class GuangyunSendParam {

    /**
     * 签名
     */
    private String smsFreeSignName;

    /**
     * 短信内容
     */
    private String msg;

    /**
     * 电话号码，最多200个
     */
    private String mobile;

    /**
     * 实名认证生成获取
     */
    private String appId;

    /**
     * 时间戳：格式yyyyMMddHHmmss
     */
    private String timestamp;

    /**
     * Md5(appid+timestamp+appsecret)小写32（有效期为5分钟）
     */
    private String sign;
}
