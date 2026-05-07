import request from '@/config/axios'

// 活动 VO
export interface MobileActivityVO {
  id: number
  title: string
  author?: string
  coverImage?: string
  description?: string
  graphicContent?: string
  introduction?: string
  participantCount?: number
  requirements?: string
  needAccommodation?: boolean
  hasRegistrationForm?: boolean
  registrationFormId?: number
  createTime?: string
}

// 移动端活动 API（公开接口，无需登录）
export const MobileActivityApi = {
  // 获取公开活动列表（无需登录）
  getPublicList: async (params: any) => {
    return await request.get({ 
      url: '/fabaosi/mobile-activity/public/list', 
      params 
    })
  },

  // 获取公开活动详情（无需登录）
  getPublicDetail: async (id: number) => {
    return await request.get({ 
      url: `/fabaosi/mobile-activity/public/detail?id=${id}` 
    })
  }
}
