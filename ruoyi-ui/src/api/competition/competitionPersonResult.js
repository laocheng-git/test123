import request from '@/utils/request'

// 查询赛事个人结果列表
export function listCompetitionPersonResult(query) {
  return request({
    url: '/competition/competitionPersonResult/list',
    method: 'get',
    params: query
  })
}

// 查询赛事个人结果详细
export function getCompetitionPersonResult(id) {
  return request({
    url: '/competition/competitionPersonResult/' + id,
    method: 'get'
  })
}

// 新增赛事个人结果
export function addCompetitionPersonResult(data) {
  return request({
    url: '/competition/competitionPersonResult',
    method: 'post',
    data: data
  })
}

// 修改赛事个人结果
export function updateCompetitionPersonResult(data) {
  return request({
    url: '/competition/competitionPersonResult',
    method: 'put',
    data: data
  })
}

// 删除赛事个人结果
export function delCompetitionPersonResult(id) {
  return request({
    url: '/competition/competitionPersonResult/' + id,
    method: 'delete'
  })
}
