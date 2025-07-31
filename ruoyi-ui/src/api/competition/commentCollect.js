import request from '@/utils/request'

// 查询评论收藏列表
export function listCommentCollect(query) {
  return request({
    url: '/competition/commentCollect/list',
    method: 'get',
    params: query
  })
}

// 查询评论收藏详细
export function getCommentCollect(id) {
  return request({
    url: '/competition/commentCollect/' + id,
    method: 'get'
  })
}

// 新增评论收藏
export function addCommentCollect(data) {
  return request({
    url: '/competition/commentCollect',
    method: 'post',
    data: data
  })
}

// 修改评论收藏
export function updateCommentCollect(data) {
  return request({
    url: '/competition/commentCollect',
    method: 'put',
    data: data
  })
}

// 删除评论收藏
export function delCommentCollect(id) {
  return request({
    url: '/competition/commentCollect/' + id,
    method: 'delete'
  })
}
