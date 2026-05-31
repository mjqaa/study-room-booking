import request from '@/utils/request'

// 根据自习室ID获取反馈列表
export function getFeedbacksByRoomId(roomId) {
  return request({
    url: `/feedback/room/${roomId}`,
    method: 'get'
  })
}

// 分页获取反馈列表
export function getFeedbackPage(params) {
  return request({
    url: '/feedback/page',
    method: 'get',
    params
  })
}

// 创建反馈
export function createFeedback(data) {
  return request({
    url: '/feedback/create',
    method: 'post',
    data
  })
}

// 处理反馈
export function handleFeedback(id, data) {
  return request({
    url: `/feedback/handle/${id}`,
    method: 'put',
    data
  })
}

// 根据用户ID获取反馈列表
export function getFeedbacksByUserId() {
  return request({
    url: '/feedback/user',
    method: 'get'
  })
}