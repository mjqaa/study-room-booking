import request from '@/utils/request'

// 获取用户学习时长记录
export function getUserStudyDuration(params) {
  return request({
    url: '/study-duration/records',
    method: 'get',
    params
  })
}

// 获取用户学习统计数据
export function getStudyStatistics() {
  return request({
    url: '/study-duration/statistics',
    method: 'get'
  })
}

// 获取用户每日学习时长
export function getDailyStudyDuration(days = 7) {
  return request({
    url: '/study-duration/daily',
    method: 'get',
    params: { days }
  })
}

// 管理员获取所有用户学习时长记录
export function getAllStudyDuration(params) {
  return request({
    url: '/study-duration/admin/records',
    method: 'get',
    params
  })
}

// 管理员获取学习时长统计
export function getOverallStudyStatistics() {
  return request({
    url: '/study-duration/admin/statistics',
    method: 'get'
  })
}
