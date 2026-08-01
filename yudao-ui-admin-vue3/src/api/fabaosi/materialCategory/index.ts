import request from '@/config/axios'

// 物资分类 VO
export interface MaterialCategoryVO {
  id: number // 分类编号
  parentId: number // 父分类编号（0或null=根节点）
  name: string // 分类名称
  description: string // 分类描述
  sort: number // 排序
  status: number // 状态
  createTime: string // 创建时间
  children?: MaterialCategoryVO[] // 子分类列表（树形结构用）
}

// 物资分类分页查询参数
export interface MaterialCategoryPageReqVO {
  pageNo: number
  pageSize: number
  name?: string
  status?: number
}

// 物资分类保存参数
export interface MaterialCategorySaveReqVO {
  id?: number
  parentId?: number
  name: string
  description?: string
  sort: number
  status: number
}

// 物资分类 API
export const MaterialCategoryApi = {
  // 查询物资分类树形列表
  getMaterialCategoryTree: async () => {
    return await request.get({ url: `/fabaosi/material-category/tree` })
  },

  // 查询指定父分类下的子分类列表
  getMaterialCategoryListByParent: async (parentId?: number) => {
    return await request.get({ url: `/fabaosi/material-category/list-by-parent`, params: { parentId } })
  },

  // 查询物资分类分页
  getMaterialCategoryPage: async (params: MaterialCategoryPageReqVO) => {
    return await request.get({ url: `/fabaosi/material-category/page`, params })
  },

  // 查询物资分类详情
  getMaterialCategory: async (id: number) => {
    return await request.get({ url: `/fabaosi/material-category/get?id=` + id })
  },

  // 新增物资分类
  createMaterialCategory: async (data: MaterialCategorySaveReqVO) => {
    return await request.post({ url: `/fabaosi/material-category/create`, data })
  },

  // 修改物资分类
  updateMaterialCategory: async (data: MaterialCategorySaveReqVO) => {
    return await request.put({ url: `/fabaosi/material-category/update`, data })
  },

  // 删除物资分类
  deleteMaterialCategory: async (id: number) => {
    return await request.delete({ url: `/fabaosi/material-category/delete?id=` + id })
  },

  // 查询指定库房的分类树形列表
  getWarehouseCategoryTree: async (warehouseId: number) => {
    return await request.get({ url: `/fabaosi/material-category/warehouse-tree`, params: { warehouseId } })
  },

  // 查询所有库房的分类树形列表（跨库房合并）
  getAllWarehouseCategoryTree: async () => {
    return await request.get({ url: `/fabaosi/material-category/all-warehouse-tree` })
  },

  // 查询指定库房的子分类列表
  getWarehouseCategoryListByParent: async (warehouseId: number, parentId?: number) => {
    return await request.get({ url: `/fabaosi/material-category/warehouse-list-by-parent`, params: { warehouseId, parentId } })
  }
}
