import request from '@/utils/request'

// 发送消息给AI助手
export function sendMessage(data) {
  return request({
    url: '/ai/chat',
    method: 'post',
    data
  })
}

// 发送消息给管理员AI助手
export function sendAdminMessage(data) {
  return request({
    url: '/ai/admin/chat',
    method: 'post',
    data
  })
}

// 获取AI助手功能列表
export function getFeatures() {
  return request({
    url: '/ai/features',
    method: 'get'
  })
}

// 获取管理员AI助手功能列表
export function getAdminFeatures() {
  return request({
    url: '/ai/admin/features',
    method: 'get'
  })
}

// 获取快捷统计数据
export function getQuickStats() {
  return request({
    url: '/ai/admin/quick-stats',
    method: 'get'
  })
}

// 获取学习建议
export function getStudyTips() {
  return request({
    url: '/ai/study-tips',
    method: 'get'
  })
}
