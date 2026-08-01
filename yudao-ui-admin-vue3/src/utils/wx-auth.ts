/**
 * 微信授权工具类（已废弃微信OpenID逻辑，改为手机号登录）
 * 
 * 此文件保留用于向后兼容，所有功能已委托给 mobile-auth.ts
 * 新代码请直接使用 @/utils/mobile-auth
 * 
 * 功能：
 * - 检查登录状态（通过后端 Cookie/Token 自动识别）
 * - 未登录时跳转到移动端登录页
 */

import { isMobileTokenValid, getMobileToken, checkAndRedirectToLogin } from '@/utils/mobile-auth'

/**
 * @deprecated 请使用 isMobileTokenValid() 代替
 */
export async function checkLoginStatus(): Promise<boolean> {
  return isMobileTokenValid()
}

/**
 * @deprecated 请使用 checkAndRedirectToLogin() 代替
 */
export async function wxSilentAuth(_redirectUri?: string): Promise<{ isLogin?: boolean; token?: string } | null> {
  const isLoggedIn = await checkAndRedirectToLogin()
  if (isLoggedIn) {
    return { isLogin: true, token: getMobileToken() || undefined }
  }
  return null
}

/**
 * @deprecated 请使用 checkAndRedirectToLogin() 代替
 */
export async function handleWxAuthCallback(): Promise<null> {
  return null
}

/**
 * @deprecated 请使用 isMobileTokenValid() 代替
 */
export async function checkAndAutoLogin(): Promise<boolean> {
  return isMobileTokenValid()
}
