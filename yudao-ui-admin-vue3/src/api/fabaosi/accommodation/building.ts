import request from '@/config/axios'

export interface BuildingVO {
  id?: number
  roomTypeId: number
  name: string
  gender: string  // 性别限制：MAN-男 WOMAN-女 NOLIMIT-不限
  sort?: number
  status?: number
  createTime?: Date
}

export const BuildingApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/building/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/building/get?id=' + id })
  },
  create: async (data: BuildingVO) => {
    return await request.post({ url: '/fabaosi/accommodation/building/create', data })
  },
  update: async (data: BuildingVO) => {
    return await request.put({ url: '/fabaosi/accommodation/building/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/building/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/accommodation/building/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/building/export-excel', params })
  },
  getListByRoomTypeId: async (roomTypeId: number) => {
    return await request.get({ url: '/fabaosi/accommodation/building/list-by-room-type-id?roomTypeId=' + roomTypeId })
  }
}
