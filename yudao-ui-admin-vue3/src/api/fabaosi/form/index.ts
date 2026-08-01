import request from '@/config/axios'

export interface FormVO {
  id?: number
  name: string
  formType?: string
  remark?: string
  status: number
  creator?: string
  createTime?: Date
}

export interface FormFieldItemVO {
  fieldDefId: number
  labelOverride?: string
  required: boolean
  colSpan: number
  sort: number
  defaultValueOverride?: string
  placeholder?: string
}

export interface FormSaveVO extends FormVO {
  fields: FormFieldItemVO[]
}

export interface FormDetailFieldVO {
  id: number
  fieldDefId: number
  fieldCode: string
  label: string
  widgetType: string
  dataType: string
  optionSource?: string
  optionDictType?: string
  optionItems?: string
  placeholder?: string
  defaultValue?: string
  maxLength?: number
  minValue?: number
  maxValue?: number
  required: boolean
  colSpan: number
  sort: number
  uniqueKey?: string
}

export interface FormDetailVO extends FormVO {
  fields: FormDetailFieldVO[]
}

export const FormApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/form/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/form/get?id=' + id })
  },
  detail: async (id: number): Promise<FormDetailVO> => {
    return await request.get({ url: '/fabaosi/form/detail?id=' + id })
  },
  create: async (data: FormSaveVO) => {
    return await request.post({ url: '/fabaosi/form/create', data })
  },
  update: async (data: FormSaveVO) => {
    return await request.put({ url: '/fabaosi/form/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/form/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/form/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/form/export-excel', params })
  }
}
