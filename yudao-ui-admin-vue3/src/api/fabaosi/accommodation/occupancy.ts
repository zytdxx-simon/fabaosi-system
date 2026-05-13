import request from '@/config/axios'

export interface BedOccupancyVO {
  id?: number
  bedId: number
  bedDesc?: string
  residentId: number
  residentName?: string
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
  }
}
