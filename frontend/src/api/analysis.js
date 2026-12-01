import request from '../utils/request'

export function getStudentRank(params) {
  return request({
    url: '/analysis/studentRank',
    method: 'get',
    params
  })
}

export function getCategoryDistribution(params) {
  return request({
    url: '/analysis/categoryDistribution',
    method: 'get',
    params
  })
}

export function getMonthlyTrend(params) {
  return request({
    url: '/analysis/monthlyTrend',
    method: 'get',
    params
  })
}

export function getClassBorrowStats(params) {
  return request({
    url: '/analysis/classBorrowStats',
    method: 'get',
    params
  })
}
