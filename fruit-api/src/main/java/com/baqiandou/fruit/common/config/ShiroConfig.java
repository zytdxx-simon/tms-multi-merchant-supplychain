package com.baqiandou.fruit.common.config;

import com.baqiandou.fruit.common.filter.JwtAuthFilter;
import com.baqiandou.fruit.common.jwt.JWTShiroRealm;
import com.baqiandou.fruit.user.service.UserService;
import org.apache.shiro.authc.Authenticator;
import org.apache.shiro.authc.pam.FirstSuccessfulStrategy;
import org.apache.shiro.authc.pam.ModularRealmAuthenticator;
import org.apache.shiro.mgt.DefaultSessionStorageEvaluator;
import org.apache.shiro.mgt.DefaultSubjectDAO;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.mgt.SessionStorageEvaluator;
import org.apache.shiro.realm.Realm;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.spring.web.config.DefaultShiroFilterChainDefinition;
import org.apache.shiro.spring.web.config.ShiroFilterChainDefinition;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.apache.shiro.web.mgt.DefaultWebSessionStorageEvaluator;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;

import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * shiro配置类
 * @author surjur
 */
@Configuration
public class ShiroConfig {

    @Bean
    public DefaultWebSecurityManager securityManager(Authenticator authenticator) {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setAuthenticator(authenticator);
        // 关闭 ShiroDAO 功能
        DefaultSubjectDAO subjectDAO = new DefaultSubjectDAO();
        DefaultSessionStorageEvaluator defaultSessionStorageEvaluator = new DefaultSessionStorageEvaluator();
        // 不需要将 Shiro Session 中的东西存到任何地方（包括 Http Session 中）
        defaultSessionStorageEvaluator.setSessionStorageEnabled(false);
        subjectDAO.setSessionStorageEvaluator(defaultSessionStorageEvaluator);
        securityManager.setSubjectDAO(subjectDAO);
        return securityManager;
    }


    @Bean
    public FilterRegistrationBean<Filter> filterRegistrationBean(SecurityManager securityManager, UserService userService, ShiroFilterFactoryBean shiroFilterFactoryBean) throws Exception {
        FilterRegistrationBean<Filter> filterRegistration = new FilterRegistrationBean<Filter>();
        filterRegistration.setFilter((Filter) Objects.requireNonNull(shiroFilterFactoryBean.getObject()));
        filterRegistration.addInitParameter("targetFilterLifecycle", "true");
        filterRegistration.setAsyncSupported(true);
        filterRegistration.setEnabled(true);
        filterRegistration.setDispatcherTypes(DispatcherType.REQUEST,DispatcherType.ASYNC);

        return filterRegistration;
    }

    @Bean
    public Authenticator authenticator(UserService userService, RedisTemplate<String, String> redisTemplate) {
        ModularRealmAuthenticator authenticator = new ModularRealmAuthenticator();
        authenticator.setRealms(Collections.singletonList(jwtShiroRealm(userService)));
        authenticator.setAuthenticationStrategy(new FirstSuccessfulStrategy());
        return authenticator;
    }

    @Bean
    protected SessionStorageEvaluator sessionStorageEvaluator(){
        DefaultWebSessionStorageEvaluator sessionStorageEvaluator = new DefaultWebSessionStorageEvaluator();
        sessionStorageEvaluator.setSessionStorageEnabled(false);
        return sessionStorageEvaluator;
    }

    @Bean("jwtRealm")
    public Realm jwtShiroRealm(UserService userService) {
        return new JWTShiroRealm(userService);
    }

    /**
     * 设置过滤器
     */
    @Bean("shiroFilter")
    public ShiroFilterFactoryBean shiroFilter(SecurityManager securityManager, UserService userService, Environment environment) {
    	ShiroFilterFactoryBean factoryBean = new ShiroFilterFactoryBean();
        factoryBean.setSecurityManager(securityManager);
        Map<String, Filter> filterMap = factoryBean.getFilters();
        filterMap.put("authcToken", new JwtAuthFilter(userService, Integer.parseInt(Objects.requireNonNull(environment.getProperty("jwt.refresh-interval")))));
        factoryBean.setFilters(filterMap);
        factoryBean.setFilterChainDefinitionMap(shiroFilterChainDefinition().getFilterChainMap());

        return factoryBean;
    }

    @Bean
    protected ShiroFilterChainDefinition shiroFilterChainDefinition() {
        DefaultShiroFilterChainDefinition chainDefinition = new DefaultShiroFilterChainDefinition();
        chainDefinition.addPathDefinition("/user/login", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/user/refreshLogin", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/oss/uploadSign", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/sms/send", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/banner/list", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/wechat/mpAuth", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/wechat/mpMessage", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/wechat/menuCreate", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/wechat/notify", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/wechat/goodsNotify", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/wechat/refundNotify", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/wechat/tallySheetRefundNotify", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/wechat/login", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/store/openCity", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/category/indexList", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/category/list", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/goods/list", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/goods/activityGoodsList", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/goods/detail", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/goods/activityGoodsDetail", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/config/general", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/health", "noSessionCreation,anon");
        chainDefinition.addPathDefinition("/**", "noSessionCreation,authcToken");
        return chainDefinition;
    }
}
