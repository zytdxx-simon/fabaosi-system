import axios from 'axios'
import { config } from '@/config/axios/config'
import type { FinanceInfoVO } from '@/api/fabaosi/finance-info'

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

export interface MobileBuddhismVO {
  id: number
  title: string
  type: string
  icon?: string
  summary?: string
  introduction?: string
  benefits?: string
  process?: string
  showFinance?: boolean
  sort?: number
  createTime?: string
  financeInfo?: FinanceInfoVO
}

export const MobileBuddhismApi = {
  getPublicList: async (): Promise<MobileBuddhismVO[]> => {
    return await appRequest.get('/fabaosi/mobile-buddhism/public/list')
  },

  getPublicDetail: async (id: number): Promise<MobileBuddhismVO> => {
    return await appRequest.get('/fabaosi/mobile-buddhism/public/detail', { params: { id } })
  }
}
