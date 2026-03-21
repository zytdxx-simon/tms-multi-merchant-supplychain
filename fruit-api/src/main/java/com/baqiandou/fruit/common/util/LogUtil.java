package com.baqiandou.fruit.common.util;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 日志工具类
 *
 * @author surjur
 */
@Slf4j
@Component
public class LogUtil {

    @Value("${spring.profiles.active}")
    private String active;

    private final static String PROD_ACTIVE = "prod";

    private final static String LOCAL_ACTIVE = "local";

    private final static String CUSTOM_REQUEST_BODY = "custom_request_body";

   // @Autowired
   // private DingTalkUtil dingTalkUtil;

    @Autowired
    private EmailUtil emailUtil;

    @Async
    public void sendCustomLog(String action, Object query, Object result, Exception e) {
        Map<String, Object> errMap = new HashMap<>(1);
        errMap.put("action", action);
        errMap.put("query", query);
        errMap.put("result", result);
        if (ObjectUtil.isNotNull(e)) {
            errMap.put("exceptionMsg", e.getMessage());
            if (e.getMessage() == null) {
                errMap.put("exceptionMsg", "NPE");
            }
            errMap.put("exceptionTrace", e.getStackTrace());
        }

        //发送钉钉
       // String dingTalkErrorMsg = msgPrefix() + JSONUtil.toJsonPrettyStr(errMap);
        //dingTalkUtil.sendMsg(dingTalkErrorMsg);

        //发送邮件
        String mailErrorMsg = msgPrefix() + JSONUtil.toJsonPrettyStr(errMap);
        if (!LOCAL_ACTIVE.equals(active)) {
            //emailUtil.sendText("fruit20211103@163.com", "SERVER错报报警", mailErrorMsg);
        }
    }

    @Async
    public void slf4jLogException(Exception e) {
        log.error("msg: {} \n trace: {}", e.getMessage(), e.getStackTrace());
    }


    /**
     * 异常日志发送钉钉消息
     * @param ex
     */
    @Async
    public void sendExceptionLog(Exception ex, HttpServletRequest request) {
        try {
            Map<String, Object> bodyMap = new HashMap<>(1);
            Boolean bodyIsJson = true;
            if(StrUtil.isNotEmpty(request.getHeader(CUSTOM_REQUEST_BODY))) {
                try {
                    bodyMap = JSONUtil.parseObj(request.getHeader(CUSTOM_REQUEST_BODY));
                } catch (Exception e){
                    bodyIsJson = false;
                }
            }
            Map<String, Object> exMap = new HashMap<>(2);
            exMap.put("xAuthToken", request.getHeader("x-auth-token"));
            exMap.put("requestMethod", request.getMethod());
            exMap.put("requestUrl", request.getRequestURL());
            exMap.put("requestParam", request.getQueryString());
            if (bodyIsJson) {
                exMap.put("requestBody", bodyMap);
            } else {
                exMap.put("requestBody", request.getHeader(CUSTOM_REQUEST_BODY));
            }
            exMap.put("timestamp", System.currentTimeMillis());

            //发送钉钉
           // String dingTalkErrorMsg = msgPrefix() + JSONUtil.toJsonPrettyStr(exMap) + "\n" + "message: \n" + ex.getMessage();
            //dingTalkUtil.sendMsg(dingTalkErrorMsg);

            //发送邮件
            StringBuffer sb = new StringBuffer();
            StackTraceElement[] stackArray = ex.getStackTrace();
            for (int i = 0; i < stackArray.length; i++) {
                StackTraceElement element = stackArray[i];
                sb.append(element.toString() + "\n");
            }
            String mailErrorMsg = msgPrefix() + JSONUtil.toJsonPrettyStr(exMap) + "\n" + "message:\n" + ex.getMessage() + "\ntrace:\n" + sb;
            if (!LOCAL_ACTIVE.equals(active)) {
                //emailUtil.sendText("zytdxx_126@126.com", "SERVER错报报警", mailErrorMsg);
            }
        } catch (Exception e) {
            log.error("发送日志报错：" + e.getMessage());
        }

    }

    String msgPrefix() {
        return "[" + LocalDateTime.now() + "][" + active + "] 错误警报: \n";
    }
}