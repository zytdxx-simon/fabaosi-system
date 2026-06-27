import axios from 'axios'
import { config } from '@/config/axios/config'
import { getMobileToken, handleTokenInvalid } from '@/utils/mobile-auth'

// 移动端 API 使用 app-api 前缀
const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'

// 创建移动端公开 API 请求实例（无需 token）
const appRequest = axios.create({
  baseURL: appBaseUrl,
  timeout: config.request_timeout,
  withCredentials: false
})

// 请求拦截器（公开接口不需要 token）
appRequest.interceptors.request.use(
  (reqConfig) => {
    reqConfig.headers.isToken = false
    return reqConfig
  }
)

// 响应拦截器（公开接口）
appRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res.data
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 创建移动端认证 API 请求实例（需携带 token）
const authRequest = axios.create({
  baseURL: appBaseUrl,
  timeout: config.request_timeout,
  withCredentials: false
})

// 请求拦截器（携带移动端 token）
authRequest.interceptors.request.use(
  (reqConfig) => {
    const token = getMobileToken()
    if (token) {
      reqConfig.headers.Authorization = `Bearer ${token}`
    }
    return reqConfig
  }
)

// 响应拦截器（认证接口）
authRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      // Token无效/过期，清除本地Token并跳转登录页
      if (res.code === 1200007003 || res.code === 1200007004) {
        handleTokenInvalid()
        return Promise.reject(new Error(res.msg || '登录已过期'))
      }
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res.data
  },
  (error) => {
    return Promise.reject(error)
  }
)

export interface MobileRecruitmentVO {
  id: number
  title: string
  author?: string
  publishTime?: string
  department?: string
  recruitType?: string
  salary?: string
  content?: string
  formId?: number
  status?: string
}

// 志工招募VO
export interface MobileVolunteerRecruitVO {
  id: number
  title: string
  author?: string
  publishTime?: string
  department?: string
  content?: string
  formId?: number
  volunteerType?: string
}

// 学修课程VO
export interface MobileTrainingVO {
  id: number
  title: string
  subtitle?: string
  description?: string
  duration?: string
  schedule?: string
  maxParticipants?: number
  currentParticipants?: number
  level?: string
  theme?: string
  sort?: number
  formId?: number
  status?: string
}

// 表单字段定义
export interface FormFieldVO {
  id: number
  fieldDefId: number
  fieldCode: string
  label: string
  widgetType: string
  dataType: string
  required: boolean
  optionSource: string
  optionDictType: string
  optionItems: string
  defaultValue: string
  placeholder: string
  sort: number
}

// 表单详情
export interface FormDetailVO {
  id: number
  name: string
  formType: string
  fields: FormFieldVO[]
}

// 字段值
export interface FieldValueVO {
  fieldCode: string
  value: string
}

// 表单提交请求
export interface FormSubmitReqVO {
  formId: number
  bizType: string
  bizId?: number
  values: FieldValueVO[]
}

// 提交状态响应
export interface SubmissionStatusVO {
  submitted: boolean
  status: number | null
  statusText: string
  remark: string
}

export const MobileRecruitmentApi = {
  // 获取公开招聘列表（无需登录）
  getPublicList: async (): Promise<MobileRecruitmentVO[]> => {
    return await appRequest.get('/fabaosi/mobile-recruitment/public/list')
  },

  // 获取表单详情（公开接口）
  getFormDetail: async (id: number): Promise<FormDetailVO> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/mobile-form/detail', {
      params: { id }
    })
  },

  // 提交应聘表单（需登录）
  submitForm: async (data: FormSubmitReqVO): Promise<number> => {
    return await authRequest.post('/fabaosi/mobile-form-submission/submit', data)
  },

  // 检查当前用户是否已提交（需登录）
  checkSubmitted: async (formId: number, bizType: string, bizId: number): Promise<boolean> => {
    return await authRequest.get('/fabaosi/mobile-form-submission/check-submitted', {
      params: { formId, bizType, bizId }
    })
  },

  // ===== 志工招募 =====
  // 获取公开志工招募列表（无需登录）
  getVolunteerPublicList: async (): Promise<MobileVolunteerRecruitVO[]> => {
    return await appRequest.get('/fabaosi/mobile-volunteer-recruit/public/list')
  },

  // 获取志工招募详情（无需登录）
  getVolunteerRecruit: async (id: number): Promise<MobileVolunteerRecruitVO> => {
    return await appRequest.get('/fabaosi/mobile-volunteer-recruit/get', { params: { id } })
  },

  // ===== 学修课程 =====
  // 获取公开学修课程列表（无需登录）
  getTrainingPublicList: async (): Promise<MobileTrainingVO[]> => {
    return await appRequest.get('/fabaosi/mobile-training/public/list')
  },

  // 获取学修课程详情（无需登录）
  getTrainingDetail: async (id: number): Promise<MobileTrainingVO> => {
    return await appRequest.get('/fabaosi/mobile-training/public/get', { params: { id } })
  },

  // 获取学修报名表单（公开接口，按form_type='training'查找）
  getTrainingForm: async (): Promise<FormDetailVO> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/training-form')
  },

  // 获取当前用户报名提交状态（需登录）
  getSubmissionStatus: async (bizType: string, bizId: number): Promise<SubmissionStatusVO> => {
    return await authRequest.get('/fabaosi/mobile-form-submission/submission-status', {
      params: { bizType, bizId }
    })
  }
}
