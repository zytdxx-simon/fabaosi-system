import request from '@/config/axios'

// ==================== 床位状态枚举 ====================
export const BED_STATUS = {
  VACANT: 'VACANT',      // 空闲
  OCCUPIED: 'OCCUPIED',  // 已入住
  DIRTY: 'DIRTY',        // 脏房（退房未打扫）
  RESERVED: 'RESERVED',  // 已预定
  DISABLED: 'DISABLED'   // 停用
} as const

export type BedStatusType = typeof BED_STATUS[keyof typeof BED_STATUS]

// ==================== 铺位位置枚举 ====================
export const BED_POSITION = {
  LOWER: 'LOWER',      // 下铺
  MIDDLE: 'MIDDLE',    // 中铺
  UPPER: 'UPPER',      // 上铺
  DEFAULT: 'DEFAULT'   // 默认（单一床铺）
} as const

export type BedPositionType = typeof BED_POSITION[keyof typeof BED_POSITION]

// ==================== 挂载层级枚举 ====================
export const BED_PARENT_TYPE = {
  BUILDING: 'BUILDING',  // 楼栋
  UNIT: 'UNIT',          // 单元
  ROOM: 'ROOM'           // 房间
} as const

export type BedParentTypeType = typeof BED_PARENT_TYPE[keyof typeof BED_PARENT_TYPE]

export interface BedVO {
  id?: number
  roomId: number
  parentType?: string  // BUILDING-楼栋 UNIT-单元 ROOM-房间
  parentId?: number
  bedNo: string
  position?: string  // LOWER-下铺 MIDDLE-中铺 UPPER-上铺 DEFAULT-默认（使用BED_POSITION枚举）
  status?: string    // VACANT-空闲 OCCUPIED-已入住 DIRTY-脏房 RESERVED-已预定 DISABLED-停用（使用BED_STATUS枚举）
  currentResidentId?: number
  currentResidentName?: string
  currentCheckInTime?: Date
  expectedCheckOutTime?: Date
  gender?: string    // 性别限制（来自房间/层级）
  createTime?: Date
}

export const BedApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/bed/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/bed/get?id=' + id })
  },
  create: async (data: BedVO) => {
    return await request.post({ url: '/fabaosi/accommodation/bed/create', data })
  },
  update: async (data: BedVO) => {
    return await request.put({ url: '/fabaosi/accommodation/bed/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/bed/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/accommodation/bed/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/bed/export-excel', params })
  },
  getListByRoomId: async (roomId: number) => {
    return await request.get({ url: '/fabaosi/accommodation/bed/list-by-room-id?roomId=' + roomId })
  },
  checkIn: async (bedId: number, residentId: number, checkInTime?: string, expectedCheckOutTime?: string, remark?: string) => {
    return await request.post({
      url: '/fabaosi/accommodation/bed/check-in',
      params: { bedId, residentId, checkInTime, expectedCheckOutTime, remark }
    })
  },
  checkOut: async (bedId: number, checkOutTime?: string, remark?: string) => {
    return await request.post({
      url: '/fabaosi/accommodation/bed/check-out',
      params: { bedId, checkOutTime, remark }
    })
  },
  markCleaned: async (bedId: number) => {
    return await request.put({
      url: '/fabaosi/accommodation/bed/mark-cleaned',
      params: { bedId }
    })
  }
}
