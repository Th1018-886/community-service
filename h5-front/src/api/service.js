import request from '@/utils/request'

// 居民端只查询自己的申请
export function getMyServices(userId) {
  return request({
    url: '/service/list',
    method: 'get',
    params: { userId }
  })
}

export function addService(data) {
  return request({
    url: '/service/add',
    method: 'post',
    data
  })
}

export function updateService(data) {
  return request({
    url: '/service/update',
    method: 'put',
    data
  })
}

export function deleteService(id) {
  return request({
    url: `/service/${id}`,
    method: 'delete'
  })
}

export function getMyMessages(userId) {
  return request({
    url: '/message/list',
    method: 'get',
    params: { receiveUserId: userId }
  })
}
