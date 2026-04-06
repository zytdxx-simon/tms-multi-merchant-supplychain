# fruit-admin-api — 后台管理接口端

生鲜配送平台后台管理系统的服务端，基于 **eladmin** 框架二次开发，采用 Spring Boot 2.2.x 多模块 Maven 结构。

---

## 技术栈

| 技术 | 说明 |
|------|------|
| Spring Boot 2.2.10 | 核心框架 |
| Spring Security + JWT | 认证与授权 |
| Spring Data JPA + MyBatis-Plus | ORM |
| MySQL | 主数据库 |
| Redis | 缓存 / 在线会话 |
| Druid | 数据库连接池 |
| Quartz | 定时任务 |
| Swagger 2.9.2 | API 文档 |
| WebSocket | 实时通信 |
| 阿里云 OSS | 文件存储 |
| 微信 SDK（WxJava） | 微信支付 / 小程序 / 公众号 |
| 快麦打印机 SDK | 云打印功能 |
| Apache POI | Excel 导入导出 |

---

## 服务端口

| 环境 | 端口 | Context Path | 说明 |
|------|------|-------------|------|
| local（本地） | **18001** | `/fruit-admin` | 默认启动环境 |
| dev（开发） | **18001** | `/fruit-admin` | |
| prod（生产） | **18001** | `/fruit-admin` | 反向代理后对外 8443 |

> 默认激活环境：`local`（由 `application.yml` 中 `spring.profiles.active: ${SPRING_PROFILES_ACTIVE:local}` 控制）
>
> Swagger 文档地址（本地）：`http://localhost:18001/fruit-admin/swagger-ui.html`
>
> Druid 监控地址（本地）：`http://localhost:18001/fruit-admin/druid`

---

## 模块结构

```
fruit-admin-api/
├── pom.xml                    # 父级 Maven 聚合配置（groupId: me.zhengjie，version: 2.6）
├── eladmin-common/            # 公共基础模块
├── eladmin-logging/           # 操作日志模块
├── eladmin-tools/             # 工具模块
├── eladmin-generator/         # 代码生成模块
└── eladmin-system/            # 核心业务模块（主启动模块，打包为 fruit-admin-service.jar）
```

---

## 各模块说明

### eladmin-common — 公共模块

所有子模块共用的基础代码，不可单独启动。

```
eladmin-common/src/main/java/me/zhengjie/
├── annotation/     # 自定义注解（匿名访问、权限限制等）
├── aspect/         # AOP 切面（权限检查等）
├── base/           # 基础实体类（BaseEntity）
├── cache/          # Redis 缓存工具
├── config/         # 公共配置（Redis、Swagger、线程池、跨域等）
├── db/             # 多数据源配置
├── enums/          # 公共枚举（数据权限类型等）
├── exception/      # 全局异常处理（BadRequestException、EntityNotFoundException 等）
├── platform/       # 第三方平台集成（阿里云 OSS、短信、钉钉等）
└── utils/          # 通用工具类（字符串、日期、文件、加密等）
```

**主要依赖**：Hutool、WxJava（微信支付/公众号/小程序）、钉钉 SDK、javax.mail

---

### eladmin-logging — 日志模块

负责记录管理后台的操作日志，被 `eladmin-tools` 依赖。

```
eladmin-logging/src/main/java/me/zhengjie/
├── annotation/     # @Log 注解，标记需要记录日志的接口
├── aspect/         # 日志切面，拦截带 @Log 注解的方法并异步写入数据库
├── domain/         # 日志实体（SysLog）
├── repository/     # 日志数据访问层
├── rest/           # 日志查询接口（/api/logs）
└── service/        # 日志服务（查询、导出、清理）
```

---

### eladmin-tools — 工具模块

提供文件管理、邮件、第三方存储等工具能力，依赖 `eladmin-logging`。

```
eladmin-tools/src/main/java/me/zhengjie/
├── config/         # 工具配置
├── domain/         # 实体（本地文件记录、七牛云配置、阿里云 OSS 配置、邮件配置等）
├── repository/     # 数据访问层
├── rest/           # 接口（文件上传下载、邮件发送、存储配置管理）
├── service/        # 服务（本地存储、七牛云存储、阿里云 OSS、邮件）
└── utils/          # 工具（文件大小转换、邮件工具等）
```

**主要依赖**：阿里云 OSS SDK、七牛云 SDK、支付宝 SDK、jsoup

---

### eladmin-generator — 代码生成模块

根据数据库表结构自动生成前后端代码，依赖 `eladmin-common`。

```
eladmin-generator/src/main/java/me/zhengjie/
├── domain/         # 代码生成配置实体（GenConfig、ColumnInfo）
├── repository/     # 数据访问层
├── rest/           # 接口（/api/generator，查询表信息、生成代码、下载）
├── service/        # 生成服务（解析表结构、填充模板、打包下载）
└── utils/          # 模板工具（Freemarker 渲染）
```

**主要依赖**：spring-boot-starter-freemarker、commons-configuration

> 生产环境建议将 `application.yml` 中 `generator.enabled` 设为 `false`。

---

### eladmin-system — 核心业务模块（启动入口）

项目主模块，包含启动类、所有业务逻辑及安全配置。打包产物为 `fruit-admin-service.jar`。

