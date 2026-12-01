import request from '../utils/request'

export function getDashboardOverview() {
  return request({
    url: '/dashboard/overview',
    method: 'get'
  })
}

export function getBorrowTrend() {
  return request({
    url: '/dashboard/borrowTrend',
    method: 'get'
  })
}

export function getBookCategoryRank() {
  return request({
    url: '/dashboard/bookCategoryRank',
    method: 'get'
  })
}

export function getRecentWarnings() {
  return request({
    url: '/dashboard/recentWarnings',
    method: 'get'
  })
}


export function getDashboardBorrowTrend() {
  return request({
    url: '/dashboard/borrowTrend',
    method: 'get'
  })
}

export function getDashboardCategoryRank() {
  return request({
    url: '/dashboard/categoryRank',
    method: 'get'
  })
}

export function getDashboardProfileDistribution() {
  return request({
    url: '/dashboard/profileDistribution',
    method: 'get'
  })
}

export function getDashboardRecentWarnings() {
  return request({
    url: '/dashboard/recentWarnings',
    method: 'get'
  })
}
