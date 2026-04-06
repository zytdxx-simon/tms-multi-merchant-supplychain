

## 1、全局路由守卫

#####  (1) 路由拦截
[uni-simple-router](https://hhyang.cn/) 路由、拦截、最优雅的解决方案

#####  (2) 路由配置
通过 vue.config.js 配合[uni-read-pages](https://github.com/SilurianYang/uni-read-pages)，可以随心所欲的读取 pages.json 下的所有配置


## 2、Request封装
 适用于一项目多域名请求、七牛云图片上传、本地服务器图片上传、支持 Promise.

## 3、api集中管理
api集中管理； 为简化逻辑代码量整洁的原则，像调用函数一样调用api，做到代码分离，在apis目录统一创建api函数，并且封装接口返回数据类型校验的方法，挂载到vue原型中，页面通过`this.$apis.apiName()`调用

## 4、分包
sub目录分包管理 由于微信小程序的限制，上传发布机制总包大小不能大于2m，所以项目若超出该限制，要在page.json中做分包处理，分包处理的配置与pages目录保持一致

## 5、配置vuex
不需要引入每个子store模块

```javascript
import Vue from "vue";
import Vuex from "vuex";

Vue.use(Vuex);
const files = require.context("./modules", false, /\.js$/);
let modules = {
	state: {},
	mutations: {},
	actions: {}
};

files.keys().forEach((key) => {
  Object.assign(modules.state, files(key)["state"]);
  Object.assign(modules.mutations, files(key)["mutations"]);
  Object.assign(modules.actions, files(key)["actions"]);
});
const store = new Vuex.Store(modules);
export default store;
```
页面使用Vuex

```javascript
import { mapState,mapActions } from 'vuex';

computed: {
			...mapState(['userInfo'])
		}
methods: {
			...mapActions(['getUserInfo'])
		}
		
```

## 6、全局过滤器filters
main.js引入filters，使用如下
```javascript
{{shop.shopAddress|autoAddPoints}}
```

## 7、无关系组件间的通信=>事件车
> 事件车的基本原理就是在本项目Vue的原型对象里新生成一个Vue对象专门用来负责无关系，跨级组件间的通信

main.js声明事件bus
```javascript
Vue.prototype.$bus = new Vue() // event Bus 用于无关系组件间的通信。
```
A组件 监听($on) 

```javascript
// onload 里面
 this.$bus.$on('updateChecked', this.updateChecked)

// methods 里面
updateChecked(index){
 	console.log('这里就拿到了跨级组件的index',index)
 }
```
B组件 触发($emit)
> B组件触发A组件的updateChecked 传index值给A组件 
```javascript
 this.$bus.$emit('updateChecked', index);
```


## 8、首页热门推荐商品配置

### 8.1 显示逻辑说明

首页"热门推荐"区域显示的商品由数据库中的 `index_category_id` 字段控制。

**核心查询条件**（位于 `fruit-api/src/main/java/com/baqiandou/fruit/common/db/mapper/GoodsInfoMapper.java`）：

```sql
SELECT ... FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code
WHERE agi.status = 1              -- 区域商品上架
  AND gi.status = 1               -- 商品上架
  AND agi.is_delete = 0           -- 未删除
  AND gi.is_delete = 0            -- 未删除
  AND gi.index_category_id = 1    -- 首页分类ID为1
ORDER BY gi.weight ASC,           -- 按权重排序（越小越靠前）
         gi.create_time DESC      -- 同权重按创建时间倒序
```

**前端调用**（位于 `miniprogram/pages/tabbar/home.vue`）：

```javascript
getGoodsList() {
  const data = {
    cityCode: uni.getStorageSync('storeInfo')?.cityCode || '710000',
    isIndex: 1,                    // 1表示首页
    categoryId: getApp().globalData.homeCategoryId,  // 默认为1
    isShoppingCart: 0,
    pageSize: 10,
    pageNo: this.goodsListPage
  };
  this.$apis.goodsList(data).then(res => {
    // 处理返回的商品列表
    this.flowList = this.flowList.concat(res.rows);
  });
}
```

### 8.2 如何设置首页推荐商品

#### 方法一：直接修改数据库（推荐）

**1. 查看当前首页推荐商品**

```sql
USE fruit;

SELECT 
    gi.goods_info_code AS '商品编码',
    gi.goods_name AS '商品名称',
    gi.goods_img AS '商品图片',
    gi.index_category_id AS '首页分类ID',
    gi.weight AS '权重(越小越前)',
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
```

**2. 设置商品为首页推荐**

```sql
-- 单个商品设置为首页推荐
UPDATE goods_info 
SET index_category_id = 1,
    weight = 1,  -- 第1个显示，数字越大越靠后
    update_time = NOW()
WHERE goods_info_code = '你的商品编码';

-- 批量设置多个商品
UPDATE goods_info 
SET index_category_id = 1,
    update_time = NOW()
WHERE goods_info_code IN ('商品编码1', '商品编码2', '商品编码3');
```

**3. 调整显示顺序**

```sql
-- 权重越小越靠前
UPDATE goods_info SET weight = 1 WHERE goods_info_code = '商品A';  -- 第1个
UPDATE goods_info SET weight = 2 WHERE goods_info_code = '商品B';  -- 第2个
UPDATE goods_info SET weight = 3 WHERE goods_info_code = '商品C';  -- 第3个
```

**4. 从首页移除商品**

```sql
UPDATE goods_info 
SET index_category_id = NULL,  -- 或设置为0
    update_time = NOW()
WHERE goods_info_code = '要移除的商品编码';
```

#### 方法二：使用管理脚本

项目中已提供完整的管理SQL脚本：`sql/manage_home_recommend_goods.sql`

```bash
# 连接数据库
mysql -u root -p fruit

# 执行管理脚本
source /path/to/sql/manage_home_recommend_goods.sql
```

该脚本包含：
- ✅ 查看当前首页推荐商品
- ✅ 设置商品为首页推荐
- ✅ 调整商品显示顺序
- ✅ 取消首页推荐
- ✅ 常用查询和管理示例

### 8.3 关键字段说明

| 字段 | 说明 | 取值 |
|------|------|------|
| `index_category_id` | 首页分类ID | 1=首页推荐，NULL或其他=非首页 |
| `weight` | 权重 | 数字越小越靠前，默认255 |
| `status` | 商品状态 | 1=上架，2=下架 |
| `is_delete` | 删除标记 | 0=未删除，1=已删除 |

### 8.4 注意事项

1. **只有上架且未删除的商品才会显示**
   - `status = 1` （上架）
   - `is_delete = 0` （未删除）

2. **商品必须在对应城市有配置**
   - 需要在 `area_goods_info` 表中有对应城市的记录
   - `city_code` 需要匹配

3. **修改后需要清除小程序缓存**
   - 微信开发者工具 → 清除缓存 → 全部清除
   - 重新编译小程序

4. **定期检查维护**
   - 及时下架缺货商品
   - 根据季节和活动调整推荐
   - 检查是否有已下架但仍在家页推荐的商品

### 8.5 最佳实践

**选择热销商品作为首页推荐：**

```sql
-- 查找销量好的商品
SELECT 
    gi.goods_info_code,
    gi.goods_name,
    agi.sales,
    agi.stock
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code
WHERE gi.status = 1 
  AND gi.is_delete = 0
  AND gi.index_category_id IS NULL  -- 当前不是首页推荐
  AND agi.city_code = '710000'
ORDER BY agi.sales DESC
LIMIT 10;
```

**检查需要维护的商品：**

```sql
-- 检查库存为0的首页推荐商品
SELECT 
    gi.goods_name,
    agi.stock,
    agi.sale_price
FROM goods_info gi
LEFT JOIN area_goods_info agi ON gi.goods_info_code = agi.goods_info_code 
    AND agi.city_code = '710000'
WHERE gi.index_category_id = 1 
  AND (agi.stock IS NULL OR agi.stock <= 0);

-- 检查已下架但仍在首页推荐的商品
SELECT 
    gi.goods_name,
    gi.status
FROM goods_info gi
WHERE gi.index_category_id = 1 
  AND gi.status != 1;
```

### 8.6 完整示例

```sql
-- 步骤1: 查看当前首页推荐商品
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
```

---

**相关文档**：
- 后端Mapper: `fruit-api/src/main/java/com/baqiandou/fruit/common/db/mapper/GoodsInfoMapper.java`
- 前端页面: `miniprogram/pages/tabbar/home.vue`
- 管理脚本: `sql/manage_home_recommend_goods.sql`


