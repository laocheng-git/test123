import request from '@/utils/request'

// 查询生态社区列表
export function listEcoCommunity(query) {
  return request({
    url: '/competition/ecoCommunity/list',
    method: 'get',
    params: query
  })
}

// 查询生态社区详细
export function getEcoCommunity(id) {
  return request({
    url: '/competition/ecoCommunity/' + id,
    method: 'get'
  })
}

// 新增生态社区
export function addEcoCommunity(data) {
  return request({
    url: '/competition/ecoCommunity',
    method: 'post',
    data: data
  })
}

// 修改生态社区
export function updateEcoCommunity(data) {
  return request({
    url: '/competition/ecoCommunity',
    method: 'put',
    data: data
  })
}

// 删除生态社区
export function delEcoCommunity(id) {
  return request({
    url: '/competition/ecoCommunity/' + id,
    method: 'delete'
  })
}
