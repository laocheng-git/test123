import request from '@/utils/request'

// 查询赛事关联需求列表
export function listRelateNeed(query) {
  return request({
    url: '/competition/relateNeed/list',
    method: 'get',
    params: query
  })
}

// 查询赛事关联需求详细
export function getRelateNeed(id) {
  return request({
    url: '/competition/relateNeed/' + id,
    method: 'get'
  })
}

// 新增赛事关联需求
export function addRelateNeed(data) {
  return request({
    url: '/competition/relateNeed',
    method: 'post',
    data: data
  })
}

// 修改赛事关联需求
export function updateRelateNeed(data) {
  return request({
    url: '/competition/relateNeed',
    method: 'put',
    data: data
  })
}

// 删除赛事关联需求
export function delRelateNeed(id) {
  return request({
    url: '/competition/relateNeed/' + id,
    method: 'delete'
  })
}
