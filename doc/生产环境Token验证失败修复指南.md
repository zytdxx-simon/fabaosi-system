# 生产环境 Token 验证失败修复指南

## 问题描述

生产环境所有移动端 API 请求的 Token 验证都失败，日志显示：
```
[AppUserToken] 提取到Token, URI=/app-api/..., token前8位=cb2933b5
[AppUserToken] Token验证失败, token前8位=cb2933b5
```

## 根本原因

Apache 反向代理默认会移除 `Authorization` Header，导致后端无法接收到移动端传递的 Bearer Token。

虽然配置了 `SetEnvIf Authorization "(.+)" HTTP_AUTHORIZATION=$1`，但在某些 Apache 版本中这还不够。

## 解决方案

### 步骤 1：更新 Apache 配置

在服务器上修改 `/etc/apache2/sites-available/adm.fabaosi.cn-le-ssl.conf`，添加以下配置：

```apache
# 确保 Authorization Header 不被 Apache 移除（关键配置）
# 方案1：使用 SetEnvIf 复制到环境变量
SetEnvIf Authorization "(.+)" HTTP_AUTHORIZATION=$1
# 方案2：强制传递 Authorization Header 到后端
RequestHeader set Authorization "%{HTTP:Authorization}e" env=HTTP_AUTHORIZATION
```

**完整的相关配置段落：**
```apache
# 代理Java后端 58080
ProxyPreserveHost On
ProxyRequests Off

# 保留 Authorization Header（用于移动端 Token 认证）
RequestHeader set X-Forwarded-Proto "https"

# 确保 Authorization Header 不被 Apache 移除（关键配置）
# 方案1：使用 SetEnvIf 复制到环境变量
SetEnvIf Authorization "(.+)" HTTP_AUTHORIZATION=$1
# 方案2：强制传递 Authorization Header 到后端
RequestHeader set Authorization "%{HTTP:Authorization}e" env=HTTP_AUTHORIZATION

ProxyPass /admin-api http://127.0.0.1:58080/admin-api nocanon
ProxyPassReverse /admin-api http://127.0.0.1:58080/admin-api

ProxyPass /app-api http://127.0.0.1:58080/app-api nocanon
ProxyPassReverse /app-api http://127.0.0.1:58080/app-api
```

### 步骤 2：启用必要的 Apache 模块

确保以下 Apache 模块已启用：
```bash
sudo a2enmod headers
sudo a2enmod proxy
sudo a2enmod proxy_http
sudo a2enmod rewrite
```

### 步骤 3：重启 Apache

```bash
# 测试配置语法
sudo apache2ctl configtest

# 重启 Apache
sudo systemctl restart apache2
```

### 步骤 4：验证修复

1. 在手机浏览器中清除缓存或使用无痕模式
2. 重新登录移动端
3. 访问任意需要认证的页面（如"我的"）
4. 检查后端日志，应该看到：
```
[AppUserToken] 自动登录成功, userId=XX, mobile=XXX, URI=/app-api/...
```

## 技术说明

### 为什么需要两行配置？

1. **SetEnvIf**：将 `Authorization` Header 复制到环境变量 `HTTP_AUTHORIZATION`
   - 这是因为 Apache 在某些情况下会移除原始的 Authorization Header
   
2. **RequestHeader set**：从环境变量中读取并重新设置 Authorization Header
   - 使用 `%{HTTP:Authorization}e` 语法从环境变量中读取值
   - `env=HTTP_AUTHORIZATION` 确保只在环境变量存在时才设置

### 前端如何传递 Token？

前端通过 Axios 请求拦截器添加 Authorization Header：
```typescript
const token = getMobileToken()
if (token) {
  config.headers.Authorization = `Bearer ${token}`
}
```

### 后端如何接收 Token？

后端过滤器从三个地方尝试提取 Token：
1. Cookie: `fabao_token`
2. 自定义 Header: `X-Fabao-Token`
3. 标准 Authorization Header: `Authorization: Bearer {token}`

## 相关文件

- Apache 配置：`doc/adm.fabaosi.cn-le-ssl.conf`
- Apache 配置（优化版）：`doc/adm.fabaosi.cn-le-ssl-optimized.conf`
- 后端过滤器：`qinlan-module-fabaosi/src/main/java/com/qinlan/module/fabaosi/framework/security/filter/FabaosiAppUserTokenFilter.java`
- 前端 Token 管理：`yudao-ui-admin-vue3/src/utils/mobile-auth.ts`
- 前端请求拦截器：`yudao-ui-admin-vue3/src/api/fabaosi/mobile-*/index.ts`

## 预防措施

1. 修改 Apache 配置后务必执行 `apache2ctl configtest` 检查语法
2. 部署后检查后端日志确认 Token 验证成功
3. 定期监控 Apache 错误日志：`tail -f /var/log/apache2/adm.fabaosi.cn-error.log`
