import request from '@/utils/request'

// 查询赛事新闻列表
export function listBizNews(query) {
  return request({
    url: '/competition/bizNews/list',
    method: 'get',
    params: query
  })
}

// 查询赛事新闻详细
export function getBizNews(id) {
  return request({
    url: '/competition/bizNews/' + id,
    method: 'get'
  })
}

// 新增赛事新闻
export function addBizNews(data) {
  return request({
    url: '/competition/bizNews',
    method: 'post',
    data: data
  })
}

// 修改赛事新闻
export function updateBizNews(data) {
  return request({
    url: '/competition/bizNews',
    method: 'put',
    data: data
  })
}

// 删除赛事新闻
export function delBizNews(id) {
  return request({
    url: '/competition/bizNews/' + id,
    method: 'delete'
  })
}
