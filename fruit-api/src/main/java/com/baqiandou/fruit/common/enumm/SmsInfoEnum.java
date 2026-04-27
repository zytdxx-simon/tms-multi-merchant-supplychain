package com.baqiandou.fruit.common.enumm;

import cn.hutool.core.util.StrUtil;
import com.baqiandou.fruit.common.exceptions.BizException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 短信模板
 * @author surjur
 */
@AllArgsConstructor
@NoArgsConstructor
public enum SmsInfoEnum {

    /**
     * 手机登录验证码
     * sign：就是阿里云的签名（从配置文件sms.dy.sign读取）
     * templateCode：短信模板代码（从配置文件sms.dy.verify-code-template读取）
     */
    PHONE_LOGIN_VERIFY_CODE("phone_login_verify_code", SmsChannel.ALI_DAYU.getValue(), SmsChildChannel.YZM.getValue(),  10, 30, "VERIFY_CODE_TEMPLATE",  "SIGN_NAME", "您的验证码为{code}, 有效期为10分钟");

    @Getter
    private String value;

    @Getter
    private String smsChannel;

    @Getter
    private String smsChildChannel;

    @Getter
    private Integer dayLimit;

    @Getter
    private Integer secondLimit;

    @Getter
    private String templateCode;

    @Getter
    private String sign;

    @Getter
    private String content;

    public String getContentFormat(Map<String, Object> param) {
        return StrUtil.format(this.content, param);
    }

    /**
     * 根据value返回枚举类型,主要在switch中使用
     * @param value
     * @return
     */
    public static SmsInfoEnum getByValue(String value) {
        if (StrUtil.isEmpty(value)) {
            return null;
        }
        for (SmsInfoEnum sms : values()) {
            if (sms.getValue().equals(value)) {
                return sms;
            }
        }
        throw new BizException("不存在的短信模板信息");
    }
}
