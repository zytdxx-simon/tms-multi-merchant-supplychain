# 删除手机号 18089290351 绑定信息的SQL语句

> **生成时间**: 2026-04-22  
> **数据库**: fruit  
> **目标手机号**: 18089290351  
> **操作类型**: 删除用户绑定信息

---

## 📋 数据库表结构分析

根据 `dump-fruit-202604151722.sql` 备份文件分析，与用户绑定信息相关的表包括：

### 1. 用户相关表

| 表名 | 说明 | 关键字段 | 是否包含手机号 |
|------|------|----------|---------------|
| `user_info` | 用户基表 | `phone`, `user_info_code` | ✅ 是 |
| `user_third_account_info` | 第三方账号表 | `user_info_code`, `third_account_uid` | ❌ 否（通过user_info_code关联）|
| `sys_user` | 系统用户表 | `phone`, `user_id` | ✅ 是 |

### 2. 门店相关表

| 表名 | 说明 | 关键字段 | 是否包含手机号 |
|------|------|----------|---------------|
| `store_info` | 门店表 | `contact_phone`, `store_info_code` | ✅ 是 |

### 3. 订单相关表

| 表名 | 说明 | 关键字段 | 是否包含手机号 |
|------|------|----------|---------------|
| `order_info` | 订单表 | `user_info_code` | ❌ 否（通过user_info_code关联）|
| `tally_sheet` | 理货单表 | `store_info_code`, `store_contact_phone` | ✅ 是 |

### 4. 关联表

| 表名 | 说明 | 关联字段 |
|------|------|----------|
| `sys_users_roles` | 用户角色关联 | `user_id` |
| `sys_users_jobs` | 用户岗位关联 | `user_id` |

---

## 🔍 数据关联关系

```
user_info (phone = '18089290351')
  ├─ user_info_code
  │   ├─> user_third_account_info.user_info_code (第三方账号)
  │   └─> order_info.user_info_code (用户订单)
  │
  └─ user_info_id (系统用户)
      ├─> sys_user.user_id
      │   ├─> sys_users_roles.user_id (角色关联)
      │   └─> sys_users_jobs.user_id (岗位关联)
      │
      └─> sys_user.phone = '18089290351'

store_info (contact_phone = '18089290351')
  └─ store_info_code
      └─> tally_sheet.store_info_code (理货单)
          └─> tally_sheet.store_contact_phone
```

---

## ⚠️ 删除策略

### 方案选择

根据业务需求，提供两种删除方案：

#### 方案A：仅删除用户账号（推荐）
- 删除用户基本信息
- 删除第三方账号绑定
- 删除系统用户及关联
- **保留**：订单数据、门店数据、理货单数据（历史数据）

#### 方案B：完全删除（包括业务数据）
- 删除用户信息
- 删除订单数据
- 删除门店数据
- 删除理货单数据
- **风险**：可能影响财务对账和配送记录

**本文档使用方案A**，如需方案B请联系数据库管理员。

---

## 📝 SQL删除语句

### 第一步：查询确认数据

