import request from '../utils/request'

/**
 * 在线状态管理API
 */

// 发送心跳（保持在线状态）
export const sendHeartbeat = (duration: number = 30) => {
  return request.post('/stats/online/heartbeat', { duration })
}

// 用户上线通知
export const userOnline = () => {
  return request.post('/stats/online/online')
}

// 用户下线通知
export const userOffline = () => {
  return request.post('/stats/online/offline')
}

// 获取今日在线时长
export const getTodayOnlineTime = () => {
  return request.get('/stats/online/today')
}

// 获取用户统计信息
export const getUserOnlineStats = () => {
  return request.get('/stats/online/user')
}

// 获取在线用户列表
export const getOnlineUsersList = (role?: string) => {
  return request.get('/stats/online/list', { 
    params: role ? { role } : {} 
  })
}

// 获取在线统计信息
export const getOnlineStats = () => {
  return request.get('/stats/online/stats')
}

// 获取在线时长排行榜
export const getOnlineLeaderboard = (type: string = 'month', limit: number = 10) => {
  return request.get('/stats/online/leaderboard', {
    params: { type, limit }
  })
}
