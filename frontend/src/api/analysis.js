import request from '@/utils/request'

export function getOverview() {
  return request({
    url: '/analysis/overview',
    method: 'get'
  })
}

export function getRidingStats(days) {
  return request({
    url: '/analysis/riding-stats',
    method: 'get',
    params: { days }
  })
}

export function getPeakHours() {
  return request({
    url: '/analysis/peak-hours',
    method: 'get'
  })
}

export function getBikeUsage(limit) {
  return request({
    url: '/analysis/bike-usage',
    method: 'get',
    params: { limit }
  })
}

export function getStationStatus() {
  return request({
    url: '/analysis/station-status',
    method: 'get'
  })
}

export function getUserStats() {
  return request({
    url: '/analysis/user-stats',
    method: 'get'
  })
}
