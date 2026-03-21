package me.zhengjie.platform.kuaimai.config;

import me.zhengjie.platform.kuaimai.client.KuaimaiCustomClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author surjur
 */
@Configuration
public class KuaimaiConfig {

    @Value("${kuaimai.appId}")
    private String appId;

    @Value("${kuaimai.appSecret}")
    private String appSecret;

    @Value("${kuaimai.host}")
    private String host;

    @Bean(name = "kuamaiCustomClient")
    public KuaimaiCustomClient kuaimaiCustomClient() {
        return new KuaimaiCustomClient(appId, appSecret, host);
    }
}
