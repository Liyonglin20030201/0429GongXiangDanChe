import request from '@/utils/request'

export function getOrders(params) {
  return request({
    url: '/orders',
    method: 'get',
    params
  })
}

export function getMyOrders(params) {
  return request({
    url: '/orders/user/my',
    method: 'get',
    params
  })
}

export function getOrderById(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

export function payOrder(id) {
  return request({
    url: `/orders/${id}/pay`,
    method: 'put'
  })
}
