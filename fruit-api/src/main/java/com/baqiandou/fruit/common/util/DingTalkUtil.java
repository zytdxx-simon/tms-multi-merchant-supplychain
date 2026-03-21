package com.baqiandou.fruit.common.util;

import com.dingtalk.api.DefaultDingTalkClient;
import com.dingtalk.api.DingTalkClient;
import com.dingtalk.api.request.OapiRobotSendRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author surjur
 */
@Component
@Slf4j
public class DingTalkUtil {

    @Value("${spring.profiles.active}")
    private String active;

    private final static String PROD_ACTIVE = "prod";

    private final static String LOCAL_ACTIVE = "local";

    //private final static String NOTIFY_URL = "https://oapi.dingtalk.com/robot/send?access_token=e";
    private final static String NOTIFY_URL = "https://oapi.ding.com/robot/send?access_token=e";

    public void sendMsg(String msg) {
        try {
            if (LOCAL_ACTIVE.equals(active)) {
                log.error(msg);
            } else {
                DingTalkClient client = new DefaultDingTalkClient(NOTIFY_URL);
                OapiRobotSendRequest request = new OapiRobotSendRequest();
                request.setMsgtype("text");
                OapiRobotSendRequest.Text text = new OapiRobotSendRequest.Text();
                text.setContent(msg);
                request.setText(text);
                OapiRobotSendRequest.At at = new OapiRobotSendRequest.At();
                at.setIsAtAll(true);
                request.setAt(at);
                client.execute(request);
            }
        } catch (Exception e) {
            log.error("钉钉机器人报错：" + e.getMessage());
        }
    }
}
