import { showFailToast, showLoadingToast, showToast } from 'vant'
import { getAccessToken } from '@/utils/auth'

/**
 * 微信授权工具类
 * 
 * 功能：
 * 1. 静默授权获取 OpenID
 * 2. 自动注册/绑定用户
 * 3. 下发登录 Token
 * 
 * 环境区分：
 * - 本地开发环境（local/dev）：使用传统 Token 登录方式
 * - 生产环境（prod）：使用微信授权方式
 * 
 * 使用场景：
 * - 移动端需要登录的页面
 * - 报名提交等需要用户身份的操作
 */

/**
 * 检查是否启用微信授权
 * 根据环境变量 VITE_WX_AUTH_ENABLE 判断
 */
const isWxAuthEnabled = (): boolean => {
  return import.meta.env.VITE_WX_AUTH_ENABLE === 'true'
}

/**
 * 检查是否为本地开发环境
 */
const isLocalDev = (): boolean => {
  return !isWxAuthEnabled()
}

/**
 * 微信授权返回数据
 */
export interface WxAuthData {
  token?: string       // 登录 Token
  refreshToken?: string // 刷新 Token
  userId?: number      // 用户ID
  openid?: string      // 微信 OpenID
  nickname?: string    // 昵称
  avatar?: string      // 头像
  isNewUser?: boolean  // 是否新用户
  isLogin?: boolean    // 是否已登录
  authUrl?: string     // 授权跳转 URL
}

/**
 * 获取基础 URL
 */
const getBaseURL = (): string => {
  return import.meta.env.VITE_BASE_URL || ''
}

/**
 * 获取微信授权回调域名
 * 优先使用环境变量 VITE_WX_AUTH_REDIRECT_URI，否则使用当前页面域名
 */
const getWxAuthRedirectUri = (): string => {
  // 优先使用环境变量中配置的回调域名
  const configUri = import.meta.env.VITE_WX_AUTH_REDIRECT_URI
  if (configUri) {
    return configUri
  }
  
  // 否则使用当前页面的域名（去掉路径和参数）
  const url = new URL(window.location.href)
  return url.origin
}

/**
 * 检查登录状态
 * 
 * 本地开发环境：检查本地是否有 Token
 * 生产环境：调用后端接口检查微信授权登录状态
 * 
 * @returns true 表示已登录，false 表示未登录
 */
