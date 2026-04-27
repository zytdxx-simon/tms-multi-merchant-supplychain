package com.baqiandou.fruit.common.platform.weixin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * wxpay pay properties.
 *
 * @author Surjur
 */
@Data
@ConfigurationProperties(prefix = "wx.pay")
public class WxPayProperties {
  /**
   * 设置微信公众号或者小程序等的appid
   */
  private String appId;

  /**
   * 微信支付商户号
   */
  private String mchId;

  /**
   * 微信支付商户密钥
   */
  private String mchKey;

  /**
   * 微信B2B支付AppKey（用于B2B门店支付签名）
   */
  private String b2bAppKey;

  /**
   * 微信B2B OfferID（用于B2B门店业务）
   */
  private String offerId;

  /**
   * 服务商模式下的子商户公众账号ID，普通模式请不要配置，请在配置文件中将对应项删除
   */
  private String subAppId;

  /**
   * 服务商模式下的子商户号，普通模式请不要配置，最好是请在配置文件中将对应项删除
   */
  private String subMchId;

  /**
   * apiclient_cert.p12文件的绝对路径，或者如果放在项目中，请以classpath:开头指定
   */
  private String keyPath;

  /**
   * APIv3 RSA私钥路径（apiclient_key.pem），用于购物订单上报接口签名
   */
  private String privateKeyPath;

  /**
   * APIv3 商户证书路径（apiclient_cert.pem），用于自动提取证书序列号
   */
  private String privateCertPath;

}
