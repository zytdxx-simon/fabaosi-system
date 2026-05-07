# 微信公众号移动端活动模块 - 安装和部署说明

## 📦 第一步：安装 Vant 组件库

在项目根目录执行：

```bash
cd yudao-ui-admin-vue3
pnpm add vant
```

或者使用 npm：

```bash
npm install vant
```

## 🔧 第二步：引入 Vant 样式

在 `src/main.ts` 或 `src/App.vue` 中引入 Vant 样式：

```typescript
// 在 main.ts 中添加
import 'vant/lib/index.css'
```

或者在 `vite.config.ts` 中配置自动导入（推荐）：

```typescript
import Components from 'unplugin-vue-components/vite'
import { VantResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    Components({
      resolvers: [VantResolver()]
    })
  ]
})
```

## 🚀 第三步：启动项目

```bash
pnpm dev
```

## 🌐 第四步：访问移动端页面

### 本地开发访问地址：

```
# 活动列表页
http://localhost:5173/mobile/activity/list

# 活动详情页（ID=1）
http://localhost:5173/mobile/activity/detail/1

# 活动报名页（活动ID=1）
http://localhost:5173/mobile/activity/registration/1
```

### 生产环境访问地址：

假设您的域名是 `fabaosi.com`：

```
# 活动列表页
https://fabaosi.com/mobile/activity/list

# 活动详情页
https://fabaosi.com/mobile/activity/detail/1
```

## 📱 第五步：配置微信公众号菜单

1. 登录微信公众号后台：https://mp.weixin.qq.com
2. 进入"内容与互动" → "自定义菜单"
3. 添加菜单项：

```
菜单名称：法报寺活动
菜单类型：跳转网页
网页地址：https://yourdomain.com/mobile/activity/list
```

4. 保存并发布菜单

## 🔍 测试验证

### 1. 测试列表页
- 浏览器打开：`http://localhost:5173/mobile/activity/list`
- 应该能看到活动列表
- 支持下拉刷新和上拉加载更多

### 2. 测试详情页
- 点击任意活动卡片
- 应该能跳转到详情页
- URL 应该变为：`/mobile/activity/detail/{id}`

### 3. 测试报名功能
- 如果活动有报名表单，点击"立即报名"
- 填写表单并提交
- 应该显示"报名成功"

## ⚙️ 后端配置说明

### 已完成的配置：

✅ 创建了公开接口 Controller：
- `/fabaosi/mobile-activity/public/list` - 活动列表
- `/fabaosi/mobile-activity/public/detail` - 活动详情

✅ 配置了租户过滤器忽略 URL：
- `/fabaosi/mobile-activity/public/**` 无需登录和租户标识

✅ 添加了 Service 方法：
- `getPublicActivityPage()` - 公开活动分页查询
- `getPublicActivity()` - 公开活动详情查询

## 📂 文件结构

```
yudao-ui-admin-vue3/
├── src/
│   ├── api/fabaosi/
│   │   └── mobile-activity/
│   │       └── index.ts                    # 移动端活动API
│   ├── views/fabaosi/
│   │   └── mobile-activity/
│   │       ├── index.vue                   # 活动列表页
│   │       ├── detail.vue                  # 活动详情页
│   │       └── registration.vue            # 活动报名表单页
│   ├── router/modules/
│   │   └── mobile-activity.ts              # 移动端路由配置
│   └── layout/
│       └── blank.vue                       # 空白布局（无侧边栏）
│
qinlan-module-fabaosi/
└── src/main/java/.../controller/app/activity/
    └── MobileActivityController.java       # 移动端公开接口
```

## 🎨 功能特性

### 活动列表页
- ✅ 渐变色顶部导航
- ✅ 搜索功能
- ✅ 下拉刷新
- ✅ 上拉加载更多
- ✅ 卡片式布局
- ✅ 标签显示（提供住宿、可报名）
- ✅ 参与人数显示

### 活动详情页
- ✅ 封面图片展示
- ✅ 活动基本信息
- ✅ 图文内容展示
- ✅ 标签显示
- ✅ 分享提示
- ✅ 底部操作栏（分享、报名）

### 活动报名表单页
- ✅ 活动信息卡片
- ✅ 动态表单渲染
- ✅ 支持多种字段类型（文本、数字、单选、多选、日期等）
- ✅ 必填项验证
- ✅ 提交报名
- ✅ 成功跳转

## 🔐 安全说明

### 公开接口特点：
1. **无需登录**：用户不需要账号即可浏览活动
2. **无需租户标识**：微信公众号访问无法携带租户信息
3. **只读权限**：公开接口只能查看，不能修改/删除
4. **报名接口**：使用已有的 `/fabaosi/form-submission/submit`，支持匿名提交

### 数据过滤：
- 只返回未删除的活动（`deleted = 0`）
- 自动过滤敏感信息

## 🐛 常见问题

### Q1: 页面显示空白？
A: 检查是否安装了 Vant 并引入了样式

### Q2: 提示"租户标识未传递"？
A: 检查 `application.yaml` 中是否正确配置了 `ignore-urls`

### Q3: 微信公众号无法访问？
A: 
1. 确保域名已备案
2. 确保服务器公网可访问
3. 微信公众号后台配置正确的域名

### Q4: 报名提交失败？
A: 检查后端日志，确认表单提交接口是否正常工作

## 📞 技术支持

如有问题，请检查：
1. 浏览器控制台是否有错误
2. 网络请求是否成功
3. 后端日志是否有异常

---

**祝您使用愉快！** 🎉
