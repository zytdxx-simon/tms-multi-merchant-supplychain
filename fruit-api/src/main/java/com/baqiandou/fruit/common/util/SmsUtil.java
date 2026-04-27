package com.baqiandou.fruit.common.util;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.baqiandou.fruit.common.enumm.SmsChannel;
import com.baqiandou.fruit.common.enumm.SmsChildChannel;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.param.GuangyunSendParam;
import com.baqiandou.fruit.common.param.SmsSendParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author surjur
 */
@Slf4j
@Repository
public class SmsUtil {

    @Value("${sms.dy.access-key-id}")
    private String dyAccessKeyId;

    @Value("${sms.dy.access-key-secret}")
    private String dyAccessKeySecret;

    @Value("${sms.gy.yx.app-id}")
    private String gyYxAppId;

    @Value("${sms.gy.yx.secret}")
    private String gyYxSecret;

    @Value("${sms.gy.tz.app-id}")
    private String gyTzAppId;

    @Value("${sms.gy.tz.secret}")
    private String gyTzSecret;

    @Value("${sms.gy.yzm.app-id}")
    private String gyYzmAppId;

    @Value("${sms.gy.yzm.secret}")
    private String gyYzmSecret;

    @Value("${sms.gy.send-msg-url}")
    private String gySendMsgUrl;

    private final String FIELD_CODE_VALUE = "OK";

    private final static String FIELD_SUCCESS = "success";

    private final static String FIELD_MSG = "msg";

    private final static String VALUE_SUCCESS = "true";

    /**
     * 发送短信
     * @param smsSendParam {@link SmsSendParam}
     */
    public void send(SmsSendParam smsSendParam) {
        if (SmsChannel.ALI_DAYU.getValue().equals(smsSendParam.getSmsChannel())) {
            aliDayuSend(smsSendParam);
        } else if (SmsChannel.GUANGYUN.getValue().equals(smsSendParam.getSmsChannel())) {
            guangyunSend(smsSendParam);
        } else {
            throw new BizException("短信渠道未知");
        }
    }

    private void aliDayuSend(SmsSendParam smsSendParam) {
        Config config = new Config();
        config.setAccessKeyId(dyAccessKeyId);
        config.setAccessKeySecret(dyAccessKeySecret);
        //config.setAccessKeyId("LTAI5t7KfDJQokGi25X6eHhY");
        //config.setAccessKeySecret("zrQASltZEK6jUPVPuFa3mntLpN01pq");
        //log.info("dyAccessKeyId11='"+dyAccessKeyId+"'");
       // log.info("dyAccessKeySecret11='"+dyAccessKeySecret+"'");
        config.endpoint = "dysmsapi.aliyuncs.com";
        log.info("[SmsUtil] dyAccessKeyId='{}'", dyAccessKeyId != null ? dyAccessKeyId : "null");
        log.info("[SmsUtil] 准备发送短信 - 手机号:{}, 签名:{}, 模板代码:{}", 
                smsSendParam.getPhone(), smsSendParam.getSign(), smsSendParam.getTemplateCode());
        try {
            Client client = new Client(config);
            SendSmsRequest sendSmsRequest = new SendSmsRequest();
            sendSmsRequest.setPhoneNumbers(smsSendParam.getPhone());
            sendSmsRequest.setSignName(smsSendParam.getSign());
            sendSmsRequest.setTemplateCode(smsSendParam.getTemplateCode());
            sendSmsRequest.setTemplateParam(JSONUtil.toJsonStr(smsSendParam.getContentParam()));
            RuntimeOptions runtime = new RuntimeOptions();
            //SendSmsResponse sendSmsResponse = client.sendSms(sendSmsRequest);
            SendSmsResponse sendSmsResponse = client.sendSmsWithOptions(sendSmsRequest, runtime);

            if (ObjectUtil.isNotNull(sendSmsResponse) && ObjectUtil.isNotNull(sendSmsResponse.getBody()) &&
                    !FIELD_CODE_VALUE.equals(sendSmsResponse.getBody().getCode())) {
                log.error("[SmsUtil] 短信发送失败 - Code:{}, Message:{}, RequestId:{}", 
                        sendSmsResponse.getBody().getCode(), 
                        sendSmsResponse.getBody().getMessage(),
                        sendSmsResponse.getBody().getRequestId());
                throw new BizException("dy短信发送失aaa败:" + sendSmsResponse.getBody().getMessage());
            }
            log.info("ali dayu {} send result: {}", sendSmsRequest, sendSmsResponse);
        } catch (Exception e) {
            log.error("[SmsUtil] 短信发送异常 - 签名:{}, 模板:{}, 错误:{}", 
                    smsSendParam.getSign(), smsSendParam.getTemplateCode(), e.getMessage(), e);
            throw new BizException("dy短信发送异aa常:" + e.getMessage());
        }
    }

    /**
     * 光云返回结果 {"requestId":"1","success":true,"errorCode":"xxx","msg":"成功"}
     * @param smsSendParam
     */
    private void guangyunSend(SmsSendParam smsSendParam) {
        try {
            String appId = "", secret = "";
            if (SmsChildChannel.YX.getValue().equals(smsSendParam.getChildSmsChannel())) {
                appId = gyYxAppId;
                secret = gyYxSecret;
            } else if (SmsChildChannel.TZ.getValue().equals(smsSendParam.getChildSmsChannel())) {
                appId = gyTzAppId;
                secret = gyTzSecret;
            } else if (SmsChildChannel.YZM.getValue().equals(smsSendParam.getChildSmsChannel())) {
                appId = gyYzmAppId;
                secret = gyYzmSecret;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String timestamp = sdf.format(new Date());
            String sign = Md5Util.guangyunMd5Encrypt(appId + timestamp + secret);
            GuangyunSendParam guangyunSendParam = new GuangyunSendParam();
            guangyunSendParam.setSmsFreeSignName(smsSendParam.getSign());
            guangyunSendParam.setMsg(smsSendParam.getContent());
            guangyunSendParam.setMobile(smsSendParam.getPhone());
            guangyunSendParam.setAppId(appId);
            guangyunSendParam.setTimestamp(timestamp);
            guangyunSendParam.setSign(sign);

            String result = HttpRequest.post(gySendMsgUrl).header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
                    .body(JSONUtil.toJsonStr(guangyunSendParam))
                    .timeout(20000)
                    .execute()
                    .body();
            if (StrUtil.isNotEmpty(result)) {
                JSONObject resultJson = JSONObject.parseObject(result);
                if (ObjectUtil.isNotEmpty(resultJson.get(FIELD_SUCCESS))
                        && !VALUE_SUCCESS.equals(resultJson.get(FIELD_SUCCESS).toString())) {
                    throw new BizException("gy短信发送失败:" + resultJson.get(FIELD_MSG));
                }
            }
            log.info("gy {} send result: {}", guangyunSendParam, result);
        } catch (Exception e) {
            throw new BizException("gy短信发送异常：" + e.getMessage());
        }
    }
}
