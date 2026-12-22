import request from '@/utils/request'

export function getServiceList(params) {
  return request({
    url: '/service/list',
    method: 'get',
    params
  })
}

export function addServiceApply(data) {
  return request({
    url: '/service/add',
    method: 'post',
    data
  })
}

export function updateServiceApply(data) {
  return request({
    url: '/service/update',
    method: 'put',
    data
  })
}

export function deleteServiceApply(id) {
  return request({
    url: `/service/${id}`,
    method: 'delete'
  })
}
