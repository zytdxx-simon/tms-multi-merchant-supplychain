# B2B支付前端参数修复说明

## 📅 修复时间：2026-04-22

---

## ✅ 修复完成

根据微信官方文档要求，已为所有前端支付页面添加必需的`paySig`和`signature`参数。

---

## 🔴 修复的问题

### 问题描述

微信官方文档明确要求`wx.requestCommonPayment`接口必须传递以下参数：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| mode | string | ✅ 是 | 支付类型（retail_pay_goods） |
| signData | Object | ✅ 是 | 支付参数（JSON字符串） |
| **paySig** | **string** | **✅ 是** | **支付签名** |
| **signature** | **string** | **✅ 是** | **用户态签名** |

**修复前**（❌ 错误）：
```javascript
wx.requestCommonPayment({
    mode: 'retail_pay_goods',
    signData: res.signData,
    // ❌ 缺少 paySig
    // ❌ 缺少 signature
    success: function() {},
    fail: function() {}
});
```

**修复后**（✅ 正确）：
```javascript
wx.requestCommonPayment({
    mode: 'retail_pay_goods',
    signData: res.signData,
    paySig: res.paySig,        // ✅ 已添加
    signature: res.signature,   // ✅ 已添加
    success: function() {},
    fail: function() {}
});
```

---

## 📁 修改的文件（5个前端页面）

