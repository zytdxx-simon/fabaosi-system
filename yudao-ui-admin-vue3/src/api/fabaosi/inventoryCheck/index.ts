import request from '@/config/axios'

// 盘点明细项 VO
export interface InventoryCheckItemVO {
  id: number
  checkId: number
  materialId: number
  materialCode: string
  materialName: string
  specification: string
  unit: string
  categoryId: number
  categoryName: string
  sysQty: number     // 系统账面库存
  realQty: number    // 实际盘点数量
  diffQty: number    // 差异数量
  diffReason: string // 差异原因
  remark: string     // 行备注
}

// 盘点单 VO
export interface InventoryCheckVO {
  id: number
  checkNo: string         // 盘点单号
  warehouseId: number     // 库房ID
  warehouseName: string   // 库房名称
  checkType: number       // 盘点类型：1全盘 2抽盘
  status: number          // 单据状态：0草稿 1已盘点 2审核完成 3作废
  checkUser: string       // 盘点人
  auditUser: string       // 审核人
  auditTime: string       // 审核时间
  remark: string          // 备注
  createTime: string      // 创建时间
  items: InventoryCheckItemVO[] // 盘点明细列表
}

// 盘点单分页查询参数
export interface InventoryCheckPageReqVO {
  pageNo: number
  pageSize: number
  warehouseId?: number
  checkNo?: string
  status?: number
  checkType?: number
}

// 盘点单保存参数
export interface InventoryCheckSaveReqVO {
  id?: number
  warehouseId?: number
  warehouseName?: string
  checkType: number
  checkUser?: string
  remark?: string
  items?: InventoryCheckItemVO[]
}

// 盘点 API
export const InventoryCheckApi = {
  // 查询盘点单分页
  getInventoryCheckPage: async (params: InventoryCheckPageReqVO) => {
    return await request.get({ url: `/fabaosi/inventory-check/page`, params })
  },

  // 查询盘点单详情（含明细）
  getInventoryCheck: async (id: number) => {
    return await request.get({ url: `/fabaosi/inventory-check/get?id=` + id })
  },

  // 新增盘点单
  createInventoryCheck: async (data: InventoryCheckSaveReqVO) => {
    return await request.post({ url: `/fabaosi/inventory-check/create`, data })
  },

  // 修改盘点单
  updateInventoryCheck: async (data: InventoryCheckSaveReqVO) => {
    return await request.put({ url: `/fabaosi/inventory-check/update`, data })
  },

  // 删除盘点单
  deleteInventoryCheck: async (id: number) => {
    return await request.delete({ url: `/fabaosi/inventory-check/delete?id=` + id })
  },

  // 提交盘点（录入实盘数量）
  submitInventoryCheck: async (id: number, items: InventoryCheckItemVO[]) => {
    return await request.put({ url: `/fabaosi/inventory-check/submit`, data: { id, items } })
  },

  // 审核盘点单
  auditInventoryCheck: async (id: number) => {
    return await request.put({ url: `/fabaosi/inventory-check/audit?id=` + id })
  },

  // 作废盘点单
  cancelInventoryCheck: async (id: number) => {
    return await request.put({ url: `/fabaosi/inventory-check/cancel?id=` + id })
  },

  // 获得盘点单明细列表
  getCheckItemList: async (checkId: number) => {
    return await request.get({ url: `/fabaosi/inventory-check/item-list`, params: { checkId } })
  },

  // 按库房获取物资列表（全盘拉取）
  getMaterialsByWarehouse: async (warehouseName: string) => {
    return await request.get({ url: `/fabaosi/inventory-check/materials-by-warehouse`, params: { warehouseName } })
  },

  // 导出盘点明细
  exportCheckDetail: async (id: number) => {
    return await request.get({ url: `/fabaosi/inventory-check/export-detail`, params: { id }, responseType: 'blob' })
  },

  // 导出差异清单
  exportCheckDiff: async (id: number) => {
    return await request.get({ url: `/fabaosi/inventory-check/export-diff`, params: { id }, responseType: 'blob' })
  }
}
