# storeAuth.vue 补充表单提交功能 - 修改完成

## ✅ 修改完成

在B2B门店助手授权成功后，添加了联系人和地址选择表单，使用与application.vue相同的提交逻辑。

---

## 📝 修改内容

### 1. 模板部分 (Template)

#### 新增补充信息表单
在授权信息展示卡片后，添加了新的表单卡片：

```vue
<!-- 补充信息表单 -->
<view class="card form-card">
    <view class="card-title">补充联系信息</view>
    
    <!-- 联系人 -->
    <view class="form-item">
        <view class="form-label"><text class="required">*</text>联系人</view>
        <input
            type="text"
            v-model="form.contactName"
            placeholder="请输入联系人姓名"
            class="form-input"
        />
    </view>

    <!-- 门店地址（省市区） -->
    <view class="form-item">
        <view class="form-label"><text class="required">*</text>门店地址</view>
        <view @click="addressShow = true">
            显示已选择的省市区
        </view>
    </view>

    <!-- 详细地址 -->
    <view class="form-item">
        <view class="form-label">详细地址</view>
        <view @click="choseMap()">
            显示已选择的详细地址
        </view>
    </view>
</view>

<!-- 地址三级联动选择器 -->
<pickerAddress v-model="addressShow" @confirm="addresspick" />
```

### 2. 脚本部分 (Script)

#### 引入组件和插件
```javascript
import pickerAddress from '../liudx-pickerAddress/index.vue';
const chooseLocation = requirePlugin('chooseLocation');
```

#### 新增表单数据
```javascript
data() {
    return {
        addressShow: false,  // 地址选择器显示控制
        form: {
            contactName: '',  // 联系人
            province: '',     // 省
            city: '',         // 市
            region: '',       // 区
            address: '',      // 详细地址
            lon: '',          // 经度
            lat: ''           // 纬度
        }
    };
}
```

#### 修改 onShow 生命周期
添加从地图选择插件返回后的地址处理：

```javascript
onShow() {
    // 从插件页返回后重新检查授权状态
    if (this.state !== 'loading') {
        this.checkAuth();
    }
    // 从地图选择返回后处理地址信息
    if (chooseLocation.getLocation()) {
        const location = chooseLocation.getLocation();
        if (location && location.name) {
            this.form.address = location.name;
            this.form.lon = location.longitude;
            this.form.lat = location.latitude;
            // 解析省市区（如果插件返回了这些信息）
            if (location.province) this.form.province = location.province;
            if (location.city) this.form.city = location.city;
            if (location.district) this.form.region = location.district;
        }
    }
}
```

#### 修改 submitAuth 提交方法

**修改前**:
```javascript
// 只提交B2B插件信息
const data = {
    storeName: this.retailInfo.retailName,
    contactPhone: this.retailInfo.phone,
    contactName: this.retailInfo.managerName,
    address: this.retailInfo.storeAddress,
    storeType: this.retailInfo.storeType,
    businessName: this.retailInfo.businessName,
    businessId: this.retailInfo.businessId,
    b2bOpenid: this.retailInfo.openid
};
this.$apis.b2bAuthSubmit(data);
```

**修改后**:
```javascript
// 验证表单
if (!this.form.contactName) {
    uni.showToast({ title: '请填写联系人', icon: 'none' });
    return;
}
if (!this.form.province) {
    uni.showToast({ title: '请选择门店地址', icon: 'none' });
    return;
}

// 合并B2B插件信息和表单信息
const data = {
    // 门店基本信息（从B2B插件获取）
    storeName: this.retailInfo.retailName,
    contactPhone: this.retailInfo.phone || userInfo?.phone || '',
    shopImage: '',  // B2B插件中已有门头照
    remark: '',
    // 联系人和地址信息（从表单获取）
    contactName: this.form.contactName,
    province: this.form.province,
    city: this.form.city,
    region: this.form.region,
    address: this.form.address,
    lon: this.form.lon,
    lat: this.form.lat,
    // B2B相关信息
    storeType: this.retailInfo.storeType,
    businessName: this.retailInfo.businessName,
    businessId: this.retailInfo.businessId,
    b2bOpenid: this.retailInfo.openid,
    managerName: this.retailInfo.managerName
};

// 使用与application.vue相同的提交接口
this.$apis.applySubmit(data);
```

