# B2B支付官方文档对比验证报告

## 📅 验证时间：2026-04-22

---

## ✅ 验证结果：发现并修复1个关键错误

### 🔴 错误：mode参数值不正确

| 项目 | 错误值 | 正确值 | 状态 |
|------|--------|--------|------|
| mode参数 | `retail_pay_indirect_goods` ❌ | `retail_pay_goods` ✅ | 已修复 |

---

## 📋 官方文档要求（3.3.2 下单）

### 1. wx.requestCommonPayment请求参数

```javascript
{
    "signData": "...",      // ✅ 已实现
    "mode": "retail_pay_goods",  // ✅ 已修复（原错误：retail_pay_indirect_goods）
    "paySig": "...",        // ✅ 已实现
    "signature": "..."      // ✅ 已实现
}
```

### 2. signData字段对照

| 字段 | 类型 | 必填 | 官方示例 | 当前实现 | 状态 |
|------|------|------|----------|----------|------|
| mchid | string[1,32] | ✅ | "1230000109" | ✅ "1744600020" | ✅ 正确 |
| out_trade_no | string[6,32] | ✅ | "1217752501201407033233368018" | ✅ 订单号 | ✅ 正确 |
| description | string[1,127] | ✅ | "Image形象店-深圳腾大-QQ公仔" | ✅ 商品名称 | ✅ 正确 |
| amount | object | ✅ | 见Amount对象 | ✅ 见Amount对象 | ✅ 正确 |
| attach | string[1,128] | ❌ 可选 | "test_attach" | ❌ 未设置 | ⚠️ 可选 |
| product_info | object | ❌ 可选 | 见ProductInfo对象 | ❌ 未设置 | ⚠️ 可选 |
| delivery_type | uint32 | ❌ 可选 | 2 | ❌ 未设置 | ⚠️ 可选 |
| env | uint32 | ✅ | 0 | ✅ 0 | ✅ 正确 |

### 3. Amount对象对照

| 字段 | 类型 | 必填 | 官方示例 | 当前实现 | 状态 |
|------|------|------|----------|----------|------|
| product_amount | int64 | ❌ 可选 | 1000 | ❌ 未设置 | ⚠️ 可选 |
| freight | int64 | ❌ 可选 | 200 | ❌ 未设置 | ⚠️ 可选 |
| discount | int64 | ❌ 可选 | 500 | ❌ 未设置 | ⚠️ 可选 |
| other_fee | int64 | ❌ 可选 | 600 | ❌ 未设置 | ⚠️ 可选 |
| order_amount | int64 | ✅ | 1300 | ✅ 订单金额(分) | ✅ 正确 |
| currency | string | ❌ 可选 | "CNY" | ✅ "CNY" | ✅ 正确 |

### 4. ProductInfo对象（可选，未实现）

官方文档提供了详细的商品信息结构，但标记为**可选**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| spu_id | string | ✅ | 商品spuid |
| sku_id | string | ✅ | 商品skuid |
| title | string[1,60] | ✅ | 商品标题 |
| path | string | ✅ | 商详页小程序路径 |
| head_img | string | ✅ | 商品主图url |
| category | string | ✅ | 商品类目 |
| sku_attr | string | ✅ | sku属性 |
| org_price | int32 | ✅ | 商品原价（分） |
| sale_price | int32 | ✅ | 商品售价（分） |
| quantity | int32 | ✅ | 购买数量 |

**当前状态**：❌ 未实现（因为是可选字段）

---

## 🔍 详细对比分析

### ✅ 已正确实现的部分

#### 1. 前端调用方式
```javascript
// ✅ 正确
wx.requestCommonPayment({
    mode: 'retail_pay_goods',  // 已修复
    signData: res.signData,
    success: function() {},
    fail: function() {}
});
```

#### 2. 后端signData生成
```java
// ✅ 正确
Map<String, Object> signDataMap = new HashMap<>();
signDataMap.put("mchid", "1744600020");
signDataMap.put("out_trade_no", orderNo);
signDataMap.put("description", goodsDescription);
signDataMap.put("amount", amountMap);
signDataMap.put("env", 0);
```

#### 3. 签名算法
```java
// ✅ 正确 - signature
String signature = hmacSha256(signDataJson, sessionKey);

// ✅ 正确 - paySig
String paySig = hmacSha256("requestCommonPayment" + "&" + signDataJson, b2bAppKey);
```

#### 4. session_key获取
```java
// ✅ 正确
String sessionKey = redisTemplate.opsForValue()
    .get("wxma_session_key:" + openId);
```

