import axios from 'axios'
import { config } from '@/config/axios/config'

const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'

const appRequest = axios.create({
  baseURL: appBaseUrl,
  timeout: config.request_timeout,
  withCredentials: false
})

appRequest.interceptors.request.use((config) => {
  config.headers.isToken = false
  return config
})

appRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res.data
  },
  (error) => Promise.reject(error)
)

export interface MobileBuddhismActivityVO {
  id: number
  title: string
  author?: string
  startTime?: string
  endTime?: string
  coverImage?: string
  createTime?: string
}

export interface MobileBuddhismActivityDetailVO {
  id: number
  title: string
  buddhismType?: string
  author?: string
  startTime?: string
  endTime?: string
  coverImage?: string
  content?: string
  registrationFormId?: number
  showFinance?: boolean
  createTime?: string
  financeInfo?: {
    contactName?: string
    contactPhone?: string
    contactWechatQr?: string
    accountName?: string
    bankCardNo?: string
    bankName?: string
    bankAccountNo?: string
    corporateQr?: string
  }
}

export const MobileBuddhismActivityApi = {
  getList: async (): Promise<MobileBuddhismActivityVO[]> => {
    return await appRequest.get('/fabaosi/mobile-buddhism-activity/public/list')
  },

  getDetail: async (id: number): Promise<MobileBuddhismActivityDetailVO> => {
    return await appRequest.get('/fabaosi/mobile-buddhism-activity/public/detail', { params: { id } })
  }
}
