package com.baqiandou.fruit.common.handler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONException;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * @author surjur
 */
@Slf4j
@ControllerAdvice
public class ResponseHeaderAdvice implements ResponseBodyAdvice<Object> {

    private final static String CUSTOM_REQUEST_BODY = "custom_request_body";

    @Override
    public boolean supports(MethodParameter methodParameter, Class<? extends HttpMessageConverter<?>> aClass) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object o, MethodParameter methodParameter, MediaType mediaType, Class<? extends HttpMessageConverter<?>> aClass,
                                  ServerHttpRequest serverHttpRequest, ServerHttpResponse serverHttpResponse) {

        try {
            Map<String, Object> map = new LinkedHashMap<>();
            HttpServletRequest servletRequest = ((ServletServerHttpRequest) serverHttpRequest).getServletRequest();
            map.put("x-auth-token", servletRequest.getHeader("x-auth-token"));
            map.put("request_method", servletRequest.getMethod());
            map.put("request_url", serverHttpRequest.getURI());
            //获取parameters信息
            String requestBody = servletRequest.getHeader(CUSTOM_REQUEST_BODY);
            Map<String, Object> bodyMap = new HashMap<>(1);
            boolean bodyIsJson = true;
            if (StrUtil.isNotEmpty(requestBody)) {
                try {
                    bodyMap = JSONUtil.parseObj(requestBody);
                } catch (JSONException jsonException) {
                    bodyIsJson = false;
                }
            }
            if (bodyIsJson) {
                map.put("request_body", bodyMap);
            } else {
                map.put("request_body", requestBody);
            }
            HttpServletResponse ret = ((ServletServerHttpResponse) serverHttpResponse).getServletResponse();
            Map<String, Object> mapRet = new HashMap<>(1);
            mapRet.put("response", o);
            mapRet.put("x-auth-token", ret.getHeader("x-auth-token"));
            log.info( "\n Request："+ JSONUtil.toJsonPrettyStr(map) + "\n Response：" + JSONUtil.toJsonPrettyStr(mapRet));
        }catch (Exception e){
            log.error("记录日志出错", e);
        }

        try {
            ServletServerHttpRequest serverRequest = (ServletServerHttpRequest) serverHttpRequest;
            ServletServerHttpResponse serverResponse = (ServletServerHttpResponse) serverHttpResponse;
            if (serverRequest == null || serverResponse == null
                    || serverRequest.getServletRequest() == null || serverResponse.getServletResponse() == null) {
                return o;
            }

            // 对于未添加跨域消息头的响应进行处理
            HttpServletRequest request = serverRequest.getServletRequest();
            HttpServletResponse response = serverResponse.getServletResponse();
            String originHeader = "Access-Control-Allow-Origin";
            if (!response.containsHeader(originHeader)) {
                String origin = request.getHeader("Origin");
                if (origin == null) {
                    String referer = request.getHeader("Referer");
                    if (referer != null) {
                        origin = referer.substring(0, referer.indexOf("/", 7));
                    }
                }
                if (origin != null) {
                    response.setHeader("Access-Control-Allow-Origin", origin);
                }
            }

            String allowHeaders = "Access-Control-Allow-Headers";
            if (!response.containsHeader(allowHeaders)) {
                if (request.getHeader(allowHeaders) != null) {
                    response.setHeader(allowHeaders, request.getHeader(allowHeaders));
                }
            }
            String allowMethods = "Access-Control-Allow-Methods";
            if (!response.containsHeader(allowMethods)) {
                response.setHeader(allowMethods, "GET,POST,OPTIONS,HEAD");
            }
            String exposeHeaders = "access-control-expose-headers";
            if (!response.containsHeader(exposeHeaders)) {
                response.setHeader(exposeHeaders, "x-auth-token");
            }
        }catch (Exception e){
            log.error("beforeBodyWrite 出现报错", e);
        }
        return o;
    }

}
