import request from '@/config/axios'

export interface BedVO {
  id?: number
  roomId: number
  parentType?: string  // BUILDING-楼栋 UNIT-单元 ROOM-房间
  parentId?: number
  bedNo: string
  position?: string  // LOWER-下铺 MIDDLE-中铺 UPPER-上铺 DEFAULT-默认
  status?: string    // VACANT-空闲 OCCUPIED-已入住 DISABLED-停用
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
  }
}
