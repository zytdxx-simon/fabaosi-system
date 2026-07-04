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
  gender?: string  // 性别：MAN-男 WOMAN-女
  creator?: string
  creatorName?: string
  createTime?: string
  liveRoomId?: number  // 入住房间ID（床位ID）
  liveRoomDesc?: string  // 入住房间完整路径
  liveBeginDate?: string  // 入住开始时间
  liveEndDate?: string    // 预计离开时间
  remark?: string         // 备注
}

// 空闲床位信息VO
export interface AvailableBedVO {
  id: number      // 床位ID
  roomId: number  // 房间ID
  roomNo: string  // 床位号
  gender: string  // 性别限制
  fullPath: string // 完整路径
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
    roomId?: number  // 分配的床位ID
    liveBeginDate?: string  // 入住开始时间
    liveEndDate?: string    // 预计离开时间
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
  },

  // 获取空闲床位列表（根据性别 + 入住时间段过滤）
  getAvailableRooms: async (gender: string, startDate?: string, endDate?: string): Promise<AvailableBedVO[]> => {
    return await request.get({ url: '/fabaosi/accommodation/audit/available-rooms', params: { gender, startDate, endDate } })
  }
}
