import request from '@/config/axios'

export interface CourseVO {
  id?: number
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

export interface CoursePageReqVO {
  pageNo: number
  pageSize: number
  title?: string
  trainingId?: number
  courseType?: string
  status?: string
}

// 课程管理 API
export const CourseApi = {
  // 查询课程分页
  getCoursePage: async (params: CoursePageReqVO) => {
    return await request.get({ url: '/fabaosi/course/page', params })
  },

  // 查询课程详情
  getCourse: async (id: number) => {
    return await request.get({ url: `/fabaosi/course/get?id=${id}` })
  },

  // 新增课程
  createCourse: async (data: CourseVO) => {
    return await request.post({ url: '/fabaosi/course/create', data })
  },

  // 修改课程
  updateCourse: async (data: CourseVO) => {
    return await request.put({ url: '/fabaosi/course/update', data })
  },

  // 删除课程
  deleteCourse: async (id: number) => {
    return await request.delete({ url: `/fabaosi/course/delete?id=${id}` })
  },

  // 更新课程状态
  updateStatus: async (id: number, status: string) => {
    return await request.put({ url: '/fabaosi/course/update-status', params: { id, status } })
  }
}
