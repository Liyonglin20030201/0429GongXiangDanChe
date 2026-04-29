import request from '@/utils/request'

export function getTasks(params) {
  return request({
    url: '/dispatch/tasks',
    method: 'get',
    params
  })
}

export function getTaskDetail(id) {
  return request({
    url: `/dispatch/tasks/${id}`,
    method: 'get'
  })
}

export function getStationStatus() {
  return request({
    url: '/dispatch/station-status',
    method: 'get'
  })
}

export function generateSuggestions() {
  return request({
    url: '/dispatch/suggestions',
    method: 'get'
  })
}

export function createTask(data) {
  return request({
    url: '/dispatch/tasks',
    method: 'post',
    data
  })
}

export function assignTask(id, assignedPerson) {
  return request({
    url: `/dispatch/tasks/${id}/assign`,
    method: 'put',
    params: { assignedPerson }
  })
}

export function startTask(id, operator) {
  return request({
    url: `/dispatch/tasks/${id}/start`,
    method: 'put',
    params: { operator }
  })
}

export function completeTask(id, data) {
  return request({
    url: `/dispatch/tasks/${id}/complete`,
    method: 'put',
    params: data
  })
}

export function cancelTask(id, data) {
  return request({
    url: `/dispatch/tasks/${id}/cancel`,
    method: 'put',
    params: data
  })
}

export function getTaskRecords(taskId) {
  return request({
    url: `/dispatch/tasks/${taskId}/records`,
    method: 'get'
  })
}

export function getDailyStats() {
  return request({
    url: '/dispatch/stats/daily',
    method: 'get'
  })
}