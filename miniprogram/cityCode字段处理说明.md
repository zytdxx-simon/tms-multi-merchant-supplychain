# cityCode字段处理说明

## ⚠️ 关键字段：cityCode

**cityCode是决定用户能看到哪些商品和价格的关键字段！**

---

## 📊 字段说明

### 后端需要的地址字段

根据 `ApplySubmitParam.java`，后端需要以下字段：

| 字段 | 类型 | 说明 | 重要性 |
|------|------|------|--------|
| province | String | 省名称 | ✅ 必须 |
| **provinceCode** | String | 省代码 | ✅ 必须 |
| city | String | 市名称 | ✅ 必须 |
| **cityCode** | String | **市代码** | 🔴 **最关键** |
| region | String | 区名称 | ✅ 必须 |
| **regionCode** | String | 区代码 | ✅ 必须 |

### 为什么cityCode最关键？

在后端代码中，cityCode用于：

1. **商品列表查询**
```java
// GoodsInfoMapper.java
"<if test=\"param.cityCode != null and param.cityCode != ''\">" +
" AND agi.city_code = #{param.cityCode}" +
```

2. **购物车商品查询**
```java
// ShoppingCartServiceImpl.java
String cityCode = (storeInfo != null && StrUtil.isNotEmpty(storeInfo.getCityCode()))
    ? storeInfo.getCityCode() 
    : defaultCityCode;  // 默认西安
    
.shoppingCartAreaGoodsList(areaGoodsCodeList, cityCode);
```

3. **活动商品查询**
```java
.shoppingCartActivityGoodsList(activityGoodsCodeList, cityCode);
```

**如果cityCode为空或错误，用户将看到错误的商品和价格！**

---

## ✅ 已完成的修改

### 1. form数据结构

```javascript
form: {
    contactName: '',
    province: '',
    provinceCode: '',  // ✅ 新增
    city: '',
    cityCode: '',      // ✅ 新增（关键字段）
    region: '',
    regionCode: ''     // ✅ 新增
}
```

### 2. 地址选择器处理

```javascript
addresspick(e) {
    // 与application.vue保持一致，保存名称和代码
    this.form.province = e.province ? e.province.AreaName : '';
    this.form.provinceCode = e.province ? e.province.AreaId : '';
    this.form.city = e.city ? e.city.AreaName : '';
    this.form.cityCode = e.city ? e.city.AreaId : '';  // ⚠️ 关键字段
    this.form.region = e.area ? e.area.AreaName : '';
    this.form.regionCode = e.area ? e.area.AreaId : '';
    console.log('[storeAuth] cityCode:', this.form.cityCode);
}
```

### 3. 提交数据

```javascript
const data = {
    // 联系人和地址信息
    contactName: this.form.contactName,
    province: this.form.province,
    provinceCode: this.form.provinceCode,
    city: this.form.city,
    cityCode: this.form.cityCode,      // ⚠️ 关键字段
    region: this.form.region,
    regionCode: this.form.regionCode,
    // ... 其他字段
};
```

### 4. 表单验证

```javascript
// 验证cityCode（关键字段）
if (!this.form.cityCode) {
    uni.showToast({ title: '请完整选择省市区', icon: 'none', duration: 2000 });
    console.error('[storeAuth] cityCode is empty');
    return;
}
```

---

## 🔄 数据流程

### 地址选择器返回的数据结构

```javascript
// liudx-pickerAddress组件返回
{
    province: {
        AreaId: "610000",      // 省代码
        AreaName: "陕西省"      // 省名称
    },
    city: {
        AreaId: "610100",      // 市代码 ⚠️ 关键字段
        AreaName: "西安市"      // 市名称
    },
    area: {
        AreaId: "610113",      // 区代码
        AreaName: "雁塔区"      // 区名称
    }
}
```

### 保存到form

```javascript
form: {
    province: "陕西省",
    provinceCode: "610000",
    city: "西安市",
    cityCode: "610100",      // ⚠️ 这个值决定了看到的商品和价格
    region: "雁塔区",
    regionCode: "610113"
}
```

### 提交到后端

```javascript
{
    province: "陕西省",
    provinceCode: "610000",
    city: "西安市",
    cityCode: "610100",      // ⚠️ 后端用这个查询商品
    region: "雁塔区",
    regionCode: "610113",
    // ... 其他字段
}
```

