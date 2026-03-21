package com.baqiandou.fruit.common.config;

import com.baqiandou.fruit.common.interceptor.FormCheckSubmitInterceptor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;


/**
 * 拦截器配置.
 *
 * @author surjur
 */
@Configuration
public class InterceptorConfiguration implements WebMvcConfigurer, InitializingBean {

    @Resource
    private FormCheckSubmitInterceptor formCheckSubmitInterceptor;

    /**
     * 增加拦截器
     *
     * @param registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 表单防重复提交 拦截器
        registry.addInterceptor(formCheckSubmitInterceptor).addPathPatterns("/**");
    }

    @Override
    public void afterPropertiesSet() throws Exception {
    }
}
