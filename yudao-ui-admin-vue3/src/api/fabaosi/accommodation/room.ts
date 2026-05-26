import request from '@/config/axios'

export interface RoomVO {
  id?: number
  unitId: number
  roomNo: string
  gender: string  // 性别限制：MAN-男 WOMAN-女 NOLIMIT-不限
  sort?: number
  status?: number
  createTime?: Date
}

export const RoomApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/room/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/room/get?id=' + id })
  },
  create: async (data: RoomVO) => {
    return await request.post({ url: '/fabaosi/accommodation/room/create', data })
  },
  update: async (data: RoomVO) => {
    return await request.put({ url: '/fabaosi/accommodation/room/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/room/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/accommodation/room/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/room/export-excel', params })
  },
  getListByUnitId: async (unitId: number) => {
    return await request.get({ url: '/fabaosi/accommodation/room/list-by-unit-id?unitId=' + unitId })
  }
}
