import request from '@/utils/request'

// 查询时光胶囊列表
export function listCapsule(query) {
  return request({
    url: '/system/capsule/list',
    method: 'get',
    params: query
  })
}

// 查询时光胶囊详细
export function getCapsule(capsuleId) {
  return request({
    url: '/system/capsule/' + capsuleId,
    method: 'get'
  })
}

// 新增时光胶囊
export function addCapsule(data) {
  return request({
    url: '/system/capsule',
    method: 'post',
    data: data
  })
}

export function delCapsule(capsuleId) {
  return request({
    url: '/system/capsule/' + capsuleId,
    method: 'delete'
  })
}
