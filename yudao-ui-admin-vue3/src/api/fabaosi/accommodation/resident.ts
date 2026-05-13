import request from '@/config/axios'

export interface ResidentVO {
  id?: number
  name: string
  gender?: number
  age?: number
  idCard?: string
  category?: number
  phone?: string
  sourceType?: number
  sourceSubmissionId?: number
  currentBedId?: number
  currentBedDesc?: string
  remark?: string
  createTime?: Date
}

export const ResidentApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/accommodation/resident/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/accommodation/resident/get?id=' + id })
  },
  create: async (data: ResidentVO) => {
    return await request.post({ url: '/fabaosi/accommodation/resident/create', data })
  },
  update: async (data: ResidentVO) => {
    return await request.put({ url: '/fabaosi/accommodation/resident/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/accommodation/resident/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/accommodation/resident/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/accommodation/resident/export-excel', params })
  }
}