```sql
-- ============================================
-- 第一步：查询确认要删除的数据
-- ============================================

-- 1. 查询用户基本信息
SELECT 
    user_info_id,
    user_info_code,
    username,
    nickname,
    phone,
    type,
    status,
    create_time
FROM user_info 
WHERE phone = '18089290351';

-- 2. 查询第三方账号绑定
SELECT 
    third_account_id,
    channel,
    user_info_code,
    third_account_uid,
    third_account,
    is_auth
FROM user_third_account_info 
WHERE user_info_code IN (
    SELECT user_info_code 
    FROM user_info 
    WHERE phone = '18089290351'
);

-- 3. 查询系统用户
SELECT 
    user_id,
    username,
    nick_name,
    phone,
    email,
    is_admin,
    enabled
FROM sys_user 
WHERE phone = '18089290351';

-- 4. 查询系统用户角色关联
SELECT 
    ur.user_id,
    ur.role_id,
    su.username
FROM sys_users_roles ur
LEFT JOIN sys_user su ON ur.user_id = su.user_id
WHERE su.phone = '18089290351';

-- 5. 查询系统用户岗位关联
SELECT 
    uj.user_id,
    uj.job_id,
    su.username
FROM sys_users_jobs uj
LEFT JOIN sys_user su ON uj.user_id = su.user_id
WHERE su.phone = '18089290351';

-- 6. 查询关联的门店（如果有）
SELECT 
    store_info_id,
    store_info_code,
    store_name,
    contact_name,
    contact_phone,
    audit_status
FROM store_info 
WHERE contact_phone = '18089290351';

-- 7. 统计关联的订单数量
SELECT 
    COUNT(*) as order_count
FROM order_info 
WHERE user_info_code IN (
    SELECT user_info_code 
    FROM user_info 
    WHERE phone = '18089290351'
);

-- 8. 统计关联的理货单数量
SELECT 
    COUNT(*) as tally_sheet_count
FROM tally_sheet 
WHERE store_contact_phone = '18089290351';
```

---

### 第二步：执行删除（按依赖顺序）

```sql
-- ============================================
-- 第二步：执行删除操作
-- 注意：按外键依赖关系逆序删除
-- ============================================

-- 关闭外键检查（避免删除顺序问题）
SET FOREIGN_KEY_CHECKS = 0;

-- 开启事务
START TRANSACTION;

-- 1. 删除第三方账号绑定信息
DELETE FROM user_third_account_info 
WHERE user_info_code IN (
    SELECT user_info_code 
    FROM user_info 
    WHERE phone = '18089290351'
);

-- 2. 删除系统用户角色关联
DELETE FROM sys_users_roles 
WHERE user_id IN (
    SELECT user_id 
    FROM sys_user 
    WHERE phone = '18089290351'
);

-- 3. 删除系统用户岗位关联
DELETE FROM sys_users_jobs 
WHERE user_id IN (
    SELECT user_id 
    FROM sys_user 
    WHERE phone = '18089290351'
);

-- 4. 删除系统用户
DELETE FROM sys_user 
WHERE phone = '18089290351';

-- 5. 删除用户基本信息
DELETE FROM user_info 
WHERE phone = '18089290351';

-- 提交事务
COMMIT;

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 删除完成
-- ============================================
```

---

### 第三步：验证删除结果

```sql
-- ============================================
-- 第三步：验证删除结果
-- ============================================

-- 1. 验证用户信息已删除
SELECT COUNT(*) as user_count 
FROM user_info 
WHERE phone = '18089290351';
-- 预期结果: 0

-- 2. 验证第三方账号已删除
SELECT COUNT(*) as third_account_count 
FROM user_third_account_info 
WHERE user_info_code IN (
    SELECT user_info_code 
    FROM user_info 
    WHERE phone = '18089290351'
);
-- 预期结果: 0 (或查询不到，因为user_info已删除)

-- 3. 验证系统用户已删除
SELECT COUNT(*) as sys_user_count 
FROM sys_user 
WHERE phone = '18089290351';
-- 预期结果: 0

-- 4. 验证角色关联已删除
SELECT COUNT(*) as role_count 
FROM sys_users_roles 
WHERE user_id IN (
    SELECT user_id 
    FROM sys_user 
    WHERE phone = '18089290351'
);
-- 预期结果: 0

-- 5. 验证岗位关联已删除
SELECT COUNT(*) as job_count 
FROM sys_users_jobs 
WHERE user_id IN (
    SELECT user_id 
    FROM sys_user 
    WHERE phone = '18089290351'
);
-- 预期结果: 0
```

---

## 🎯 完整执行脚本（一键执行）

