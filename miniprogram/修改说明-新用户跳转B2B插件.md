# 新用户跳转B2B门店助手插件 - 修改完成

## ✅ 修改完成

所有新用户跳转已从旧的应用页面 (`/public/application/application`) 改为B2B门店助手插件页面 (`/public/storeAuth/storeAuth`)

---

## 📝 修改文件清单

### 1. pages/login/login.vue
**位置**: 第204-212行  
**场景**: 微信一键登录后，新用户的跳转  
**修改**:
```javascript
// 修改前
uni.redirectTo({
  url: '/public/application/application'
});

// 修改后
// 新用户：跳转到B2B门店助手插件页面
uni.redirectTo({
  url: '/public/storeAuth/storeAuth'
});
```

### 2. public/smcodeLogin/smcodeLogin.vue
**位置**: 第225-233行  
**场景**: 手机号验证码登录后，新用户的跳转  
**修改**:
```javascript
// 修改前
uni.redirectTo({
  url: '/public/application/application'
});

// 修改后
// 新用户：跳转到B2B门店助手插件页面
uni.redirectTo({
  url: '/public/storeAuth/storeAuth'
});
```

### 3. pages/tabbar/home.vue (3处)

#### 位置1: 第611-615行
**场景**: 首页点击"立即申请"按钮  
**修改**:
```javascript
// 修改前
applyNew() {
  uni.navigateTo({
    url: '/public/application/application?new=1'
  });
}

// 修改后
applyNew() {
  // 新用户：跳转到B2B门店助手插件页面
  uni.navigateTo({
    url: '/public/storeAuth/storeAuth'
  });
}
```

#### 位置2: 第625-629行
**场景**: 登录后检查申请列表为空时  
**修改**:
```javascript
// 修改前
if (res.rows.length == 0) {
  uni.navigateTo({
    url: '/public/application/application'
  });
}

// 修改后
if (res.rows.length == 0) {
  // 新用户：跳转到B2B门店助手插件页面
  uni.navigateTo({
    url: '/public/storeAuth/storeAuth'
  });
}
```

#### 位置3: 第458-463行
**场景**: 未登录用户添加商品时，检查到未申请门店  
**修改**:
```javascript
// 修改前
if(this.userInfo.rolePermission != 3){
  uni.redirectTo({
    url: '/public/application/application'
  });
  return;
}

// 修改后
if(this.userInfo.rolePermission != 3){
  // 未申请门店：跳转到B2B门店助手插件页面
  uni.redirectTo({
    url: '/public/storeAuth/storeAuth'
  });
  return;
}
```

### 4. pages/tabbar/buycarNew.vue
**位置**: 第391-395行  
**场景**: 购物车页面检查到未申请门店  
**修改**:
```javascript
// 修改前
if (res.rolePermission != 3) {
  uni.redirectTo({
    url: '/public/application/application'
  });
}

// 修改后
if (res.rolePermission != 3) {
  // 未申请门店：跳转到B2B门店助手插件页面
  uni.redirectTo({
    url: '/public/storeAuth/storeAuth'
  });
}
```

### 5. pages/tabbar/shopping.vue
**位置**: 第417-422行  
**场景**: 分类页面添加商品时，检查到未申请门店  
**修改**:
```javascript
// 修改前
if(this.userInfo.rolePermission != 3){
  uni.redirectTo({
    url: '/public/application/application'
  });
  return;
}

// 修改后
if(this.userInfo.rolePermission != 3){
  // 未申请门店：跳转到B2B门店助手插件页面
  uni.redirectTo({
    url: '/public/storeAuth/storeAuth'
  });
  return;
}
```

---

## 🎯 修改覆盖的场景

### ✅ 已修改的场景

1. **首页"立即申请"按钮** → B2B门店助手插件
2. **微信一键登录后（新用户）** → B2B门店助手插件
3. **手机号验证码登录后（新用户）** → B2B门店助手插件
4. **添加商品时（未申请门店）** → B2B门店助手插件
5. **购物车页面（未申请门店）** → B2B门店助手插件
6. **分类页面（未申请门店）** → B2B门店助手插件

