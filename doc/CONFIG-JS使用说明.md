# 运行时配置文件使用说明

## 📋 概述

从 Vite 打包后，环境变量（`.env.*`）会被编译到代码中，**修改后必须重新打包**。

为了解决这个问题，我们引入了**运行时配置文件** `config.js`，放在 `public` 目录下，打包后可以直接修改服务器上的文件，**无需重新打包**。

---

## 🎯 解决的问题

### ❌ 之前（使用 .env 文件）
```bash
# 1. 修改 .env.prod
VITE_APP_CAPTCHA_ENABLE=false

# 2. 必须重新打包
pnpm build:prod

# 3. 上传到服务器
scp -r dist-prod/* root@server:/opt/admsys/frontend/
```

### ✅ 现在（使用 config.js）
```bash
# 1. 直接在服务器上修改
vim /opt/admsys/frontend/dist-prod/config.js

# 2. 刷新浏览器即可生效
# 无需重新打包！无需重新上传！
```

---

## 📁 文件位置

### 开发环境
```
yudao-ui-admin-vue3/
├── public/
│   └── config.js          ← 运行时配置文件（源码）
├── index.html             ← 已引入 <script src="/config.js"></script>
└── src/
    └── types/
        └── app-config.d.ts ← TypeScript 类型声明
```

### 生产环境（打包后）
```
/opt/admsys/frontend/dist-prod/
├── config.js              ← 直接修改这个文件！
├── index.html
├── assets/
└── ...
```

---

## 🔧 配置项说明

```javascript
window.__APP_CONFIG__ = {
  // 验证码开关：true 开启，false 关闭
  captchaEnable: true,
  
  // 验证码类型
  // - blockPuzzle: 滑块验证码（推荐）
  // - clickWord: 点击文字验证码
  // - pictureWord: 文字图形验证码
  captchaType: 'blockPuzzle',
  
  // 租户开关：true 开启，false 关闭
  tenantEnable: false,
  
  // 默认租户名称（租户开启时有效）
  defaultTenant: '',
  
  // 默认用户名
  defaultUsername: 'admin',
  
  // 默认密码
  defaultPassword: 'admin123',
  
  // 移动端基础URL（用于生成活动二维码）
  mobileBaseUrl: 'https://adm.fabaosi.cn/',
  
  // API 地址（如果使用相对路径，留空即可）
  baseUrl: ''
};
```

---

## 🚀 使用示例

### 示例1：关闭验证码

**服务器操作**：
```bash
# 1. 编辑配置文件
vim /opt/admsys/frontend/dist-prod/config.js

# 2. 修改这一行
captchaEnable: false,

# 3. 保存退出
:wq

# 4. 刷新浏览器（Ctrl+F5 强制刷新）
```

### 示例2：切换验证码类型

```javascript
// 从滑块验证码改为文字图形验证码
captchaType: 'pictureWord',
```

### 示例3：开启租户模式

```javascript
tenantEnable: true,
defaultTenant: '法宝寺',
```

---

## ⚠️ 注意事项

### 1. 优先级

**运行时配置 > 环境变量配置**

- 如果 `config.js` 中有配置，优先使用
- 如果 `config.js` 中没有配置，使用 `.env.*` 中的值
- 这样可以保证向后兼容

### 2. 浏览器缓存

修改 `config.js` 后，需要**强制刷新浏览器**才能生效：

- **Windows/Linux**: `Ctrl + F5` 或 `Ctrl + Shift + R`
- **Mac**: `Cmd + Shift + R`

或者清除浏览器缓存后刷新。

### 3. 文件格式

- 必须是**合法的 JavaScript 对象**
- 注意逗号、引号、括号匹配
- 修改后可以用浏览器访问 `https://adm.fabaosi.cn/config.js` 检查语法

### 4. 安全问题

- `config.js` 是公开文件，任何人都可以访问
- **不要存放敏感信息**（如数据库密码、API密钥等）
- 只适合存放前端展示相关的配置

---

## 🔍 验证配置是否生效

### 方法1：浏览器控制台

1. 打开浏览器开发者工具（F12）
2. 切换到 Console 标签
3. 输入：
```javascript
window.__APP_CONFIG__
```
4. 查看输出是否为你修改的值

### 方法2：Network 面板

1. 打开开发者工具（F12）
2. 切换到 Network 标签
3. 刷新页面
4. 找到 `config.js` 请求
5. 查看 Response 内容

### 方法3：直接访问

浏览器访问：
```
https://adm.fabaosi.cn/config.js
```
查看文件内容是否正确。

---

## 📝 常用配置场景

### 场景1：测试环境关闭验证码

```javascript
captchaEnable: false,
tenantEnable: false,
```

### 场景2：生产环境开启验证码

```javascript
captchaEnable: true,
captchaType: 'blockPuzzle',  // 滑块验证码（推荐）
tenantEnable: false,
```

### 场景3：多租户环境

```javascript
captchaEnable: true,
captchaType: 'blockPuzzle',
tenantEnable: true,
defaultTenant: '租户名称',
```

---

## 🎉 优势总结

| 对比项 | .env 文件 | config.js |
|--------|----------|-----------|
| 修改后是否需要重新打包 | ✅ 需要 | ❌ 不需要 |
| 修改后是否需要重新上传 | ✅ 需要 | ❌ 不需要 |
| 修改方式 | 本地修改 → 打包 → 上传 | 服务器直接修改 |
| 生效方式 | 重新部署 | 刷新浏览器 |
| 适合场景 | 开发环境 | 生产环境 |
| 安全性 | 编译到代码中 | 公开可访问 |

---

## 💡 最佳实践

1. **开发阶段**：使用 `.env.local` 或 `.env.dev`
2. **生产部署**：使用 `config.js`，方便运维人员调整
3. **重要配置**：如 API 地址等，仍使用 `.env.*`（安全性更高）
4. **频繁调整的配置**：如验证码开关，使用 `config.js`

---

## 🔗 相关代码

- **配置文件**: `public/config.js`
- **类型声明**: `src/types/app-config.d.ts`
- **HTML引入**: `index.html` (第17行)
- **读取配置**: `src/views/Login/components/LoginForm.vue` (第131-140行)
