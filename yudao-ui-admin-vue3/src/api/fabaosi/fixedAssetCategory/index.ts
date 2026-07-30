import request from '@/config/axios'

// 固定资产分类 VO
export interface FixedAssetCategoryVO {
  id: number // 分类编号
  parentId: number // 父分类编号（null=根节点）
  name: string // 分类名称
  description: string // 分类描述
  sort: number // 排序
  status: number // 状态
  createTime: string // 创建时间
  children?: FixedAssetCategoryVO[] // 子分类列表（树形结构用）
}

// 固定资产分类保存参数
export interface FixedAssetCategorySaveReqVO {
  id?: number
  parentId?: number
  name: string
  description?: string
  sort: number
  status: number
}

// 固定资产分类 API
export const FixedAssetCategoryApi = {
  // 查询固定资产分类树形列表
  getFixedAssetCategoryTree: async () => {
    return await request.get({ url: `/fabaosi/fixed-asset-category/tree` })
  },

  // 查询指定父分类下的子分类列表
  getFixedAssetCategoryListByParent: async (parentId?: number) => {
    return await request.get({ url: `/fabaosi/fixed-asset-category/list-by-parent`, params: { parentId } })
  },

  // 查询固定资产分类详情
  getFixedAssetCategory: async (id: number) => {
    return await request.get({ url: `/fabaosi/fixed-asset-category/get?id=` + id })
  },

  // 新增固定资产分类
  createFixedAssetCategory: async (data: FixedAssetCategorySaveReqVO) => {
    return await request.post({ url: `/fabaosi/fixed-asset-category/create`, data })
  },

  // 修改固定资产分类
  updateFixedAssetCategory: async (data: FixedAssetCategorySaveReqVO) => {
    return await request.put({ url: `/fabaosi/fixed-asset-category/update`, data })
  },

  // 删除固定资产分类
  deleteFixedAssetCategory: async (id: number) => {
    return await request.delete({ url: `/fabaosi/fixed-asset-category/delete?id=` + id })
  }
}
