import request from '@/utils/request'

export function getMessageList(receiveUserId) {
  return request({
    url: '/message/list',
    method: 'get',
    params: { receiveUserId }
  })
}
