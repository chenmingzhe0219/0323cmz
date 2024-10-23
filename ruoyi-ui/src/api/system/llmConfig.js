import request from '@/utils/request'

// 查询大模型基础配置列表
export function listLlmConfig(query) {
  return request({
    url: '/system/llmConfig/list',
    method: 'get',
    params: query
  })
}

// 查询大模型基础配置详细
export function getLlmConfig(llmId) {
  return request({
    url: '/system/llmConfig/' + llmId,
    method: 'get'
  })
}

// 新增大模型基础配置
export function addLlmConfig(data) {
  return request({
    url: '/system/llmConfig',
    method: 'post',
    data: data
  })
}

// 修改大模型基础配置
export function updateLlmConfig(data) {
  return request({
    url: '/system/llmConfig',
    method: 'put',
    data: data
  })
}

// 删除大模型基础配置
export function delLlmConfig(llmId) {
  return request({
    url: '/system/llmConfig/' + llmId,
    method: 'delete'
  })
}
