import request from '@/utils/request'

// 1. 获取当前用户的历史会话列表
export function listSession() {
  return request({
    url: '/system/ai/session/list',
    method: 'get'
  })
}

// 2. 创建新对话
export function addSession(data) {
  return request({
    url: '/system/ai/session/create',
    method: 'post',
    data: data
  })
}

// 3. 删除对话
export function delSession(sessionId) {
  return request({
    url: '/system/ai/session/' + sessionId,
    method: 'delete'
  })
}

// 4. 获取某个会话的所有历史消息
export function listMessage(sessionId) {
  return request({
    url: '/system/ai/message/list/' + sessionId,
    method: 'get'
  })
}
