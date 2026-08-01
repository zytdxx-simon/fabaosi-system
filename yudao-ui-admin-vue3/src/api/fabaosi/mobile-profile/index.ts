import axios from 'axios'
import { config } from '@/config/axios/config'
import { getMobileToken, handleTokenInvalid } from '@/utils/mobile-auth'

// 移动端 API 使用 app-api 前缀
const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'

// 创建移动端 API 请求实例
const appRequest = axios.create({
  baseURL: appBaseUrl,
  timeout: config.request_timeout,
  withCredentials: false
})

// 请求拦截器：携带移动端token
appRequest.interceptors.request.use(
  (config) => {
    const token = getMobileToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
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
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res.data
  },
  (error) => {
    console.error('Profile Request Error:', error)
    return Promise.reject(error)
  }
)

// 用户信息
export interface UserProfileVO {
  userId: number
  name: string
  mobile: string
  nickname: string
  gender: string
  birthday: string
  education: string
  address: string
  buddhistExperience: string
  avatar: string
}

// 我的报名列表项
export interface MySubmissionVO {
  id: number
  activityId: number
  activityTitle: string
  startTime: string
  endTime: string
  status: string  // PENDING-待确认 APPROVED-已确认 REJECTED-已拒绝
  submitTime: string
}

// 我的报名详情
export interface MySubmissionDetailVO {
  id: number
  activityId: number
  activityTitle: string
  startTime: string
  endTime: string
  status: string
  submitTime: string
  rejectReason?: string
  fieldValues: Array<{
    fieldCode: string
    fieldName: string
    fieldValue: string
  }>
}

// 我的住宿申请列表项
export interface MyAccommodationVO {
  id: number
  activityId: number | null
  activityName: string  // 活动名称-住宿人，如果没有活动则显示"自我申请"
  guestName: string     // 住宿人姓名
  gender: string        // 性别
  checkInDate: string   // 入住开始时间
  checkOutDate: string  // 预计离开时间
  status: string        // PENDING-待审核 APPROVED-已审核通过 REJECTED-已拒绝 ARRANGED-已安排
  bedPath: string       // 床位完整路径（例如：女众居士寮房/女众居士楼一楼/西一3/1号房间/A床）
}

// 我的住宿申请详情
export interface MyAccommodationDetailVO {
  id: number
  activityId: number | null
  activityName: string
  guestName: string
  gender: string
  checkInDate: string
  checkOutDate: string
  status: string
  statusText: string
  bedPath: string
  remark?: string
  rejectReason?: string
  fieldValues: Array<{
    fieldCode: string
    fieldName: string
    fieldValue: string
  }>
}

// 我的助念申请列表项
export interface MyZhunianVO {
  id: number
  activityId: number | null
  activityName: string
  applicantName: string
  gender: string
  applyDate: string
  status: string
  submitTime: string
}

// 我的助念申请详情
export interface MyZhunianDetailVO {
  id: number
  activityId: number | null
  activityName: string
  applicantName: string
  gender: string
  applyDate: string
  status: string
  statusText: string
  remark?: string
  rejectReason?: string
  submitTime: string
  fieldValues: Array<{
    fieldCode: string
    fieldName: string
    fieldValue: string
  }>
}

// 我的寺务上报列表项
export interface MyFeedbackVO {
  id: number
  activityId: number | null
  activityName: string
  reporterName: string
  gender: string
  reportDate: string
  status: string
  submitTime: string
}

// 我的寺务上报详情
export interface MyFeedbackDetailVO {
  id: number
  activityId: number | null
  activityName: string
  reporterName: string
  gender: string
  reportDate: string
  status: string
  statusText: string
  remark?: string
  rejectReason?: string
  submitTime: string
  fieldValues: Array<{
    fieldCode: string
    fieldName: string
    fieldValue: string
  }>
}

// 表单字段定义
export interface FormDetailFieldVO {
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
  fields: FormDetailFieldVO[]
}

// 更新用户信息请求
export interface UpdateProfileReqVO {
  name?: string
  nickname?: string
  avatar?: string
  birthday?: string
  gender?: string
  education?: string
  address?: string
  buddhistExperience?: string
}

