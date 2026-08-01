import request from '@/config/axios'

export interface AppUserVO {
  id: number
  name: string
  mobile: string
  nickname: string
  avatar: string
  gender: string
  birthday: string
  education: string
  address: string
  buddhistExperience: string
  auditStatus: string
  auditStatusText: string
  status: number
  statusText: string
  registerIp: string
  registerSource: string
  registerTime: any
  lastLoginTime: any
  createTime: any
}

export interface AppUserPageReqVO extends PageParam {
  name?: string
  mobile?: string
  auditStatus?: string
  status?: number
  registerTime?: string[]
}

export interface AppUserAuditReqVO {
  userId: number
  auditStatus: string
  auditRemark?: string
}

export interface AppUserResetPasswordReqVO {
  userId: number
  newPassword: string
}

// 查询用户分页列表
export const getAppUserPage = (params: AppUserPageReqVO) => {
  return request.get({ url: '/fabaosi/app-user/page', params })
}

// 审核用户
export const auditUser = (data: AppUserAuditReqVO) => {
  return request.put({ url: '/fabaosi/app-user/audit', data })
}

// 禁用用户
export const disableUser = (userId: number) => {
  return request.put({ url: '/fabaosi/app-user/disable', params: { userId } })
}

// 恢复用户
export const enableUser = (userId: number) => {
  return request.put({ url: '/fabaosi/app-user/enable', params: { userId } })
}

// 重置用户密码
export const resetUserPassword = (data: AppUserResetPasswordReqVO) => {
  return request.put({ url: '/fabaosi/app-user/reset-password', data })
}

// 导出用户列表
export const exportUsers = (params: AppUserPageReqVO) => {
  return request.download({ url: '/fabaosi/app-user/export', params })
}