```sql
-- ============================================
-- 删除手机号 18089290351 的完整绑定信息
-- 执行前请确认手机号正确！
-- ============================================

-- 关闭外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- 开启事务
START TRANSACTION;

-- 1. 删除第三方账号
DELETE FROM user_third_account_info 
WHERE user_info_code IN (
    SELECT user_info_code FROM user_info WHERE phone = '18089290351'
);

-- 2. 删除系统用户角色关联
DELETE FROM sys_users_roles 
WHERE user_id IN (
    SELECT user_id FROM sys_user WHERE phone = '18089290351'
);

-- 3. 删除系统用户岗位关联
DELETE FROM sys_users_jobs 
WHERE user_id IN (
    SELECT user_id FROM sys_user WHERE phone = '18089290351'
);

-- 4. 删除系统用户
DELETE FROM sys_user 
WHERE phone = '18089290351';

-- 5. 删除用户基本信息
DELETE FROM user_info 
WHERE phone = '18089290351';

-- 提交事务
COMMIT;

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 执行完成，请验证删除结果
-- ============================================

-- 验证查询
SELECT 
    (SELECT COUNT(*) FROM user_info WHERE phone = '18089290351') as user_info_count,
    (SELECT COUNT(*) FROM sys_user WHERE phone = '18089290351') as sys_user_count,
    (SELECT COUNT(*) FROM user_third_account_info WHERE user_info_code IN (SELECT user_info_code FROM user_info WHERE phone = '18089290351')) as third_account_count;

-- 所有结果应该为 0
```

---

## ⚠️ 重要提示

### 1. 执行前注意事项

- ✅ **确认手机号正确**：`18089290351`
- ✅ **先执行查询确认**：确认要删除的数据
- ✅ **备份数据库**：建议执行前备份相关表
- ✅ **在事务中执行**：可以回滚

### 2. 保留的数据

以下数据**不会被删除**（历史业务数据）：

| 表名 | 说明 | 原因 |
|------|------|------|
| `order_info` | 订单表 | 财务对账需要 |
| `order_goods` | 订单商品表 | 财务对账需要 |
| `order_after_sale` | 售后表 | 售后服务需要 |
| `tally_sheet` | 理货单表 | 配送记录需要 |
| `tally_sheet_goods` | 理货单商品表 | 配送记录需要 |
| `store_info` | 门店表 | 业务数据需要 |

### 3. 如果需要删除门店

如果该手机号也是门店联系人，需要额外执行：

```sql
-- 查询门店
SELECT * FROM store_info WHERE contact_phone = '18089290351';

-- 删除门店（谨慎操作！）
-- DELETE FROM store_info WHERE contact_phone = '18089290351';
```

### 4. 如果需要删除订单

如果需要删除该用户的所有订单：

```sql
-- 查询订单数量
SELECT COUNT(*) FROM order_info 
WHERE user_info_code IN (
    SELECT user_info_code FROM user_info WHERE phone = '18089290351'
);

-- 删除订单（谨慎操作！会影响财务数据）
-- DELETE FROM order_info WHERE user_info_code IN (...);
```

---

## 📊 影响范围评估

### 删除的数据量（预估）

| 表名 | 预估删除行数 | 影响 |
|------|-------------|------|
| `user_info` | 1行 | 用户账号 |
| `user_third_account_info` | 1-2行 | 微信绑定 |
| `sys_user` | 1行 | 后台账号 |
| `sys_users_roles` | 1行 | 角色关联 |
| `sys_users_jobs` | 0-1行 | 岗位关联 |
| **总计** | **4-6行** | - |

### 不影响的数据

- ✅ 历史订单数据
- ✅ 理货单数据
- ✅ 门店数据（除非同时删除）
- ✅ 商品数据
- ✅ 财务数据

---

## 🔧 回滚方案

如果误删，可以从备份恢复：

```sql
-- 从备份恢复（假设有备份文件）
-- mysql -u root -p fruit < backup_before_delete.sql

-- 或者手动恢复（如果有记录删除前的数据）
-- INSERT INTO user_info VALUES (...);
-- INSERT INTO sys_user VALUES (...);
-- ...
```

---

## 📞 联系方式

如有问题，请联系：
- 数据库管理员
- 系统运维人员

---

**文档生成时间**: 2026-04-22  
**最后更新**: 2026-04-22  
**版本**: v1.0
