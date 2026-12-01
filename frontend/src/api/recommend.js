import request from '../utils/request'

export function getRecommendSummary(studentId) {
  return request({
    url: `/recommend/summary/${studentId}`,
    method: 'get'
  })
}

export function getRecommendList(studentId) {
  return request({
    url: `/recommend/list/${studentId}`,
    method: 'get'
  })
}

export function generateRecommend(studentId) {
  return request({
    url: `/recommend/generate/${studentId}`,
    method: 'post'
  })
}
