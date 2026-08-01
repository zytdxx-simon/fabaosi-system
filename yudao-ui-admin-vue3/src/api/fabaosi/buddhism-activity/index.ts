import request from '@/config/axios'

/** 佛事活动信息 */
export interface BuddhismActivityVO {
  id?: number
  title: string
  buddhismType: string
  author?: string
  startTime: string
  endTime: string
  coverImage?: string
  content?: string
  registrationFormId?: number
  registrationFormName?: string
  showFinance?: boolean
}

/** 佛事活动分页查询参数 */
export interface BuddhismActivityPageReqVO {
  pageNo: number
  pageSize: number
  title?: string
  buddhismType?: string
  author?: string
  startTime?: string[]
  endTime?: string[]
}

/** 佛事活动 API */
export const BuddhismActivityApi = {
  /** 查询佛事活动分页 */
  getPage: async (params: BuddhismActivityPageReqVO) => {
    return await request.get({ url: '/fabaosi/buddhism-activity/page', params })
  },

  /** 查询佛事活动详情 */
  get: async (id: number) => {
    return await request.get({ url: `/fabaosi/buddhism-activity/get?id=${id}` })
  },

  /** 新增佛事活动 */
  create: async (data: BuddhismActivityVO) => {
    return await request.post({ url: '/fabaosi/buddhism-activity/create', data })
  },

  /** 修改佛事活动 */
  update: async (data: BuddhismActivityVO) => {
    return await request.put({ url: '/fabaosi/buddhism-activity/update', data })
  },

  /** 删除佛事活动 */
  delete: async (id: number) => {
    return await request.delete({ url: `/fabaosi/buddhism-activity/delete?id=${id}` })
  },

  /** 批量删除佛事活动 */
  deleteList: async (ids: number[]) => {
    return await request.delete({ url: '/fabaosi/buddhism-activity/delete-list', params: { ids } })
  },

  /** 导出佛事活动 Excel */
  export: async (params: BuddhismActivityPageReqVO) => {
    return await request.download({ url: '/fabaosi/buddhism-activity/export-excel', params })
  }
}
