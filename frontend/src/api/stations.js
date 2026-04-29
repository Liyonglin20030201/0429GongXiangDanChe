import request from '@/utils/request'

export function getStations(params) {
  return request({
    url: '/stations',
    method: 'get',
    params
  })
}

export function getAllStations() {
  return request({
    url: '/stations/all',
    method: 'get'
  })
}

export function getAvailableStations() {
  return request({
    url: '/stations/available',
    method: 'get'
  })
}

export function getStationById(id) {
  return request({
    url: `/stations/${id}`,
    method: 'get'
  })
}

export function createStation(data) {
  return request({
    url: '/stations',
    method: 'post',
    data
  })
}

export function updateStation(id, data) {
  return request({
    url: `/stations/${id}`,
    method: 'put',
    data
  })
}

export function updateStationStatus(id, data) {
  return request({
    url: `/stations/${id}/status`,
    method: 'put',
    data
  })
}

export function deleteStation(id) {
  return request({
    url: `/stations/${id}`,
    method: 'delete'
  })
}
