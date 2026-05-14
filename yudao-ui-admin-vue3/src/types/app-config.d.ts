/**
 * 运行时配置文件的 TypeScript 类型声明
 */

interface AppConfig {
  /** 验证码开关 */
  captchaEnable: boolean
  /** 验证码类型：blockPuzzle（滑块）/ clickWord（点击文字）/ pictureWord（文字图形） */
  captchaType: 'blockPuzzle' | 'clickWord' | 'pictureWord'
  /** 租户开关 */
  tenantEnable: boolean
  /** 默认租户名称 */
  defaultTenant: string
  /** 默认用户名 */
  defaultUsername: string
  /** 默认密码 */
  defaultPassword: string
  /** 移动端基础URL */
  mobileBaseUrl: string
  /** API 地址 */
  baseUrl: string
  /** API 请求白名单（无需 token 的接口路径前缀） */
  apiWhiteList: string[]
}

interface Window {
  /** 运行时配置 */
  __APP_CONFIG__?: AppConfig
}
