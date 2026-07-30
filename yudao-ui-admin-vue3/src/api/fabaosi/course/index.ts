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
  courseDuration?: number
  content?: string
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
}

export interface CourseStudyRecordVO {
  id?: number
  courseId?: number
  userId?: number
  userName?: string
  userMobile?: string
  studyTime?: string
  studyNotes?: string
  createTime?: string
}

export interface CourseStudyRecordPageReqVO {
  pageNo: number
  pageSize: number
  courseId: number
}

export interface CourseViewRecordVO {
  id?: number
  courseId?: number
  userId?: number
  userName?: string
  userMobile?: string
  ipAddress?: string
  enterTime?: string
  leaveTime?: string
  viewSeconds?: number
}

export interface CourseViewRecordPageReqVO {
  pageNo: number
  pageSize: number
  courseId: number
}

export interface CoursePageReqVO {
  pageNo: number
  pageSize: number
  title?: string
  trainingId?: number
  courseType?: string
  status?: string
  courseTagId?: number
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
  },

  // 查询课程学习心得
  getStudyRecords: async (courseId: number): Promise<CourseStudyRecordVO[]> => {
    return await request.get({ url: '/fabaosi/course/study-records', params: { courseId } })
  },

  // 查询课程学习心得（分页）
  getStudyRecordsPage: async (params: CourseStudyRecordPageReqVO) => {
    return await request.get({ url: '/fabaosi/course/study-records/page', params })
  },

  // 导出课程学习心得
  exportStudyRecords: async (courseId: number) => {
    return await request.download({ url: '/fabaosi/course/study-records/export', params: { courseId } })
  },

  // 分页查询课程浏览记录
  getViewRecordsPage: async (params: CourseViewRecordPageReqVO) => {
    return await request.get({ url: '/fabaosi/course/view-records/page', params })
  },

  // 导出课程浏览记录
  exportViewRecords: async (courseId: number) => {
    return await request.download({ url: '/fabaosi/course/view-records/export', params: { courseId } })
  },

  // 检测音频/视频文件时长（秒）- 外部大文件可能需要较长时间，设置600秒（10分钟）最大超时
  detectAudioDuration: async (url: string, signal?: AbortSignal): Promise<number> => {
    return await request.get({ url: '/fabaosi/course/detect-audio-duration', params: { url }, timeout: 600000, signal })
  },

  // 删除课程音频文件
  deleteAudioFile: async (url: string): Promise<boolean> => {
    return await request.delete({ url: '/fabaosi/course/delete-audio-file', params: { url } })
  },

  // 上传讲义附件（支持 word/pptx/pdf，自动转 PDF）
  uploadLectureAttachment: async (file: File): Promise<{ url: string; name: string }> => {
    const formData = new FormData()
    formData.append('file', file)
    return await request.upload({ url: '/fabaosi/course/upload-lecture-attachment', data: formData })
  }
}
