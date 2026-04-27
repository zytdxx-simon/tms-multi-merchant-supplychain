# OfferID配置说明

## ✅ 已完成的配置

### 1. 配置文件

#### prod/application.yml
```yaml
wx:
  pay:
    #微信B2B支付AppKey（用于B2B门店支付签名）
    b2b-app-key: 9bhO2k1wUbsJNJDL2QoPi35zXjUytObU
    #微信B2B OfferID（用于B2B门店业务）
    offer-id: 1450518213
```

#### local/application.yml
```yaml
wx:
  pay:
    #微信B2B支付AppKey（用于B2B门店支付签名）
    b2b-app-key: 9bhO2k1wUbsJNJDL2QoPi35zXjUytObU
    #微信B2B OfferID（用于B2B门店业务）
    offer-id: 1450518213
```

### 2. Java配置类

#### WxPayProperties.java
```java
/**
 * 微信B2B支付AppKey（用于B2B门店支付签名）
 */
private String b2bAppKey;

/**
 * 微信B2B OfferID（用于B2B门店业务）
 */
private String offerId;
```

---

## 📋 OfferID说明

### 什么是OfferID？

OfferID是微信支付为**特殊业务场景**（如电商收付通、B2B业务等）分配的业务标识符。

### 当前状态

- ✅ **已配置**：1450518213
- ✅ **可在代码中使用**：通过 `@Value("${wx.pay.offer-id}")` 读取
- ℹ️ **暂未使用**：当前支付流程不需要此参数

### 何时需要使用？

以下场景可能需要使用OfferID：

1. **微信电商收付通**
   - 平台型电商业务
   - 需要分账功能
   - 需要二级商户管理

2. **B2B特殊业务**
   - B2B门店助手特殊接口
   - 企业采购业务
   - 批量支付场景

3. **微信支付特殊产品**
   - 物流快递行业
   - 生活缴费
   - 其他特殊行业

### 当前业务是否需要？

**当前业务（生鲜配送电商）**：
- ✅ JSAPI支付 - 不需要OfferID
- ✅ B2B门店支付 - 暂不需要（使用AppKey签名即可）
- ✅ 订单上报 - 不需要OfferID
- ✅ 退款 - 不需要OfferID

**结论**：当前业务暂不需要使用OfferID，但已配置好，后续需要时可直接使用。

---

## 🔧 如何在代码中使用

### 方式1：通过@Value注解

```java
@Value("${wx.pay.offer-id}")
private String offerId;

public void someMethod() {
    // 使用offerId
    log.info("B2B OfferID: {}", offerId);
}
```

### 方式2：通过WxPayProperties

```java
@Autowired
private WxPayProperties wxPayProperties;

public void someMethod() {
    String offerId = wxPayProperties.getOfferId();
    // 使用offerId
}
```

### 示例：在B2B支付中使用

```java
// 判断是否为B2B订单
boolean isB2bOrder = checkUserB2bStore(userDTO);

if (isB2bOrder) {
    // 使用B2B相关配置
    String offerId = wxPayProperties.getOfferId();
    String b2bAppKey = wxPayProperties.getB2bAppKey();
    
    log.info("B2B支付 - OfferID: {}, AppKey: {}", offerId, b2bAppKey);
    
    // 调用B2B特殊接口（如果需要）
    // wxPayService.b2bPay(offerId, ...);
}
```

---

## 📊 完整配置清单

| 配置项 | 值 | 用途 | 状态 |
|--------|------|------|------|
| app-id | wxdc5046c85ba40db2 | 小程序AppID | ✅ 使用中 |
| mch-id | 1744600020 | 商户号 | ✅ 使用中 |
| mch-key | FUZHONGWANGfuzhongwang1234567890 | V2密钥 | ✅ 使用中 |
| b2b-app-key | 9bhO2k1wUbsJNJDL2QoPi35zXjUytObU | B2B签名密钥 | ✅ 使用中 |
| **offer-id** | **1450518213** | **B2B业务标识** | ✅ **已配置** |
| key-path | classpath:*/cert/wxpay/apiclient_cert.p12 | P12证书 | ✅ 使用中 |
| private-key-path | classpath:*/cert/wxpay/apiclient_key.pem | V3私钥 | ✅ 使用中 |
| private-cert-path | classpath:*/cert/wxpay/apiclient_cert.pem | V3证书 | ✅ 使用中 |

---

## ⚠️ 注意事项

1. **不要随意修改**
   - OfferID是微信分配的固定值
   - 修改可能导致B2B业务接口调用失败

2. **保密性**
   - OfferID属于敏感配置
   - 不要提交到公开代码库

3. **环境差异**
   - 生产环境和测试环境可能使用不同的OfferID
   - 当前local和prod使用相同的OfferID

4. **后续使用**
   - 如果微信B2B接口需要OfferID，可直接使用
   - 无需修改配置文件

---

## 🔍 验证配置

### 启动日志验证

重启服务后，查看日志：
```
[INFO] WxPayProperties初始化完成
[INFO] offer-id: 1450518213
```

### 代码验证

在任意Service中添加测试代码：
```java
@Value("${wx.pay.offer-id}")
private String offerId;

@PostConstruct
public void test() {
    log.info("OfferID配置验证: {}", offerId);
}
```

启动后应该看到：
```
[INFO] OfferID配置验证: 1450518213
```

---

## ✅ 完成状态

- [x] prod/application.yml 添加 offer-id 配置
- [x] local/application.yml 添加 offer-id 配置
- [x] WxPayProperties.java 添加 offerId 属性
- [x] 配置可被代码读取使用
- [x] 不影响现有支付流程

---

**OfferID配置完成！后续如需要使用，可直接通过 `@Value("${wx.pay.offer-id}")` 或 `wxPayProperties.getOfferId()` 获取。**
