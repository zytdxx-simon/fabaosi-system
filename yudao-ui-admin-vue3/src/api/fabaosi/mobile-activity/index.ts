import request from '@/config/axios'
import axios from 'axios'
import { config } from '@/config/axios/config'

// 移动端 API 使用 app-api 前缀
const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'

// 创建移动端 API 请求实例
const appRequest = axios.create({
  baseURL: appBaseUrl,
  timeout: config.request_timeout,
  withCredentials: false
})

// 请求拦截器
appRequest.interceptors.request.use(
  (config) => {
    // 移动端公开接口不需要 token
    config.headers.isToken = false
    return config
  }
)

// 响应拦截器
appRequest.interceptors.response.use(
  (response) => {
    console.log('API Response:', response);
    // 直接返回 data 中的内容
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      console.error('API Error:', res)
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    // 返回 CommonResult 中的 data 字段（即实际的业务数据）
    return res.data
  },
  (error) => {
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

export interface MobileActivityVO {
  id: number
  title: string
  author?: string
  coverImage?: string
  description?: string
  graphicContent?: string
  introduction?: string
  participantCount?: number
  registeredCount?: number
  requirements?: string
  needAccommodation?: boolean
  accommodationFormId?: number
  hasRegistrationForm?: boolean
  registrationFormId?: number
  createTime?: string
  activityType?: string
  startTime?: string
  endTime?: string
  location?: string
  status?: string
}

export const MobileActivityApi = {
  getPublicList: async (params: any): Promise<any> => {
    return await appRequest.get('/fabaosi/mobile-activity/public/list', { params })
  },

  getPublicDetail: async (id: number): Promise<MobileActivityVO> => {
    return await appRequest.get('/fabaosi/mobile-activity/public/detail', { params: { id } })
  }
}
