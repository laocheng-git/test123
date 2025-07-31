import request from '@/utils/request'

// 查询参赛队伍申请信息列表
export function listCompetitionTeamApply(query) {
  return request({
    url: '/competition/competitionTeamApply/list',
    method: 'get',
    params: query
  })
}

// 查询参赛队伍申请信息详细
export function getCompetitionTeamApply(id) {
  return request({
    url: '/competition/competitionTeamApply/' + id,
    method: 'get'
  })
}

// 新增参赛队伍申请信息
export function addCompetitionTeamApply(data) {
  return request({
    url: '/competition/competitionTeamApply',
    method: 'post',
    data: data
  })
}

// 修改参赛队伍申请信息
export function updateCompetitionTeamApply(data) {
  return request({
    url: '/competition/competitionTeamApply',
    method: 'put',
    data: data
  })
}

// 删除参赛队伍申请信息
export function delCompetitionTeamApply(id) {
  return request({
    url: '/competition/competitionTeamApply/' + id,
    method: 'delete'
  })
}
