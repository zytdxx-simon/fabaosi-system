import axios from 'axios'
import { config } from '@/config/axios/config'

// 移动端 API 使用 app-api 前缀
const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'

// 创建字典数据 API 请求实例
const dictRequest = axios.create({
  baseURL: appBaseUrl,
  timeout: config.request_timeout,
  withCredentials: false
})

// 请求拦截器：公开接口不需要token
dictRequest.interceptors.request.use(
  (config) => {
    config.headers.isToken = false
    return config
  }
)

// 响应拦截器
dictRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res.data
  },
  (error) => {
    console.error('Dict Request Error:', error)
    return Promise.reject(error)
  }
)

// 字典数据项
export interface DictDataItem {
  label: string
  value: string
  dictType: string
  sort: number
}

// 移动端字典 API
export const MobileDictApi = {
  // 根据字典类型查询字典数据
  getDictDataByType: async (type: string): Promise<DictDataItem[]> => {
    return await dictRequest.get(`/system/dict-data/type?type=${type}`)
  }
}
