import request from '@/config/axios'

export interface UnitVO {
  id?: number
  buildingId: number
  name: string
  gender: string  // 性别限制：MAN-男 WOMAN-女 NOLIMIT-不限
  sort?: number
  status?: number
  createTime?: Date
}

export const UnitApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/unit/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/unit/get?id=' + id })
  },
  create: async (data: UnitVO) => {
    return await request.post({ url: '/fabaosi/accommodation/unit/create', data })
  },
  update: async (data: UnitVO) => {
    return await request.put({ url: '/fabaosi/accommodation/unit/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/unit/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/accommodation/unit/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/unit/export-excel', params })
  },
  getListByBuildingId: async (buildingId: number) => {
    return await request.get({ url: '/fabaosi/accommodation/unit/list-by-building-id?buildingId=' + buildingId })
  }
}