### ✅ 无需修改的文件

- `public/applyList/applyList.vue` - 已经正确跳转到storeAuth
- `public/detail/detail.vue` - 跳转到application-loading（查看申请进度），正确

---

## 🔄 跳转流程

### 新用户完整流程

```
用户未登录
    ↓
点击"立即申请"或尝试购物
    ↓
跳转到登录页 (/pages/login/login)
    ↓
用户登录（微信一键登录 或 手机号登录）
    ↓
检测 rolePermission != 3（未申请门店）
    ↓
跳转到 B2B门店助手插件页 (/public/storeAuth/storeAuth)
    ↓
用户在插件内完成门店授权
    ↓
返回小程序确认提交
    ↓
跳转到申请加载页 (/public/application-loading/application-loading)
    ↓
显示审核状态
```

---

## 📌 B2B门店助手插件页面

**文件**: `public/storeAuth/storeAuth.vue`

**功能**:
1. 检查用户是否已完成微信门店授权
2. 未授权：引导用户进入插件完成授权
3. 已授权：显示授权信息，确认提交

**插件调用**:
```javascript
// 跳转到插件页面
<navigator url="plugin://bb-plugin/info-regist">
  前往微信门店助手授权
</navigator>

// 检查授权状态
const plugin = requirePlugin('bb-plugin');
plugin.getRetailInfo({
  success: res => {
    if (res.data.isGrantRetailInfo) {
      // 已授权
    }
  }
});
```

---

## ✅ 测试建议

### 测试场景1: 首页立即申请
1. 退出登录
2. 打开小程序首页
3. 点击"立即申请"
4. 应该跳转到登录页
5. 登录成功后应该跳转到B2B门店助手插件页

### 测试场景2: 微信一键登录
1. 退出登录
2. 点击"本机号码一键登录"
3. 授权手机号
4. 如果是新用户，应该跳转到B2B门店助手插件页

### 测试场景3: 手机号登录
1. 退出登录
2. 点击"手机号验证登录"
3. 输入手机号和验证码
4. 如果是新用户，应该跳转到B2B门店助手插件页

### 测试场景4: 购物时检测
1. 使用未申请门店的账号登录
2. 尝试添加商品到购物车
3. 应该跳转到B2B门店助手插件页

---

## 🔍 如何验证

### 1. 查看日志
在微信开发者工具的控制台中，应该看到：
```
[storeAuth] 页面加载
[storeAuth] 检查授权状态...
```

### 2. 查看页面路径
跳转后，页面路径应该是：
```
/public/storeAuth/storeAuth
```

### 3. 查看插件调用
点击"前往微信门店助手授权"按钮后，应该进入微信官方的门店助手插件界面

---

## ⚠️ 注意事项

1. **旧的应用页面保留**
   - `/public/application/application` 页面仍然保留
   - 用于查看历史申请记录
   - 不再作为新用户的默认入口

2. **插件配置**
   - manifest.json中已配置bb-plugin
   - provider: wx69b7451feb427f0e
   - 确保插件权限已开通

3. **权限检测**
   - rolePermission == 3 表示已申请并通过审核
   - rolePermission != 3 表示未申请或审核中

---

## 📊 修改统计

- **修改文件数**: 5个
- **修改位置数**: 7处
- **新增注释**: 7条
- **影响场景**: 6个主要用户流程

---

## ✅ 完成状态

- [x] login.vue - 微信一键登录跳转
- [x] smcodeLogin.vue - 手机号登录跳转
- [x] home.vue - 首页"立即申请"按钮
- [x] home.vue - 登录后检查申请列表
- [x] home.vue - 添加商品时检测
- [x] buycarNew.vue - 购物车检测
- [x] shopping.vue - 分类页检测
- [x] applyList.vue - 已正确，无需修改

**所有修改已完成！** 🎉
