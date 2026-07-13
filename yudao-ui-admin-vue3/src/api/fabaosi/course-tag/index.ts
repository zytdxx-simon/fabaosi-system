import request from '@/config/axios'

export interface CourseTagVO {
  id?: number
  trainingId?: number
  name: string
  sort?: number
  trainingName?: string
  createTime?: string
}

// 课程标签 API
export const CourseTagApi = {
  // 按学修班获取标签列表
  getCourseTagList: async (trainingId: number): Promise<CourseTagVO[]> => {
    return await request.get({ url: '/fabaosi/course-tag/list', params: { trainingId } })
  },

  // 获取所有学修班的标签列表（含学修班名称，Redis缓存）
  getAllCourseTags: async (): Promise<CourseTagVO[]> => {
    return await request.get({ url: '/fabaosi/course-tag/all' })
  },

  // 创建标签
  createCourseTag: async (data: CourseTagVO) => {
    return await request.post({ url: '/fabaosi/course-tag/create', data })
  },

  // 更新标签
  updateCourseTag: async (data: CourseTagVO) => {
    return await request.put({ url: '/fabaosi/course-tag/update', data })
  },

  // 删除标签
  deleteCourseTag: async (id: number) => {
    return await request.delete({ url: `/fabaosi/course-tag/delete?id=${id}` })
  }
}
