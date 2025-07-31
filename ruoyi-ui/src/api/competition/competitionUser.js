import request from '@/utils/request'

// 查询赛事和人员关系列表
export function listCompetitionUser(query) {
  return request({
    url: '/competition/competitionUser/list',
    method: 'get',
    params: query
  })
}

// 查询赛事和人员关系详细
export function getCompetitionUser(id) {
  return request({
    url: '/competition/competitionUser/' + id,
    method: 'get'
  })
}

// 新增赛事和人员关系
export function addCompetitionUser(data) {
  return request({
    url: '/competition/competitionUser',
    method: 'post',
    data: data
  })
}

// 修改赛事和人员关系
export function updateCompetitionUser(data) {
  return request({
    url: '/competition/competitionUser',
    method: 'put',
    data: data
  })
}

// 删除赛事和人员关系
export function delCompetitionUser(id) {
  return request({
    url: '/competition/competitionUser/' + id,
    method: 'delete'
  })
}
