import request from '../utils/request'

export function getProfileList() {
  return request({
    url: '/profile/list',
    method: 'get'
  })
}

export function getProfileByStudentId(studentId) {
  return request({
    url: `/profile/${studentId}`,
    method: 'get'
  })
}

export function getProfileDistribution() {
  return request({
    url: '/profile/distribution',
    method: 'get'
  })
}