```
eladmin-system/src/main/
├── resources/
│   ├── config/
│   │   ├── application.yml          # 主配置（端口 18001、邮件、JPA、线程池等）
│   │   ├── application-local.yml    # 本地环境（DB: 127.0.0.1:3306）
│   │   ├── application-dev.yml      # 开发环境（DB: 127.0.0.1:3306）
│   │   └── application-prod.yml     # 生产环境（DB: 172.18.0.1:36612）
│   ├── cert/                        # 微信支付 p12 证书
│   ├── template/                    # 代码生成 Freemarker 模板
│   ├── banner.txt                   # 启动 Banner
│   ├── logback-local.xml            # 本地日志配置
│   ├── logback-dev.xml              # 开发日志配置
│   └── logback-prod.xml             # 生产日志配置
└── java/me/zhengjie/
    ├── AppRun.java                  # 启动类
    ├── config/                      # 系统配置
    │   ├── ConfigurerAdapter.java   # Web MVC 配置（静态资源、跨域）
    │   ├── WebSocketConfig.java     # WebSocket 配置
    │   └── thread/                  # 异步线程池配置
    └── modules/                     # 业务模块（按领域划分）
        ├── security/                # 安全认证
        │   ├── config/              # Spring Security 配置（放行规则、过滤器链）
        │   ├── rest/                # 登录/注销接口、验证码接口
        │   ├── security/            # JWT 过滤器、Token 工具
        │   └── service/             # 在线用户服务、用户详情加载
        ├── system/                  # 系统基础管理
        │   ├── domain/              # 实体（用户、角色、菜单、部门、岗位、字典等）
        │   ├── repository/          # 数据访问层
        │   ├── rest/                # 接口（用户/角色/菜单/部门/岗位/字典/在线用户等）
        │   └── service/             # 服务（含缓存刷新、数据权限逻辑）
        ├── order/                   # 订单管理
        │   ├── domain/              # 实体（订单、订单商品、售后、客户、理货单等）
        │   ├── repository/          # 数据访问层
        │   ├── request/             # 请求参数对象
        │   ├── rest/                # 接口
        │   │   ├── OrderInfoController            # 订单列表与详情
        │   │   ├── OrderGoodsController           # 订单商品
        │   │   ├── OrderAfterSaleController       # 售后管理
        │   │   ├── QueryCustomerController        # 客户查询
        │   │   ├── TallySheetController           # 理货单管理
        │   │   ├── TallySheetGoodsController      # 理货商品
        │   │   └── TallySheetOperationLogController # 理货操作日志
        │   └── service/             # 订单服务（下单、退款、理货单生成等）
        ├── goods/                   # 商品管理
        │   ├── domain/              # 实体（商品、分类、区域商品、活动商品）
        │   ├── repository/          # 数据访问层
        │   ├── rest/                # 商品/分类/区域商品/活动商品接口
        │   └── service/             # 商品服务
        ├── driver/                  # 司机管理
        │   ├── domain/              # 司机实体
        │   ├── repository/          # 数据访问层
        │   ├── rest/                # 司机接口
        │   └── service/             # 司机服务
        ├── merchant/                # 商户 & 门店管理
        │   ├── domain/              # 商户、门店实体
        │   ├── repository/          # 数据访问层
        │   ├── rest/                # 商户/门店接口
        │   └── service/             # 商户服务
        ├── supplier/                # 供应商管理
        │   ├── domain/              # 供应商实体
        │   ├── repository/
        │   ├── rest/
        │   └── service/
        ├── marketing/               # 营销活动管理
        │   ├── domain/              # 活动实体
        │   ├── repository/
        │   ├── rest/
        │   └── service/
        ├── electronic/              # 电子秤管理
        │   ├── domain/
        │   ├── repository/
        │   ├── rest/
        │   └── service/
        ├── apply/                   # 申请管理（商户申请等）
        │   ├── domain/
        │   ├── rest/
        │   └── service/
        ├── user/                    # 小程序用户管理
        │   ├── domain/
        │   ├── repository/
        │   ├── rest/
        │   └── service/
        ├── quartz/                  # 定时任务
        │   ├── domain/              # 任务实体
        │   ├── repository/
        │   ├── rest/                # 任务管理接口
        │   ├── service/             # 任务执行服务
        │   └── utils/               # Quartz 工具类
        └── mnt/                     # 运维管理
            ├── domain/              # 服务器、应用、数据库实体
            ├── repository/
            ├── rest/                # 服务器/应用部署/数据库管理接口
            └── service/             # SSH 连接、文件上传、应用部署
```

---

## 环境依赖

| 依赖 | 版本要求 |
|------|---------|
| JDK | 1.8 |
| MySQL | 5.7+ |
| Redis | 3.0+ |
| Maven | 3.5+ |

---

## 本地启动步骤

1. **导入数据库**：执行 `sql/eladmin.sql` 初始化表结构与基础数据

2. **修改配置**：编辑 `eladmin-system/src/main/resources/config/application-local.yml`，配置数据库连接和 Redis 地址

3. **安装私有 jar**（如需打印功能）：
   ```bash
   mvn install:install-file -Dfile="print-core-1.0.2.jar" -DgroupId=com.kuaimai -DartifactId=print-core -Dversion=1.0.2 -Dpackaging=jar
   ```

4. **编译打包**：
   ```bash
   mvn clean package -pl eladmin-system -am
   ```

5. **启动服务**：
   ```bash
   java -jar eladmin-system/target/fruit-admin-service.jar --spring.profiles.active=local
   ```

6. **访问 Swagger**：`http://localhost:18001/fruit-admin/swagger-ui.html`

---

## 打包输出

| 文件 | 路径 |
|------|------|
| 可执行 Jar | `eladmin-system/target/fruit-admin-service.jar` |
