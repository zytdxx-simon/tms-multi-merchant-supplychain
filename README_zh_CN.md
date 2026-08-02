# 生鲜配送电商平台

一个完整的生鲜配送电商平台，包含后台管理系统、小程序客户端、司机端小程序及配套的前后端接口服务。

## 项目模块概览

| 模块 | 说明 |
|------|------|
| `fruit-admin-api` | 后台管理系统接口端（Spring Boot 多模块） |
| `fruit-admin-web` | 后台管理系统前端（Vue 2）|
| `fruit-api` | 小程序后端接口（Spring Boot）|
| `fruit-driver-mp` | 司机端微信小程序（原生微信小程序）|
| `miniprogram` | 客户端小程序（UniApp）|

---

## 目录结构

### 1. fruit-admin-api（后台管理接口端）

Spring Boot 多模块 Maven 项目，基于 eladmin 框架二次开发。

```
fruit-admin-api/
├── pom.xml                          # 父级 Maven 配置
├── eladmin-common/                  # 公共模块
│   └── src/main/java/me/zhengjie/
│       ├── annotation/              # 自定义注解
│       ├── aspect/                  # AOP 切面
│       ├── base/                    # 基础类（BaseEntity 等）
│       ├── cache/                   # 缓存工具
│       ├── config/                  # 公共配置（Redis、Swagger 等）
│       ├── db/                      # 多数据源配置
│       ├── enums/                   # 公共枚举
│       ├── exception/               # 全局异常处理
│       ├── platform/                # 平台工具（OSS、短信等）
│       └── utils/                   # 通用工具类
├── eladmin-logging/                 # 日志模块
│   └── src/main/java/me/zhengjie/
│       ├── annotation/              # 日志注解（@Log）
│       ├── aspect/                  # 日志切面
│       ├── domain/                  # 日志实体
│       ├── repository/              # 日志数据访问
│       ├── rest/                    # 日志查询接口
│       └── service/                 # 日志服务
├── eladmin-tools/                   # 工具模块（文件、邮件等）
│   └── src/main/java/me/zhengjie/
│       ├── config/                  # 工具配置
│       ├── domain/                  # 实体（本地存储、OSS 等）
│       ├── repository/              # 数据访问层
│       ├── rest/                    # 接口层
│       ├── service/                 # 服务层
│       └── utils/                   # 工具类
├── eladmin-generator/               # 代码生成模块
│   └── src/main/java/me/zhengjie/
│       ├── domain/                  # 生成器配置实体
│       ├── repository/              # 数据访问层
│       ├── rest/                    # 代码生成接口
│       ├── service/                 # 生成服务
│       └── utils/                   # 模板工具
└── eladmin-system/                  # 核心业务模块（主启动模块）
    └── src/main/java/me/zhengjie/
        ├── AppRun.java              # 启动类
        ├── config/                  # 系统配置（WebSocket、跨域等）
        └── modules/                 # 业务模块
            ├── apply/               # 申请管理
            ├── driver/              # 司机管理
            ├── electronic/          # 电子秤管理
            ├── goods/               # 商品管理
            │   ├── domain/          # 商品实体
            │   ├── repository/      # 数据访问层
            │   ├── rest/            # 商品接口
            │   └── service/         # 商品服务
            ├── marketing/           # 营销活动管理
            ├── merchant/            # 商户管理
            ├── mnt/                 # 服务器运维管理
            ├── order/               # 订单管理
            │   ├── domain/          # 订单实体
            │   ├── repository/      # 数据访问层
            │   ├── request/         # 请求参数
            │   ├── rest/            # 订单接口
            │   └── service/         # 订单服务
            ├── quartz/              # 定时任务
            ├── security/            # 安全认证（JWT）
            ├── supplier/            # 供应商管理
            ├── system/              # 系统基础管理
            │   ├── domain/          # 用户、角色、菜单、部门等实体
            │   ├── repository/      # 数据访问层
            │   ├── rest/            # 系统管理接口
            │   └── service/         # 系统服务
            └── user/                # 用户管理
```

---

### 2. fruit-admin-web（后台管理前端）

Vue 2 + Element UI 后台管理前端。

