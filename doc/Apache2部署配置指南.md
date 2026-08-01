# Apache2 配置 adm.fabaosi.cn 域名部署指南

## API 前缀确认

✅ 已与代码确认，以下前缀与项目完全一致：
- **管理后台 API**：`/admin-api` （所有 `.env.*` 文件中 `VITE_API_URL=/admin-api`）
- **移动端 API**：`/app-api` （mobile-activity 模块使用）

Apache 配置中的代理规则已正确配置这两个前缀。

## 前置条件

1. ✅ 域名 `adm.fabaosi.cn` 已解析到服务器IP
2. ✅ Apache2 已安装（Ubuntu 22）
3. ✅ 后端服务部署在 `/opt/admsys/backend/`，运行在 58080 端口
4. ✅ 前端已打包：`pnpm build:prod`（生成 dist-prod 目录）
5. ✅ 前端部署目录：`/opt/admsys/frontend/`

## 步骤一：启用必要的 Apache 模块

```bash
# 启用代理模块
sudo a2enmod proxy
sudo a2enmod proxy_http
sudo a2enmod proxy_wstunnel

# 启用重写模块（Vue Router history模式需要）
sudo a2enmod rewrite

# 重启 Apache
sudo systemctl restart apache2
```

## 步骤二：部署前端文件

```bash
# 创建部署目录（如果不存在）
sudo mkdir -p /opt/admsys/frontend

# 将打包好的 dist-prod 目录复制到部署目录
# 假设你的项目在家目录
cp -r ~/ruoyi-vue-pro/yudao-ui-admin-vue3/dist-prod /opt/admsys/frontend/

# 设置权限
sudo chown -R www-data:www-data /opt/admsys/frontend
sudo chmod -R 755 /opt/admsys/frontend
```

## 步骤三：配置 Apache 虚拟主机

### 3.1 复制配置文件

将配置文件复制到 Apache 配置目录：

```bash
sudo cp apache2-fabaosi-admin.conf /etc/apache2/sites-available/fabaosi-admin.conf
```

### 3.2 修改配置中的路径

编辑配置文件，将路径修改为实际路径：

```bash
sudo nano /etc/apache2/sites-available/fabaosi-admin.conf
```

确保以下配置正确：
```apache
DocumentRoot /opt/admsys/frontend/dist-prod

<Directory /opt/admsys/frontend/dist-prod>
    # ... 其他配置
</Directory>
```

### 3.3 启用站点

```bash
# 启用新站点
sudo a2ensite fabaosi-admin.conf

# 如果有默认站点，可以禁用（可选）
# sudo a2dissite 000-default.conf

# 测试配置是否正确
sudo apache2ctl configtest

# 如果显示 "Syntax OK"，则重新加载配置
sudo systemctl reload apache2
```

## 步骤四：配置 HTTPS（推荐 - 使用 Let's Encrypt）

```bash
# 安装 certbot
sudo apt install certbot python3-certbot-apache

# 获取并配置 SSL 证书
sudo certbot --apache -d adm.fabaosi.cn -d www.adm.fabaosi.cn

# 按照提示完成配置
# 建议选择自动重定向到 HTTPS
```

## 步骤五：验证部署

### 5.1 检查服务状态

```bash
# 检查 Apache 状态
sudo systemctl status apache2

# 检查后端服务
curl http://localhost:58080/admin-api/system/tenant/simple
```

### 5.2 浏览器访问

1. 访问：`http://adm.fabaosi.cn`
2. 如果配置了 HTTPS：`https://adm.fabaosi.cn`
3. 应该能看到登录页面

### 5.3 测试 API 代理

打开浏览器开发者工具（F12），在 Console 中执行：

```javascript
fetch('/admin-api/system/tenant/simple')
  .then(res => res.json())
  .then(data => console.log(data))
```

应该能看到后端返回的数据。

## 配置文件说明

### 核心配置项

