import request from '@/config/axios'

/** 固定资产地点 VO */
export interface FixedAssetLocationVO {
  id: number
  deptId: number
  parentId: number
  name: string
  sort: number
  children?: FixedAssetLocationVO[]
}

/** 获得地点树形列表 */
export const getFixedAssetLocationTree = (deptId?: number) => {
  return request.get({ url: '/fabaosi/fixed-asset-location/tree', params: { deptId } })
}

/** 新增地点 */
export const createFixedAssetLocation = (data: FixedAssetLocationVO) => {
  return request.post({ url: '/fabaosi/fixed-asset-location/create', data })
}

/** 修改地点 */
export const updateFixedAssetLocation = (data: FixedAssetLocationVO) => {
  return request.put({ url: '/fabaosi/fixed-asset-location/update', data })
}

/** 删除地点 */
export const deleteFixedAssetLocation = (id: number) => {
  return request.delete({ url: '/fabaosi/fixed-asset-location/delete?id=' + id })
}
