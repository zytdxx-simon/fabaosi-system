import request from '@/config/axios'

// ======================== 大事记录 ========================

export interface EventRecordVO {
  id: number
  eventDate: string
  weekday: string
  weekNumber: number
  eventType: string
  content: string
  tags: string[]
  status: number
  remark: string
  createTime?: string
}

// 查询大事记录分页
export const getEventRecordPage = (params: any) => {
  return request.get({ url: '/fabaosi/event-record/page', params })
}

// 查询大事记录详情
export const getEventRecord = (id: number) => {
  return request.get({ url: `/fabaosi/event-record/get?id=${id}` })
}

// 新增大事记录
export const createEventRecord = (data: EventRecordVO) => {
  return request.post({ url: '/fabaosi/event-record/create', data })
}

// 修改大事记录
export const updateEventRecord = (data: EventRecordVO) => {
  return request.put({ url: '/fabaosi/event-record/update', data })
}

// 删除大事记录
export const deleteEventRecord = (id: number) => {
  return request.delete({ url: `/fabaosi/event-record/delete?id=${id}` })
}

// 导出大事记录
export const exportEventRecord = (params: any) => {
  return request.download({ url: '/fabaosi/event-record/export-excel', params })
}

// 导入大事记录
export const importEventRecord = (data: any) => {
  return request.upload({ url: '/fabaosi/event-record/import-excel', data })
}

// 统计结果 VO
export interface EventRecordStatisticsVO {
  name: string
  count: number
  percentage: number
}

// 获取大事统计数据
export const getEventRecordStatistics = (params: any) => {
  return request.get({ url: '/fabaosi/event-record/statistics', params })
}

// 导出大事统计
export const exportEventRecordStatistics = (params: any) => {
  return request.download({ url: '/fabaosi/event-record/export-statistics-excel', params })
}

// 获取去重的事务类型列表
export const getDistinctEventTypes = () => {
  return request.get({ url: '/fabaosi/event-record/distinct-event-types' })
}
