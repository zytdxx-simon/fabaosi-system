import request from '@/config/axios'

export interface BuddhismVO {
  id?: number
  title: string
  type: string
  icon?: string
  summary: string
  introduction?: string
  benefits?: string
  process?: string
  showFinance: boolean
  sort?: number
  status: number
  createTime?: string
}

export const BuddhismApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/buddhism/page', params })
  },

  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/buddhism/get?id=' + id })
  },

  create: async (data: BuddhismVO) => {
    return await request.post({ url: '/fabaosi/buddhism/create', data })
  },

  update: async (data: BuddhismVO) => {
    return await request.put({ url: '/fabaosi/buddhism/update', data })
  },

  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/buddhism/delete?id=' + id })
  },

  deleteList: async (ids: number[]) => {
    return await request.delete({ url: '/fabaosi/buddhism/delete-list', params: { ids: ids.join(',') } })
  },

  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/buddhism/export-excel', params })
  }
}
