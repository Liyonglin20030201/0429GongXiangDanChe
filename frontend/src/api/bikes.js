import request from '@/utils/request'

export function getBikes(params) {
  return request({
    url: '/bikes',
    method: 'get',
    params
  })
}

export function getBikeById(id) {
  return request({
    url: `/bikes/${id}`,
    method: 'get'
  })
}

export function getBikeByCode(code) {
  return request({
    url: `/bikes/code/${code}`,
    method: 'get'
  })
}

export function getAvailableBikesByStation(stationId) {
  return request({
    url: `/bikes/station/${stationId}/available`,
    method: 'get'
  })
}

export function createBike(data) {
  return request({
    url: '/bikes',
    method: 'post',
    data
  })
}

export function updateBike(id, data) {
  return request({
    url: `/bikes/${id}`,
    method: 'put',
    data
  })
}

export function updateBikeStatus(id, data) {
  return request({
    url: `/bikes/${id}/status`,
    method: 'put',
    data
  })
}

export function deleteBike(id) {
  return request({
    url: `/bikes/${id}`,
    method: 'delete'
  })
}