// 移动端个人中心 API
export const MobileProfileApi = {
  // 获取当前用户信息
  getProfile: async (): Promise<UserProfileVO> => {
    return await appRequest.get('/fabaosi/app-user/profile')
  },

  // 获取我的报名列表
  getMySubmissions: async (pageSize: number = 20): Promise<MySubmissionVO[]> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/my-list', {
      params: { pageSize }
    })
  },

  // 获取报名详情
  getSubmissionDetail: async (id: number): Promise<MySubmissionDetailVO> => {
    return await appRequest.get(`/fabaosi/mobile-form-submission/detail/${id}`)
  },

  // 获取我的住宿申请列表
  getMyAccommodations: async (pageSize: number = 20): Promise<MyAccommodationVO[]> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/my-accommodations', {
      params: { pageSize }
    })
  },

  // 获取住宿申请详情
  getAccommodationDetail: async (id: number): Promise<MyAccommodationDetailVO> => {
    return await appRequest.get(`/fabaosi/mobile-form-submission/accommodation-detail/${id}`)
  },

  // 获取住宿申请表单（根据formType动态查询）
  getAccommodationForm: async (): Promise<FormDetailVO> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/accommodation-form')
  },

  // 获取助念申请表单（根据formType动态查询）
  getZhunianForm: async (): Promise<FormDetailVO> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/zhunian-form')
  },

  // 获取信息上报表单
  getFeedbackForm: async (): Promise<FormDetailVO> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/feedback-form')
  },

  // 提交住宿申请
  submitAccommodation: async (data: { formId: number; bizType: string; bizId?: number | null; values: Array<{ fieldCode: string; value: string }> }): Promise<number> => {
    return await appRequest.post('/fabaosi/mobile-form-submission/submit', data)
  },

  // 检查重复
  checkAccommodationDuplicate: async (formId: number, bizType: string, name: string): Promise<boolean> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/check-duplicate', {
      params: { formId, bizType, bizId: 0, name }
    })
  },

  // 更新用户信息
  updateProfile: async (data: UpdateProfileReqVO): Promise<void> => {
    return await appRequest.put('/fabaosi/app-user/update', data)
  },

  // 修改密码
  updatePassword: async (data: { oldPassword: string; newPassword: string }): Promise<void> => {
    return await appRequest.put('/fabaosi/app-user/update-password', data)
  },

  // ========== 消息相关 ==========

  // 获取未读消息数量
  getUnreadMessageCount: async (userId: number): Promise<number> => {
    return await appRequest.get('/fabaosi/message/unread-count', { params: { userId } })
  },

  // 获取总消息数量
  getTotalMessageCount: async (userId: number): Promise<number> => {
    return await appRequest.get('/fabaosi/message/total-count', { params: { userId } })
  },

  // 获取我的消息列表
  getMyMessages: async (userId: number, pageNo: number = 1, pageSize: number = 20): Promise<any[]> => {
    return await appRequest.get('/fabaosi/message/list', { params: { userId, pageNo, pageSize } })
  },

  // 获取消息详情（标记已读）
  getMessageDetail: async (messageUserId: number, userId: number): Promise<any> => {
    return await appRequest.get('/fabaosi/message/detail', { params: { messageUserId, userId } })
  },

  // ========== 助念申请相关 ==========

  // 获取我的助念申请列表
  getMyZhunianList: async (pageSize: number = 20): Promise<MyZhunianVO[]> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/my-zhunian', {
      params: { pageSize }
    })
  },

  // 获取助念申请详情
  getZhunianDetail: async (id: number): Promise<MyZhunianDetailVO> => {
    return await appRequest.get(`/fabaosi/mobile-form-submission/zhunian-detail/${id}`)
  },

  // ========== 寺务上报相关 ==========

  // 获取我的寺务上报列表
  getMyFeedbackList: async (pageSize: number = 20): Promise<MyFeedbackVO[]> => {
    return await appRequest.get('/fabaosi/mobile-form-submission/my-feedback', {
      params: { pageSize }
    })
  },

  // 获取寺务上报详情
  getFeedbackDetail: async (id: number): Promise<MyFeedbackDetailVO> => {
    return await appRequest.get(`/fabaosi/mobile-form-submission/feedback-detail/${id}`)
  },

  // 检查当前用户是否为在住人员
  checkActiveResident: async (): Promise<boolean> => {
    return await appRequest.get('/fabaosi/app-user/check-active-resident')
  }
}
