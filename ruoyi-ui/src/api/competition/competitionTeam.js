import request from '@/utils/request'

// 查询参赛队伍列表
export function listCompetitionTeam(query) {
  return request({
    url: '/competition/competitionTeam/list',
    method: 'get',
    params: query
  })
}

// 查询参赛队伍详细
export function getCompetitionTeam(id) {
  return request({
    url: '/competition/competitionTeam/' + id,
    method: 'get'
  })
}

// 新增参赛队伍
export function addCompetitionTeam(data) {
  return request({
    url: '/competition/competitionTeam',
    method: 'post',
    data: data
  })
}

// 修改参赛队伍
export function updateCompetitionTeam(data) {
  return request({
    url: '/competition/competitionTeam',
    method: 'put',
    data: data
  })
}

// 删除参赛队伍
export function delCompetitionTeam(id) {
  return request({
    url: '/competition/competitionTeam/' + id,
    method: 'delete'
  })
}
