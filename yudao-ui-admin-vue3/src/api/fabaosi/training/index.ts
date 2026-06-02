import request from '@/config/axios'

export interface TrainingVO {
  id?: number
  title: string
  subtitle?: string
  description?: string
  duration?: string
  schedule?: string
  maxParticipants?: number
  currentParticipants?: number
  level?: string
  theme?: string
  sort?: number
  formId?: number
  formName?: string
  status?: string
  createTime?: string
}

export interface TrainingPageReqVO {
  pageNo: number
  pageSize: number
  title?: string
  level?: string
  status?: string
}

// 培训课程 API
export const TrainingApi = {
  // 查询培训课程分页
  getTrainingPage: async (params: TrainingPageReqVO) => {
    return await request.get({ url: '/fabaosi/training/page', params })
  },

  // 查询培训课程详情
  getTraining: async (id: number) => {
    return await request.get({ url: `/fabaosi/training/get?id=${id}` })
  },

  // 新增培训课程
  createTraining: async (data: TrainingVO) => {
    return await request.post({ url: '/fabaosi/training/create', data })
  },

  // 修改培训课程
  updateTraining: async (data: TrainingVO) => {
    return await request.put({ url: '/fabaosi/training/update', data })
  },

  // 删除培训课程
  deleteTraining: async (id: number) => {
    return await request.delete({ url: `/fabaosi/training/delete?id=${id}` })
  },

  // 更新培训课程状态
  updateStatus: async (id: number, status: string) => {
    return await request.put({ url: '/fabaosi/training/update-status', params: { id, status } })
  }
}
