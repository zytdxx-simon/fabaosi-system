import request from '@/config/axios'

export const RESIDENT_GENDER = {
  MAN: 'MAN',
  WOMAN: 'WOMAN',
  NOLIMIT: 'NOLIMIT'
} as const

export const RESIDENT_STATUS = {
  PENDING: 'PENDING',
  APPROVED: 'APPROVED',
  REJECTED: 'REJECTED',
  CHECKED_IN: 'CHECKED_IN',
  CHECKED_OUT: 'CHECKED_OUT'
} as const

export interface ResidentVO {
  id?: number
  name: string
  gender?: string
  age?: number
  idCard?: string
  category?: string
  phone?: string
  sourceType?: number
  sourceSubmissionId?: number
  remark?: string
  registerDate?: string
  nation?: string
  nativePlace?: string
  birthDate?: string
  address?: string
  idCardValidity?: string
  fireSeedCollection?: string
  liveBeginDate?: string
  liveEndDate?: string
  liveRoomId?: number
  liveRoomDesc?: string
  status?: string
  currentBedId?: number
  currentBedDesc?: string
  createTime?: Date
}

export const ResidentApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/resident/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/resident/get?id=' + id })
  },
  create: async (data: ResidentVO) => {
    return await request.post({ url: '/fabaosi/accommodation/resident/create', data })
  },
  update: async (data: ResidentVO) => {
    return await request.put({ url: '/fabaosi/accommodation/resident/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/resident/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/accommodation/resident/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/resident/export-excel', params })
  },
  // 获取待审核的住宿申请列表（用于床位管理入住）
  getPendingAuditList: async (gender?: string) => {
    return await request.get({ 
      url: '/fabaosi/accommodation/resident/pending-audit-list', 
      params: gender ? { gender } : {} 
    })
  }
}
