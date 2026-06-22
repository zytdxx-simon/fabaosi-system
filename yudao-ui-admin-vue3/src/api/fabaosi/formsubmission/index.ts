import request from '@/config/axios'

// 字段值
export interface FieldValueVO {
  fieldCode: string
  value: string
}

// 表单提交请求VO
export interface FormSubmissionSubmitReqVO {
  formId: number
  bizType?: string
  bizId?: number
  values: FieldValueVO[]
}

// 管理后台手动添加报名请求VO
export interface FormSubmissionAdminSubmitReqVO {
  formId: number
  bizType?: string
  bizId?: number
  values: FieldValueVO[]
  status?: number  // 默认审核通过=1
}

// 表单提交 API
export const FormSubmissionApi = {
  // 提交表单
  submit: async (data: FormSubmissionSubmitReqVO) => {
    return await request.post({ url: '/fabaosi/form-submission/submit', data })
  },

  // 检查姓名是否已报名
  checkDuplicate: async (formId: number, bizType: string, bizId: number, name: string) => {
    return await request.get({ 
      url: '/fabaosi/form-submission/check-duplicate',
      params: { formId, bizType, bizId, name }
    })
  },

  // 更新报名状态
  updateStatus: async (data: {
    id: number
    status: number
    reason?: string
    remark?: string
    addToBlacklist?: boolean
    blacklistType?: string
  }) => {
    return await request.put({ 
      url: '/fabaosi/form-submission/update-status',
      data
    })
  },

  // 批量更新报名状态
  batchUpdateStatus: async (data: {
    ids: number[]
    status: number
    reason?: string
    addToBlacklist?: boolean
    blacklistType?: string  // this_activity-当前活动，all_activity-所有活动
  }) => {
    return await request.put({ 
      url: '/fabaosi/form-submission/batch-update-status',
      data
    })
  },

  // 获取提交详情
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/form-submission/get?id=' + id })
  },

  // 删除提交
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/form-submission/delete?id=' + id })
  },

  // 分页查询
  getPage: async (data: any) => {
    return await request.post({ url: '/fabaosi/form-submission/page', data })
  },

  // 导出Excel
  exportExcel: async (data: any) => {
    return await request.download({ url: '/fabaosi/form-submission/export-excel', method: 'POST', data })
  },

  // 管理后台手动添加报名
  adminSubmit: async (data: FormSubmissionAdminSubmitReqVO) => {
    return await request.post({ url: '/fabaosi/form-submission/admin-submit', data })
  },

  // 下载导入模板
  downloadTemplate: async (formId: number) => {
    return await request.download({ url: '/fabaosi/form-submission/download-template', method: 'GET', params: { formId } })
  },

  // 导入Excel
  importExcel: async (file: File, formId: number, bizType: string, bizId: number) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('formId', String(formId))
    formData.append('bizType', bizType)
    formData.append('bizId', String(bizId))
    return await request.post({ url: '/fabaosi/form-submission/import-excel', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
  },

  // 更新报名字段值
  updateFieldValue: async (submissionId: number, fieldCode: string, value: string) => {
    return await request.put({ 
      url: '/fabaosi/form-submission/update-field-value',
      params: { submissionId, fieldCode, value }
    })
  }
}
