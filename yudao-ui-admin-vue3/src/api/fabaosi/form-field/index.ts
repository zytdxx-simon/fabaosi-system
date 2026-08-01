import request from '@/config/axios'

// 基础字段定义 VO
export interface FormFieldDefVO {
  id?: number
  fieldCode: string
  label: string
  widgetType: string // INPUT/NUMBER/DATE/DATETIME/SELECT/RADIO/CHECKBOX/TEXTAREA/EDITOR
  dataType?: string  // STRING/NUMBER/DATE/TEXT
  optionSource?: string // MANUAL / DICT
  optionDictType?: string
  optionItems?: string  // JSON: [{label,value}]
  placeholder?: string
  defaultValue?: string
  maxLength?: number
  minValue?: number
  maxValue?: number
  sort?: number
  status: number       // 0 启用 / 1 停��
  remark?: string
  createTime?: Date
}

export const FormFieldDefApi = {
  getPage: async (params: any) => {
    return await request.get({ url: '/fabaosi/form-field/page', params })
  },
  get: async (id: number) => {
    return await request.get({ url: '/fabaosi/form-field/get?id=' + id })
  },
  listEnabled: async (): Promise<FormFieldDefVO[]> => {
    return await request.get({ url: '/fabaosi/form-field/list-enabled' })
  },
  create: async (data: FormFieldDefVO) => {
    return await request.post({ url: '/fabaosi/form-field/create', data })
  },
  update: async (data: FormFieldDefVO) => {
    return await request.put({ url: '/fabaosi/form-field/update', data })
  },
  delete: async (id: number) => {
    return await request.delete({ url: '/fabaosi/form-field/delete?id=' + id })
  },
  deleteList: async (ids: number[]) => {
    return await request.delete({
      url: '/fabaosi/form-field/delete-list',
      params: { ids: ids.join(',') }
    })
  },
  export: async (params: any) => {
    return await request.download({ url: '/fabaosi/form-field/export-excel', params })
  }
}
