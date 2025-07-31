import request from '@/utils/request'

// 查询参赛报名列表
export function listCompetitionApply(query) {
  return request({
    url: '/competition/competitionApply/list',
    method: 'get',
    params: query
  })
}

// 查询参赛报名详细
export function getCompetitionApply(id) {
  return request({
    url: '/competition/competitionApply/' + id,
    method: 'get'
  })
}

// 新增参赛报名
export function addCompetitionApply(data) {
  return request({
    url: '/competition/competitionApply',
    method: 'post',
    data: data
  })
}

// 修改参赛报名
export function updateCompetitionApply(data) {
  return request({
    url: '/competition/competitionApply',
    method: 'put',
    data: data
  })
}

// 删除参赛报名
export function delCompetitionApply(id) {
  return request({
    url: '/competition/competitionApply/' + id,
    method: 'delete'
  })
}
