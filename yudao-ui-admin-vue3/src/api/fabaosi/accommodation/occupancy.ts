import request from '@/config/axios'

export interface BedOccupancyVO {
  id?: number
  bedId: number
  bedDesc?: string
  residentId: number
  residentName?: string
  sourceType?: string
  checkInTime?: Date
  checkOutTime?: Date
  status?: number
  remark?: string
  createTime?: Date
}

export const BedOccupancyApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/occupancy/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/occupancy/get?id=' + id })
  },
  create: async (data: BedOccupancyVO) => {
    return await request.post({ url: '/fabaosi/accommodation/occupancy/create', data })
  },
  update: async (data: BedOccupancyVO) => {
    return await request.put({ url: '/fabaosi/accommodation/occupancy/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/occupancy/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/accommodation/occupancy/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/occupancy/export-excel', params })
  },
  getListByBedId: async (bedId: number) => {
    return await request.get({ url: '/fabaosi/accommodation/occupancy/list-by-bed-id?bedId=' + bedId })
  },
  getListByResidentId: async (residentId: number) => {
    return await request.get({ url: '/fabaosi/accommodation/occupancy/list-by-resident-id?residentId=' + residentId })
  },
  temporaryLeave: async (id: number) => {
    return await request.put({ url: '/fabaosi/accommodation/occupancy/temporary-leave?id=' + id })
  },
  // 查询可调换的床位列表
  getSwapAvailableBeds: async (occupancyId: number) => {
    return await request.get({ url: '/fabaosi/accommodation/occupancy/swap-available-beds?occupancyId=' + occupancyId })
  },
  // 调换床位
  swapBed: async (occupancyId: number, targetBedId: number) => {
    return await request.put({ url: '/fabaosi/accommodation/occupancy/swap-bed', params: { occupancyId, targetBedId } })
  }
}
