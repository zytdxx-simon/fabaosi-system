import request from '@/config/axios'

/** 固定资产部门 VO */
export interface FixedAssetDeptVO {
  id: number
  parentId: number
  name: string
  sort: number
  children?: FixedAssetDeptVO[]
}

/** 获得部门树形列表 */
export const getFixedAssetDeptTree = () => {
  return request.get({ url: '/fabaosi/fixed-asset-dept/tree' })
}

/** 新增部门 */
export const createFixedAssetDept = (data: FixedAssetDeptVO) => {
  return request.post({ url: '/fabaosi/fixed-asset-dept/create', data })
}

/** 修改部门 */
export const updateFixedAssetDept = (data: FixedAssetDeptVO) => {
  return request.put({ url: '/fabaosi/fixed-asset-dept/update', data })
}

/** 删除部门 */
export const deleteFixedAssetDept = (id: number) => {
  return request.delete({ url: '/fabaosi/fixed-asset-dept/delete?id=' + id })
}
