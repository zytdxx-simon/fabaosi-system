import request from '@/config/axios'

export interface RecruitmentVO {
  id?: number
  title: string
  author?: string
  publishTime: string
  department?: string
  recruitType: string
  salary?: string
  content?: string
  formId?: number
  formName?: string
  status?: string
  createTime?: string
}

export interface RecruitmentPageReqVO {
  pageNo: number
  pageSize: number
  title?: string
  recruitType?: string
  department?: string
  author?: string
}

// 寺院招聘 API
export const RecruitmentApi = {
  // 查询寺院招聘分页
  getRecruitmentPage: async (params: RecruitmentPageReqVO) => {
    return await request.get({ url: '/fabaosi/recruitment/page', params })
  },

  // 查询寺院招聘详情
  getRecruitment: async (id: number) => {
    return await request.get({ url: `/fabaosi/recruitment/get?id=${id}` })
  },

  // 新增寺院招聘
  createRecruitment: async (data: RecruitmentVO) => {
    return await request.post({ url: '/fabaosi/recruitment/create', data })
  },

  // 修改寺院招聘
  updateRecruitment: async (data: RecruitmentVO) => {
    return await request.put({ url: '/fabaosi/recruitment/update', data })
  },

  // 删除寺院招聘
  deleteRecruitment: async (id: number) => {
    return await request.delete({ url: `/fabaosi/recruitment/delete?id=${id}` })
  },

  // 批量删除寺院招聘
  deleteRecruitmentList: async (ids: number[]) => {
    return await request.delete({ url: '/fabaosi/recruitment/delete-list', params: { ids } })
  },

  // 更新寺院招聘状态（启用/停用）
  updateStatus: async (id: number, status: string) => {
    return await request.put({ url: '/fabaosi/recruitment/update-status', params: { id, status } })
  }
}
