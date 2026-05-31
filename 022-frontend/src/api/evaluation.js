import request from '@/utils/request'

// 根据自习室ID获取评价列表
export function getEvaluationsByRoomId(roomId) {
  return request({
    url: `/evaluation/room/${roomId}`,
    method: 'get'
  })
}

// 获取自习室的平均评分
export function getAverageScoreByRoomId(roomId) {
  return request({
    url: `/evaluation/room/${roomId}/average-score`,
    method: 'get'
  })
}

// 分页获取评价列表
export function getEvaluationPage(params) {
  return request({
    url: '/evaluation/page',
    method: 'get',
    params
  })
}

// 创建评价
export function createEvaluation(data) {
  return request({
    url: '/evaluation/create',
    method: 'post',
    data
  })
}

// 检查是否已经评价过
export function checkEvaluation(roomId) {
  return request({
    url: '/evaluation/check',
    method: 'get',
    params: { roomId }
  })
}

// 获取我的评价列表
export function getMyEvaluations(params) {
  return request({
    url: '/evaluation/my',
    method: 'get',
    params
  })
}

// 删除评价
export function deleteEvaluation(id) {
  return request({
    url: `/evaluation/${id}`,
    method: 'delete'
  })
}