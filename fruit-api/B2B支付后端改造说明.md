# B2B支付后端改造说明

> **修改时间**: 2026-04-22  
> **修改文件**: `fruit-api/src/main/java/com/baqiandou/fruit/common/platform/weixin/impl/WeixinPay.java`  
> **修改方法**: `unifiedTrade()`

---

## 🔴 问题原因

### 错误信息
```
err_code=NOAUTH
err_code_des=商户号该产品权限未开通，请前往商户平台>产品中心检查后重试
mch_id=1742617927
```

### 根因分析

1. **后端调用了传统JSAPI支付接口**
   ```java
   // ❌ 错误：调用统一下单接口
   wxPayUnifiedOrderResult = wxPayService.unifiedOrder(request);
   ```

2. **商户号`1742617927`只开通了B2B支付权限**
   - 没有开通普通JSAPI支付权限
   - 调用`unifiedOrder()`会向微信发起普通支付请求
   - 微信返回NOAUTH错误（权限未开通）

3. **前端已改为B2B支付**
   - 前端使用`wx.requestCommonPayment()`
   - 但后端仍在调用传统支付接口
   - **前后端不匹配**导致支付失败

---

## ✅ 解决方案

### 修改内容

**完全移除传统JSAPI支付调用，直接使用B2B支付参数生成**

#### 修改前（236行代码）
```java
// 1. 构建统一下单请求
WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
request.setBody(...)
       .setOutTradeNo(...)
       .setTotalFee(...)
       ...

// 2. 调用微信统一下单接口 ❌
wxPayUnifiedOrderResult = wxPayService.unifiedOrder(request);

// 3. 处理统一下单结果
if (wxPayUnifiedOrderResult.getReturnCode().equals(...)) {
    // ...
}

// 4. 生成B2B支付参数
signDataMap.put("mchid", ...);
// ...
```

#### 修改后（82行代码）
```java
// B2B支付：直接生成signData和签名，无需调用微信统一下单接口
try {
    // 1. 构建 signData JSON
    Map<String, Object> signDataMap = new HashMap<>();
    signDataMap.put("mchid", wxPayService.getConfig().getMchId());
    signDataMap.put("out_trade_no", unifiedTradeRequest.getOrderNo());
    signDataMap.put("description", unifiedTradeRequest.getBody());
    
    // 2. 金额信息（单位：分）
    Map<String, Object> amountMap = new HashMap<>();
    int orderAmount = unifiedTradeRequest.getAmount().multiply(new BigDecimal("100")).intValue();
    if (!SPRING_ACTIVE_PROD.equals(springActive)) {
        orderAmount = 1;
        log.info("【测试环境】金额调整为1分");
    }
    amountMap.put("order_amount", orderAmount);
    amountMap.put("currency", "CNY");
    signDataMap.put("amount", amountMap);
    
    // 3. 固定使用生产环境（env=0）
    signDataMap.put("env", 0);
    
    // 4. 转换为JSON字符串
    String signDataJson = JSON.toJSONString(signDataMap);
    
    // 5. 计算用户态签名 signature = HMAC-SHA256(sessionKey, signData)
    String sessionKey = getSessionKey(unifiedTradeRequest.getThirdAccountId());
    String signature = hmacSha256(signDataJson, sessionKey);
    
    // 6. 计算支付签名 paySig = HMAC-SHA256(appKey, uri + "&" + signData)
    String uri = "requestCommonPayment";
    String paySigMessage = uri + "&" + signDataJson;
    String paySig = hmacSha256(paySigMessage, b2bAppKey);
    
    // 7. 设置到响应中
    payResponse.setCode(PayConstant.SUCCESS_NUM_VALUE)
            .setMsg("B2B支付参数生成成功")
            .setSubCode(PayConstant.SUCCESS_CODE_VALUE)
            .setSubMsg("success");
    payResponse.setSignData(signDataJson);
    payResponse.setSignature(signature);
    payResponse.setPaySig(paySig);
    payResponse.setIsB2bOrder(true);
    
} catch (Exception e) {
    // 异常处理
}
```

---

## 📊 B2B支付流程

### 完整流程

```
┌─────────────┐
│  小程序前端  │
│ (用户点击支付)│
└──────┬──────┘
       │
       ▼
┌──────────────────────────────────┐
│  前端调用后端支付接口             │
│  POST /api/order/pay             │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│  后端生成B2B支付参数              │
│  1. 构建signData (JSON)          │
│  2. 计算signature (HMAC-SHA256)  │
│  3. 计算paySig (HMAC-SHA256)     │
│  ❌ 不再调用wxPayService.unifiedOrder()
└──────┬───────────────────────────┘
       │
       │ 返回: signData, signature, paySig
       ▼
┌──────────────────────────────────┐
│  前端调用微信支付                 │
│  wx.requestCommonPayment({       │
│    mode: 'retail_pay_goods',     │
│    signData: ...,                │
│    signature: ...,               │
│    paySig: ...                   │
│  })                              │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│  微信客户端显示支付界面           │
│  (用户输入密码完成支付)           │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│  微信异步回调后端通知接口         │
│  POST /api/wx/pay/notify         │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│  后端处理支付结果                 │
│  1. 验证签名                     │
│  2. 更新订单状态                  │
│  3. 返回success给微信             │
└──────────────────────────────────┘
```

---

## 🎯 关键变化

