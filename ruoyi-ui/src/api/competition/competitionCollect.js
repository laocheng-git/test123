import request from '@/utils/request'

// 查询赛事收藏列表
export function listCompetitionCollect(query) {
  return request({
    url: '/competition/competitionCollect/list',
    method: 'get',
    params: query
  })
}

// 查询赛事收藏详细
export function getCompetitionCollect(id) {
  return request({
    url: '/competition/competitionCollect/' + id,
    method: 'get'
  })
}

// 新增赛事收藏
export function addCompetitionCollect(data) {
  return request({
    url: '/competition/competitionCollect',
    method: 'post',
    data: data
  })
}

// 修改赛事收藏
export function updateCompetitionCollect(data) {
  return request({
    url: '/competition/competitionCollect',
    method: 'put',
    data: data
  })
}

// 删除赛事收藏
export function delCompetitionCollect(id) {
  return request({
    url: '/competition/competitionCollect/' + id,
    method: 'delete'
  })
}
