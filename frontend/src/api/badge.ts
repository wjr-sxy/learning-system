import request from '../utils/request'

export interface UserBadgeVO {
  id: number
  name: string
  description: string
  iconUrl: string
  conditionType: string
  conditionValue: number
  rewardPoints: number
  obtained: boolean
  reason?: string
  obtainTime?: string
}

// 获取用户成就墙
export const getMyAchievements = () => {
  return request.get<UserBadgeVO[]>('/badges/my-achievements')
}

// 手动触发成就检查
export const checkAchievements = () => {
  return request.post<string>('/badges/check-achievements')
}
