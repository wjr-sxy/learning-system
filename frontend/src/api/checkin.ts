import request from '../utils/request'

// 获取打卡状态 - 不再需要传递userId，后端从JWT获取
export const getCheckinStatus = () => {
  return request.get('/checkin/status')
}

// 每日打卡 - 不再需要传递userId，后端从JWT获取
export const dailyCheckin = () => {
  return request.post('/checkin/daily')
}

// 补卡 - 只需要传递日期，userId从JWT获取
export const reCheckin = (date: string) => {
  return request.post('/checkin/recheckin', { date })
}

// 使用补卡券补卡
export const reCheckinWithCoupon = (date: string) => {
  return request.post('/checkin/recheckin-with-coupon', { date })
}

// 获取打卡历史 - 不再需要传递userId，后端从JWT获取
export const getCheckinHistory = () => {
  return request.get('/checkin/history')
}
