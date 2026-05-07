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

// 表单提交 API
export const FormSubmissionApi = {
  // 提交表单
  submit: async (data: FormSubmissionSubmitReqVO) => {
    return await request.post({ url: '/fabaosi/form-submission/submit', data })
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
    return await request.download({ url: '/fabaosi/form-submission/export-excel', data })
  }
}
