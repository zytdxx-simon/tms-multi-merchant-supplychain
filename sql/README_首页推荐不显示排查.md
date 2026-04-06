# 首页推荐商品不显示 - 快速排查指南

## 🚨 问题现象

- ✅ 后台勾选了"首页推荐"
- ✅ SQL查询 `goods_info` 表能查到数据
- ❌ 小程序首页"热门推荐"区域显示为空

---

## 🔍 根本原因

**小程序查询的不是 `goods_info` 表，而是 `area_goods_info` 表！**

你的SQL：
```sql
SELECT * FROM goods_info WHERE index_category_id = 1 AND status = 1
-- ✅ 能查到数据
```

小程序实际SQL：
```sql
SELECT ... FROM area_goods_info agi
LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code
WHERE agi.status = 1              -- ❌ 这里可能有问题
  AND gi.status = 1               
  AND agi.is_delete = 0           -- ❌ 这里可能有问题
  AND gi.is_delete = 0            
  AND agi.city_code = '710000'    -- ❌ 这里可能有问题
  AND gi.index_category_id = 1    
```

---

## ⚡ 5分钟快速修复

### 方法一：一键自动修复（推荐）⭐

```bash
# 1. 连接数据库
mysql -u root -p fruit

# 2. 执行修复脚本
source /path/to/sql/fix_home_recommend_display.sql
```

脚本会自动：
- ✅ 诊断所有问题
- ✅ 添加缺失的区域配置
- ✅ 修复状态和删除标记
- ✅ 验证修复结果

### 方法二：手动快速修复

#### 步骤1：检查问题（30秒）

```sql
SELECT 
    gi.goods_name AS '商品名称',
    CASE 
        WHEN agi.goods_info_code IS NULL THEN '❌ 缺少区域配置'
        WHEN agi.status != 1 THEN '❌ 区域未上架'
        WHEN agi.is_delete = 1 THEN '❌ 区域已删除'
        ELSE '✅ 正常'
    END AS '问题'
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
WHERE gi.index_category_id = 1 AND gi.status = 1;
```

#### 步骤2：一键修复（30秒）

```sql
-- 添加缺失的区域配置
INSERT INTO area_goods_info (
    goods_info_code, city_code, status, is_delete, 
    stock, sale_price, create_time, update_time
)
SELECT 
    gi.goods_info_code, '710000', 1, 0, 
    100, gi.forecast_price, NOW(), NOW()
FROM goods_info gi
WHERE gi.index_category_id = 1 AND gi.status = 1
AND NOT EXISTS (
    SELECT 1 FROM area_goods_info agi 
    WHERE agi.goods_info_code = gi.goods_info_code 
    AND agi.city_code = '710000'
);

-- 修复状态
UPDATE area_goods_info agi
INNER JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code
SET agi.status = 1, agi.is_delete = 0, agi.update_time = NOW()
WHERE gi.index_category_id = 1 AND agi.city_code = '710000';
```

#### 步骤3：验证（30秒）

```sql
SELECT COUNT(*) AS '首页推荐商品数量'
FROM area_goods_info agi
LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code
WHERE agi.status = 1 AND gi.status = 1
  AND agi.is_delete = 0 AND gi.is_delete = 0
  AND agi.city_code = '710000' AND gi.index_category_id = 1;
```

应该返回 > 0 的数字。

#### 步骤4：清除缓存（1分钟）

微信开发者工具：
1. 菜单栏 → **编译** → **清除缓存** → **全部清除**
2. 重新编译

---

## 📋 必须满足的7个条件

| # | 条件 | 表 | 字段 | 值 | 检查SQL |
|---|------|-----|------|-----|---------|
| 1 | 商品设置首页推荐 | goods_info | index_category_id | 1 | ✅ 你已确认 |
| 2 | 商品上架 | goods_info | status | 1 | ✅ 你已确认 |
| 3 | 商品未删除 | goods_info | is_delete | 0 | 通常没问题 |
| 4 | **区域配置存在** | area_goods_info | - | **有记录** | ❌ **常见问题** |
| 5 | **区域商品上架** | area_goods_info | status | **1** | ❌ **常见问题** |
| 6 | **区域商品未删除** | area_goods_info | is_delete | **0** | ❌ **常见问题** |
| 7 | **城市代码匹配** | area_goods_info | city_code | **710000** | ❌ **常见问题** |

**标红的是最容易出问题的地方！**

---

## 🎯 常见场景及解决方案

### 场景1：新添加的商品

**问题**：在后台添加了商品并勾选"首页推荐"，但小程序不显示

**原因**：`area_goods_info` 表中没有该商品的区域配置

**解决**：
```sql
-- 为新商品添加区域配置
INSERT INTO area_goods_info (
    goods_info_code, city_code, status, is_delete, 
    stock, sale_price, create_time, update_time
) VALUES (
    '你的商品编码', '710000', 1, 0, 
    100, 99.9, NOW(), NOW()
);
```

### 场景2：批量导入的商品

