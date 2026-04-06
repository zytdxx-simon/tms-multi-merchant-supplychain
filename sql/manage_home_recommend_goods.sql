-- ============================================
-- 首页热门推荐商品管理SQL
-- 生成时间: 2026-04-04
-- 说明: 用于管理小程序首页"热门推荐"显示的商品
-- ============================================

USE `fruit`;

-- ============================================
-- 一、查看当前首页推荐商品
-- ============================================

-- 1.1 查看所有首页推荐商品
SELECT 
    gi.goods_info_code AS '商品编码',
    gi.goods_name AS '商品名称',
    gi.goods_img AS '商品图片',
    gi.index_category_id AS '首页分类ID',
    gi.weight AS '权重(越小越靠前)',
    gi.status AS '状态(1上架/2下架)',
    agi.sale_price AS '售价',
    agi.stock AS '库存',
    agi.sales AS '销量'
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
WHERE gi.index_category_id = 1 
  AND gi.status = 1 
  AND gi.is_delete = 0
ORDER BY gi.weight ASC, gi.create_time DESC;

-- 1.2 统计首页推荐商品数量
SELECT COUNT(*) AS '首页推荐商品总数'
FROM goods_info 
WHERE index_category_id = 1 
  AND status = 1 
  AND is_delete = 0;

-- ============================================
-- 二、设置商品为首页推荐
-- ============================================

-- 2.1 单个商品设置为首页推荐
-- 将商品编码替换为实际的商品编码
UPDATE goods_info 
SET index_category_id = 1,
    update_time = NOW()
WHERE goods_info_code = '20220211072740991512578';  -- 替换为实际商品编码

-- 2.2 批量设置多个商品为首页推荐
UPDATE goods_info 
SET index_category_id = 1,
    update_time = NOW()
WHERE goods_info_code IN (
    '商品编码1',
    '商品编码2',
    '商品编码3'
);

-- 2.3 根据分类批量设置
-- 将某个分类下的所有商品设为首页推荐
UPDATE goods_info gi
INNER JOIN category c ON gi.category_id = c.category_id
SET gi.index_category_id = 1,
    gi.update_time = NOW()
WHERE c.name = '水果';  -- 替换为实际分类名称

-- ============================================
-- 三、调整商品显示顺序（权重）
-- ============================================

-- 3.1 查看当前权重排序
SELECT 
    goods_info_code,
    goods_name,
    weight,
    create_time
FROM goods_info 
WHERE index_category_id = 1 
  AND status = 1
ORDER BY weight ASC;

-- 3.2 设置商品权重（数字越小越靠前）
-- 第1个显示
UPDATE goods_info 
SET weight = 1,
    update_time = NOW()
WHERE goods_info_code = '商品编码1';

-- 第2个显示
UPDATE goods_info 
SET weight = 2,
    update_time = NOW()
WHERE goods_info_code = '商品编码2';

-- 第3个显示
UPDATE goods_info 
SET weight = 3,
    update_time = NOW()
WHERE goods_info_code = '商品编码3';

-- 3.3 批量重新排序（按创建时间）
SET @row_number = 0;
UPDATE goods_info gi
INNER JOIN (
    SELECT goods_info_code, (@row_number := @row_number + 1) AS new_weight
    FROM goods_info
    WHERE index_category_id = 1 
      AND status = 1
    ORDER BY create_time DESC
) AS ranked ON gi.goods_info_code = ranked.goods_info_code
SET gi.weight = ranked.new_weight,
    gi.update_time = NOW();

-- ============================================
-- 四、取消首页推荐
-- ============================================

-- 4.1 取消单个商品的首页推荐
UPDATE goods_info 
SET index_category_id = NULL,  -- 或设置为0
    update_time = NOW()
WHERE goods_info_code = '商品编码';

-- 4.2 批量取消首页推荐
UPDATE goods_info 
SET index_category_id = NULL,
    update_time = NOW()
WHERE goods_info_code IN (
    '商品编码1',
    '商品编码2'
);

-- 4.3 清空所有首页推荐
UPDATE goods_info 
SET index_category_id = NULL
WHERE index_category_id = 1;

-- ============================================
-- 五、常用查询
-- ============================================

-- 5.1 查找适合设为首页推荐的商品（上架、有库存、销量好）
SELECT 
    gi.goods_info_code,
    gi.goods_name,
    gi.goods_img,
    gi.category_id,
    c.name AS category_name,
    agi.sale_price,
    agi.stock,
    agi.sales,
    gi.weight,
    gi.create_time
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
LEFT JOIN category c ON gi.category_id = c.category_id
WHERE gi.status = 1 
  AND gi.is_delete = 0
  AND gi.index_category_id IS NULL  -- 当前不是首页推荐
  AND agi.stock > 0  -- 有库存
ORDER BY agi.sales DESC  -- 按销量排序
LIMIT 20;

-- 5.2 检查已下架但仍在首页推荐的商品
SELECT 
    gi.goods_info_code,
    gi.goods_name,
    gi.status,
    gi.index_category_id
FROM goods_info gi
WHERE gi.index_category_id = 1 
  AND gi.status != 1;  -- 状态不是上架

-- 5.3 检查库存为0的首页推荐商品
SELECT 
    gi.goods_info_code,
    gi.goods_name,
    agi.stock,
    agi.sale_price
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
WHERE gi.index_category_id = 1 
  AND (agi.stock IS NULL OR agi.stock <= 0);

-- ============================================
-- 六、完整示例：设置新的首页推荐商品
-- ============================================

-- 步骤1: 先查看当前有哪些商品
SELECT goods_info_code, goods_name, weight 
FROM goods_info 
WHERE index_category_id = 1
ORDER BY weight ASC;

-- 步骤2: 取消不想要的商品
UPDATE goods_info 
SET index_category_id = NULL
WHERE goods_info_code IN ('旧商品编码1', '旧商品编码2');

-- 步骤3: 添加新商品并设置权重
UPDATE goods_info 
SET index_category_id = 1, weight = 1
WHERE goods_info_code = '新商品编码1';  -- 第1个

UPDATE goods_info 
SET index_category_id = 1, weight = 2
WHERE goods_info_code = '新商品编码2';  -- 第2个

UPDATE goods_info 
SET index_category_id = 1, weight = 3
WHERE goods_info_code = '新商品编码3';  -- 第3个

-- 步骤4: 验证结果
SELECT 
    goods_info_code,
    goods_name,
    weight,
    create_time
FROM goods_info 
WHERE index_category_id = 1
ORDER BY weight ASC;

-- ============================================
-- 注意事项
-- ============================================
-- 1. index_category_id = 1 表示首页推荐
-- 2. weight 字段控制显示顺序，数字越小越靠前
-- 3. 只有 status=1（上架）且 is_delete=0（未删除）的商品才会显示
-- 4. 商品必须在 area_goods_info 表中有对应城市的配置
-- 5. 修改后需要清除小程序缓存才能看到效果
-- 6. 建议定期清理库存为0或已下架的首页推荐商品
