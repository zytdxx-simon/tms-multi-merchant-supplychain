# B2B支付实现与微信官方文档对比分析

## ⚠️ 发现的问题

### 问题描述

**当前实现使用的参数格式不符合微信B2B支付官方文档要求！**

---

## 📋 微信官方文档要求

### wx.requestCommonPayment 正确参数格式

根据官方文档：https://developers.weixin.qq.com/miniprogram/dev/api/payment/wx.requestCommonPayment.html

```javascript
wx.requestCommonPayment({
    mode: 'retail_pay_indirect_goods',  // 必填：支付类型
    signData: '{...}',                   // 必填：JSON字符串，包含支付参数
    success: function(res) {
        // 支付成功
    },
    fail: function(err) {
        // 支付失败
    }
});
```

### signData 必填字段

```javascript
signData: JSON.stringify({
    mchid: "1744600020",                    // 必填：商户号
    out_trade_no: "订单号",                  // 必填：商户订单号 [6,32]位
    description: "商品描述",                // 必填：商品描述
    amount: {                               // 必填：订单金额信息
        order_amount: 100,                  // 必填：订单总金额，单位：分
        product_amount: 100,                // 可选：商品原价总和
        freight: 0,                         // 可选：运费
        discount: 0,                        // 可选：优惠金额
        other_fee: 0,                       // 可选：其他费用
        currency: "CNY"                     // 可选：货币类型
    },
    attach: "test_attach",                  // 可选：附加数据
    env: 0,                                 // 必填：0-生产环境 1-沙箱环境
    product_info: [...]                     // 可选：商品详情列表
})
```

---

## ❌ 当前实现（错误）

### 前端代码

```javascript
// order-detail.vue 第328-334行
wx.requestCommonPayment({
    timeStamp: wxJsapiCustomSignature.timestamp.toString(),  // ❌ 不应该在这里传
    nonceStr: wxJsapiCustomSignature.nonceStr,               // ❌ 不应该在这里传
    package: wxJsapiCustomSignature.pkg,                     // ❌ 不应该在这里传
    signType: wxJsapiCustomSignature.signType,               // ❌ 不应该在这里传
    paySign: wxJsapiCustomSignature.paySign,                 // ❌ 不应该在这里传
    mode: 'retail_pay_indirect_goods',
    success: function(res) { },
    fail: function(err) { }
});
```

### 问题分析

1. **❌ 参数位置错误**：timeStamp、nonceStr、package、signType、paySign 不应该作为 wx.requestCommonPayment 的直接参数
2. **❌ 缺少signData**：没有使用 signData 参数传递订单信息
3. **❌ 混淆了两种接口**：把普通JSAPI支付（uni.requestPayment）的参数用在了B2B支付（wx.requestCommonPayment）上

---

## ✅ 正确实现方案

### 方案一：使用 signData（推荐）

#### 后端需要返回的数据结构

```java
// PayResponse.java 需要新增字段
public class PayResponse {
    // ... 现有字段
    
    // B2B支付专用
    private String signData;  // signData JSON字符串
}
```

#### 后端生成 signData

```java
// WeixinPay.java unifiedTrade方法中
if (payResponse.getSubCode().equals(SUCCESS_VALUE)) {
    // 构建 signData
    Map<String, Object> signDataMap = new HashMap<>();
    signDataMap.put("mchid", mchId);  // 商户号
    signDataMap.put("out_trade_no", unifiedTradeRequest.getOrderNo());
    signDataMap.put("description", unifiedTradeRequest.getBody());
    
    // 金额信息（单位：分）
    Map<String, Object> amountMap = new HashMap<>();
    amountMap.put("order_amount", unifiedTradeRequest.getAmount().multiply(new BigDecimal("100")).intValue());
    amountMap.put("currency", "CNY");
    signDataMap.put("amount", amountMap);
    
    // 环境标识
    signDataMap.put("env", SPRING_ACTIVE_PROD.equals(springActive) ? 0 : 1);
    
    // 转换为JSON字符串
    String signDataJson = JSON.toJSONString(signDataMap);
    
    log.info("【B2B signData】: {}", signDataJson);
    
    // 设置到响应中
    payResponse.setSignData(signDataJson);
}
```

#### 前端调用方式

```javascript
// order-detail.vue
this.$apis.payFreight(data).then(res => {
    wx.hideLoading();
    if (res) {
        // 使用 signData 方式
        wx.requestCommonPayment({
            mode: 'retail_pay_indirect_goods',
            signData: res.signData,  // ← 后端返回的signData JSON字符串
            success: function(res) {
                console.log('[B2B支付] 支付成功:', res);
                // 处理支付成功
            },
            fail: function(err) {
                console.log('[B2B支付] 支付失败:', err);
                // 处理支付失败
            }
        });
    }
});
```

