import request from '@/utils/request'

export function getPointRules() {
  return request({
    url: '/point-rules/list',
    method: 'get'
  })
}

export function getCurrentRule() {
  return request({
    url: '/point-rules/current',
    method: 'get'
  })
}

export function updateRule(data) {
  return request({
    url: '/point-rules',
    method: 'post',
    data
  })
}

export function enableRule(id) {
  return request({
    url: `/point-rules/enable/${id}`,
    method: 'put'
  })
}