import request from '@/utils/request'

// 查询消息提醒列表
export function listRemindMessage(query) {
  return request({
    url: '/competition/remindMessage/list',
    method: 'get',
    params: query
  })
}

// 查询消息提醒详细
export function getRemindMessage(id) {
  return request({
    url: '/competition/remindMessage/' + id,
    method: 'get'
  })
}

// 新增消息提醒
export function addRemindMessage(data) {
  return request({
    url: '/competition/remindMessage',
    method: 'post',
    data: data
  })
}

// 修改消息提醒
export function updateRemindMessage(data) {
  return request({
    url: '/competition/remindMessage',
    method: 'put',
    data: data
  })
}

// 删除消息提醒
export function delRemindMessage(id) {
  return request({
    url: '/competition/remindMessage/' + id,
    method: 'delete'
  })
}
