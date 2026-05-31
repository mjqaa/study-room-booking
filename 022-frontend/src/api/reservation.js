import request from '@/utils/request'

// 创建预约
export function createReservation(data) {
  return request({
    url: '/reservation',
    method: 'post',
    data
  })
}

// 获取我的预约记录
export function getMyReservations(params, options = {}) {
  return request({
    url: '/reservation/my',
    method: 'get',
    params,
    ...options
  })
}

// 获取所有预约记录（管理员）
export function getAllReservations(params, options = {}) {
  return request({
    url: '/reservation/admin/list',
    method: 'get',
    params,
    ...options
  })
}

// 获取预约详情
export function getReservationDetail(reservationId) {
  return request({
    url: `/reservation/${reservationId}`,
    method: 'get'
  })
}

// 取消预约
export function cancelReservation(reservationId, options = {}) {
  return request({
    url: `/reservation/${reservationId}/cancel`,
    method: 'put',
    ...options
  })
}

// 签到
export function checkIn(reservationId, options = {}) {
  return request({
    url: '/reservation/checkin',
    method: 'post',
    data: { qrcodeContent: reservationId },
    ...options
  })
}

// 结束使用
export function endReservation(reservationId, options = {}) {
  return request({
    url: `/reservation/${reservationId}/end`,
    method: 'put',
    ...options
  })
}

// 获取预约统计
export function getReservationStatistics(params) {
  return request({
    url: '/reservation/my',
    method: 'get',
    params
  })
}

// 扫码验证
export function verifyQRCode(data) {
  return request({
    url: '/reservation/checkin',
    method: 'post',
    data
  })
}