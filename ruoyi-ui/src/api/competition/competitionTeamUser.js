import request from '@/utils/request'

// 查询参赛队伍成员列表
export function listCompetitionTeamUser(query) {
  return request({
    url: '/competition/competitionTeamUser/list',
    method: 'get',
    params: query
  })
}

// 查询参赛队伍成员详细
export function getCompetitionTeamUser(id) {
  return request({
    url: '/competition/competitionTeamUser/' + id,
    method: 'get'
  })
}

// 新增参赛队伍成员
export function addCompetitionTeamUser(data) {
  return request({
    url: '/competition/competitionTeamUser',
    method: 'post',
    data: data
  })
}

// 修改参赛队伍成员
export function updateCompetitionTeamUser(data) {
  return request({
    url: '/competition/competitionTeamUser',
    method: 'put',
    data: data
  })
}

// 删除参赛队伍成员
export function delCompetitionTeamUser(id) {
  return request({
    url: '/competition/competitionTeamUser/' + id,
    method: 'delete'
  })
}
