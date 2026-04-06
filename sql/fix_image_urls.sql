-- ============================================
-- 修复小程序图片URL问题
-- 生成时间: 2026-04-04
-- 说明: 将所有HTTP和无效域名的图片URL替换为正确的HTTPS地址
-- ============================================

USE `fruit`;

-- ============================================
-- 第一步：查看当前图片URL情况
-- ============================================

-- 查看分类图片
SELECT 'category' AS table_name, category_id AS id, name, catpic AS image_url 
FROM category 
WHERE catpic IS NOT NULL AND catpic != ''
UNION ALL
-- 查看商品图片（如果有goods_info表）
SELECT 'goods' AS table_name, goods_info_id AS id, goods_name, main_img AS image_url 
FROM goods_info 
WHERE main_img IS NOT NULL AND main_img != ''
LIMIT 20;

-- ============================================
-- 第二步：批量替换错误的URL
-- ============================================

-- 1. 替换 localhost 地址为生产域名
UPDATE category 
SET catpic = REPLACE(catpic, 'http://localhost:8013', 'https://www.fuzhongwang.cn')
WHERE catpic LIKE '%localhost:8013%';

UPDATE goods_info 
SET main_img = REPLACE(main_img, 'http://localhost:8013', 'https://www.fuzhongwang.cn')
WHERE main_img LIKE '%localhost:8013%';

-- 2. 替换 agreement.qinrongyi.com 为本地路径
UPDATE category 
SET catpic = REPLACE(catpic, 'https://agreement.qinrongyi.com/catepic/', '/imgs/catepic/')
WHERE catpic LIKE '%agreement.qinrongyi.com/catepic/%';

-- 3. 替换 OSS 地址（如果OSS已停用）
UPDATE category 
SET catpic = REPLACE(catpic, 'https://xianqinrong.oss-cn-beijing.aliyuncs.com/', '/imgs/')
WHERE catpic LIKE '%xianqinrong.oss-cn-beijing.aliyuncs.com%';

UPDATE goods_info 
SET main_img = REPLACE(main_img, 'https://xianqinrong.oss-cn-beijing.aliyuncs.com/', '/imgs/')
WHERE main_img LIKE '%xianqinrong.oss-cn-beijing.aliyuncs.com%';

-- 4. 替换其他可能的旧域名
UPDATE category 
SET catpic = REPLACE(catpic, 'http://119.6.50.233:9009/api/file/', '/imgs/')
WHERE catpic LIKE '%119.6.50.233:9009%';

-- ============================================
-- 第三步：验证更新结果
-- ============================================

-- 检查是否还有HTTP地址
SELECT 'HTTP URLs remaining' AS check_type, COUNT(*) AS count 
FROM category 
WHERE catpic LIKE 'http://%';

-- 检查是否还有无效域名
SELECT 'Invalid domains remaining' AS check_type, COUNT(*) AS count 
FROM category 
WHERE catpic LIKE '%agreement.qinrongyi.com%'
   OR catpic LIKE '%xianqinrong.oss%'
   OR catpic LIKE '%localhost%';

-- 查看所有分类图片URL
SELECT category_id, name, catpic 
FROM category 
WHERE catpic IS NOT NULL AND catpic != ''
ORDER BY category_id;

-- ============================================
-- 注意事项
-- ============================================
-- 1. 执行前请备份数据库
-- 2. 确保图片已上传到服务器 /opt/fruit/admfront/imgs/ 目录
-- 3. 确保Nginx配置了 /imgs/ 路径映射
-- 4. 生产环境必须使用HTTPS
-- 5. 可以使用绝对URL或相对路径：
--    - 绝对URL: https://www.fuzhongwang.cn/imgs/xxx.png (推荐)
--    - 相对路径: /imgs/xxx.png (需要在小程序中处理)
