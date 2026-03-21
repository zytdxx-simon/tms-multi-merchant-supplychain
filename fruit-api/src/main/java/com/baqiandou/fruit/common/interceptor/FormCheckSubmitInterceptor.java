package com.baqiandou.fruit.common.interceptor;

import com.baqiandou.fruit.common.annotation.CheckFormMoreTimesSubmit;
import com.baqiandou.fruit.common.enumm.Code;
import com.baqiandou.fruit.common.exceptions.BizException;
import com.baqiandou.fruit.common.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;


/**
 * 拦截器：表单重复提交拦截器.
 *
 * @author surjur
 */
@Slf4j
@Component
public class FormCheckSubmitInterceptor implements HandlerInterceptor {

    @Resource
    private RedisUtil redisUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        response.setContentType("application/json;charset=utf-8");

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();
        //被CheckFormMoreTimesSubmit标记的扫描
        CheckFormMoreTimesSubmit methodAnnotation = method.getAnnotation(CheckFormMoreTimesSubmit.class);
        if (methodAnnotation != null) {
            // 幂等性校验, 校验通过则放行, 校验失败则抛出异常, 并通过统一异常处理返回友好提示
            String token = request.getHeader("x-auth-token");
            String url = request.getRequestURI();
            String redisKey = "token_" + token + "_" + url;
            redisUtil.get(redisKey);
            if (redisUtil.hasKey(redisKey)) {
                // 请不要重复点击
                throw new BizException(Code.FREQUENT_CLICK, Code.FREQUENT_CLICK.getMsg());
            }
            redisUtil.set(redisKey, "1", methodAnnotation.delaySeconds());
        }
        //必须返回true,否则会被拦截一切请求
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, ModelAndView modelAndView) {
    }

    @Override
    public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, Exception e) {

    }
}
