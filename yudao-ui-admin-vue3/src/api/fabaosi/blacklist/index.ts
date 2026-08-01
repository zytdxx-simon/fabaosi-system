import request from '@/config/axios'

// 黑名单VO
export interface BlacklistVO {
  id: number
  name: string
  phone?: string
  reason?: string
  submissionId?: number
  activityId: string
  activityName?: string
  blacklistType: string
  blacklistTypeText?: string
  bizType?: string
  sourceTypeText?: string
  creator?: string
  creatorName?: string
  createTime: string
}

// 黑名单分页请求VO
export interface BlacklistPageReqVO {
  pageNo: number
  pageSize: number
  name?: string
  phone?: string
  activityId?: string
  blacklistType?: string
  bizType?: string
}

// 黑名单创建请求VO
export interface BlacklistCreateReqVO {
  name: string
  phone?: string
  reason?: string
  activityId: string
  blacklistType: string
  bizType?: string
}

// 黑名单更新请求VO
export interface BlacklistUpdateReqVO {
  id: number
  name: string
  phone?: string
  reason?: string
  activityId: string
  blacklistType: string
  bizType?: string
}

// 黑名单 API
export const BlacklistApi = {
  // 查询黑名单分页
  getBlacklistPage: async (data: BlacklistPageReqVO) => {
    return await request.post({ url: '/fabaosi/blacklist/page', data })
  },

  // 创建黑名单
  createBlacklist: async (data: BlacklistCreateReqVO) => {
    return await request.post({ url: '/fabaosi/blacklist/create', data })
  },

  // 更新黑名单
  updateBlacklist: async (data: BlacklistUpdateReqVO) => {
    return await request.put({ url: '/fabaosi/blacklist/update', data })
  },

  // 删除黑名单
  deleteBlacklist: async (id: number) => {
    return await request.delete({ url: '/fabaosi/blacklist/delete?id=' + id })
  }
}
