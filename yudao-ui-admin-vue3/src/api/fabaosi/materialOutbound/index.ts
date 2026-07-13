import request from '@/config/axios'

// 物资出库 VO
export interface MaterialOutboundVO {
  id: number // 出库编号
  outboundType: number // 出库类型（1内部领用 2对外销售）
  materialId: number // 物资ID
  materialName: string // 物资名称
  specification: string // 规格型号
  unit: string // 单位（箱/桶/瓶/斤/件）
  quantity: number // 出库数量
  receiverName: string // 领用人/购买人
  deptId: number // 领用部门ID
  purpose: string // 用途
  salePrice: number // 销售单价
  purchasePrice: number // 采购单价
  saleAmount: number // 销售金额
  warehouseId: number // 存放库房ID
  warehouseName: string // 存放库房名称
  remark: string // 备注
  outboundTime: string // 出库时间
  createTime: string // 创建时间
}

// 物资出库分页查询参数
export interface MaterialOutboundPageReqVO {
  pageNo: number
  pageSize: number
  outboundType?: number
  materialName?: string
  receiverName?: string
}

// 物资出库保存参数
export interface MaterialOutboundSaveReqVO {
  id?: number
  outboundType: number
  materialId?: number
  materialName: string
  specification?: string
  unit: string
  quantity: number
  receiverName?: string
  deptId?: number
  purpose?: string
  salePrice?: number
  purchasePrice?: number
  saleAmount?: number
  warehouseId?: number
  remark?: string
  outboundTime?: string
}

// 物资出库 API
export const MaterialOutboundApi = {
  // 查询物资出库分页
  getMaterialOutboundPage: async (params: MaterialOutboundPageReqVO) => {
    return await request.get({ url: `/fabaosi/material-outbound/page`, params })
  },

  // 查询物资出库详情
  getMaterialOutbound: async (id: number) => {
    return await request.get({ url: `/fabaosi/material-outbound/get?id=` + id })
  },

  // 新增物资出库
  createMaterialOutbound: async (data: MaterialOutboundSaveReqVO) => {
    return await request.post({ url: `/fabaosi/material-outbound/create`, data })
  },

  // 修改物资出库
  updateMaterialOutbound: async (data: MaterialOutboundSaveReqVO) => {
    return await request.put({ url: `/fabaosi/material-outbound/update`, data })
  },

  // 删除物资出库
  deleteMaterialOutbound: async (id: number) => {
    return await request.delete({ url: `/fabaosi/material-outbound/delete?id=` + id })
  }
}