#### 新增地址选择方法

```javascript
// 选择地图地址
choseMap() {
    // #ifdef MP-WEIXIN
    uni.navigateTo({
        url: 'plugin://chooseLocation/index'
    });
    // #endif
}

// 地址三级联动选择确认
addresspick(e) {
    this.form.province = e.province.label || e.province;
    this.form.city = e.city.label || e.city;
    this.form.region = e.district.label || e.district;
}
```

### 3. 样式部分 (Style)

新增表单样式：

```scss
/* 表单样式 */
.form-card {
    .form-item {
        margin-bottom: 30rpx;
        .form-label {
            font-size: 28rpx;
            color: #333;
            margin-bottom: 16rpx;
            font-weight: 500;
            .required {
                color: #ff4444;
                margin-right: 4rpx;
            }
        }
        .form-input {
            height: 80rpx;
            background: #f8f8f8;
            border-radius: 8rpx;
            padding: 0 24rpx;
            font-size: 28rpx;
            color: #333;
        }
        .form-select {
            height: 80rpx;
            background: #f8f8f8;
            border-radius: 8rpx;
            padding: 0 24rpx;
            display: flex;
            align-items: center;
            justify-content: space-between;
            .placeholder {
                font-size: 28rpx;
                color: #d6d6d6;
            }
            .value-text {
                font-size: 28rpx;
                color: #333;
                flex: 1;
            }
            .arrow-icon {
                font-size: 32rpx;
                color: #999;
            }
        }
    }
}
```

---

## 🎯 功能说明

### 用户操作流程

```
1. 用户完成微信B2B门店助手授权
   ↓
2. 返回storeAuth页面，显示授权信息
   ↓
3. 显示"补充联系信息"表单
   - 联系人（必填）
   - 门店地址-省市区（必填，点击选择）
   - 详细地址（选填，点击地图选择）
   ↓
4. 用户填写表单
   ↓
5. 点击"确认提交"
   ↓
6. 验证表单（联系人和地址必填）
   ↓
7. 合并数据并提交到后台
   - 使用 applySubmit 接口（与application.vue相同）
   ↓
8. 提交成功
   ↓
9. 跳转到申请结果页
   /public/application-result/application-result?applyCode=xxx
```

### 数据来源

| 字段 | 数据来源 | 说明 |
|------|---------|------|
| storeName | B2B插件 | 门店名称 |
| contactPhone | B2B插件/用户信息 | 联系电话 |
| contactName | **表单填写** | 联系人姓名（必填） |
| province | **表单选择** | 省份（必填） |
| city | **表单选择** | 城市（必填） |
| region | **表单选择** | 区域（必填） |
| address | **地图选择** | 详细地址（选填） |
| lon | **地图选择** | 经度（选填） |
| lat | **地图选择** | 纬度（选填） |
| shopImage | 固定为空 | B2B插件已有门头照 |
| remark | 固定为空 | 备注 |
| storeType | B2B插件 | 门店类型 |
| businessName | B2B插件 | 企业名称 |
| businessId | B2B插件 | 营业执照号 |
| b2bOpenid | B2B插件 | B2B开放平台ID |
| managerName | B2B插件 | 经营者姓名 |

---

## 🔄 与application.vue的对比

### 相同点

1. ✅ 使用相同的提交接口：`applySubmit`
2. ✅ 提交相同的表单字段结构
3. ✅ 相同的验证逻辑（联系人、地址必填）
4. ✅ 相同的跳转逻辑（申请结果页）
5. ✅ 触发相同的后台审核流程

### 不同点

| 项目 | application.vue | storeAuth.vue |
|------|----------------|---------------|
| 门店名称 | 手动填写 | B2B插件自动获取 |
| 联系电话 | 手动填写 | B2B插件自动获取 |
| 联系人 | 手动填写 | **手动填写** |
| 地址选择 | 三级联动+地图 | **三级联动+地图** |
| 门头照片 | 手动上传 | B2B插件已包含 |
| B2B信息 | 无 | 包含B2B插件数据 |