```
fruit-admin-web/
├── public/
│   └── index.html                   # HTML 入口
├── src/
│   ├── main.js                      # 应用入口
│   ├── App.vue                      # 根组件
│   ├── settings.js                  # 全局配置
│   ├── api/                         # 接口请求层
│   │   ├── login.js                 # 登录接口
│   │   ├── data.js                  # 数据字典接口
│   │   ├── apply/                   # 申请相关接口
│   │   ├── driver/                  # 司机接口
│   │   ├── electronic/              # 电子秤接口
│   │   ├── goods/                   # 商品接口（分类、商品信息、活动商品等）
│   │   ├── marketing/               # 营销接口
│   │   ├── merchant/                # 商户 & 门店接口
│   │   ├── mnt/                     # 运维接口
│   │   ├── monitor/                 # 监控接口
│   │   ├── order/                   # 订单相关接口
│   │   ├── oss/                     # 文件上传接口
│   │   ├── store/                   # 门店接口
│   │   ├── supplierInfo.js          # 供应商接口
│   │   ├── system/                  # 系统管理接口（用户、角色、菜单等）
│   │   ├── tools/                   # 工具接口（邮件、OSS 等）
│   │   ├── generator/               # 代码生成接口
│   │   └── user/                    # 用户中心接口
│   ├── assets/                      # 静态资源（图片、样式等）
│   ├── components/                  # 公共组件
│   │   ├── Crud/                    # CRUD 操作组件
│   │   ├── Pagination/              # 分页组件
│   │   ├── Dict/                    # 字典组件
│   │   ├── Echarts/                 # 图表组件
│   │   ├── Permission/              # 权限控制组件
│   │   ├── RichText/                # 富文本编辑器
│   │   ├── UploadExcel/             # Excel 上传组件
│   │   └── ...                      # 其他通用 UI 组件
│   ├── layout/                      # 整体布局
│   ├── mixins/                      # 全局 mixins
│   ├── router/                      # 路由配置
│   ├── store/                       # Vuex 状态管理
│   ├── utils/                       # 工具函数
│   └── views/                       # 页面视图
│       ├── login.vue                # 登录页
│       ├── home.vue                 # 首页
│       ├── dashboard/               # 数据看板
│       ├── goods/                   # 商品管理页
│       │   ├── category/            # 分类管理
│       │   ├── goodsInfo/           # 商品信息
│       │   ├── activityGoodsInfo/   # 活动商品
│       │   └── areaGoodsInfo/       # 区域商品
│       ├── order/                   # 订单管理页
│       │   ├── orderInfo/           # 订单列表
│       │   ├── orderGoods/          # 订单商品
│       │   ├── orderAfterSale/      # 售后管理
│       │   ├── customerInfo/        # 客户信息
│       │   ├── tallySheet/          # 理货单
│       │   ├── tallySheetGoods/     # 理货商品
│       │   └── tallySheetOperationLog/ # 理货操作日志
│       ├── merchant/                # 商户管理页
│       │   ├── merchant/            # 商户列表
│       │   └── store/               # 门店管理
│       ├── driver/                  # 司机管理页
│       ├── electronic/              # 电子秤管理页
│       ├── marketing/               # 营销活动页
│       ├── supplierInfo/            # 供应商信息页
│       ├── apply/                   # 申请管理页
│       ├── system/                  # 系统管理页
│       │   ├── user/                # 用户管理
│       │   ├── role/                # 角色管理
│       │   ├── menu/                # 菜单管理
│       │   ├── dept/                # 部门管理
│       │   ├── job/                 # 岗位管理
│       │   ├── dict/                # 数据字典
│       │   └── timing/              # 定时任务
│       ├── monitor/                 # 系统监控页
│       ├── mnt/                     # 运维管理页
│       ├── tools/                   # 系统工具页
│       ├── generator/               # 代码生成页
│       └── user/                    # 个人中心页
├── .env.development                 # 开发环境配置
├── .env.production                  # 生产环境配置
├── vue.config.js                    # Vue CLI 配置
└── package.json                     # 依赖配置
```

---

### 3. fruit-api（小程序后端接口）

Spring Boot 单体应用，为客户端小程序提供后端接口服务。

```
fruit-api/
├── pom.xml
└── src/main/
    ├── resources/
    │   ├── local/                   # 本地开发配置
    │   ├── test/                    # 测试环境配置
    │   └── prod/                    # 生产环境配置
    └── java/com/baqiandou/fruit/
        ├── FruitApplication.java    # 启动类
        ├── common/                  # 公共基础模块
        │   ├── annotation/          # 自定义注解
        │   ├── cache/               # 缓存
        │   ├── config/              # 配置（Redis、Swagger、OSS 等）
        │   ├── constant/            # 常量定义
        │   ├── db/                  # 数据库配置
        │   ├── enumm/               # 枚举类
        │   ├── exceptions/          # 全局异常
        │   ├── filter/              # 过滤器
        │   ├── handler/             # 全局处理器
        │   ├── interceptor/         # 拦截器
        │   ├── jwt/                 # JWT 认证
        │   ├── param/               # 公共请求参数
        │   ├── platform/            # 第三方平台（微信、OSS 等）
        │   ├── util/                # 工具类
        │   └── vo/                  # 公共响应 VO
        ├── goods/                   # 商品模块
        │   ├── controller/          # 商品控制器
        │   ├── dto/                 # 数据传输对象
        │   ├── enums/               # 商品枚举
        │   ├── param/               # 请求参数
        │   └── service/             # 商品服务
        ├── order/                   # 订单模块
        │   ├── controller/          # 订单控制器
        │   ├── dto/                 # 订单 DTO
        │   ├── enums/               # 订单枚举
        │   ├── job/                 # 订单定时任务
        │   ├── param/               # 订单请求参数
        │   └── service/             # 订单服务
        ├── user/                    # 用户模块
        │   ├── controller/          # 用户控制器
        │   ├── dto/                 # 用户 DTO
        │   ├── enums/               # 用户枚举
        │   ├── param/               # 请求参数
        │   └── service/             # 用户服务
        ├── driver/                  # 司机模块
        │   ├── controller/
        │   ├── dto/
        │   └── service/
        ├── store/                   # 门店模块
        │   ├── controller/
        │   ├── dto/
        │   └── service/
        ├── marketing/               # 营销活动模块
        │   ├── controller/
        │   ├── dto/
        │   └── service/
        ├── tool/                    # 工具模块
        │   ├── controller/
        │   ├── dto/
        │   └── service/
        └── wechat/                  # 微信支付 & 通知模块
            ├── controller/
            └── service/
```

