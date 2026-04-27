package com.baqiandou.fruit.tool.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baqiandou.fruit.common.enumm.SmsInfoEnum;
import com.baqiandou.fruit.common.enumm.redis.SmsRedisKeyEnum;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.param.SmsSendParam;
import com.baqiandou.fruit.common.util.SmsUtil;
import com.baqiandou.fruit.tool.param.SendParam;
import com.baqiandou.fruit.tool.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 用户信息接口
 * @author surjur
 */
@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    @Autowired
    private SmsUtil smsUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Value("${sms.dy.sign}")
    private String smsSign;

    @Value("${sms.dy.verify-code-template}")
    private String verifyCodeTemplate;

    @Override
    public void send(SendParam sendParam) {
        SmsInfoEnum smsInfoEnum = SmsInfoEnum.getByValue(sendParam.getType());
        String secondLimitKey = "";
        String dayLimitKey = "";
        SmsInfoEnum smsEnum;
        Map<String, Object> paramMap = new HashMap<>(1);
        switch (smsInfoEnum) {
            case PHONE_LOGIN_VERIFY_CODE:
                secondLimitKey = SmsRedisKeyEnum.LOGIN_PHONE_SECOND_LIMIT.getValue() + sendParam.getPhone();
                dayLimitKey = SmsRedisKeyEnum.LOGIN_PHONE_DAY_LIMIT.getValue() + sendParam.getPhone();
                smsEnum = SmsInfoEnum.PHONE_LOGIN_VERIFY_CODE;
                String code = RandomUtil.randomNumbers(6);
                paramMap.put("code", code);
                break;
            default:
                throw new BizException("短信模板类型错误");
        }
        verifyLimitRule(secondLimitKey, dayLimitKey, smsEnum, sendParam, paramMap);

        //发送短信
        SmsSendParam smsSendParam = new SmsSendParam();
        smsSendParam.setPhone(sendParam.getPhone())
                .setSmsChannel(smsEnum.getSmsChannel())
                .setTemplateCode(verifyCodeTemplate)  // 从配置文件读取
                .setSign(smsSign)  // 从配置文件读取
                .setContent(smsEnum.getContentFormat(paramMap))
                .setContentParam(paramMap)
                .setChildSmsChannel(smsEnum.getSmsChildChannel());
        smsUtil.send(smsSendParam);
    }

    /**
     * 判断短信是否满足发送
     * @param secondLimitKey
     * @param dayLimitKey
     * @param smsEnum
     */
    private void verifyLimitRule(String secondLimitKey, String dayLimitKey, SmsInfoEnum smsEnum, SendParam sendParam, Map<String, Object> param) {
        String secondLimitStr = "";
        if (StrUtil.isNotEmpty(secondLimitKey)) {
            secondLimitStr = redisTemplate.opsForValue().get(secondLimitKey);
        }
        if (StrUtil.isNotEmpty(secondLimitStr)) {
            throw new BizException("太快啦，请稍后重试");
        }
        String dayLimitStr = "";
        if (StrUtil.isNotEmpty(dayLimitKey)) {
            dayLimitStr = redisTemplate.opsForValue().get(dayLimitKey);
        }
        if (StrUtil.isNotEmpty(dayLimitStr)) {
            if (smsEnum.getDayLimit() != 0 && Convert.toInt(dayLimitStr) >= smsEnum.getDayLimit()) {
                throw new BizException("今日该手机号码获取次数已达到上限");
            }
        }

        //如果规则通过就设置缓存时间
        switch (smsEnum) {
            case PHONE_LOGIN_VERIFY_CODE:
                redisTemplate.opsForValue().set(secondLimitKey, "1");
                redisTemplate.expire(secondLimitKey, smsEnum.getSecondLimit(), TimeUnit.SECONDS);
                redisTemplate.opsForValue().increment(dayLimitKey);
                redisTemplate.expire(dayLimitKey, DateUtil.between(new Date(), DateUtil.parseDate(DateUtil.today() + " 23:59:59"), DateUnit.SECOND), TimeUnit.SECONDS);
                redisTemplate.opsForValue().set(SmsRedisKeyEnum.LOGIN_PHONE_VERIFY_CODE.getValue() + sendParam.getPhone(), param.get("code").toString());
                redisTemplate.expire(SmsRedisKeyEnum.LOGIN_PHONE_VERIFY_CODE.getValue() + sendParam.getPhone(), 600, TimeUnit.SECONDS);
                break;
            default:
                break;
        }
    }
}
