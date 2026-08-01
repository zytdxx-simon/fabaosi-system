import request from '@/config/axios'

// 物资信息 VO
export interface MaterialInfoVO {
  id: number // 物资编号
  materialCode: string // 物资编码
  materialName: string // 物资名称
  categoryId: number // 所属分类ID
  categoryName: string // 分类名称
  unit: string // 单位
  specification: string // 规格型号
}

// 物资信息 API
export const MaterialInfoApi = {
  // 根据物资名称模糊查询物资信息列表（最多200条）
  getMaterialInfoListByName: async (materialName: string) => {
    return await request.get({ url: `/fabaosi/material-info/list-by-name`, params: { materialName } })
  },

  // 根据物资编码查询物资信息
  getMaterialInfoByCode: async (materialCode: string) => {
    return await request.get({ url: `/fabaosi/material-info/get-by-code`, params: { materialCode } })
  }
}
