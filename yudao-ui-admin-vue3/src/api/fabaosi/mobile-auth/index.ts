import axios from 'axios'
import { config } from '@/config/axios/config'

// 移动端 API 使用 app-api 前缀
const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'

// 创建移动端认证 API 请求实例
const authRequest = axios.create({
  baseURL: appBaseUrl,
  timeout: config.request_timeout,
  withCredentials: false
})

// 请求拦截器：公开接口不需要token
authRequest.interceptors.request.use(
  (config) => {
    config.headers.isToken = false
    return config
  }
)

// 响应拦截器
authRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res.data
  },
  (error) => {
    console.error('Auth Request Error:', error)
    return Promise.reject(error)
  }
)

// 登录请求
export interface LoginReqVO {
  mobile: string
  password: string
}

// 登录响应
export interface LoginRespVO {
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

// 注册请求
export interface RegisterReqVO {
  name: string
  mobile: string
  password: string
  birthday?: string
  gender?: string
  education?: string
  nativePlace?: string
  address?: string
  buddhistExperience?: string
  category?: string
}

// 登录状态检查响应
export interface CheckStatusRespVO {
  isLogin: boolean
  userId?: number
}

// 移动端认证 API
export const MobileAuthApi = {
  // 手机号密码登录
  login: async (data: LoginReqVO): Promise<LoginRespVO> => {
    return await authRequest.post('/fabaosi/app-user/login', data)
  },

  // 用户注册
  register: async (data: RegisterReqVO): Promise<LoginRespVO> => {
    return await authRequest.post('/fabaosi/app-user/register', data)
  },

  // 退出登录
  logout: async (): Promise<void> => {
    await authRequest.post('/fabaosi/app-user/logout')
  },

  // 检查登录状态（通过Token自动登录后的状态检查）
  checkStatus: async (): Promise<CheckStatusRespVO> => {
    return await authRequest.get('/fabaosi/wx-auth/check-status')
  }
}
