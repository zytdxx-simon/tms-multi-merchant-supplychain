package com.baqiandou.fruit.common.config;

import com.baqiandou.fruit.common.filter.RequestFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author surjur
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean requestFilter() {
        FilterRegistrationBean<RequestFilter> bean = new FilterRegistrationBean<>();
        bean.setFilter(new RequestFilter());
        bean.addUrlPatterns("/*");
        bean.setName("requestFilter");
        bean.setOrder(0);

        return bean;
    }

}