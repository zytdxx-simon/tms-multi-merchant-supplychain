# B2B支付signData类型错误修复

> **修复时间**: 2026-04-22  
> **错误信息**: `requestCommonPayment:fail signData参数类型必须是string`

---

## 🔴 问题描述

### 错误信息
```
requestCommonPayment:fail signData参数类型必须是string
```

### 错误原因

1. **后端DTO缺少B2B支付字段**
   - `PayFreightDTO`只有`wxJsapiCustomSignature`（传统JSAPI支付参数）
   - 没有`signData`、`signature`、`paySig`字段
   - 导致B2B支付参数无法传递给前端

2. **后端Service未设置B2B参数**
   - `OrderServiceImpl.payFreight()`只设置了传统JSAPI参数
   - 没有从`PayResponse`中提取B2B支付参数

3. **前端可能接收到非字符串类型**
   - 后端返回的signData虽然是String类型
   - 但经过JSON序列化后可能被解析为对象
   - 需要在前端确保是字符串类型

---

## ✅ 修复方案

### 修改1：PayFreightDTO添加B2B字段

**文件**: `fruit-api/src/main/java/com/baqiandou/fruit/order/dto/PayFreightDTO.java`

```java
@Data
@Accessors(chain = true)
@NoArgsConstructor
public class PayFreightDTO {

    private String orderNo;
    private Integer status;
    private WxJsapiCustomSignature wxJsapiCustomSignature;
    
    // ✅ 新增B2B支付参数字段
    /**
     * B2B支付signData（JSON字符串）
     */
    private String signData;

    /**
     * B2B支付用户态签名signature
     */
    private String signature;

    /**
     * B2B支付签名paySig
     */
    private String paySig;

    /**
     * 是否为B2B订单
     */
    private Boolean isB2bOrder;
}
```

---

### 修改2：OrderServiceImpl设置B2B参数

**文件**: `fruit-api/src/main/java/com/baqiandou/fruit/order/service/impl/OrderServiceImpl.java`

**修改位置**: `payFreight()`方法（第310-316行）

#### 修改前
```java
log.info("✅ 支付成功，准备返回JSAPI参数");
payFreightDTO.setOrderNo(orderInfoEntity.getOrderNo())
        .setStatus(orderInfoEntity.getStatus())
        .setWxJsapiCustomSignature(payResponse.getWxJsapiCustomSignature());
```

#### 修改后
```java
log.info("✅ 支付成功，准备返回支付参数");

// B2B支付：返回signData、signature、paySig
if (Boolean.TRUE.equals(payResponse.getIsB2bOrder())) {
    log.info("【B2B支付参数】");
    log.info("signData: {}", payResponse.getSignData());
    log.info("signature: {}", payResponse.getSignature());
    log.info("paySig: {}", payResponse.getPaySig());
    
    payFreightDTO.setOrderNo(orderInfoEntity.getOrderNo())
            .setStatus(orderInfoEntity.getStatus())
            .setSignData(payResponse.getSignData())
            .setSignature(payResponse.getSignature())
            .setPaySig(payResponse.getPaySig())
            .setIsB2bOrder(true);
} else {
    // 传统JSAPI支付（兼容旧逻辑）
    payFreightDTO.setOrderNo(orderInfoEntity.getOrderNo())
            .setStatus(orderInfoEntity.getStatus())
            .setWxJsapiCustomSignature(payResponse.getWxJsapiCustomSignature())
            .setIsB2bOrder(false);
}
```

---

### 修改3：前端确保signData是字符串

**修改文件**: 4个支付页面

#### 修改逻辑
```javascript
console.log('[B2B支付] signData类型:', typeof res.signData);
console.log('[B2B支付] signData:', res.signData);

// ✅ 确保signData是字符串类型（如果是对象则转为JSON字符串）
let signDataStr = res.signData;
if (typeof signDataStr !== 'string') {
    signDataStr = JSON.stringify(signDataStr);
    console.log('[B2B支付] signData已转为字符串:', signDataStr);
}

wx.requestCommonPayment({
    mode: 'retail_pay_goods',
    signData: signDataStr,  // ✅ 使用确保是字符串的signData
    paySig: res.paySig,
    signature: res.signature,
    // ...
});
```

#### 修改的文件
1. ✅ `miniprogram/public/order-detail/order-detail.vue`
2. ✅ `miniprogram/public/order/order.vue`
3. ✅ `miniprogram/public/submit/submit.vue`
4. ✅ `miniprogram/public/received-pay/received-pay.vue`

---

## 📊 完整数据流

