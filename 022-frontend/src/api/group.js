import request from '@/utils/request'

// 创建学习小组
export function createGroup(data) {
  return request({
    url: '/group/create',
    method: 'post',
    data
  })
}

// 更新学习小组
export function updateGroup(data) {
  return request({
    url: '/group/update',
    method: 'put',
    data
  })
}

// 删除学习小组
export function deleteGroup(groupId) {
  return request({
    url: `/group/${groupId}`,
    method: 'delete'
  })
}

// 获取学习小组详情
export function getGroupById(groupId) {
  return request({
    url: `/group/${groupId}`,
    method: 'get'
  })
}

// 获取学习小组列表
export function getGroupList(params) {
  return request({
    url: '/group/page',
    method: 'get',
    params
  })
}

// 获取我的学习小组
export function getMyGroups() {
  return request({
    url: '/group/my',
    method: 'get'
  })
}

// 加入学习小组
export function joinGroup(groupId) {
  return request({
    url: `/group/${groupId}/join`,
    method: 'post'
  })
}

// 退出学习小组
export function leaveGroup(groupId) {
  return request({
    url: `/group/${groupId}/leave`,
    method: 'post'
  })
}

// 获取小组成员
export function getGroupMembers(groupId) {
  return request({
    url: `/group/${groupId}/members`,
    method: 'get'
  })
}