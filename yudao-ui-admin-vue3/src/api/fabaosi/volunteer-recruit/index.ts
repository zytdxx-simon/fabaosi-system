import request from '@/config/axios'

export interface VolunteerRecruitVO {
  id?: number
  title: string
  author?: string
  publishTime: string
  department?: string
  content?: string
  formId?: number
  formName?: string
  volunteerType: string
  createTime?: string
}

export interface VolunteerRecruitPageReqVO {
  pageNo: number
  pageSize: number
  title?: string
  volunteerType?: string
  department?: string
  author?: string
}

// 志工招募 API
export const VolunteerRecruitApi = {
  // 查询志工招募分页
  getVolunteerRecruitPage: async (params: VolunteerRecruitPageReqVO) => {
    return await request.get({ url: '/fabaosi/volunteer-recruit/page', params })
  },

  // 查询志工招募详情
  getVolunteerRecruit: async (id: number) => {
    return await request.get({ url: `/fabaosi/volunteer-recruit/get?id=${id}` })
  },

  // 新增志工招募
  createVolunteerRecruit: async (data: VolunteerRecruitVO) => {
    return await request.post({ url: '/fabaosi/volunteer-recruit/create', data })
  },

  // 修改志工招募
  updateVolunteerRecruit: async (data: VolunteerRecruitVO) => {
    return await request.put({ url: '/fabaosi/volunteer-recruit/update', data })
  },

  // 删除志工招募
  deleteVolunteerRecruit: async (id: number) => {
    return await request.delete({ url: `/fabaosi/volunteer-recruit/delete?id=${id}` })
  },

  // 批量删除志工招募
  deleteVolunteerRecruitList: async (ids: number[]) => {
    return await request.delete({ url: '/fabaosi/volunteer-recruit/delete-list', params: { ids } })
  }
}
