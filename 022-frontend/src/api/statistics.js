import request from '@/utils/request'

// 获取使用统计数据
export function getUsageStatistics(params) {
  return request({
    url: '/statistics/overall',
    method: 'get',
    params
  })
}

// 获取今日统计
export function getTodayStatistics() {
  return request({
    url: '/statistics/dashboard',
    method: 'get'
  })
}

// 获取趋势数据
export function getTrendData(params) {
  return request({
    url: '/statistics/date-range',
    method: 'get',
    params
  })
}

// 获取热门座位
export function getPopularSeats(params) {
  return request({
    url: '/statistics/dashboard',
    method: 'get',
    params
  })
}

// 获取高峰时段
export function getPeakHours(params) {
  return request({
    url: '/statistics/peak-hours/' + (params.roomId || 1),
    method: 'get',
    params
  })
}

// 导出统计报表
export function exportStatistics(params) {
  return request({
    url: '/statistics/dashboard',
    method: 'get',
    params,
    responseType: 'blob'
  })
}