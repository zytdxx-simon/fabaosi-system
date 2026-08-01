import request from '@/config/axios'

// 每日统计汇总VO
export interface DailyStatsSummaryVO {
  date: string
  // 房间统计
  totalRooms: number
  occupiedRooms: number
  dirtyRooms: number
  vacantRooms: number
  reservedRooms: number
  // 床位统计 ✨ 新增
  totalBeds: number
  occupiedBeds: number
  dirtyBeds: number
  vacantBeds: number
  reservedBeds: number
  // 人数统计
  totalPeople: number
  maleMonkCount: number
  femaleMonkCount: number
  maleLaityCount: number
  femaleLaityCount: number
  temporaryLeaveCount: number
}

// 床位详情VO
export interface BedDetailVO {
  bedId: number
  bedNo: string
  position: string
  positionName: string
  status: string
  statusName: string
  residentId?: number
  residentName?: string
  residentCategory?: string
  residentGender?: string
}

// 房间业务详情VO
export interface RoomBusinessDetailVO {
  roomId: number
  roomNo: string
  fullPath: string
  roomStatus: string
  roomStatusName: string
  roomGender?: string
  roomGenderName?: string
  totalBeds: number
  occupiedBeds: number
  dirtyBeds: number
  vacantBeds: number
  reservedBeds: number
  residentCount: number
  beds: BedDetailVO[]
}

export const RoomBusinessApi = {
  // 获取月度日历统计
  getMonthlyStats: async (year: number, month: number): Promise<DailyStatsSummaryVO[]> => {
    return await request.get({ url: '/fabaosi/accommodation/room-business/monthly-stats', params: { year, month } })
  },

  // 获取某天的统计详情
  getDailyStats: async (date: string): Promise<DailyStatsSummaryVO> => {
    return await request.get({ url: '/fabaosi/accommodation/room-business/daily-stats', params: { date } })
  },

  // 获取某天的房间列表
  getRoomList: async (date: string, status?: string): Promise<RoomBusinessDetailVO[]> => {
    return await request.get({ url: '/fabaosi/accommodation/room-business/room-list', params: { date, status } })
  },

  // 退房操作
  checkOut: async (bedId: number, checkOutTime?: string, remark?: string) => {
    return await request.put({ url: '/fabaosi/accommodation/room-business/check-out', params: { bedId, checkOutTime, remark } })
  },

  // 打扫完成
  markCleaned: async (bedId: number) => {
    return await request.put({ url: '/fabaosi/accommodation/room-business/mark-cleaned', params: { bedId } })
  },

  // 入住操作
  checkIn: async (bedId: number, residentId: number, residentName?: string, checkInTime?: string, expectedCheckOutTime?: string, remark?: string) => {
    return await request.put({ url: '/fabaosi/accommodation/room-business/check-in', params: { bedId, residentId, residentName, checkInTime, expectedCheckOutTime, remark } })
  },

  // 退订操作
  cancelReservation: async (bedId: number) => {
    return await request.put({ url: '/fabaosi/accommodation/room-business/cancel-reservation', params: { bedId } })
  },

  // 已预订房入住
  reservedCheckIn: async (bedId: number) => {
    return await request.put({ url: '/fabaosi/accommodation/room-business/reserved-check-in', params: { bedId } })
  },

  // 查询空闲床位（用于预定），excludeResidentId 为该人员自己的预定不视为冲突
  getAvailableBeds: async (startDate: string, endDate: string, gender?: string, excludeResidentId?: number) => {
    return await request.get({ 
      url: '/fabaosi/accommodation/room-business/available-beds', 
      params: { startDate, endDate, gender, excludeResidentId } 
    })
  },

  // 预定床位
  reserveBed: async (data: {
    bedId: number
    startDate: string
    endDate: string
    residentName?: string
    residentGender: string
    remark?: string
  }) => {
    return await request.post({ url: '/fabaosi/accommodation/room-business/reserve', params: data })
  },

  // 手动执行快照刷新
  generateSnapshot: async () => {
    return await request.put({ url: '/fabaosi/accommodation/room-business/generate-snapshot' })
  },

  // 实时导出住宿明细Excel
  exportAccommodationDetail: async () => {
    return await request.download({ url: '/fabaosi/accommodation/room-business/export-excel' })
  },

  // 导出住宿人员Excel
  exportResidents: async () => {
    return await request.download({ url: '/fabaosi/accommodation/room-business/export-residents' })
  },

  // 按人员类别获取在住人员列表
  getResidentsByCategory: async (categoryType: string) => {
    return await request.get({ url: '/fabaosi/accommodation/room-business/residents-by-category', params: { categoryType } })
  }
}
