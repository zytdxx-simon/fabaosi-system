import request from '@/config/axios'

export interface MessageVO {
  id?: number
  title: string
  messageType?: string
  content?: string
  sendTarget?: string
  activityId?: number
  activityTitle?: string
  recipientCount?: number
  recipientDesc?: string
  createTime?: string
}

export interface MessageCreateReqVO {
  title: string
  messageType: string
  content: string
  sendTarget: string
  activityId?: number
  selectedUserIds?: number[]
}

export interface MessageUpdateReqVO {
  id: number
  title: string
  messageType: string
  content: string
}

export interface MessagePageReqVO {
  pageNo: number
  pageSize: number
  title?: string
  messageType?: string
  sendTarget?: string
  createTime?: string[]
}

// 消息管理 API
export const MessageApi = {
  // 查询消息分页
  getPage: async (params: MessagePageReqVO) => {
    return await request.get({ url: '/fabaosi/message/page', params })
  },

  // 查询消息详情
  get: async (id: number) => {
    return await request.get({ url: `/fabaosi/message/get?id=${id}` })
  },

  // 创建并发送消息
  create: async (data: MessageCreateReqVO) => {
    return await request.post({ url: '/fabaosi/message/create', data })
  },

  // 更新消息
  update: async (data: MessageUpdateReqVO) => {
    return await request.put({ url: '/fabaosi/message/update', data })
  },

  // 删除消息
  delete: async (id: number) => {
    return await request.delete({ url: `/fabaosi/message/delete?id=${id}` })
  }
}
