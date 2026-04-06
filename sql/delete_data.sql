-- ============================================
-- 数据清理SQL语句 - 秦荣生鲜配送系统
-- 生成时间: 2026-04-04
-- 说明: 此脚本用于清空用户、商品、订单等业务数据
--       保留系统配置、字典、菜单等基础数据
-- ============================================
-- ⚠️  重要提示:
--    1. 执行前请务必备份数据库！
--    2. 建议先在测试环境验证
--    3. 仔细检查每个DELETE语句
--    4. 确认无误后再执行
-- ============================================

USE `fruit`;

-- 临时禁用外键检查（避免外键约束问题）
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================
-- 一、订单相关数据清理
-- ============================================

-- 1.1 结算单操作日志
DELETE FROM `tally_sheet_operation_log`;
ALTER TABLE `tally_sheet_operation_log` AUTO_INCREMENT = 1;

-- 1.2 结算单商品明细
DELETE FROM `tally_sheet_goods`;
ALTER TABLE `tally_sheet_goods` AUTO_INCREMENT = 1;

-- 1.3 售后订单
DELETE FROM `order_after_sale`;
ALTER TABLE `order_after_sale` AUTO_INCREMENT = 1;

-- 1.4 订单商品明细
DELETE FROM `order_goods`;
ALTER TABLE `order_goods` AUTO_INCREMENT = 1;

-- 1.5 结算单主表
DELETE FROM `tally_sheet`;
ALTER TABLE `tally_sheet` AUTO_INCREMENT = 1;

-- 1.6 订单主表
DELETE FROM `order_info`;
ALTER TABLE `order_info` AUTO_INCREMENT = 1;

-- ============================================
-- 二、商品相关数据清理
-- ============================================

-- 2.1 活动商品关联
DELETE FROM `activity_goods_info`;
ALTER TABLE `activity_goods_info` AUTO_INCREMENT = 1;

-- 2.2 区域商品关联
DELETE FROM `area_goods_info`;
ALTER TABLE `area_goods_info` AUTO_INCREMENT = 1;

-- 2.3 商品信息
DELETE FROM `goods_info`;
ALTER TABLE `goods_info` AUTO_INCREMENT = 1;

-- 2.4 活动信息
DELETE FROM `activity`;
ALTER TABLE `activity` AUTO_INCREMENT = 1;

-- 2.5 Banner广告
DELETE FROM `banner`;
ALTER TABLE `banner` AUTO_INCREMENT = 1;

-- 2.6 开通城市
DELETE FROM `open_city`;
ALTER TABLE `open_city` AUTO_INCREMENT = 1;

-- 注意: category(商品分类)建议保留，作为基础数据
-- 如需清空，取消下面注释
-- DELETE FROM `category`;
-- ALTER TABLE `category` AUTO_INCREMENT = 1;

-- ============================================
-- 三、用户相关数据清理
-- ============================================

-- 3.1 用户第三方账号绑定
DELETE FROM `user_third_account_info`;
ALTER TABLE `user_third_account_info` AUTO_INCREMENT = 1;

-- 3.2 用户信息
DELETE FROM `user_info`;
ALTER TABLE `user_info` AUTO_INCREMENT = 1;

-- 3.3 司机信息
DELETE FROM `driver_info`;
ALTER TABLE `driver_info` AUTO_INCREMENT = 1;

-- 3.4 商家信息
DELETE FROM `merchant_info`;
ALTER TABLE `merchant_info` AUTO_INCREMENT = 1;

-- 3.5 门店信息
DELETE FROM `store_info`;
ALTER TABLE `store_info` AUTO_INCREMENT = 1;

-- 3.6 供应商信息
DELETE FROM `supplier_info`;
ALTER TABLE `supplier_info` AUTO_INCREMENT = 1;

-- 注意: sys_user(系统管理员)建议保留至少一个管理员账号
-- 如需清空所有系统用户，取消下面注释
-- DELETE FROM `sys_users_jobs`;
-- DELETE FROM `sys_users_roles`;
-- DELETE FROM `sys_user`;
-- ALTER TABLE `sys_user` AUTO_INCREMENT = 1;

-- ============================================
-- 四、可选清理项（根据需求决定是否执行）
-- ============================================

-- 4.1 系统日志（可选清理）
DELETE FROM `sys_log`;
ALTER TABLE `sys_log` AUTO_INCREMENT = 1;

-- 4.2 定时任务日志（可选清理）
 DELETE FROM `sys_quartz_log`;
 ALTER TABLE `sys_quartz_log` AUTO_INCREMENT = 1;

-- 4.3 部署历史（可选清理）
DELETE FROM `mnt_deploy_history`;
ALTER TABLE `mnt_deploy_history` AUTO_INCREMENT = 1;

-- ============================================
-- 恢复外键检查
-- ============================================
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 完成提示
-- ============================================
SELECT '数据清理完成！' AS message;
SELECT '请检查以下关键表的数据量:' AS reminder;
SELECT 'user_info' AS table_name, COUNT(*) AS row_count FROM user_info
UNION ALL
SELECT 'goods_info', COUNT(*) FROM goods_info
UNION ALL
SELECT 'order_info', COUNT(*) FROM order_info
UNION ALL
SELECT 'order_goods', COUNT(*) FROM order_goods;
