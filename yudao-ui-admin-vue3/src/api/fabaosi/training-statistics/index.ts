import request from '@/config/axios'

export interface TrainingStatisticsVO {
  userId?: number
  name?: string
  gender?: string
  mobile?: string
  education?: string
  address?: string
  nickname?: string
  studyNotesCount?: number
  totalCourseCount?: number
  completedCourseCount?: number
}

export interface TrainingStatisticsPageReqVO {
  pageNo: number
  pageSize: number
  trainingId?: number
  name?: string
  mobile?: string
  minCompletionPercent?: number
}

export interface UserStudyNotesVO {
  id?: number
  courseId?: number
  courseTitle?: string
  studyTime?: string
  studyNotes?: string
  createTime?: string
}

export interface UserCourseCompletionVO {
  courseId?: number
  courseTitle?: string
  courseDuration?: number
  totalStudySeconds?: number
  completed?: boolean
  completionPercent?: number
}

export interface TrainingStatisticsSummaryVO {
  totalCount?: number
  completedCount?: number
  uncompletedCount?: number
  completionPercent?: number
}

// 学修统计 API
export const TrainingStatisticsApi = {
  // 获取学修统计分页
  getPage: async (params: TrainingStatisticsPageReqVO): Promise<PageResult<TrainingStatisticsVO>> => {
    return await request.get({ url: '/fabaosi/training-statistics/page', params })
  },
  // 获取学修统计汇总
  getSummary: async (trainingId: number): Promise<TrainingStatisticsSummaryVO> => {
    return await request.get({ url: '/fabaosi/training-statistics/summary', params: { trainingId } })
  },
  // 获取用户学习心得列表
  getUserStudyNotes: async (userId: number, trainingId: number): Promise<UserStudyNotesVO[]> => {
    return await request.get({ url: '/fabaosi/training-statistics/user-study-notes', params: { userId, trainingId } })
  },
  // 获取用户课程完成情况
  getUserCourseCompletion: async (userId: number, trainingId: number): Promise<UserCourseCompletionVO[]> => {
    return await request.get({ url: '/fabaosi/training-statistics/user-course-completion', params: { userId, trainingId } })
  }
}