| 文件 | 修改内容 | 状态 |
|------|----------|------|
| [order-detail.vue](file:///d:/zhangyt/zhangyt/code/刘东师兄/codeqinrong/miniprogram/public/order-detail/order-detail.vue) | 添加paySig和signature参数 | ✅ |
| [order.vue](file:///d:/zhangyt/zhangyt/code/刘东师兄/codeqinrong/miniprogram/public/order/order.vue) | 添加paySig和signature参数 | ✅ |
| [submit.vue](file:///d:/zhangyt/zhangyt/code/刘东师兄/codeqinrong/miniprogram/public/submit/submit.vue) | 添加paySig和signature参数 | ✅ |
| [submitCopy.vue](file:///d:/zhangyt/zhangyt/code/刘东师兄/codeqinrong/miniprogram/public/submit/submitCopy.vue) | 添加paySig和signature参数 | ✅ |
| [received-pay.vue](file:///d:/zhangyt/zhangyt/code/刘东师兄/codeqinrong/miniprogram/public/received-pay/received-pay.vue) | 添加paySig和signature参数 | ✅ |

---

## 📊 完整调用示例

### 前端代码

```javascript
// 发起支付
this.$apis.payFreight(data).then(res => {
    wx.hideLoading();
    if (res) {
        console.log('[B2B支付] 使用B2B支付接口');
        console.log('[B2B支付] signData:', res.signData);
        console.log('[B2B支付] paySig:', res.paySig);
        console.log('[B2B支付] signature:', res.signature);
        
        wx.requestCommonPayment({
            mode: 'retail_pay_goods',           // B2B支付固定值
            signData: res.signData,             // 支付参数（JSON字符串）
            paySig: res.paySig,                 // 支付签名 ✅
            signature: res.signature,            // 用户态签名 ✅
            success: function(res) {
                console.log('[B2B支付] 支付成功:', res);
                // 处理支付成功逻辑
            },
            fail: function(err) {
                console.log('[B2B支付] 支付失败:', JSON.stringify(err));
                // 处理支付失败逻辑
            }
        });
    }
});
```

### 后端返回的数据结构

```java
PayResponse {
    signData: '{"mchid":"1742617927","out_trade_no":"xxx","description":"xxx","amount":{"order_amount":100,"currency":"CNY"},"env":0}',
    paySig: "abc123def456...",      // HMAC-SHA256(appKey, uri + "&" + signData)
    signature: "xyz789uvw012...",   // HMAC-SHA256(sessionKey, signData)
    isB2bOrder: true
}
```

---

## 🔐 签名计算逻辑（后端）

### 1. paySig（支付签名）

**算法**：
```
paySig = HMAC-SHA256(appKey, uri + "&" + signData)
```

**参数说明**：
- `appKey`：B2B现网AppKey（SjXLnts36mBqg3ZTZBwVH6RxGtY6IQHn）
- `uri`：固定为 `"requestCommonPayment"`
- `signData`：JSON字符串

**代码实现**：
```java
String uri = "requestCommonPayment";
String paySigMessage = uri + "&" + signDataJson;
String paySig = hmacSha256(paySigMessage, b2bAppKey);
```

### 2. signature（用户态签名）

**算法**：
```
signature = HMAC-SHA256(sessionKey, signData)
```

**参数说明**：
- `sessionKey`：用户登录后的session_key（从Redis获取）
- `signData`：JSON字符串

**代码实现**：
```java
String sessionKey = getSessionKey(unifiedTradeRequest.getThirdAccountId());
String signature = hmacSha256(signDataJson, sessionKey);
```

---

## 📝 官方文档依据

### wx.requestCommonPayment参数说明

来自：https://developers.weixin.qq.com/miniprogram/dev/api/payment/wx.requestCommonPayment.html

```
Object object

| 属性     | 类型   | 必填 | 说明                    |
|---------|--------|------|------------------------|
| mode    | string | 是   | 支付的类型               |
| signData| Object | 是   | 具体支付参数             |
| paySig  | string | 是   | 支付签名，详见签名详解    |
| signature| string| 是   | 用户态签名，详见签名详解  |
```

### mode合法值

```
| 合法值                    | 说明        |
|--------------------------|------------|
| retail_pay_goods         | B2b支付     | ✅ 我们使用这个
| retail_pay_indirect_goods| 间接支付    |
| retail_pay_combined_goods| 合单支付    |
| retail_pay_goods_new     | 多渠道B2b支付|
```

---

## ✅ 验证清单

部署后请检查以下项目：

- [ ] 前端编译成功，无语法错误
- [ ] 小程序能正常发起支付
- [ ] 控制台日志显示paySig和signature已传递
- [ ] 微信支付界面能正常弹出
- [ ] 支付成功后回调正常
- [ ] 后端日志显示签名计算正确

---

## 🚀 下一步

### 1. 编译前端
```bash
cd miniprogram
npm run build:mp-weixin
```

### 2. 上传小程序代码
- 使用微信开发者工具上传代码
- 提交审核

### 3. 测试支付流程
- 在小程序中发起支付
- 确认能正常唤起微信支付
- 确认支付成功

### 4. 查看日志

**前端控制台**应该看到：
```javascript
[B2B支付] 使用B2B支付接口
[B2B支付] signData: {"mchid":"1742617927",...}
[B2B支付] paySig: abc123...
[B2B支付] signature: xyz789...
[B2B支付] 支付成功: {...}
```

**后端日志**应该看到：
```
【B2B signData生成】
signData: {"mchid":"1742617927",...}

【B2B signature生成】
sessionKey来源: Redis (wxma_session_key:oXXXX...)
signature: xyz789...

【B2B paySig生成】
uri: requestCommonPayment
paySig: abc123...
```

---

## 📚 相关文档

- [B2B支付官方文档对比验证报告.md](file:///d:/zhangyt/zhangyt/code/刘东师兄/codeqinrong/fruit-api/B2B支付官方文档对比验证报告.md)
- [B2B支付HMAC-SHA256签名改造说明.md](file:///d:/zhangyt/zhangyt/code/刘东师兄/codeqinrong/fruit-api/B2B支付HMAC-SHA256签名改造说明.md)
- [微信支付商户号配置更新说明.md](file:///d:/zhangyt/zhangyt/code/刘东师兄/codeqinrong/fruit-api/微信支付商户号配置更新说明.md)

---

## ⚠️ 重要提醒

### 支付类型确认

✅ **我们使用的是标准B2B支付**：
- mode：`retail_pay_goods`
- 场景：品牌商直接收款
- 不需要：requestPaymentInfo

❌ **不是间接支付**：
- mode：~~`retail_pay_indirect_goods`~~
- 不需要：signData中的requestPaymentInfo字段

---

**修复完成时间**：2026-04-22  
**修复依据**：微信官方文档 wx.requestCommonPayment  
**修复状态**：✅ 已完成  
**测试状态**：⏳ 待测试