**问题**：通过Excel或其他方式批量导入商品后，首页不显示

**原因**：只导入了 `goods_info` 表，没有导入 `area_goods_info` 表

**解决**：执行上面的"一键修复"SQL

### 场景3：之前能显示，突然不显示了

**问题**：之前正常，最近突然不显示

**可能原因**：
1. `area_goods_info.status` 被改为 2（下架）
2. `area_goods_info.is_delete` 被改为 1（删除）
3. 库存为 0（某些逻辑会隐藏）

**解决**：
```sql
-- 检查状态
SELECT goods_info_code, status, is_delete, stock
FROM area_goods_info
WHERE goods_info_code IN (
    SELECT goods_info_code FROM goods_info WHERE index_category_id = 1
);

-- 修复
UPDATE area_goods_info 
SET status = 1, is_delete = 0, stock = 100, update_time = NOW()
WHERE goods_info_code IN (
    SELECT goods_info_code FROM goods_info WHERE index_category_id = 1
);
```

### 场景4：多城市配置

**问题**：有多个城市，不确定哪个城市的配置有问题

**解决**：
```sql
-- 查看所有城市的配置
SELECT 
    gi.goods_name,
    agi.city_code,
    agi.status,
    agi.is_delete
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code
WHERE gi.index_category_id = 1
ORDER BY agi.city_code;

-- 确保西安(710000)的配置正确
UPDATE area_goods_info 
SET status = 1, is_delete = 0
WHERE city_code = '710000'
AND goods_info_code IN (
    SELECT goods_info_code FROM goods_info WHERE index_category_id = 1
);
```

---

## 🔧 调试技巧

### 技巧1：对比查询

```sql
-- 你的查询（能查到）
SELECT COUNT(*) FROM goods_info 
WHERE index_category_id = 1 AND status = 1;

-- 小程序查询（查不到）
SELECT COUNT(*) 
FROM area_goods_info agi
LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code
WHERE agi.status = 1 AND gi.status = 1
  AND agi.is_delete = 0 AND gi.is_delete = 0
  AND agi.city_code = '710000' AND gi.index_category_id = 1;
```

如果第一个有数据，第二个没数据，说明是 `area_goods_info` 的问题。

### 技巧2：逐步排除

```sql
-- 第1步：检查是否有区域配置
SELECT COUNT(*) FROM area_goods_info 
WHERE city_code = '710000'
AND goods_info_code IN (
    SELECT goods_info_code FROM goods_info WHERE index_category_id = 1
);

-- 第2步：检查状态
SELECT COUNT(*) FROM area_goods_info 
WHERE city_code = '710000' AND status = 1
AND goods_info_code IN (
    SELECT goods_info_code FROM goods_info WHERE index_category_id = 1
);

-- 第3步：检查删除标记
SELECT COUNT(*) FROM area_goods_info 
WHERE city_code = '710000' AND status = 1 AND is_delete = 0
AND goods_info_code IN (
    SELECT goods_info_code FROM goods_info WHERE index_category_id = 1
);
```

每一步都应该返回相同的数字，如果某一步变少了，说明那一步的条件有问题。

### 技巧3：查看完整信息

```sql
SELECT 
    gi.goods_info_code,
    gi.goods_name,
    gi.index_category_id,
    gi.status AS '商品状态',
    gi.is_delete AS '商品删除',
    agi.city_code,
    agi.status AS '区域状态',
    agi.is_delete AS '区域删除',
    agi.stock,
    agi.sale_price,
    CASE 
        WHEN agi.goods_info_code IS NULL THEN '缺少区域配置'
        WHEN agi.status != 1 THEN '区域未上架'
        WHEN agi.is_delete = 1 THEN '区域已删除'
        WHEN agi.city_code != '710000' THEN '城市代码不匹配'
        ELSE '正常'
    END AS '问题诊断'
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
WHERE gi.index_category_id = 1;
```

---

## 📞 还是不行？

如果按照以上步骤操作后仍然不显示，请检查：

1. **小程序代码是否正确**
   - 检查 `miniprogram/pages/tabbar/home.vue` 中的 `getGoodsList()` 方法
   - 确认传入的参数：`isIndex: 1`, `categoryId: 1`

2. **后端接口是否正常**
   - 检查浏览器控制台的网络请求
   - 查看 `/goods/list` 接口的返回数据

3. **缓存问题**
   - 清除小程序缓存
   - 重启微信开发者工具
   - 在真机上测试

4. **数据库连接**
   - 确认小程序后端连接的是正确的数据库
   - 确认查询的是同一个数据库实例

---

## 📚 相关文档

- [商品首页推荐功能说明.md](./商品首页推荐功能说明.md) - 完整的功能说明
- [fix_home_recommend_display.sql](./fix_home_recommend_display.sql) - 自动修复脚本
- [manage_home_recommend_goods.sql](./manage_home_recommend_goods.sql) - 管理脚本

---

**最后提醒**：修改数据库前请先备份！