---

### ⚠️ 可选字段（未实现但不影响功能）

#### 1. attach（附加数据）
- **作用**：在支付通知中原样返回，可用于自定义参数
- **建议**：可以添加订单号或用户ID，方便回调时识别
- **实现示例**：
```java
signDataMap.put("attach", orderInfoEntity.getOrderNo());
```

#### 2. product_info（商品信息）
- **作用**：提供详细的商品列表
- **优势**：用户支付时能看到商品详情
- **实现复杂度**：中等（需要查询订单商品列表）
- **建议**：后续优化时添加

#### 3. delivery_type（配送方式）
- **作用**：标识配送方式
- **可选值**：1-同城配送 2-快递配送 3-门店自提 4-无需配送
- **建议**：根据订单实际情况设置

#### 4. Amount详细字段
- **product_amount**：商品原价总和
- **freight**：运费
- **discount**：优惠金额
- **other_fee**：其他费用
- **建议**：如果有这些数据，可以完善Amount对象

---

## 📊 signData示例对比

### 官方示例
```json
{
    "mchid": "1654806452",
    "out_trade_no": "test1244",
    "description": "测试测试",
    "amount": {
        "order_amount": 1,
        "currency": "CNY"
    },
    "attach": "test_attach",
    "env": 1
}
```

### 当前实现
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

**对比结果**：✅ 必填字段全部正确，缺少可选字段（不影响功能）

---

## 🔧 已修复的问题

### 修复1：mode参数值

**修复前**：
```javascript
mode: 'retail_pay_indirect_goods'  // ❌ 错误
```

**修复后**：
```javascript
mode: 'retail_pay_goods'  // ✅ 正确（B2B支付固定值）
```

**影响范围**：
- ✅ order-detail.vue
- ✅ order.vue
- ✅ submit.vue
- ✅ submitCopy.vue
- ✅ received-pay.vue

---

## 📝 建议优化（非必须）

### 优先级：中

#### 1. 添加attach字段
```java
// 在signData中添加订单号
signDataMap.put("attach", unifiedTradeRequest.getOrderNo());
```

**优势**：
- 支付回调时能快速获取订单号
- 方便对账和调试

#### 2. 添加delivery_type字段
```java
// 根据订单类型设置配送方式
signDataMap.put("delivery_type", 4);  // 4-无需配送与提货
```

#### 3. 完善Amount对象
```java
// 如果有这些字段，可以补充
amountMap.put("product_amount", productAmount);
amountMap.put("freight", freightAmount);
amountMap.put("discount", discountAmount);
```

### 优先级：低

#### 4. 添加product_info（商品信息）
需要遍历订单商品列表，构建ProductInfo数组：

```java
List<Map<String, Object>> productList = new ArrayList<>();
for (OrderGoodsEntity goods : orderGoodsList) {
    Map<String, Object> product = new HashMap<>();
    product.put("spu_id", goods.getGoodsCode());
    product.put("sku_id", goods.getGoodsSku());
    product.put("title", goods.getGoodsName());
    product.put("path", "pages/goods/detail?id=" + goods.getGoodsId());
    product.put("head_img", goods.getGoodsImage());
    product.put("category", goods.getCategoryName());
    product.put("sku_attr", goods.getSpec());
    product.put("org_price", goods.getOriginalPrice());
    product.put("sale_price", goods.getSalePrice());
    product.put("quantity", goods.getQuantity());
    productList.add(product);
}
signDataMap.put("product_info", productList);
```

---

## ✅ 最终结论

### 核心功能：✅ 完全符合官方要求

1. ✅ **mode参数**：已修复为 `retail_pay_goods`
2. ✅ **signData必填字段**：全部正确
3. ✅ **签名算法**：HMAC-SHA256正确实现
4. ✅ **session_key**：从Redis正确获取
5. ✅ **前端调用**：使用signData方式正确

### 可选字段：⚠️ 未实现但不影响功能

- attach（附加数据）
- product_info（商品信息）
- delivery_type（配送方式）
- Amount详细字段

**建议**：可以后续优化时添加，当前版本可以正常支付。

---

## 🚀 下一步

1. **立即部署**：mode参数已修复，可以部署测试
2. **验证支付**：在微信开发者工具中测试支付流程
3. **检查日志**：确认签名计算正确
4. **可选优化**：根据业务需要添加可选字段

---

**验证完成时间**：2026-04-22  
**验证依据**：微信官方文档 3.3.2 下单  
**修复状态**：✅ 已完成  
**测试状态**：⏳ 待测试
