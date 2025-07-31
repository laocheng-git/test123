import request from '@/utils/request'

// 查询赛事状态追踪列表
export function listCompetitionStatusLog(query) {
  return request({
    url: '/competition/competitionStatusLog/list',
    method: 'get',
    params: query
  })
}

// 查询赛事状态追踪详细
export function getCompetitionStatusLog(id) {
  return request({
    url: '/competition/competitionStatusLog/' + id,
    method: 'get'
  })
}

// 新增赛事状态追踪
export function addCompetitionStatusLog(data) {
  return request({
    url: '/competition/competitionStatusLog',
    method: 'post',
    data: data
  })
}

// 修改赛事状态追踪
export function updateCompetitionStatusLog(data) {
  return request({
    url: '/competition/competitionStatusLog',
    method: 'put',
    data: data
  })
}

// 删除赛事状态追踪
export function delCompetitionStatusLog(id) {
  return request({
    url: '/competition/competitionStatusLog/' + id,
    method: 'delete'
  })
}