### 1. 移除了统一下单调用
```java
// ❌ 删除
WxPayUnifiedOrderRequest request = new WxPayUnifiedOrderRequest();
wxPayUnifiedOrderResult = wxPayService.unifiedOrder(request);
```

### 2. 直接生成B2B支付参数
```java
// ✅ 新增
Map<String, Object> signDataMap = new HashMap<>();
signDataMap.put("mchid", ...);
signDataMap.put("out_trade_no", ...);
// ...
String signature = hmacSha256(signDataJson, sessionKey);
String paySig = hmacSha256(paySigMessage, b2bAppKey);
```

### 3. 简化了错误处理
```java
// ❌ 删除
try {
    // 统一下单
} catch (WxPayException e) {
    // 微信异常处理
} catch (Exception e) {
    // 系统异常处理
}

// ✅ 改为
try {
    // 生成B2B参数
} catch (Exception e) {
    // 统一异常处理
}
```

---

## 📝 涉及的表和方法

### WeixinPay.java

| 方法 | 修改前 | 修改后 | 说明 |
|------|--------|--------|------|
| `unifiedTrade()` | 236行 | 82行 | 移除统一下单，直接生成B2B参数 |
| `hmacSha256()` | 未变 | 未变 | HMAC-SHA256签名算法 |
| `getSessionKey()` | 未变 | 未变 | 从Redis获取session_key |

### 使用的方法

| 方法 | 来源 | 用途 |
|------|------|------|
| `wxPayService.getConfig().getMchId()` | 微信支付SDK | 获取商户号 |
| `getSessionKey(openId)` | WeixinPay.java | 获取用户session_key |
| `hmacSha256(message, key)` | WeixinPay.java | HMAC-SHA256签名 |
| `JSON.toJSONString(map)` | FastJSON | JSON序列化 |

---

## ✅ 验证清单

### 后端验证

- [x] 不再调用`wxPayService.unifiedOrder()`
- [x] 直接生成signData、signature、paySig
- [x] 包含测试环境金额调整逻辑（1分）
- [x] 异常处理完善
- [x] 日志输出完整

### 前端验证

- [x] 使用`wx.requestCommonPayment()`
- [x] mode='retail_pay_goods'
- [x] 传递signData、signature、paySig
- [x] 4个支付页面已修改

### 配置验证

- [x] 商户号：1742617927
- [x] B2B AppKey：SjXLnts36mBqg3ZTZBwVH6RxGtY6IQHn
- [x] OfferID：1450497959
- [x] 小程序AppID：wxdc5046c85ba40db2

---

## 🚀 部署步骤

### 1. 编译后端
```bash
cd fruit-api
mvn clean package -Dmaven.test.skip=true
```

### 2. 部署后端
```bash
# 停止旧服务
# 启动新服务
java -jar fruit-api.jar --spring.profiles.active=prod
```

### 3. 测试支付
1. 打开小程序
2. 添加商品到购物车
3. 提交订单
4. 点击支付
5. 确认能正常唤起微信支付界面
6. 完成支付后检查订单状态

### 4. 查看日志
```bash
# 查看后端日志
tail -f logs/fruit-service/fruit-api.log

# 关键日志
【B2B signData生成】
signData: {"mchid":"1742617927",...}

【B2B signature生成】
sessionKey来源: Redis (wxma_session_key:...)
signature: ...

【B2B paySig生成】
uri: requestCommonPayment
paySig: ...

✅ B2B支付参数生成成功
```

---

## 📊 预期效果

### 修改前
```
❌ err_code=NOAUTH
❌ err_code_des=商户号该产品权限未开通
❌ 支付失败
```

### 修改后
```
✅ 正常唤起微信支付界面
✅ 用户完成支付
✅ 订单状态更新
✅ 支付成功
```

---

## ⚠️ 注意事项

### 1. 不再使用统一下单接口
- B2B支付**不需要**调用`wxPayService.unifiedOrder()`
- 前端直接调用`wx.requestCommonPayment()`
- 微信在支付成功后异步回调通知接口

### 2. 支付回调处理
- 回调接口保持不变：`/api/wx/pay/notify`
- 需要正确处理微信的异步通知
- 验证签名、更新订单状态

### 3. session_key管理
- session_key存储在Redis中
- Key格式：`wxma_session_key:{openId}`
- TTL：30天
- 确保用户登录后能正确获取

### 4. 测试环境
- 测试环境金额自动调整为1分
- 判断条件：`!SPRING_ACTIVE_PROD.equals(springActive)`
- 方便测试，减少真实支付

---

## 📞 相关问题

### Q1: 为什么之前的代码会报错？
A: 因为调用了`wxPayService.unifiedOrder()`，这是普通JSAPI支付接口。商户号`1742617927`只开通了B2B支付，没有开通普通支付权限，所以返回NOAUTH错误。

### Q2: B2B支付不需要统一下单吗？
A: 不需要。B2B支付的流程是：
1. 后端生成signData和签名
2. 前端调用`wx.requestCommonPayment()`
3. 微信在支付成功后异步回调通知接口

### Q3: 支付回调接口需要修改吗？
A: 不需要。支付回调接口保持不变，仍然处理微信的异步通知。

### Q4: 如何确认修改成功？
A: 查看后端日志，应该看到：
- `支付类型: ⭐ B2B支付（无需统一下单）`
- `【B2B signData生成】`
- `✅ B2B支付参数生成成功`
- 不应该看到`调用微信统一下单接口`

---

**文档生成时间**: 2026-04-22  
**最后更新**: 2026-04-22  
**版本**: v1.0
