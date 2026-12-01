import request from '../utils/request'

export function generateWarnings() {
  return request({
    url: '/warning/generate',
    method: 'post'
  })
}

export function getWarningOverview() {
  return request({
    url: '/warning/overview',
    method: 'get'
  })
}

export function getWarningPage(params) {
  return request({
    url: '/warning/page',
    method: 'get',
    params
  })
}

export function getWarningDetail(studentId) {
  return request({
    url: `/warning/detail/${studentId}`,
    method: 'get'
  })
}

export function getWarningTrend(studentId) {
  return request({
    url: `/warning/trend/${studentId}`,
    method: 'get'
  })
}