```apache
# 域名
ServerName adm.fabaosi.cn

# 前端文件目录
DocumentRoot /opt/admsys/frontend/dist-prod

# 后端API代理
ProxyPass /admin-api http://localhost:58080/admin-api
ProxyPassReverse /admin-api http://localhost:58080/admin-api
```

### Vue Router History 模式支持

```apache
# 所有非文件请求都重定向到 index.html
RewriteCond %{REQUEST_FILENAME} !-f
RewriteCond %{REQUEST_FILENAME} !-d
RewriteRule . /index.html [L]
```

这样配置后，刷新 `adm.fabaosi.cn/system/user` 等子路由不会报 404。

## 常见问题

### 1. 访问出现 403 Forbidden

```bash
# 检查文件权限
sudo chown -R www-data:www-data /opt/admsys/frontend
sudo chmod -R 755 /opt/admsys/frontend
```

### 2. API 请求 502 Bad Gateway

```bash
# 检查后端服务是否运行
sudo systemctl status fabaosi-backend

# 检查端口是否正确
curl http://localhost:58080/admin-api/system/tenant/simple

# 检查 Apache 错误日志
sudo tail -f /var/log/apache2/fabaosi-admin-error.log
```

### 3. 刷新页面 404

确保 `.htaccess` 文件或 Apache 配置中有重写规则：

```bash
# 方式1：在 Apache 配置中已包含（推荐）
# 方式2：创建 .htaccess 文件
sudo nano /opt/admsys/frontend/dist-prod/.htaccess
```

内容：
```apache
<IfModule mod_rewrite.c>
  RewriteEngine On
  RewriteBase /
  RewriteRule ^index\.html$ - [L]
  RewriteCond %{REQUEST_FILENAME} !-f
  RewriteCond %{REQUEST_FILENAME} !-d
  RewriteRule . /index.html [L]
</IfModule>
```

### 4. HTTPS 混合内容错误

如果页面部分资源加载失败，确保 `.env.prod` 中使用正确的协议：

```env
VITE_BASE_URL='https://adm.fabaosi.cn'
# 或者使用相对路径（推荐，让 Apache 代理处理）
VITE_BASE_URL=''
```

## 性能优化建议

### 启用 Gzip 压缩

```bash
sudo a2enmod deflate
sudo a2enmod headers
```

在虚拟主机配置中添加：

```apache
<IfModule mod_deflate.c>
    AddOutputFilterByType DEFLATE text/html text/css application/javascript application/json
</IfModule>

<IfModule mod_headers.c>
    # 浏览器缓存静态资源
    <FilesMatch "\.(jpg|jpeg|png|gif|ico|svg|css|js|woff2)$">
        Header set Cache-Control "max-age=31536000, public"
    </FilesMatch>
</IfModule>
```

## 更新部署

当需要更新前端代码时：

```bash
# 1. 本地重新打包
pnpm build:prod

# 2. 上传到服务器
scp -r dist-prod/* user@server:/opt/admsys/frontend/dist-prod/

# 3. 或者使用 rsync（推荐）
rsync -avz --delete dist-prod/ user@server:/opt/admsys/frontend/dist-prod/

# 4. 更新权限
sudo chown -R www-data:www-data /opt/admsys/frontend/dist-prod
```

后端更新只需重启 Java 服务即可，Apache 配置无需修改。

## 监控日志

```bash
# 查看访问日志
sudo tail -f /var/log/apache2/fabaosi-admin-access.log

# 查看错误日志
sudo tail -f /var/log/apache2/fabaosi-admin-error.log
```

## 安全建议

1. ✅ 使用 HTTPS（Let's Encrypt 免费证书）
2. ✅ 定期更新 Apache：`sudo apt update && sudo apt upgrade apache2`
3. ✅ 配置防火墙：只开放 80、443 端口
4. ✅ 隐藏 Apache 版本信息
5. ✅ 限制请求大小（防止大文件上传攻击）

在虚拟主机配置中添加：

```apache
# 限制请求体大小为 50MB
LimitRequestBody 52428800

# 隐藏版本信息
ServerTokens Prod
ServerSignature Off
```
