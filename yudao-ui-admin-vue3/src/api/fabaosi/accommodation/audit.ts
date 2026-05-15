import request from '@/config/axios'

export interface AccommodationAuditVO {
  id: number
  formId?: number
  formName?: string
  bizType?: string
  bizId?: number
  activityName?: string
  sourceType?: string
  sourceTypeText?: string
  submitterUserId?: number
  submitTime?: string
  status?: number
  statusText?: string
  rejectReason?: string
  values?: any[]
  valueMap?: Record<string, any>
  name?: string
  phone?: string
  creator?: string
  creatorName?: string
  createTime?: string
}

export const AccommodationAuditApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/audit/page', params })
  },

  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/audit/get?id=' + id })
  },

  audit: async (data: {
    id: number
    status: number
    reason?: string
    addToBlacklist?: boolean
  }) => {
    return await request.put({ url: '/fabaosi/accommodation/audit/audit', data })
  },

  batchAudit: async (data: {
    ids: number[]
    status: number
    reason?: string
    addToBlacklist?: boolean
  }) => {
    return await request.put({ url: '/fabaosi/accommodation/audit/batch-audit', data })
  },

  exportExcel: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/audit/export-excel', params })
  }
}
