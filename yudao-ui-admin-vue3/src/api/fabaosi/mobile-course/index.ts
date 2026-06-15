import axios from 'axios'

// 移动端 API 使用 app-api 前缀
const appBaseUrl = import.meta.env.VITE_BASE_URL + '/app-api'

const appRequest = axios.create({
  baseURL: appBaseUrl,
  timeout: 15000,
  withCredentials: true  // 携带Cookie，后端通过 fabao_token 识别移动端用户
})

// 请求拦截器
appRequest.interceptors.request.use(
  (config) => {
    // 接口标记不需要管理后台token（课程公开接口由@PreAuthorize控制）
    config.headers.isToken = false
    return config
  }
)

// 响应拦截器
appRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 0 && res.code !== 200) {
      console.error('API Error:', res)
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res.data
  },
  (error) => {
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

export interface MobileCourseVO {
  id: number
  title: string
  author?: string
  trainingId?: number
  trainingName?: string
  courseType?: string
  publishTime?: number | string
  coverImage?: string
  audioFile?: string
  content?: string
  clickCount?: number
  status?: string
  createTime?: string
}

// 学习记录请求
export interface StudyRecordCreateVO {
  courseId: number
  studyNotes?: string
}

export const MobileCourseApi = {
  // 获取课程列表（按培训班过滤）
  getPublicList: async (trainingId?: number): Promise<MobileCourseVO[]> => {
    return await appRequest.get('/fabaosi/course/public/list', { params: { trainingId } })
  },

  // 获取课程详情
  getPublicDetail: async (id: number): Promise<MobileCourseVO> => {
    return await appRequest.get('/fabaosi/course/public/detail', { params: { id } })
  }
}
