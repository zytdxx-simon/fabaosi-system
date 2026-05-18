import axios from 'axios'
import { config } from '@/config/axios/config'
import { getMobileToken } from '@/utils/mobile-auth'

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
  checkInDate: string   // 入驻开始时间
  checkOutDate: string  // 预计离开时间
  status: string        // PENDING-待审核 APPROVED-已审核通过 REJECTED-已拒绝 ARRANGED-已安排
  bedPath: string       // 床位完整路径（例如：女众居士寮房/女众居士楼一楼/西一3/1号房间/A床）
}

// 更新用户信息请求
export interface UpdateProfileReqVO {
  name?: string
  nickname?: string
  avatar?: string
  birthday?: string
  gender?: string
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

  // 更新用户信息
  updateProfile: async (data: UpdateProfileReqVO): Promise<void> => {
    return await appRequest.put('/fabaosi/app-user/update', data)
  }
}