---

## 📊 提交到后台的数据格式

```javascript
{
    // 门店基本信息
    storeName: "XX门店",              // 从B2B插件获取
    contactPhone: "13800138000",      // 从B2B插件获取
    contactName: "张三",              // 从表单填写 ⭐
    
    // 地址信息
    province: "陕西省",               // 从表单选择 ⭐
    city: "西安市",                   // 从表单选择 ⭐
    region: "雁塔区",                 // 从表单选择 ⭐
    address: "科技路100号",           // 从地图选择 ⭐
    lon: "108.9456",                  // 从地图选择 ⭐
    lat: "34.2345",                   // 从地图选择 ⭐
    
    // 其他
    shopImage: "",                    // 空（B2B插件已包含）
    remark: "",                       // 空
    
    // B2B相关信息
    storeType: "便利店",              // 从B2B插件获取
    businessName: "XX商贸有限公司",   // 从B2B插件获取
    businessId: "91610000XXXX",       // 从B2B插件获取
    b2bOpenid: "xxx",                 // 从B2B插件获取
    managerName: "李四"               // 从B2B插件获取
}
```

---

## ✅ 验证规则

### 必填字段

1. **联系人** (`contactName`)
   - 不能为空
   - 提示："请填写联系人"

2. **门店地址** (`province`)
   - 必须选择省市区
   - 提示："请选择门店地址"

### 选填字段

- 详细地址 (`address`)
- 经度 (`lon`)
- 纬度 (`lat`)

---

## 🔍 测试建议

### 测试场景1: 完整流程
1. 新用户登录
2. 跳转到storeAuth页面
3. 完成B2B门店助手授权
4. 返回后填写联系人
5. 选择省市区
6. 选择详细地址（可选）
7. 点击确认提交
8. 验证是否跳转到申请结果页

### 测试场景2: 表单验证
1. 不填写联系人，点击提交
   - 应该提示"请填写联系人"
2. 不选择地址，点击提交
   - 应该提示"请选择门店地址"

### 测试场景3: 地址选择
1. 点击省市区选择
   - 应该弹出三级联动选择器
2. 选择完省市区后
   - 应该显示已选择的地址
3. 点击详细地址选择
   - 应该打开地图选择插件
4. 选择地图位置后
   - 应该显示详细地址和经纬度

### 测试场景4: 后台数据验证
1. 提交后检查数据库
   - store_info表应该有记录
   - 联系人和地址字段应该正确保存
2. 检查审核流程
   - 应该触发与application.vue相同的审核流程

---

## ⚠️ 注意事项

1. **提交接口**
   - 使用 `applySubmit` 而不是 `b2bAuthSubmit`
   - 确保后台接口能正确处理所有字段

2. **地址选择**
   - 省市区：使用三级联动选择器 (`pickerAddress`)
   - 详细地址：使用微信地图选择插件 (`chooseLocation`)

3. **B2B插件数据**
   - 门头照片已在B2B插件中，无需重复上传
   - 联系电话优先使用B2B插件的数据

4. **兼容性**
   - 保留了原有的B2B字段（storeType, businessName等）
   - 后台需要能同时处理传统申请和B2B申请的数据

---

## 📁 涉及的文件

- ✅ `miniprogram/public/storeAuth/storeAuth.vue` - 主要修改文件
- ✅ `miniprogram/public/liudx-pickerAddress/index.vue` - 地址选择器组件（已存在）
- ✅ `miniprogram/apis/index.js` - API接口（applySubmit已存在）

---

## ✅ 完成状态

- [x] 添加联系人输入框
- [x] 添加省市区选择器
- [x] 添加详细地址地图选择
- [x] 添加表单验证逻辑
- [x] 修改提交数据结构
- [x] 使用applySubmit接口
- [x] 跳转到申请结果页
- [x] 添加表单样式
- [x] 添加地址选择方法

**所有修改已完成！** 🎉
