import type { LoginRespVO } from '@/api/fabaosi/mobile-auth'
import { MobileAuthApi } from '@/api/fabaosi/mobile-auth'

/**
 * 移动端Token管理工具
 * 
 * 功能：
 * 1. Token存储在localStorage中（带过期时间）
 * 2. 每次访问自动检查Token是否有效
 * 3. 登录后设置Cookie供后端过滤器读取
 */

const TOKEN_KEY = 'fabao_token'
const TOKEN_DATA_KEY = 'fabao_token_data'

// Token存储数据结构
interface TokenData {
  token: string
  userId: number
  name: string
  mobile: string
  nickname: string
  gender: string
  birthday: string
  education: string
  address: string
  buddhistExperience: string
  expiresTime: string
}

/**
 * 获取Token值
 */
export const getMobileToken = (): string | null => {
  const tokenData = getTokenData()
  return tokenData?.token || null
}

/**
 * 获取完整Token数据
 */
const getTokenData = (): TokenData | null => {
  try {
    const data = localStorage.getItem(TOKEN_DATA_KEY)
    if (!data) return null
    const tokenData: TokenData = JSON.parse(data)
    // 检查是否过期
    if (tokenData.expiresTime && new Date(tokenData.expiresTime) < new Date()) {
      removeMobileToken()
      return null
    }
    return tokenData
  } catch {
    removeMobileToken()
    return null
  }
}

/**
 * 存储Token
 */
export const setMobileToken = (loginData: LoginRespVO): void => {
  const tokenData: TokenData = {
    token: loginData.token,
    userId: loginData.userId,
    name: loginData.name,
    mobile: loginData.mobile,
    nickname: loginData.nickname,
    gender: loginData.gender || '',
    birthday: loginData.birthday || '',
    education: loginData.education || '',
    address: loginData.address || '',
    buddhistExperience: loginData.buddhistExperience || '',
    expiresTime: loginData.expiresTime
  }
  
  // 存储Token数据到localStorage
  localStorage.setItem(TOKEN_DATA_KEY, JSON.stringify(tokenData))
  
  // 同时设置Cookie，供后端过滤器读取（365天过期）
  const expires = new Date()
  expires.setDate(expires.getDate() + 365)
  document.cookie = `${TOKEN_KEY}=${loginData.token};path=/;expires=${expires.toUTCString()};SameSite=Lax`
}

/**
 * 删除Token
 */
export const removeMobileToken = (): void => {
  localStorage.removeItem(TOKEN_DATA_KEY)
  // 清除Cookie（设置过期时间为过去）
  document.cookie = `${TOKEN_KEY}=;path=/;expires=Thu, 01 Jan 1970 00:00:00 GMT`
}

/**
 * 判断Token是否有效
 */
export const isMobileTokenValid = (): boolean => {
  return getMobileToken() !== null
}

/**
 * 获取当前用户信息
 */
export const getCurrentUser = (): TokenData | null => {
  return getTokenData()
}

/**
 * 处理Token无效/过期错误
 * 当API返回 1200007003（登录已过期）或 1200007004（登录凭证无效）时调用
 * 清除本地Token并跳转到登录页
 */
export const handleTokenInvalid = (): void => {
  removeMobileToken()
  const loginPath = '/mobile/user/login'
  const redirect = window.location.pathname + window.location.search
  window.location.href = `${loginPath}?redirect=${encodeURIComponent(redirect)}`
}

/**
 * 检查登录状态并跳转到登录页
 * 
 * @param currentPath 当前页面路径（用于登录后回跳）
 * @returns true表示已登录，false表示已触发跳转
 */
export const checkAndRedirectToLogin = async (currentPath?: string): Promise<boolean> => {
  // 1. 先检查本地Token
  if (isMobileTokenValid()) {
    return true
  }

  // 2. 检查后端是否已通过Cookie自动登录
  try {
    const status = await MobileAuthApi.checkStatus()
    if (status && status.isLogin) {
      // 后端的Filter已经帮我们自动登录了，但前端可能需要刷新Token数据
      return true
    }
  } catch (e) {
    // 忽略检查失败
  }

  // 3. 未登录，跳转到登录页
  const loginPath = '/mobile/user/login'
  const redirect = currentPath || window.location.pathname + window.location.search
  window.location.href = `${loginPath}?redirect=${encodeURIComponent(redirect)}`
  return false
}
