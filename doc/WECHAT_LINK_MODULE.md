# 公众号链接模块部署说明

## 📦 模块概述

公众号链接管理模块用于管理微信公众号菜单中的链接配置，支持预览功能。

## 🗂️ 文件清单

### 后端文件

```
qinlan-module-fabaosi/src/main/java/com/qinlan/module/fabaosi/
├── dal/
│   ├── dataobject/wechatlink/
│   │   └── WechatLinkDO.java                    # 实体类
│   └── mysql/wechatlink/
│       └── WechatLinkMapper.java                 # Mapper
├── controller/admin/wechatlink/
│   ├── vo/
│   │   ├── WechatLinkSaveReqVO.java             # 保存请求VO
│   │   ├── WechatLinkPageReqVO.java             # 分页查询VO
│   │   └── WechatLinkRespVO.java                # 响应VO
│   └── WechatLinkController.java                # 控制器
├── service/wechatlink/
│   ├── WechatLinkService.java                   # Service接口
│   └── WechatLinkServiceImpl.java               # Service实现
└── enums/
    └── ErrorCodeConstants.java                  # 错误码（已添加）
```

### 前端文件

```
yudao-ui-admin-vue3/src/
├── api/fabaosi/wechatlink/
│   └── index.ts                                 # API接口
└── views/fabaosi/wechatlink/
    ├── index.vue                                # 列表页面
    └── WechatLinkForm.vue                       # 表单组件
```

### SQL文件

```
sql/thisproject/
├── fabaosi_wechat_link.sql                      # 建表脚本
└── fabaosi_wechat_link_menu.sql                 # 菜单脚本
```

## 🚀 部署步骤

### 1. 执行SQL脚本

```bash
# 1. 创建数据表
mysql -u root -p your_database < sql/thisproject/fabaosi_wechat_link.sql

# 2. 创建菜单（需要根据实际父菜单ID调整）
mysql -u root -p your_database < sql/thisproject/fabaosi_wechat_link_menu.sql
```

**注意**：菜单脚本中的 `parent_id = 1200` 需要替换为实际的"法报寺管理"菜单ID。

### 2. 重启后端服务

```bash
cd /path/to/ruoyi-vue-pro
mvn clean install
# 重启 yudao-server
```

### 3. 重启前端服务

```bash
cd yudao-ui-admin-vue3
pnpm install  # 如果有新依赖
pnpm run dev
```

## 📋 功能说明

### 主要功能

1. **链接管理**
   - 新增公众号链接
   - 编辑链接信息
   - 删除链接（支持批量删除）
   - 导出链接列表

2. **链接预览**
   - 手机样式预览
   - 显示完整URL
   - 复制URL功能
   - 新窗口打开测试

3. **智能辅助**
   - 常用URL快速选择
   - JSON参数格式校验
   - URL格式提示

### 字段说明

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| 名称 | String | ✅ | 链接名称，如"活动列表" |
| URL | String | ✅ | 链接路径，如 `/mobile/activity/list` |
| 参数 | JSON | ❌ | URL参数，如 `{"id":"1"}` |
| 备注 | String | ❌ | 备注信息 |
| 状态 | Integer | ✅ | 0-启用 1-停用 |

## 🔧 API接口

### 基础路径
```
/fabaosi/wechat-link
```

### 接口列表

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | /create | 创建链接 | fabaosi:wechat-link:create |
| PUT | /update | 更新链接 | fabaosi:wechat-link:update |
| DELETE | /delete?id={id} | 删除链接 | fabaosi:wechat-link:delete |
| DELETE | /delete-list?ids={ids} | 批量删除 | fabaosi:wechat-link:delete |
| GET | /get?id={id} | 获取详情 | fabaosi:wechat-link:query |
| GET | /page | 分页查询 | fabaosi:wechat-link:query |
| GET | /export-excel | 导出Excel | fabaosi:wechat-link:export |

## 📱 使用示例

### 1. 创建活动列表链接

```
名称：活动列表
URL：/mobile/activity/list
参数：（留空）
备注：公众号菜单-活动查看
状态：启用
```

### 2. 创建活动详情链接

```
名称：活动详情
URL：/mobile/activity/detail
参数：{"id":"123"}
备注：公众号菜单-最新活动
状态：启用
```

完整URL将为：`https://your-domain.com/mobile/activity/detail?id=123`

### 3. 预览链接

点击列表中的"预览"按钮，可以：
- 查看手机端效果
- 复制完整URL
- 在新窗口打开测试

## ⚠️ 注意事项

1. **菜单ID调整**
   - SQL脚本中的菜单ID（1205）和父菜单ID（1200）需要根据实际情况调整
   - 确保不与现有菜单冲突

2. **URL格式**
   - 建议以 `/` 开头的相对路径
   - 系统会自动拼接域名

3. **参数格式**
   - 必须是合法的JSON格式
   - 会自动追加到URL后面作为查询参数

4. **权限配置**
   - 需要给用户分配相应的权限才能操作
   - 权限标识：`fabaosi:wechat-link:*`

## 🎯 后续优化建议

1. 支持链接有效性检测
2. 支持链接访问统计
3. 支持链接分类管理
4. 支持二维码生成
5. 支持链接模板功能

## 📞 技术支持

如有问题，请联系开发团队。
