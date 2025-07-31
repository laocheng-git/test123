import request from '@/utils/request'

// 查询赛事团队结果列表
export function listCompetitionTeamResult(query) {
  return request({
    url: '/competition/competitionTeamResult/list',
    method: 'get',
    params: query
  })
}

// 查询赛事团队结果详细
export function getCompetitionTeamResult(id) {
  return request({
    url: '/competition/competitionTeamResult/' + id,
    method: 'get'
  })
}

// 新增赛事团队结果
export function addCompetitionTeamResult(data) {
  return request({
    url: '/competition/competitionTeamResult',
    method: 'post',
    data: data
  })
}

// 修改赛事团队结果
export function updateCompetitionTeamResult(data) {
  return request({
    url: '/competition/competitionTeamResult',
    method: 'put',
    data: data
  })
}

// 删除赛事团队结果
export function delCompetitionTeamResult(id) {
  return request({
    url: '/competition/competitionTeamResult/' + id,
    method: 'delete'
  })
}
