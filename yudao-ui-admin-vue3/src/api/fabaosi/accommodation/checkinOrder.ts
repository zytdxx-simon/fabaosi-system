import request from '@/config/axios'

// 操作流水VO
export interface CheckinOrderLogVO {
  id: number
  orderId: number
  operation: string
  operationName: string
  operatorName: string
  operateTime: string
  detail: string
}

// 入住订单VO
export interface CheckinOrderVO {
  id: number
  orderNo: string
  residentName: string
  residentId?: number
  phone: string
  bedId: number
  bedDesc: string
  checkInDate: string
  expectedCheckOutDate: string
  actualCheckOutDate: string
  occupantCount: number
  status: string
  statusName: string
  occupancyStatus?: number
  bedStatus?: string
  remark: string
  roomTypeId: number
  buildingId: number
  createTime: string
  logs?: CheckinOrderLogVO[]
}

// 分页查询参数
export interface CheckinOrderPageReqVO {
  pageNo: number
  pageSize: number
  status?: string
  residentName?: string
  bedDescKeyword?: string
  buildingId?: number
  roomTypeId?: number
  checkInDate?: string[]
  createTime?: string[]
}

// 保存参数
export interface CheckinOrderSaveReqVO {
  id?: number
  residentName: string
  residentId?: number
  gender?: string
  phone?: string
  bedId?: number
  bedDesc?: string
  checkInDate?: string
  expectedCheckOutDate?: string
  occupantCount?: number
  roomTypeId?: number
  buildingId?: number
  remark?: string
  confirmCheckInTime?: string
  checkOutTime?: string
  cancelReason?: string
}

export const CheckinOrderApi = {
  // 新增预定
  createReservation: async (data: CheckinOrderSaveReqVO): Promise<number> => {
    return await request.post({ url: '/fabaosi/accommodation/checkin-order/create-reservation', data })
  },

  // 直接入住
  directCheckIn: async (data: CheckinOrderSaveReqVO): Promise<number> => {
    return await request.post({ url: '/fabaosi/accommodation/checkin-order/direct-check-in', data })
  },

  // 确认入住
  confirmCheckIn: async (id: number, data: CheckinOrderSaveReqVO) => {
    return await request.put({ url: '/fabaosi/accommodation/checkin-order/confirm-check-in', params: { id }, data })
  },

  // 退订
  cancelOrder: async (id: number, cancelReason?: string) => {
    return await request.put({ url: '/fabaosi/accommodation/checkin-order/cancel', params: { id, cancelReason } })
  },

  // 退房
  checkOut: async (id: number, data: CheckinOrderSaveReqVO) => {
    return await request.put({ url: '/fabaosi/accommodation/checkin-order/check-out', params: { id }, data })
  },

  // 标记已打扫
  markCleaned: async (id: number) => {
    return await request.put({ url: '/fabaosi/accommodation/checkin-order/mark-cleaned', params: { id } })
  },

  // 编辑订单
  update: async (data: CheckinOrderSaveReqVO) => {
    return await request.put({ url: '/fabaosi/accommodation/checkin-order/update', data })
  },

  // 删除已退房订单
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/checkin-order/delete', params: { id } })
  },

  // 查询床位的活跃预定订单
  getBedReservation: async (bedId: number): Promise<CheckinOrderVO | null> => {
    return await request.get({ url: '/fabaosi/accommodation/checkin-order/get-bed-reservation', params: { bedId } })
  },

  // 获取订单详情
  getDetail: async (id: number): Promise<CheckinOrderVO> => {
    return await request.get({ url: '/fabaosi/accommodation/checkin-order/get', params: { id } })
  },

  // 分页列表
  getPage: async (params: CheckinOrderPageReqVO): Promise<{ list: CheckinOrderVO[]; total: number }> => {
    return await request.get({ url: '/fabaosi/accommodation/checkin-order/page', params })
  },

  // 导出Excel
  exportExcel: async (params: CheckinOrderPageReqVO) => {
    return await request.download({ url: '/fabaosi/accommodation/checkin-order/export-excel', params })
  },

  // 暂时离寺
  temporaryLeave: async (id: number) => {
    return await request.put({ url: '/fabaosi/accommodation/checkin-order/temporary-leave', params: { id } })
  },

  // 返回寺庙
  returnFromLeave: async (id: number) => {
    return await request.put({ url: '/fabaosi/accommodation/checkin-order/return-from-leave', params: { id } })
  },

  // 查询可调换的床位列表
  getSwapAvailableBeds: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/checkin-order/swap-available-beds', params: { id } })
  },

  // 调换床位
  swapBed: async (id: number, targetBedId: number) => {
    return await request.put({ url: '/fabaosi/accommodation/checkin-order/swap-bed', params: { id, targetBedId } })
  },

  // 批量导入入住人员
  batchImport: async (file: File): Promise<string> => {
    const formData = new FormData()
    formData.append('file', file)
    return await request.post({ url: '/fabaosi/accommodation/checkin-order/batch-import', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
  },

  // 获取有床位分配的活跃住宿人员列表（用于消息发送目标筛选）
  getActiveOccupants: async (): Promise<CheckinOrderVO[]> => {
    return await request.get({ url: '/fabaosi/accommodation/checkin-order/active-occupants' })
  }
}