---

### 4. fruit-driver-mp（司机端微信小程序）

微信原生小程序，供配送司机使用，支持接单、配送、设备管理等功能。

```
fruit-driver-mp/
├── app.js                           # 小程序入口（全局逻辑）
├── app.json                         # 全局配置（页面注册、TabBar）
├── app.wxss                         # 全局样式
├── config/
│   └── index.js                     # 全局配置（API 地址等）
├── pages/                           # 页面目录
│   ├── index/                       # 首页（订单列表）
│   ├── login/                       # 手机号登录页
│   ├── codeLogin/                   # 验证码登录页
│   ├── deliveryOrderDetails/        # 配送订单详情页
│   ├── deviceManage/                # 设备管理页
│   ├── makeCollectionsCheck/        # 收款核对页
│   ├── searchIndex/                 # 搜索页
│   └── user/                        # 个人中心页
├── components/                      # 自定义组件
│   ├── NavBar/                      # 导航栏组件
│   ├── OrderItem/                   # 订单列表项组件
│   ├── Search/                      # 搜索组件
│   ├── Tabs/                        # 标签页组件
│   └── CheckSubmit/                 # 核对提交组件
├── request/                         # 网络请求封装
│   ├── request.js                   # 请求基础封装
│   ├── delivery.js                  # 配送相关接口
│   ├── device.js                    # 设备相关接口
│   ├── user.js                      # 用户相关接口
│   └── ossApi.js                    # OSS 文件上传接口
├── utils/                           # 工具函数
│   ├── index.js                     # 通用工具
│   ├── util.js                      # 辅助工具
│   ├── oss.js                       # OSS 上传工具
│   ├── MD5.js                       # MD5 加密
│   ├── amap-wx.130.js               # 高德地图 SDK
│   └── weapp.qrcode.esm.js          # 二维码生成
├── computed/
│   └── status.wxs                   # WXS 状态计算脚本
└── assets/images/                   # 图片资源
    ├── icons/                       # 图标
    ├── detail/                      # 详情页图片
    ├── myinfo/                      # 个人中心图片
    └── scan/                        # 扫码相关图片
```

---

### 5. miniprogram（客户端小程序）

基于 UniApp 开发的客户端小程序，供用户浏览商品、下单购买。

```
miniprogram/
├── main.js                          # 应用入口
├── App.vue                          # 根组件（全局样式、生命周期）
├── pages.json                       # 页面路由配置
├── manifest.json                    # 应用配置（AppID、平台设置等）
├── uni.scss                         # 全局 SCSS 变量
├── vue.config.js                    # Vue 构建配置
├── config/                          # 全局配置
│   ├── index.config.js              # 基础配置（API 地址等）
│   ├── platform.js                  # 多平台适配配置
│   └── requestConfig.js             # 请求拦截器配置
├── pages/                           # 页面目录
│   ├── login/
│   │   └── login.vue                # 登录页（微信授权登录）
│   └── tabbar/                      # 主要 Tab 页面
│       ├── home.vue                 # 首页（商品展示）
│       ├── buycar.vue               # 购物车页
│       ├── shopping.vue             # 订单结算页
│       ├── shoppingLog.vue          # 历史订单页
│       └── me.vue                   # 个人中心页
├── components/                      # 自定义组件
│   ├── lb-tabbar/                   # 自定义 TabBar 组件
│   ├── nx-search/                   # 搜索组件
│   ├── page-tabpars/                # 页面标签组件
│   ├── uni-agreement/               # 用户协议弹窗组件
│   ├── uni-goBack/                  # 返回按钮组件
│   ├── uni-popup/                   # 弹出层组件
│   └── uni-transition/              # 过渡动画组件
├── apis/                            # 接口请求定义
├── request/                         # 请求封装
│   ├── index.js                     # 请求入口
│   ├── core/                        # 请求核心逻辑
│   └── upload/                      # 文件上传封装
├── common/                          # 公共工具
│   ├── utils.js                     # 通用工具函数
│   ├── router.js                    # 路由跳转封装
│   ├── filter.js                    # Vue 过滤器
│   ├── MD5.js                       # MD5 加密
│   ├── iz-aloss-uploader.js         # 阿里 OSS 上传
│   └── store/                       # 本地状态管理（Vuex）
├── static/                          # 静态资源（图片、图标等）
└── public/                          # 公共资源（TabBar 图标等）
```
