import request from '../utils/request'

// 获取最新公告列表（供学生和教师查看）
export const getPublicAnnouncements = (limit: number = 5) => {
  return request.get('/notices/public', { params: { limit } })
}
