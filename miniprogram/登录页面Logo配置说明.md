# 登录页面Logo配置说明

## 📋 配置概述

登录页面的"本机号码一键登录"按钮上方的Logo已配置为动态加载，根据环境自动使用对应的图片资源。

---

## 🎯 Logo文件位置

### 本地开发环境
```
fruit-admin-web/public/imgs/fuzhongwang.jpg
```

### 生产环境（服务器）
```
服务器目录/imgs/fuzhongwang.jpg
```

**访问URL**:
- 开发环境: `http://localhost:8013/imgs/fuzhongwang.jpg`
- 生产环境: `https://www.fuzhongwang.cn/imgs/fuzhongwang.jpg`

---

## 💻 代码实现

### 文件: `miniprogram/pages/login/login.vue`

#### 1. 模板部分（第3行）

```vue
<template>
  <view class="wrap">
    <!-- 使用动态绑定的logoUrl -->
    <image class="logo" :src="logoUrl" mode=""></image>
    ...
  </view>
</template>
```

**修改前**:
```vue
<image class="logo" src="../../static/images/common/logo.png" mode=""></image>
```

**修改后**:
```vue
<image class="logo" :src="logoUrl" mode=""></image>
```

#### 2. 计算属性（第82-88行）

```javascript
computed: {
  logoUrl() {
    // 使用配置文件中的assetsPath + fuzhongwang.jpg
    const config = require('@/config/index.config.js').default;
    return `${config.assetsPath}/fuzhongwang.jpg`;
  }
},
```

---

## 🔧 配置说明

### 开发环境配置

**文件**: `miniprogram/config/index.config.js`

```javascript
development: {
  assetsPath: "http://localhost:8013//imgs", // 本地静态资源路径
  ...
}
```

**Logo URL**: `http://localhost:8013//imgs/fuzhongwang.jpg`

### 生产环境配置

**文件**: `miniprogram/config/index.config.js`

```javascript
production: {
  assetsPath: "https://www.fuzhongwang.cn/imgs", // 生产环境静态资源路径
  ...
}
```

**Logo URL**: `https://www.fuzhongwang.cn/imgs/fuzhongwang.jpg`

---

## 📝 如何更换Logo

### 方法一：替换文件（推荐）

1. **准备新Logo图片**
   - 格式: JPG 或 PNG
   - 建议尺寸: 200x200px 或更大
   - 文件名: `fuzhongwang.jpg`

2. **替换本地文件**
   ```
   覆盖 fruit-admin-web/public/imgs/fuzhongwang.jpg
   ```

3. **上传到服务器**
   ```bash
   # 上传到服务器的imgs目录
   scp fuzhongwang.jpg user@server:/path/to/imgs/
   ```

4. **重新编译小程序**
   - 微信开发者工具 → 编译

### 方法二：修改配置文件

如果想使用不同的文件名或路径：

**文件**: `miniprogram/pages/login/login.vue`

```javascript
computed: {
  logoUrl() {
    const config = require('@/config/index.config.js').default;
    // 修改这里的文件名
    return `${config.assetsPath}/your-logo-name.png`;
  }
},
```

---

## ⚠️ 注意事项

### 1. 确保图片可访问

**测试方法**:
```bash
# 开发环境
curl http://localhost:8013/imgs/fuzhongwang.jpg

# 生产环境
curl https://www.fuzhongwang.cn/imgs/fuzhongwang.jpg
```

应该返回图片数据，而不是404错误。

### 2. Nginx配置确认

确保Nginx正确配置了 `/imgs/` 路径的静态资源映射：

```nginx
location /imgs/ {
    alias /path/to/your/imgs/;
    expires 30d;
    add_header Cache-Control "public, immutable";
}
```

### 3. 清除缓存

如果更换Logo后没有生效：

**微信开发者工具**:
1. 菜单栏 → 工具 → 清除缓存 → 全部清除
2. 重新编译

**真机测试**:
1. 删除小程序
2. 重新搜索进入

### 4. 图片格式建议

- ✅ 推荐格式: JPG, PNG
- ✅ 建议大小: < 500KB
- ✅ 建议尺寸: 200x200px ~ 500x500px
- ❌ 避免: GIF（不支持透明背景）、SVG（小程序支持有限）

---

## 🔍 调试技巧

### 检查Logo是否正确加载

在微信开发者工具中：

1. **打开调试器**
   - 点击右上角"调试器"

2. **查看Network标签**
   - 找到 `fuzhongwang.jpg` 的请求
   - 检查状态码是否为 200
   - 查看响应内容是否为图片

3. **查看Console标签**
   - 如果有加载错误，会显示具体原因

### 临时测试

可以在浏览器中直接访问Logo URL测试：

```
开发环境: http://localhost:8013/imgs/fuzhongwang.jpg
生产环境: https://www.fuzhongwang.cn/imgs/fuzhongwang.jpg
```

---

## 📊 相关文件

| 文件 | 说明 |
|------|------|
| `miniprogram/pages/login/login.vue` | 登录页面（Logo显示位置） |
| `miniprogram/config/index.config.js` | 环境配置文件（assetsPath） |
| `fruit-admin-web/public/imgs/fuzhongwang.jpg` | 本地Logo文件 |
| `服务器/imgs/fuzhongwang.jpg` | 服务器Logo文件 |

---

## 🔄 版本历史

| 日期 | 版本 | 说明 |
|------|------|------|
| 2026-04-04 | v1.0 | 初始版本，使用动态Logo配置 |

---

## ❓ 常见问题

### Q1: Logo显示为空白？

**A**: 检查以下几点：
1. 图片文件是否存在
2. Nginx是否正确配置
3. 浏览器能否直接访问图片URL
4. 清除小程序缓存

### Q2: 开发环境和生产环境的Logo不一样？

**A**: 确保两个环境的 `fuzhongwang.jpg` 文件是同一个版本：
```bash
# 对比文件大小
ls -lh fruit-admin-web/public/imgs/fuzhongwang.jpg
ls -lh /server/path/imgs/fuzhongwang.jpg
```

### Q3: 想使用不同的Logo文件名？

**A**: 修改 `login.vue` 中的计算属性：
```javascript
computed: {
  logoUrl() {
    const config = require('@/config/index.config.js').default;
    return `${config.assetsPath}/my-custom-logo.png`;
  }
},
```

---

## 📞 技术支持

如有问题，请检查：
1. Nginx日志: `/var/log/nginx/error.log`
2. 小程序控制台错误信息
3. Network标签中的请求状态
