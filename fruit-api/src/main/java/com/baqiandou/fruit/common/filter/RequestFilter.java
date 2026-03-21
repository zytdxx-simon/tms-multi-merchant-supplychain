package com.baqiandou.fruit.common.filter;


import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.filter.wrapper.SafeHttpServletRequestWrapper;
import org.apache.tomcat.util.http.MimeHeaders;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * @author surjur
 */
public class RequestFilter extends OncePerRequestFilter {

    private final static String CUSTOM_REQUEST_BODY = "custom_request_body";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        SafeHttpServletRequestWrapper requestWrapper = new SafeHttpServletRequestWrapper(request);

        reflectSetParam(request,CUSTOM_REQUEST_BODY,requestWrapper.getRequestBody());

        chain.doFilter(requestWrapper, response);
    }

    /**
     * 通过反射 修改header信息，key-value键值对儿加入到header中
     * @param request
     * @param key
     * @param value
     */
    private void reflectSetParam(HttpServletRequest request,String key,String value){
        Class<? extends HttpServletRequest> requestClass = request.getClass();
        try {
            Field request1 = requestClass.getDeclaredField("request");
            request1.setAccessible(true);
            Object o = request1.get(request);
            Field coyoteRequest = o.getClass().getDeclaredField("coyoteRequest");
            coyoteRequest.setAccessible(true);
            Object o1 = coyoteRequest.get(o);
            Field headers = o1.getClass().getDeclaredField("headers");
            headers.setAccessible(true);
            MimeHeaders o2 = (MimeHeaders)headers.get(o1);
            o2.addValue(key).setString(value);
        } catch (Exception e) {
            throw new BizException("设置请求头错误");
        }
    }
}
