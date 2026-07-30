import request from '@/config/axios'

// 库房资产 VO
export interface WarehouseAssetVO {
  id: number // 资产编号（自增序号）
  warehouseId: number // 所属库房ID
  warehouseName: string // 所在库房名称
  categoryId: number // 资产类别ID
  categoryName: string // 资产类别名称
  materialCode: string // 资产编号
  materialName: string // 资产名称
  specification: string // 规格/型号
  unitPrice: number // 单价
  quantity: number // 数量
  purchaseDate: string // 购入日期
  userName: string // 使用人
  remark: string // 备注
  createTime: string // 创建时间
}

// 库房资产分页查询参数
export interface WarehouseAssetPageReqVO {
  pageNo: number
  pageSize: number
  warehouseId?: number
  categoryId?: number
  materialName?: string
  userName?: string
  purchaseDateStart?: string
  purchaseDateEnd?: string
}

// 库房资产保存参数
export interface WarehouseAssetSaveReqVO {
  id?: number
  warehouseId: number
  categoryId?: number
  categoryName?: string
  materialCode?: string
  materialName: string
  specification?: string
  unitPrice?: number
  quantity?: number
  purchaseDate?: string
  userName?: string
  remark?: string
}

// 库房资产变更参数
export interface WarehouseAssetChangeReqVO {
  id: number
  changeType: string
  categoryId?: number
  categoryName?: string
  materialCode?: string
  materialName?: string
  specification?: string
  userName?: string
  remark?: string
}

// 资产变更类型字典
export const AssetChangeTypeDict = [
  { label: '入库', value: 'INBOUND' },
  { label: '出库', value: 'OUTBOUND' },
  { label: '盘点', value: 'CHECK' },
  { label: '更正', value: 'CORRECT' },
  { label: '其他', value: 'OTHER' }
]

// 获取变更类型名称
export const getChangeTypeName = (value: string): string => {
  // 先查找字典中的选项
  const item = AssetChangeTypeDict.find((d) => d.value === value)
  if (item) return item.label
  // 特殊处理：导入类型（仅后端使用，前端下拉框不显示）
  if (value === 'IMPORT') return '导入'
  return value || ''
}

// 库房资产变更记录
export interface WarehouseAssetChangeRecordVO {
  id: number
  assetId: number
  changeType: string
  modifierId: number
  modifierName: string
  modifyTime: string
  beforeData: string
  afterData: string
  remark: string
}

// 库房资产 API
export const WarehouseAssetApi = {
  // 查询库房资产分页
  getWarehouseAssetPage: async (params: WarehouseAssetPageReqVO) => {
    return await request.get({ url: `/fabaosi/warehouse-asset/page`, params })
  },

  // 查询库房资产详情
  getWarehouseAsset: async (id: number) => {
    return await request.get({ url: `/fabaosi/warehouse-asset/get?id=` + id })
  },

  // 新增库房资产
  createWarehouseAsset: async (data: WarehouseAssetSaveReqVO) => {
    return await request.post({ url: `/fabaosi/warehouse-asset/create`, data })
  },

  // 修改库房资产
  updateWarehouseAsset: async (data: WarehouseAssetSaveReqVO) => {
    return await request.put({ url: `/fabaosi/warehouse-asset/update`, data })
  },

  // 删除库房资产
  deleteWarehouseAsset: async (id: number) => {
    return await request.delete({ url: `/fabaosi/warehouse-asset/delete?id=` + id })
  },

  // 变更库房资产
  changeWarehouseAsset: async (data: WarehouseAssetChangeReqVO) => {
    return await request.put({ url: `/fabaosi/warehouse-asset/change`, data })
  },

  // 查询资产变更记录
  getChangeHistory: async (id: number) => {
    return await request.get({ url: `/fabaosi/warehouse-asset/change-history`, params: { id } })
  },

  // 导入库房资产
  importWarehouseAsset: async (warehouseId: number, file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return await request.upload({ url: `/fabaosi/warehouse-asset/import?warehouseId=${warehouseId}`, data: formData })
  }
}
