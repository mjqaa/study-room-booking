import request from '@/utils/request'

// 获取座位列表
export function getSeats(params, options = {}) {
  if (params.roomId) {
    return request({
      url: `/seat/room/${params.roomId}`,
      method: 'get',
      ...options
    })
  } else {
    return request({
      url: '/seat/page',
      method: 'get',
      params,
      ...options
    })
  }
}

// 获取座位详情
export function getSeatDetail(seatId) {
  return request({
    url: `/seat/${seatId}`,
    method: 'get'
  })
}

// 单个创建座位（管理员）
export function createSeat(data) {
  return request({
    url: '/seat',
    method: 'post',
    data: data
  })
}

// 批量创建座位（管理员）
export function createSeats(data) {
  // 由于后端没有批量创建接口，这里需要循环调用单个创建接口
  // 实际项目中应该在后端实现批量创建接口
  return Promise.all(data.map(seat => request({
    url: '/seat',
    method: 'post',
    data: seat
  })))
}

// 更新座位信息（管理员）
export function updateSeat(seatId, data) {
  return request({
    url: `/seat/${seatId}`,
    method: 'put',
    data
  })
}

// 批量更新座位状态（管理员）
export function updateSeatsStatus(data) {
  return request({
    url: '/seat/batch/status',
    method: 'put',
    data
  })
}

// 删除座位（管理员）
export function deleteSeat(seatId) {
  return request({
    url: `/seat/${seatId}`,
    method: 'delete'
  })
}

// 获取座位实时状态
export function getSeatsRealtime(roomId) {
  return request({
    url: `/seat/room/${roomId}`,
    method: 'get'
  })
}