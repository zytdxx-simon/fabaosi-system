import request from '@/config/axios'

export interface CourseCollectionVO {
  id?: number
  name: string
  coverImage?: string
  description?: string
  trainingId?: number
  trainingName?: string
  courseTagId?: number
  courseTagName?: string
  creator?: string
  createTime?: string
  courseCount?: number
  courseIds?: number[]
}

export interface CourseCollectionPageReqVO {
  pageNo: number
  pageSize: number
  name?: string
  trainingId?: number
  courseTagId?: number
}

// 课程合集 API
export const CourseCollectionApi = {
  // 查询课程合集分页
  getCourseCollectionPage: async (params: CourseCollectionPageReqVO) => {
    return await request.get({ url: '/fabaosi/course-collection/page', params })
  },

  // 查询课程合集详情（含课程ID列表）
  getCourseCollection: async (id: number): Promise<CourseCollectionVO> => {
    return await request.get({ url: `/fabaosi/course-collection/get?id=${id}` })
  },

  // 新增课程合集
  createCourseCollection: async (data: CourseCollectionVO) => {
    return await request.post({ url: '/fabaosi/course-collection/create', data })
  },

  // 修改课程合集
  updateCourseCollection: async (data: CourseCollectionVO) => {
    return await request.put({ url: '/fabaosi/course-collection/update', data })
  },

  // 删除课程合集
  deleteCourseCollection: async (id: number) => {
    return await request.delete({ url: `/fabaosi/course-collection/delete?id=${id}` })
  },

  // 获取合集中的课程ID列表
  getCourseIdsByCollectionId: async (collectionId: number): Promise<number[]> => {
    return await request.get({ url: '/fabaosi/course-collection/course-ids', params: { collectionId } })
  }
}
