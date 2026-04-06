-- =====================================================
-- 修复首页推荐商品不显示的问题
-- 用途：确保首页推荐商品在 area_goods_info 表中有正确配置
-- 执行前请先备份数据库！
-- =====================================================

USE fruit;

-- =====================================================
-- 第一步：诊断 - 查看问题所在
-- =====================================================

-- 1.1 查看 goods_info 中设置了首页推荐的商品
SELECT 
    '=== goods_info 表中的首页推荐商品 ===' AS '诊断步骤';

SELECT 
    gi.goods_info_code AS '商品编码',
    gi.goods_name AS '商品名称',
    gi.index_category_id AS '首页分类ID',
    gi.status AS '商品状态',
    gi.is_delete AS '删除标记',
    gi.weight AS '权重'
FROM goods_info gi
WHERE gi.index_category_id = 1
ORDER BY gi.weight ASC;

-- 1.2 检查这些商品在 area_goods_info 表中的情况
SELECT 
    '=== 检查 area_goods_info 表配置 ===' AS '诊断步骤';

SELECT 
    gi.goods_info_code AS '商品编码',
    gi.goods_name AS '商品名称',
    agi.city_code AS '城市代码',
    agi.status AS '区域状态',
    agi.is_delete AS '区域删除标记',
    agi.stock AS '库存',
    agi.sale_price AS '售价',
    CASE 
        WHEN agi.goods_info_code IS NULL THEN '❌ 缺少区域配置'
        WHEN agi.status != 1 THEN '❌ 区域商品未上架'
        WHEN agi.is_delete = 1 THEN '❌ 区域商品已删除'
        ELSE '✅ 配置正常'
    END AS '问题诊断'
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
WHERE gi.index_category_id = 1
  AND gi.status = 1
  AND gi.is_delete = 0
ORDER BY gi.weight ASC;

-- 1.3 统计问题数量
SELECT 
    '=== 问题统计 ===' AS '诊断步骤';

SELECT 
    COUNT(*) AS '首页推荐商品总数',
    SUM(CASE WHEN agi.goods_info_code IS NULL THEN 1 ELSE 0 END) AS '缺少区域配置',
    SUM(CASE WHEN agi.status != 1 THEN 1 ELSE 0 END) AS '区域商品未上架',
    SUM(CASE WHEN agi.is_delete = 1 THEN 1 ELSE 0 END) AS '区域商品已删除',
    SUM(CASE 
        WHEN agi.goods_info_code IS NOT NULL 
        AND agi.status = 1 
        AND agi.is_delete = 0 
        THEN 1 ELSE 0 
    END) AS '配置正常'
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
WHERE gi.index_category_id = 1
  AND gi.status = 1
  AND gi.is_delete = 0;

-- =====================================================
-- 第二步：修复 - 自动添加缺失的区域配置
-- =====================================================

-- 2.1 为缺少区域配置的商品添加记录
SELECT 
    '=== 开始修复：添加缺失的区域配置 ===' AS '修复步骤';

INSERT INTO area_goods_info (
    goods_info_code,
    city_code,
    status,
    is_delete,
    stock,
    sale_price,
    sales,
    create_time,
    update_time
)
SELECT 
    gi.goods_info_code,
    '710000' AS city_code,           -- 西安城市代码
    1 AS status,                      -- 上架
    0 AS is_delete,                   -- 未删除
    IFNULL(gi.stock, 100) AS stock,   -- 库存（优先使用商品表的库存，否则默认100）
    gi.forecast_price AS sale_price,  -- 售价（使用预测价格）
    0 AS sales,                       -- 销量初始为0
    NOW() AS create_time,
    NOW() AS update_time
FROM goods_info gi
WHERE gi.index_category_id = 1 
  AND gi.status = 1
  AND gi.is_delete = 0
  AND NOT EXISTS (
      SELECT 1 FROM area_goods_info agi 
      WHERE agi.goods_info_code = gi.goods_info_code 
        AND agi.city_code = '710000'
  );

SELECT ROW_COUNT() AS '新增的区域配置数量';

-- 2.2 修复区域商品状态（将未上架的改为上架）
UPDATE area_goods_info agi
INNER JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code
SET 
    agi.status = 1,
    agi.update_time = NOW()
WHERE gi.index_category_id = 1
  AND gi.status = 1
  AND gi.is_delete = 0
  AND agi.city_code = '710000'
  AND agi.status != 1;

SELECT ROW_COUNT() AS '修复的区域商品状态数量';

-- 2.3 修复删除标记
UPDATE area_goods_info agi
INNER JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code
SET 
    agi.is_delete = 0,
    agi.update_time = NOW()
WHERE gi.index_category_id = 1
  AND gi.status = 1
  AND gi.is_delete = 0
  AND agi.city_code = '710000'
  AND agi.is_delete = 1;

SELECT ROW_COUNT() AS '修复的删除标记数量';

-- =====================================================
-- 第三步：验证 - 确认修复结果
-- =====================================================

SELECT 
    '=== 验证修复结果 ===' AS '验证步骤';

-- 3.1 模拟小程序查询
SELECT 
    gi.goods_info_code AS '商品编码',
    gi.goods_name AS '商品名称',
    gi.goods_img AS '商品图片',
    gi.index_category_id AS '首页分类ID',
    gi.weight AS '权重(越小越前)',
    agi.city_code AS '城市代码',
    agi.status AS '区域状态',
    agi.is_delete AS '区域删除标记',
    agi.stock AS '库存',
    agi.sale_price AS '售价',
    agi.sales AS '销量'
FROM area_goods_info agi
LEFT JOIN goods_info gi ON agi.goods_info_code = gi.goods_info_code
WHERE agi.status = 1              -- 区域商品上架
  AND gi.status = 1               -- 商品上架
  AND agi.is_delete = 0           -- 区域商品未删除
  AND gi.is_delete = 0            -- 商品未删除
  AND agi.city_code = '710000'    -- 西安
  AND gi.index_category_id = 1    -- 首页推荐
ORDER BY gi.weight ASC, agi.create_time DESC;

-- 3.2 最终统计
SELECT 
    '=== 最终统计 ===' AS '验证步骤';

SELECT 
    COUNT(*) AS '首页推荐商品总数',
    SUM(CASE WHEN agi.goods_info_code IS NULL THEN 1 ELSE 0 END) AS '仍有问题的数量',
    SUM(CASE 
        WHEN agi.goods_info_code IS NOT NULL 
        AND agi.status = 1 
        AND agi.is_delete = 0 
        THEN 1 ELSE 0 
    END) AS '配置正常的数量'
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
WHERE gi.index_category_id = 1
  AND gi.status = 1
  AND gi.is_delete = 0;

-- =====================================================
-- 第四步：提示
-- =====================================================

SELECT 
    '================================================' AS '提示信息',
    '修复完成！请执行以下操作：' AS '',
    '1. 清除小程序缓存（微信开发者工具 -> 清除缓存 -> 全部清除）' AS '',
    '2. 重新编译小程序' AS '',
    '3. 检查首页是否显示推荐商品' AS '',
    '================================================' AS '';
