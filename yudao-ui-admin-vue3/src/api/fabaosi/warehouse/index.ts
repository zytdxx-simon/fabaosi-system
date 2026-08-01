import request from '@/config/axios'

// 库房管理 VO
export interface WarehouseVO {
  id: number // 库房编号
  warehouseCode: string // 库房编码
  warehouseName: string // 库房名称
  warehouseType: string // 库房类型
  location: string // 位置
  deptId: number // 所属部门ID
  deptName: string // 所属部门名称
  manager: string // 负责人
  contactPhone: string // 联系电话
  status: number // 库房状态（0启用 1停用）
  temperatureHumidity: string // 温湿度要求
  checkCycle: number // 盘点周期（天）
  maxCapacity: number // 最大容量
  remark: string // 备注
  createTime: string // 创建时间
}

// 库房管理分页查询参数
export interface WarehousePageReqVO {
  pageNo: number
  pageSize: number
  warehouseCode?: string
  warehouseName?: string
  warehouseType?: string
  status?: number
}

// 库房管理保存参数
export interface WarehouseSaveReqVO {
  id?: number
  warehouseCode: string
  warehouseName: string
  warehouseType: string
  location?: string
  deptId?: number
  manager?: string
  contactPhone?: string
  status: number
  temperatureHumidity?: string
  checkCycle?: number
  maxCapacity?: number
  remark?: string
}

// 库房管理 API
export const WarehouseApi = {
  // 查询库房分页
  getWarehousePage: async (params: WarehousePageReqVO) => {
    return await request.get({ url: `/fabaosi/warehouse/page`, params })
  },

  // 查询库房详情
  getWarehouse: async (id: number) => {
    return await request.get({ url: `/fabaosi/warehouse/get?id=` + id })
  },

  // 新增库房
  createWarehouse: async (data: WarehouseSaveReqVO) => {
    return await request.post({ url: `/fabaosi/warehouse/create`, data })
  },

  // 修改库房
  updateWarehouse: async (data: WarehouseSaveReqVO) => {
    return await request.put({ url: `/fabaosi/warehouse/update`, data })
  },

  // 删除库房
  deleteWarehouse: async (id: number) => {
    return await request.delete({ url: `/fabaosi/warehouse/delete?id=` + id })
  },

  // 获取库房简单列表（用于标签页筛选）
  getWarehouseSimpleList: async () => {
    return await request.get({ url: `/fabaosi/warehouse/simple-list` })
  }
}
