import request from '@/config/axios'

export interface FieldFilterVO {
  fieldCode: string
  op?: string // EQ / LIKE / GE / LE / BETWEEN
  value?: string
  value2?: string
}

export interface FormSubmissionPageReqVO {
  pageNo: number
  pageSize: number
  formId: number
  bizType?: string
  bizId?: number
  submitterUserId?: number
  submitTime?: string[]
  fieldFilters?: FieldFilterVO[]
}

export interface FieldValueVO {
  fieldCode: string
  value?: string
}

export interface SubmitReqVO {
  formId: number
  bizType?: string
  bizId?: number
  values: FieldValueVO[]
}

export interface FormSubmissionVO {
  id: number
  formId: number
  bizType?: string
  bizId?: number
  submitterUserId?: number
  submitTime: string
  values: any[]
  valueMap: Record<string, any>
}

export const FormSubmissionApi = {
  submit: async (data: SubmitReqVO) => {
    return await request.post({ url: '/fabaosi/form-submission/submit', data })
  },
  get: async (id: number): Promise<FormSubmissionVO> => {
    return await request.get({ url: '/fabaosi/form-submission/get?id=' + id })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/form-submission/delete?id=' + id })
  },
  page: async (data: FormSubmissionPageReqVO) => {
    return await request.post({ url: '/fabaosi/form-submission/page', data })
  },
  exportExcel: async (data: FormSubmissionPageReqVO) => {
    return await request.download({ url: '/fabaosi/form-submission/export-excel', method: 'POST', data })
  }
}
