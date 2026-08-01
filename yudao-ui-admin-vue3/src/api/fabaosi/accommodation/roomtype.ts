import request from '@/config/axios'

export interface RoomTypeVO {
  id?: number
  name: string
  gender?: string  // 性别限制：MAN-男 WOMAN-女 NOLIMIT-不限
  sort?: number
  status?: number  // 状态：0-启用 1-停用
  remark?: string
  createTime?: Date
}

export const RoomTypeApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/room-type/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/room-type/get?id=' + id })
  },
  create: async (data: RoomTypeVO) => {
    return await request.post({ url: '/fabaosi/accommodation/room-type/create', data })
  },
  update: async (data: RoomTypeVO) => {
    return await request.put({ url: '/fabaosi/accommodation/room-type/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/room-type/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/accommodation/room-type/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/room-type/export-excel', params })
  }
}
