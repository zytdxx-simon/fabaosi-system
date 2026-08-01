import request from '@/config/axios'

// 物资入库 VO
export interface MaterialInboundVO {
  id: number // 入库编号
  materialName: string // 物资名称
  materialCode: string // 物资编码
  specification: string // 规格型号
  unit: string // 单位（箱/桶/瓶/斤/件）
  quantity: number // 入库数量
  purchasePrice: number // 采购单价（元）
  suggestedPrice: number // 建议售价（元）
  warningStock: number // 警戒库存
  categoryId: number // 所属分类ID
  categoryName: string // 分类名称
  isForSale: number // 是否售卖（0否 1是）
  storageRoom: string // 存放库房
  shelfLife: number // 保质期（天）
  stockQuantity: number // 当前库存数量
  reversed: number // 是否已红冲（0否 1是）
  remark: string // 备注
  createTime: string // 创建时间
}

// 物资入库分页查询参数
export interface MaterialInboundPageReqVO {
  pageNo: number
  pageSize: number
  materialName?: string
  categoryId?: number
  isForSale?: number
}

// 物资入库保存参数
export interface MaterialInboundSaveReqVO {
  id?: number
  materialName: string
  materialCode?: string
  specification?: string
  unit: string
  quantity?: number
  purchasePrice?: number
  suggestedPrice?: number
  warningStock: number
  categoryId?: number
  isForSale: number
  storageRoom?: string
  shelfLife?: number
  remark?: string
}

// 物资入库变更参数
export interface MaterialInboundChangeVO {
  id: number // 入库编号
  afterStock: number // 修改后库存
  specification?: string // 规格型号
  remark: string // 变更原因
}

// 物资入库变更记录
export interface MaterialInboundChangeRecordVO {
  id: number
  modifierId: number // 修改人ID
  modifierName: string // 修改人姓名
  modifyTime: string // 修改时间
  beforeStock: number // 修改前库存
  afterStock: number // 修改后库存
  remark: string // 变更原因
}

// 物资入库 API
export const MaterialInboundApi = {
  // 查询物资入库分页
  getMaterialInboundPage: async (params: MaterialInboundPageReqVO) => {
    return await request.get({ url: `/fabaosi/material-inbound/page`, params })
  },

  // 查询物资入库详情
  getMaterialInbound: async (id: number) => {
    return await request.get({ url: `/fabaosi/material-inbound/get?id=` + id })
  },

  // 新增物资入库
  createMaterialInbound: async (data: MaterialInboundSaveReqVO) => {
    return await request.post({ url: `/fabaosi/material-inbound/create`, data })
  },

  // 修改物资入库
  updateMaterialInbound: async (data: MaterialInboundSaveReqVO) => {
    return await request.put({ url: `/fabaosi/material-inbound/update`, data })
  },

  // 删除物资入库
  deleteMaterialInbound: async (id: number) => {
    return await request.delete({ url: `/fabaosi/material-inbound/delete?id=` + id })
  },

  // 根据物资名称查询有库存的库房列表
  getStockListByMaterialName: async (materialName: string) => {
    return await request.get({ url: `/fabaosi/material-inbound/stock-list`, params: { materialName } })
  },

  // 红冲物资入库
  reverseMaterialInbound: async (id: number) => {
    return await request.put({ url: `/fabaosi/material-inbound/reverse`, params: { id } })
  },

  // 变更物资库存
  changeMaterialInbound: async (data: MaterialInboundChangeVO) => {
    return await request.put({ url: `/fabaosi/material-inbound/change`, data })
  },

  // 查询物资变更记录
  getChangeHistory: async (id: number) => {
    return await request.get({ url: `/fabaosi/material-inbound/change-history`, params: { id } })
  },

  // 按库房名称查询物资清单
  getMaterialListByWarehouse: async (warehouseName: string) => {
    return await request.get({ url: `/fabaosi/material-inbound/warehouse-list`, params: { warehouseName } })
  }
}
