import type { LoginRespVO } from '@/api/fabaosi/mobile-auth'
import { MobileAuthApi } from '@/api/fabaosi/mobile-auth'

/**
 * 移动端Token管理工具（微信H5生产方案）
 *
 * 策略：localStorage为主、Cookie为辅、每次页面加载时同步
 * 1. localStorage存Token（微信关闭后通常保留）
 * 2. Cookie也存Token（供后端Filter自动读取，微信关闭后可能被清）
 * 3. 每次进入页面前：localStorage → Cookie 同步（解决微信清Cookie）
 * 4. localStorage被清时：Cookie → check-status → 重建localStorage
 * 5. 不在本地检查过期（交给后端决定，避免前端误删有效Token）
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
 * 获取Token值（仅从localStorage读取，不做Cookie同步）
 */
export const getMobileToken = (): string | null => {
  const tokenData = getTokenData()
  return tokenData?.token || null
}

/**
 * 获取完整Token数据
 *
 * 注意：不在本地检查expiresTime过期。
 * 原因：后端每次请求都会续期365天，但前端expiresTime停在登录时。
 * 365天后前端会误判过期，删除仍然有效的Token，导致用户被迫重新登录。
 * 实际过期由后端判定——后端返回未登录时由checkAndRedirectToLogin兜底跳转。
 */
const getTokenData = (): TokenData | null => {
  try {
    const data = localStorage.getItem(TOKEN_DATA_KEY)
    if (!data) return null
    return JSON.parse(data) as TokenData
  } catch {
    removeMobileToken()
    return null
  }
}

/**
 * 从Cookie中读取Token值
 */
const getTokenFromCookie = (): string | null => {
  const cookies = document.cookie.split(';')
  for (const cookie of cookies) {
    const [name, value] = cookie.trim().split('=')
    if (name === TOKEN_KEY && value) {
      return decodeURIComponent(value)
    }
  }
  return null
}

/**
 * 将Token同步到Cookie（365天有效期）
 *
 * 解决微信浏览器关闭后Cookie被清除的问题：
 * localStorage在微信中通常能持久化，而Cookie可能被清除。
 * 每次进入页面时从localStorage恢复Cookie。
 */
const syncTokenToCookie = (token: string): void => {
  const cookieToken = getTokenFromCookie()
  if (cookieToken !== token) {
    const expires = new Date()
    expires.setDate(expires.getDate() + 365)
    document.cookie = `${TOKEN_KEY}=${token};path=/;expires=${expires.toUTCString()};SameSite=Lax`
    console.log('[MobileAuth] Cookie已从localStorage同步')
  }
}

/**
 * 存储Token（登录成功时调用）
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

  // 存储到localStorage（主存储）
  localStorage.setItem(TOKEN_DATA_KEY, JSON.stringify(tokenData))

  // 同时设置Cookie（辅助存储，供后端Filter读取）
  syncTokenToCookie(loginData.token)
  console.log('[MobileAuth] Token已存储, userId=', loginData.userId)
}

/**
 * 删除Token
 */
export const removeMobileToken = (): void => {
  localStorage.removeItem(TOKEN_DATA_KEY)
  document.cookie = `${TOKEN_KEY}=;path=/;expires=Thu, 01 Jan 1970 00:00:00 GMT;SameSite=Lax`
}

/**
 * 判断Token是否有效（仅检查localStorage是否存在Token）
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
 * 三级检查策略（覆盖微信浏览器的各种存储清除场景）：
 * 1. localStorage有Token → 同步到Cookie → 返回true（最常见场景）
 * 2. localStorage无Token但Cookie有 → 调check-status验证 → 重建localStorage → 返回true
 * 3. 都没有 → 跳转登录页
 *
 * @param currentPath 当前页面路径（用于登录后回跳）
 * @returns true表示已登录，false表示已触发跳转
 */
export const checkAndRedirectToLogin = async (currentPath?: string): Promise<boolean> => {
  // 1. localStorage有Token（最常见场景：微信保留了localStorage）
  const localToken = getMobileToken()
  if (localToken) {
    // 关键：同步到Cookie！
    // 微信关闭后Cookie可能被清，但localStorage通常保留。
    // 这里把localStorage的Token写到Cookie，确保后续API请求能被后端Filter识别。
    syncTokenToCookie(localToken)
    console.log('[MobileAuth] 登录状态正常（localStorage）')
    return true
  }

  // 2. localStorage无Token，尝试从Cookie恢复（场景：微信清了localStorage但保留了Cookie）
  const cookieToken = getTokenFromCookie()
  if (cookieToken) {
    console.log('[MobileAuth] localStorage无Token，尝试从Cookie恢复')
    try {
      // 用Cookie调后端check-status验证Token是否仍然有效
      const status = await MobileAuthApi.checkStatus()
      if (status && status.isLogin && status.token) {
        // Token有效！重建localStorage完整数据
        const tokenData: TokenData = {
          token: status.token,
          userId: status.userId || 0,
          name: status.name || '',
          mobile: status.mobile || '',
          nickname: '',
          gender: '',
          birthday: '',
          education: '',
          address: '',
          buddhistExperience: '',
          expiresTime: new Date(Date.now() + 365 * 24 * 60 * 60 * 1000).toISOString()
        }
        localStorage.setItem(TOKEN_DATA_KEY, JSON.stringify(tokenData))
        syncTokenToCookie(status.token)
        console.log('[MobileAuth] 已从Cookie恢复Token到localStorage, userId=', status.userId)
        return true
      } else {
        console.log('[MobileAuth] Cookie Token已失效（后端返回未登录）')
      }
    } catch (e) {
      console.warn('[MobileAuth] Cookie恢复失败:', e)
    }
  }

  // 3. 都没有有效Token，跳转登录页
  console.log('[MobileAuth] 未登录，跳转登录页')
  const loginPath = '/mobile/user/login'
  const redirect = currentPath || window.location.pathname + window.location.search
  window.location.href = `${loginPath}?redirect=${encodeURIComponent(redirect)}`
  return false
}