### 后端使用cityCode

```java
// 保存到store_info表
storeInfo.setCityCode(param.getCityCode());  // "610100"

// 查询商品时使用
SELECT * FROM area_goods_info 
WHERE city_code = '610100'  // 只返回西安市的商品和价格
```

---

## 🔍 验证方法

### 1. 检查控制台日志

选择地址后，控制台应该输出：
```
[storeAuth] addresspick: {province: {...}, city: {...}, area: {...}}
[storeAuth] cityCode: 610100
```

### 2. 检查提交数据

提交时，控制台应该输出完整的数据，包含cityCode：
```javascript
{
    cityCode: "610100",  // ⚠️ 必须有值
    provinceCode: "610000",
    regionCode: "610113",
    // ...
}
```

### 3. 检查数据库

提交成功后，查询store_info表：
```sql
SELECT city_code, province_code, region_code 
FROM store_info 
WHERE store_info_code = 'xxx';
```

应该看到：
```
city_code: 610100
province_code: 610000
region_code: 610113
```

### 4. 验证商品显示

登录门店账号后：
1. 查看首页商品
2. 查看购物车
3. 确认显示的是该城市的商品和价格

---

## ⚠️ 常见问题

### Q1: cityCode为空怎么办？

**现象**: 提交后看不到商品或看到错误的商品

**原因**: 
- 用户没有完整选择省市区
- 地址选择器返回数据格式不对
- addresspick方法没有正确解析

**解决**:
1. 检查表单验证是否拦截了提交
2. 查看控制台日志 `[storeAuth] cityCode:`
3. 确认地址选择器返回的数据结构

### Q2: cityCode错误怎么办？

**现象**: 看到的商品和价格不对

**原因**:
- 选择了错误的城市
- cityCode值不正确

**解决**:
1. 重新选择正确的省市区
2. 检查cityCode是否与后端数据库一致
3. 联系管理员确认城市代码映射

### Q3: 如何知道正确的cityCode？

**方法1**: 查看地址选择器返回的AreaId
```javascript
console.log('[storeAuth] addresspick:', e);
// 查看 e.city.AreaId
```

**方法2**: 查询后端数据库
```sql
SELECT DISTINCT city_code, city 
FROM area_goods_info 
WHERE city_code IS NOT NULL;
```

**方法3**: 查看其他门店的cityCode
```sql
SELECT city_code, city, store_name 
FROM store_info 
WHERE audit_status = 2  -- 已审核的门店
LIMIT 10;
```

---

## 📋 测试清单

提交前确认：

- [ ] 选择了完整的省市区
- [ ] 控制台输出了cityCode
- [ ] cityCode不为空
- [ ] 提交数据包含cityCode
- [ ] 数据库中cityCode已保存
- [ ] 登录后能看到正确的商品

---

## 🎯 与application.vue的对比

| 项目 | application.vue | storeAuth.vue | 状态 |
|------|----------------|---------------|------|
| province | ✅ | ✅ | 一致 |
| provinceCode | ✅ | ✅ | 一致 |
| city | ✅ | ✅ | 一致 |
| **cityCode** | ✅ | ✅ | ✅ **一致** |
| region | ✅ | ✅ | 一致 |
| regionCode | ✅ | ✅ | 一致 |
| address | ✅ | ❌ | 已删除（B2B插件已有） |
| lon | ✅ | ❌ | 已删除 |
| lat | ✅ | ❌ | 已删除 |

**结论**: storeAuth.vue与application.vue在关键字段上完全一致！✅

---

## 💡 重要提醒

1. **cityCode是关键字段**，决定了用户看到的商品和价格
2. **必须完整选择省市区**，否则cityCode为空
3. **提交前验证cityCode**，避免提交空值
4. **检查控制台日志**，确认cityCode正确
5. **测试商品显示**，验证cityCode生效

---

## ✅ 完成状态

- [x] form数据结构添加Code字段
- [x] addresspick方法正确解析AreaId
- [x] 提交数据包含所有Code字段
- [x] 添加cityCode验证逻辑
- [x] 添加控制台日志输出
- [x] 与application.vue保持一致

**cityCode字段处理完成！** 🎉
