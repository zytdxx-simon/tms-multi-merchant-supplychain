package com.baqiandou.fruit.common.jwt;

import org.apache.shiro.authc.HostAuthenticationToken;

/**
 * @author surjur
 */
public class JWTToken implements HostAuthenticationToken {
	private static final long serialVersionUID = 9217639903967592166L;
	
	private String token;
    private String host;
    private String channel;


    public JWTToken(String token, String channel) {
        this(token, null, channel);
    }

    public JWTToken(String token, String host, String channel) {
        this.token = token;
        this.host = host;
        this.channel = channel;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getToken(){
        return this.token;
    }

    @Override
    public String getHost() {
        return host;
    }

    @Override
    public Object getPrincipal() {
        return token;
    }

    @Override
    public Object getCredentials() {
        return token;
    }

    @Override
    public String toString(){
        return token + ':' + host;
    }
}
