import request from '@/config/axios'

export interface FinanceInfoVO {
  id?: number
  contactName?: string
  contactWechatQr?: string
  contactPhone?: string
  accountName?: string
  bankCardNo?: string
  bankName?: string
  bankAccountNo?: string
  corporateQr?: string
  status: number
  remark?: string
  createTime?: string
}

export const FinanceInfoApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/finance-info/page', params })
  },

  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/finance-info/get?id=' + id })
  },

  create: async (data: FinanceInfoVO) => {
    return await request.post({ url: '/fabaosi/finance-info/create', data })
  },

  update: async (data: FinanceInfoVO) => {
    return await request.put({ url: '/fabaosi/finance-info/update', data })
  },

  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/finance-info/delete?id=' + id })
  },

  deleteList: async (ids: number[]) => {
    return await request.delete({ url: '/fabaosi/finance-info/delete-list', params: { ids: ids.join(',') } })
  },

  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/finance-info/export-excel', params })
  }
}