```
┌──────────────────────────────┐
│  后端：WeixinPay.unifiedTrade │
│  生成B2B支付参数              │
│  - signData (String JSON)    │
│  - signature (String)        │
│  - paySig (String)           │
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  OrderServiceImpl.payFreight │
│  ✅ 新增：设置B2B参数到DTO    │
│  payFreightDTO.setSignData() │
│  payFreightDTO.setSignature()│
│  payFreightDTO.setPaySig()   │
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  OrderController.payFreight  │
│  返回JsonResult<PayFreightDTO│
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  前端：payFreight API调用    │
│  接收res对象                  │
│  res.signData (可能是对象)   │
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  前端：类型检查和转换         │
│  if (typeof !== 'string')    │
│    JSON.stringify(signData)  │
└──────────┬───────────────────┘
           │
           ▼
┌──────────────────────────────┐
│  wx.requestCommonPayment()   │
│  signData: signDataStr (String│
│  ✅ 类型正确，支付成功        │
└──────────────────────────────┘
```

---

## 🔍 调试日志

### 后端日志
```
【支付响应结果】
支付耗时: XX ms
返回码: 1
返回消息: B2B支付参数生成成功
子返回码: SUCCESS
子返回消息: success
是否为B2B订单: true

【B2B支付参数】
signData: {"mchid":"1742617927","out_trade_no":"...","description":"...","amount":{"order_amount":100,"currency":"CNY"},"env":0}
signature: xxxxxxxxxxxxxxxxxxxxxxxxxx
paySig: xxxxxxxxxxxxxxxxxxxxxxxxxx
```

### 前端日志
```
[B2B支付] 使用B2B支付接口
[B2B支付] signData类型: string
[B2B支付] signData: {"mchid":"1742617927",...}
[B2B支付] 支付成功: {...}
```

如果signData类型不是string：
```
[B2B支付] 使用B2B支付接口
[B2B支付] signData类型: object
[B2B支付] signData: {mchid: "1742617927", ...}
[B2B支付] signData已转为字符串: {"mchid":"1742617927",...}
[B2B支付] 支付成功: {...}
```

---

## ✅ 验证清单

### 后端验证
- [x] PayFreightDTO添加了signData、signature、paySig、isB2bOrder字段
- [x] OrderServiceImpl正确设置B2B支付参数
- [x] 兼容传统JSAPI支付（isB2bOrder=false）
- [x] 日志输出完整，方便调试

### 前端验证
- [x] 4个支付页面都添加了类型检查
- [x] 自动将对象转为JSON字符串
- [x] 输出signData类型日志，方便排查
- [x] 确保传给微信的是字符串类型

### 配置验证
- [x] 商户号：1742617927
- [x] B2B AppKey：SjXLnts36mBqg3ZTZBwVH6RxGtY6IQHn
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

### 3. 编译前端
```bash
# 使用HBuilderX发行小程序
# 菜单：发行 -> 小程序-微信
```

### 4. 测试支付
1. 打开小程序
2. 添加商品到购物车
3. 提交订单
4. 点击支付
5. 查看控制台日志，确认signData类型是string
6. 确认能正常唤起微信支付界面

---

## 📝 关键修改点总结

| 修改项 | 文件 | 行数 | 说明 |
|--------|------|------|------|
| **PayFreightDTO** | `order/dto/PayFreightDTO.java` | +20行 | 添加B2B支付字段 |
| **OrderServiceImpl** | `order/service/impl/OrderServiceImpl.java` | +23/-4行 | 设置B2B参数到DTO |
| **order-detail.vue** | `public/order-detail/order-detail.vue` | +10/-2行 | signData类型检查 |
| **order.vue** | `public/order/order.vue` | +10/-2行 | signData类型检查 |
| **submit.vue** | `public/submit/submit.vue` | +10/-2行 | signData类型检查 |
| **received-pay.vue** | `public/received-pay/received-pay.vue` | +10/-2行 | signData类型检查 |

---

## ⚠️ 注意事项

### 1. JSON序列化问题
- 后端返回的signData是String类型
- 但前端接收时可能被解析为对象
- 所以前端需要检查类型并转换

### 2. 兼容性
- 保留了传统JSAPI支付逻辑
- 通过`isB2bOrder`字段区分
- 确保不影响其他支付方式

### 3. 日志输出
- 后端输出signData完整内容
- 前端输出signData类型
- 方便排查类型问题

---

## 🔧 问题排查

### Q1: 如果还是报signData类型错误？
A: 检查前端日志，看signData类型是什么：
- 如果是`object`，说明需要转换（代码已自动处理）
- 如果是`undefined`，说明后端没返回（检查后端日志）

### Q2: 后端日志显示signData为null？
A: 检查WeixinPay.unifiedTrade()方法，确认：
- signDataJson生成成功
- payResponse.setSignData(signDataJson)被调用

### Q3: 前端日志显示res.signData为undefined？
A: 检查：
- PayFreightDTO是否有signData字段
- OrderServiceImpl是否设置了signData
- Controller返回的是否是PayFreightDTO

---

**文档生成时间**: 2026-04-22  
**最后更新**: 2026-04-22  
**版本**: v1.0
