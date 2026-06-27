import axios from 'axios'
import { config } from '@/config/axios/config'
import { getMobileToken, handleTokenInvalid } from '@/utils/mobile-auth'
import type { FormDetailFieldVO, FormDetailVO } from '@/api/fabaosi/form'

// 移动端 API 使用 app-api 前缀（不限制用户类型，管理员和会员都可以访问）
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
    // 公开接口不需要 token，需认证接口需要携带 token
    const publicPaths = [
      '/fabaosi/mobile-form-submission/mobile-form/detail',  // 表单详情（公开）
    ]
    
    const isPublicPath = publicPaths.some(path => config.url?.includes(path))
    
    if (isPublicPath) {
      // 公开接口不需要 token
      config.headers.isToken = false
    } else {
      // 需要认证的接口，携带移动端token
      const token = getMobileToken()
      if (token) {
        config.headers.Authorization = `Bearer ${token}`
      }
    }
    
    return config
  }
)

// 响应拦截器
appRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      // Token无效/过期，清除本地Token并跳转登录页
      if (res.code === 1200007003 || res.code === 1200007004) {
        handleTokenInvalid()
        return Promise.reject(new Error(res.msg || '登录已过期'))
      }
      console.error('API Error:', res)
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    // 返回 CommonResult 中的 data 字段
    return res.data
  },
  (error) => {
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

// 字段值
export interface FieldValueVO {
  fieldCode: string
  value: string
}

// 表单提交请求VO
export interface FormSubmissionSubmitReqVO {
  formId: number
  bizType?: string
  bizId?: number
  values: FieldValueVO[]
}

// 移动端表单提交 API（公开接口，无需登录）
export const MobileFormSubmissionApi = {
  // 提交表单
  submit: async (data: FormSubmissionSubmitReqVO) => {
    return await appRequest.post('/fabaosi/mobile-form-submission/submit', data)
  },

  // 检查姓名是否已报名
  checkDuplicate: async (formId: number, bizType: string, bizId: number, name: string) => {
    return await appRequest.get('/fabaosi/mobile-form-submission/check-duplicate', {
      params: { formId, bizType, bizId, name }
    })
  },

  // 获取表单详情（公开接口）
  getFormDetail: async (id: number): Promise<FormDetailVO> => {
    const url = '/fabaosi/mobile-form-submission/mobile-form/detail'
    console.log('[MobileFormSubmissionApi] getFormDetail, url:', url, ', id:', id)
    console.log('[MobileFormSubmissionApi] baseURL:', appBaseUrl)
    try {
      const result = await appRequest.get(url, {
        params: { id }
      })
      console.log('[MobileFormSubmissionApi] getFormDetail success:', result)
      return result as unknown as FormDetailVO
    } catch (error) {
      console.error('[MobileFormSubmissionApi] getFormDetail error:', error)
      throw error
    }
  }
}
