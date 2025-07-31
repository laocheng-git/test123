import request from '@/utils/request'

// 查询赛事信息列表
export function listCompetitionInfo(query) {
  return request({
    url: '/competition/competitionInfo/list',
    method: 'get',
    params: query
  })
}

// 查询赛事信息详细
export function getCompetitionInfo(id) {
  return request({
    url: '/competition/competitionInfo/' + id,
    method: 'get'
  })
}

// 新增赛事信息
export function addCompetitionInfo(data) {
  return request({
    url: '/competition/competitionInfo',
    method: 'post',
    data: data
  })
}

// 修改赛事信息
export function updateCompetitionInfo(data) {
  return request({
    url: '/competition/competitionInfo',
    method: 'put',
    data: data
  })
}

// 删除赛事信息
export function delCompetitionInfo(id) {
  return request({
    url: '/competition/competitionInfo/' + id,
    method: 'delete'
  })
}
