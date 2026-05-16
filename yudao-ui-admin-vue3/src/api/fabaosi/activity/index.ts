import request from '@/config/axios'

// 活动 VO
export interface ActivityVO {
  id: number | undefined
  title: string
  author?: string
  coverImage?: string
  description: string
  graphicContent: string
  introduction: string
  participantCount: number | undefined
  requirements: string
  needAccommodation: boolean
  accommodationFormId?: number | undefined
  hasRegistrationForm?: boolean
  registrationFormId: number | undefined
  activityType?: string
  startTime?: string
  endTime?: string
  location?: string
  status?: string
  createTime?: Date
}

// 活动 API
export const ActivityApi = {
  // 查询活动分页
  getActivityPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/activity/page', params })
  },

  // 查询活动详情
  getActivity: async (id: number) => {
    return await request.get({ url: '/fabaosi/activity/get?id=' + id })
  },

  // 新增活动
  createActivity: async (data: ActivityVO) => {
    return await request.post({ url: '/fabaosi/activity/create', data })
  },

  // 修改活动
  updateActivity: async (data: ActivityVO) => {
    return await request.put({ url: '/fabaosi/activity/update', data })
  },

  // 删除活动
  deleteActivity: async (id: number) => {
    return await request.delete({ url: '/fabaosi/activity/delete?id=' + id })
  },

  // 批量删除活动
  deleteActivityList: async (ids: number[]) => {
    return await request.delete({ url: '/fabaosi/activity/delete-list', params: { ids: ids.join(',') } })
  },

  // 导出活动 Excel
  exportActivity: async (params: any) => {
    return await request.download({ url: '/fabaosi/activity/export-excel', params })
  }
}
