import axios from 'axios'
import { getMobileToken } from '@/utils/mobile-auth'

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
    // 通过Header显式携带Token（比Cookie更可靠，不受微信Cookie清理策略影响）
    const token = getMobileToken()
    if (token) {
      config.headers['X-Fabao-Token'] = token
    }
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
  courseDuration?: number
  clickCount?: number
  viewCount?: number
  status?: string
  sortOrder?: number
  courseTagId?: number
  courseTagName?: string
  lectureContentType?: string
  attachmentFile?: string
  attachmentName?: string
  createTime?: string
  updateTime?: string
}

// 移动端合集 VO
export interface MobileCollectionVO {
  id: number
  name: string
  coverImage?: string
  description?: string
  trainingId?: number
  trainingName?: string
  courseTagId?: number
  courseTagName?: string
  courseCount?: number
  courseIds?: number[]
  createTime?: string
  updateTime?: string
}

// 学习记录请求
export interface StudyRecordCreateVO {
  courseId: number
  studyNotes?: string
}

// 我的课程状态
export interface MyCourseStatusVO {
  courseId: number
  status: 'NOT_STUDIED' | 'IN_PROGRESS' | 'COMPLETED'
  lastViewTime?: string
}

// 学习记录
export interface StudyRecordVO {
  id: number
  courseId: number
  userId: number
  studyTime: string
  studyNotes?: string
  createTime?: string
}

export const MobileCourseApi = {
  // 获取课程列表（按学修班过滤，支持标题搜索、标签筛选和分页）
  getPublicList: async (trainingId?: number, pageNo = 1, pageSize = 20, title?: string, courseTagId?: number): Promise<MobileCourseVO[]> => {
    return await appRequest.get('/fabaosi/course/public/list', { params: { trainingId, title, courseTagId, pageNo, pageSize } })
  },

  // 获取课程详情
  getPublicDetail: async (id: number): Promise<MobileCourseVO> => {
    return await appRequest.get('/fabaosi/course/public/detail', { params: { id } })
  },

  // 增加课程浏览人次
  incrementViewCount: async (id: number): Promise<boolean> => {
    return await appRequest.put('/fabaosi/course/increment-view-count', null, { params: { id }, timeout: 5000 })
  },

  // 创建课程浏览记录（进入页面时调用）
  createViewRecord: async (params: {
    courseId: number
    userId?: number
    userName?: string
    userMobile?: string
  }): Promise<number> => {
    return await appRequest.post('/fabaosi/course/view-record/create', null, { params, timeout: 5000 })
  },

  // 更新课程浏览记录（离开页面时调用）
  updateViewRecord: async (recordId: number, viewSeconds: number): Promise<boolean> => {
    return await appRequest.put('/fabaosi/course/view-record/update', null, { 
      params: { recordId, viewSeconds } 
    })
  },

  // 获取课程标签列表（按学修班）
  getPublicTagList: async (trainingId: number): Promise<{ id: number; name: string; sort?: number }[]> => {
    return await appRequest.get('/fabaosi/course-tag/public/list', { params: { trainingId } })
  },

  // 获取合集列表（按学修班和标签过滤）
  getPublicCollectionList: async (trainingId?: number, courseTagId?: number): Promise<MobileCollectionVO[]> => {
    return await appRequest.get('/fabaosi/course-collection/public/list', { params: { trainingId, courseTagId } })
  },

  // 分页获取合集内的课程列表
  getCollectionCourses: async (collectionId: number, pageNo = 1, pageSize = 20): Promise<MobileCourseVO[]> => {
    return await appRequest.get('/fabaosi/course-collection/public/courses', { params: { collectionId, pageNo, pageSize } })
  },

  // 获取我的课程学习状态（需要登录）
  getMyCourseStatus: async (trainingId?: number): Promise<MyCourseStatusVO[]> => {
    return await appRequest.get('/fabaosi/course/my-course-status', { params: { trainingId } })
  },

  // 获取我的学习记录列表（按课程，需要登录）
  getMyStudyRecords: async (courseId: number): Promise<StudyRecordVO[]> => {
    return await appRequest.get('/fabaosi/course/study-record/my-list', { params: { courseId } })
  }
}