export async function checkLoginStatus(): Promise<boolean> {
  try {
    // 本地开发环境：检查本地 Token
    if (isLocalDev()) {
      const token = getAccessToken()
      return !!token
    }
    
    // 生产环境：调用后端接口检查微信授权登录状态
    const response = await fetch(`${getBaseURL()}/app-api/fabaosi/wx-auth/check-status`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    
    const result = await response.json()
    
    if (result.code === 0 && result.data) {
      return result.data.isLogin === true
    }
    
    return false
  } catch (error) {
    console.error('检查登录状态失败:', error)
    return false
  }
}

/**
 * 微信静默授权
 * 
 * 本地开发环境：检查本地 Token，未登录则跳转到登录页
 * 生产环境：调用后端接口进行微信授权
 * 
 * @param redirectUri 授权回调地址（可选，默认使用环境变量配置的域名）
 * @returns 授权结果
 */
export async function wxSilentAuth(redirectUri?: string): Promise<WxAuthData | null> {
  try {
    // 本地开发环境：检查本地 Token
    if (isLocalDev()) {
      const token = getAccessToken()
      if (token) {
        // 有 Token，认为已登录
        return {
          isLogin: true,
          token: token
        }
      } else {
        // 没有 Token，跳转到登录页
        console.log('[wxSilentAuth] 本地开发环境，未登录，跳转到登录页')
        window.location.href = '/login?redirect=' + encodeURIComponent(window.location.pathname)
        return null
      }
    }
    
    // 生产环境：使用微信授权
    // 获取当前页面的 code 参数（微信授权回调）
    const urlParams = new URLSearchParams(window.location.search)
    const code = urlParams.get('code')
    
    // 如果有 code，说明是微信回调，完成授权
    if (code) {
      const response = await fetch(`${getBaseURL()}/app-api/fabaosi/wx-auth/silent-login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          code: code,
          redirectUri: redirectUri || getWxAuthRedirectUri() + window.location.pathname
        })
      })
      
      const result = await response.json()
      
      if (result.code === 0 && result.data) {
        return result.data
      } else {
        console.error('微信授权失败:', result.msg)
        return null
      }
    }
    
    // 没有 code，检查是否已登录
    const isLoggedIn = await checkLoginStatus()
    if (isLoggedIn) {
      // 已登录，获取用户信息
      const response = await fetch(`${getBaseURL()}/app-api/fabaosi/wx-auth/check-status`, {
        method: 'GET',
        headers: {
          'Content-Type': 'application/json'
        }
      })
      
      const result = await response.json()
      
      if (result.code === 0 && result.data) {
        return result.data
      }
    }
    
    // 未登录，需要获取授权 URL
    // 使用环境变量中配置的回调域名
    const finalRedirectUri = redirectUri || getWxAuthRedirectUri() + window.location.pathname
    
    const response = await fetch(`${getBaseURL()}/app-api/fabaosi/wx-auth/silent-login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        redirectUri: finalRedirectUri
      })
    })
    
    const result = await response.json()
    
    if (result.code === 0 && result.data) {
      return result.data
    }
    
    return null
  } catch (error) {
    console.error('微信授权异常:', error)
    return null
  }
}

/**
 * 处理微信授权回调
 * 
 * 本地开发环境：不处理（直接返回 null）
 * 生产环境：检查 URL 中是否有微信授权回调的 code 参数
 * 
 * @returns 授权结果，如果已授权返回用户信息，否则返回 null
 */
export async function handleWxAuthCallback(): Promise<WxAuthData | null> {
  // 本地开发环境：不处理微信回调
  if (isLocalDev()) {
    return null
  }
  
  const urlParams = new URLSearchParams(window.location.search)
  const code = urlParams.get('code')
  
  if (!code) {
    return null
  }
  
  try {
    showLoadingToast({
      message: '登录中...',
      forbidClick: true,
      duration: 0
    })
    
    // 清除 URL 中的 code 参数
    const cleanUrl = getWxAuthRedirectUri() + window.location.pathname
    window.history.replaceState({}, '', cleanUrl)
    
    const response = await fetch(`${getBaseURL()}/app-api/fabaosi/wx-auth/silent-login`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        code: code,
        redirectUri: cleanUrl
      })
    })
    
    const result = await response.json()
    
    if (result.code === 0 && result.data) {
      showToast({
        message: result.data.isNewUser ? '欢迎新用户！' : '登录成功',
        duration: 1500
      })
      return result.data
    } else {
      showFailToast(result.msg || '登录失败')
      return null
    }
  } catch (error) {
    console.error('处理微信授权回调失败:', error)
    showFailToast('登录失败，请重试')
    return null
  }
}

/**
 * 检查并自动登录
 * 
 * 本地开发环境：检查本地 Token
 * 生产环境：页面加载时调用，自动处理微信授权流程
 * 
 * @returns true 表示已登录，false 表示未登录
 */
export async function checkAndAutoLogin(): Promise<boolean> {
  // 本地开发环境：检查本地 Token
  if (isLocalDev()) {
    const token = getAccessToken()
    return !!token
  }
  
  // 生产环境：处理微信授权
  // 1. 先检查 URL 中是否有 code（微信回调）
  const authData = await handleWxAuthCallback()
  if (authData && authData.isLogin) {
    return true
  }
  
  // 2. 检查是否已登录
  const isLoggedIn = await checkLoginStatus()
  return isLoggedIn
}
