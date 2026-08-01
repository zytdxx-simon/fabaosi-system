import request from '@/config/axios'

/** 固定资产 VO */
export interface FixedAssetVO {
  id: number
  deptId: number
  deptName: string
  assetCode: string
  assetName: string
  specification: string
  unitPrice: number
  quantity: number
  purchaseDate: string
  location: string
  locationId: number
  userName: string
  handoverDate: string
  supervisor: string
  remark: string
  categoryId: number
  categoryName: string
  createTime: string
}

/** 变更类型字典 */
export const FixedAssetChangeTypeDict = {
  INBOUND: { label: '入库' },
  OUTBOUND: { label: '出库' },
  CHECK: { label: '盘点' },
  CORRECT: { label: '更正' },
  OTHER: { label: '其他' }
}

/** 获取变更类型名称 */
export const getChangeTypeName = (type: string): string => {
  return FixedAssetChangeTypeDict[type as keyof typeof FixedAssetChangeTypeDict]?.label || type
}

/** 获得固定资产分页 */
export const getFixedAssetPage = (params: any) => {
  return request.get({ url: '/fabaosi/fixed-asset/page', params })
}

/** 获得固定资产详情 */
export const getFixedAsset = (id: number) => {
  return request.get({ url: '/fabaosi/fixed-asset/get?id=' + id })
}

/** 新增固定资产 */
export const createFixedAsset = (data: FixedAssetVO) => {
  return request.post({ url: '/fabaosi/fixed-asset/create', data })
}

/** 修改固定资产 */
export const updateFixedAsset = (data: FixedAssetVO) => {
  return request.put({ url: '/fabaosi/fixed-asset/update', data })
}

/** 删除固定资产 */
export const deleteFixedAsset = (id: number) => {
  return request.delete({ url: '/fabaosi/fixed-asset/delete?id=' + id })
}

/** 变更固定资产 */
export const changeFixedAsset = (data: any) => {
  return request.put({ url: '/fabaosi/fixed-asset/change', data })
}

/** 获得变更历史 */
export const getChangeHistory = (assetId: number) => {
  return request.get({ url: '/fabaosi/fixed-asset/change-history?assetId=' + assetId })
}

/** 导入固定资产 */
export const importFixedAsset = (deptId: number, file: File) => {
  const formData = new FormData()
  formData.append('deptId', deptId.toString())
  formData.append('file', file)
  return request.upload({ url: '/fabaosi/fixed-asset/import', data: formData })
}

/** 多Sheet导入固定资产（每个Sheet对应一个部门）- 旧方法，暂不调用 */
export const importFixedAssetMultiSheet = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.upload({ url: '/fabaosi/fixed-asset/import-multi', data: formData })
}

/** 单Sheet导入固定资产（新格式：含分类列）- 现在调用的是单sheet页面的导入方法 */
export const importFixedAssetSingleSheet = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.upload({ url: '/fabaosi/fixed-asset/import-single', data: formData })
}

/** 导出模板 */
export const exportTemplate = () => {
  return request.download({ url: '/fabaosi/fixed-asset/export-template' })
}