---

### 方案二：使用 requestPaymentInfo（间连支付）

根据文档，B2B间连支付场景下，也可以使用 requestPaymentInfo 参数：

```javascript
wx.requestCommonPayment({
    mode: 'retail_pay_indirect_goods',
    signData: '{...}',  // 基础订单信息
    requestPaymentInfo: {  // 可选：支付签名信息
        timeStamp: '1234567890',
        nonceStr: '随机字符串',
        package: 'prepay_id=wx123456',
        signType: 'MD5',
        paySign: '签名值'
    },
    success: function(res) { },
    fail: function(err) { }
});
```

**注意**：这种方式仍然需要 signData，requestPaymentInfo 是可选的。

---

## 🔧 需要修改的文件

### 后端修改

| 文件 | 修改内容 | 优先级 |
|------|----------|--------|
| `PayResponse.java` | 新增 signData 字段 | 🔴 高 |
| `WeixinPay.java` | 生成 signData JSON字符串 | 🔴 高 |
| `UnifiedTradeRequest.java` | 可能需要添加商品详情字段 | 🟡 中 |

### 前端修改

| 文件 | 修改内容 | 优先级 |
|------|----------|--------|
| `order-detail.vue` | 改用 signData 参数 | 🔴 高 |
| `order.vue` | 改用 signData 参数 | 🔴 高 |
| `submit.vue` | 改用 signData 参数 | 🔴 高 |
| `submitCopy.vue` | 改用 signData 参数 | 🔴 高 |
| `received-pay.vue` | 改用 signData 参数 | 🔴 高 |

---

## 📊 对比表格

| 参数 | 普通JSAPI支付 | B2B支付（当前错误实现） | B2B支付（正确实现） |
|------|--------------|----------------------|-------------------|
| mode | ❌ 不需要 | ✅ 必填 | ✅ 必填 |
| timeStamp | ✅ 直接参数 | ❌ 不应该 | ❌ 不应该 |
| nonceStr | ✅ 直接参数 | ❌ 不应该 | ❌ 不应该 |
| package | ✅ 直接参数 | ❌ 不应该 | ❌ 不应该 |
| signType | ✅ 直接参数 | ❌ 不应该 | ❌ 不应该 |
| paySign | ✅ 直接参数 | ❌ 不应该 | ❌ 不应该 |
| **signData** | ❌ 不需要 | ❌ **缺失** | ✅ **必填** |

---

## 🎯 立即行动建议

### 第一步：修改后端

1. 在 `PayResponse.java` 添加 `signData` 字段
2. 在 `WeixinPay.java` 的 `unifiedTrade` 方法中生成 signData
3. signData 格式：
```json
{
    "mchid": "1744600020",
    "out_trade_no": "订单号",
    "description": "商品描述",
    "amount": {
        "order_amount": 100,
        "currency": "CNY"
    },
    "env": 0
}
```

### 第二步：修改前端

将所有5个支付页面的调用方式改为：

```javascript
wx.requestCommonPayment({
    mode: 'retail_pay_indirect_goods',
    signData: res.signData,  // 使用后端返回的signData
    success: function(res) { },
    fail: function(err) { }
});
```

### 第三步：测试验证

1. 编译后端代码
2. 编译前端代码
3. 在微信开发者工具中测试支付
4. 检查是否能正常唤起支付界面

---

## ⚠️ 风险提示

**当前实现可能导致的问题：**

1. ❌ 支付接口调用失败
2. ❌ 无法唤起微信支付界面
3. ❌ 微信返回参数错误
4. ❌ B2B支付功能不可用

**建议立即修改！**

---

## 📚 参考文档

1. **wx.requestCommonPayment 官方文档**
   - 链接：https://developers.weixin.qq.com/miniprogram/dev/api/payment/wx.requestCommonPayment.html
   - 重点：参数说明、signData格式

2. **B2B门店助手支付文档**
   - 链接：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/B2b_store_assistant.html#_3-B2b%E6%94%AF%E4%BB%98
   - 重点：3.3 支付与退款

3. **B2B支付组件文档**
   - 链接：https://developers.weixin.qq.com/miniprogram/dev/platform-capabilities/industry/B2b_Pay.html
   - 重点：pay-table组件使用

---

## ✅ 总结

### 核心问题

**当前实现混淆了普通JSAPI支付和B2B支付的参数格式！**

### 解决方案

**使用 signData 参数传递订单信息，而不是直接传递 timeStamp、nonceStr 等参数。**

### 紧急程度

🔴 **高优先级** - 需要立即修改，否则B2B支付无法正常工作！

---

**文档生成时间**：2026-04-22  
**审核状态**：待确认并修改
