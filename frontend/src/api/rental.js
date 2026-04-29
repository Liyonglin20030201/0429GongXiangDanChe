import request from '@/utils/request'

export function rentBike(data) {
  return request({
    url: '/rental/rent',
    method: 'post',
    data
  })
}

export function returnBike(data) {
  return request({
    url: '/rental/return',
    method: 'post',
    data
  })
}

export function getActiveOrder() {
  return request({
    url: '/rental/active',
    method: 'get'
  })
}

export function reportAbnormal(data) {
  return request({
    url: '/rental/abnormal',
    method: 'post',
    data
  })
}
