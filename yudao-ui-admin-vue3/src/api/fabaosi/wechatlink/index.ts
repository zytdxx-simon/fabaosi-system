import request from '@/config/axios'

// 公众号链接 VO
export interface WechatLinkVO {
  id?: number
  name: string
  url: string
  params?: string
  remark?: string
  status: number
  createTime?: Date
}

export const WechatLinkApi = {
  // 查询公众号链接分页
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/wechat-link/page', params })
  },

  // 查询公众号链接详情
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/wechat-link/get?id=' + id })
  },

  // 新增公众号链接
  create: async (data: WechatLinkVO) => {
    return await request.post({ url: '/fabaosi/wechat-link/create', data })
  },

  // 修改公众号链接
  update: async (data: WechatLinkVO) => {
    return await request.put({ url: '/fabaosi/wechat-link/update', data })
  },

  // 删除公众号链接
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/wechat-link/delete?id=' + id })
  },

  // 批量删除公众号链接
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/wechat-link/delete-list',
      params: { ids: ids.join(',') }
    })
  },

  // 导出公众号链接 Excel
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/wechat-link/export-excel', params })
  }
}
