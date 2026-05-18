/**
 * 运行时配置文件
 * 
 * 说明：
 * 1. 此文件放在 public 目录下，打包后会复制到 dist 根目录
 * 2. 修改此文件后无需重新打包，直接修改服务器上的文件即可
 * 3. 修改后需要刷新浏览器才能生效
 * 
 * 使用方式：
 * 服务器部署后，直接编辑 /opt/admsys/frontend/dist-prod/config.js 文件
 */

window.__APP_CONFIG__ = {
  // 验证码开关：true 开启，false 关闭
  captchaEnable: true,
  
  // 验证码类型：blockPuzzle（滑块）/ clickWord（点击文字）/ pictureWord（文字图形）
  captchaType: 'blockPuzzle',
  
  // 租户开关：true 开启，false 关闭
  tenantEnable: false,
  
  // 默认租户名称
  defaultTenant: '',
  
  // 默认用户名
  //defaultUsername: 'admin',
  
  // 默认密码
  //defaultPassword: '123456',
  
  // 移动端基础URL
  mobileBaseUrl: 'https://adm.fabaosi.cn/',
  
  // API 地址（如果使用相对路径，留空即可）
  baseUrl: '',
  
  // API 请求白名单（无需 token 的接口路径前缀）
  // 说明：匹配这些路径的API请求不会携带token，也不会触发401登录提示
  apiWhiteList: [
    '/login',                              // 登录接口
    '/refresh-token',                      // 刷新令牌接口
    '/fabaosi/mobile-activity/public',     // 移动端公开活动接口
    '/fabaosi/app-user/login',             // 移动端用户登录
    '/fabaosi/app-user/register',          // 移动端用户注册
    '/fabaosi/app-user/logout'             // 移动端用户退出
  ]
};
