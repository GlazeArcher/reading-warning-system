import request from '../utils/request'

export function getBorrowPage(params) {
  return request({
    url: '/borrowRecord/page',
    method: 'get',
    params
  })
}

export function getBorrowById(id) {
  return request({
    url: `/borrowRecord/${id}`,
    method: 'get'
  })
}

export function getBorrowDetailById(id) {
  return request({
    url: `/borrowRecord/detail/${id}`,
    method: 'get'
  })
}

export function addBorrow(data) {
  return request({
    url: '/borrowRecord',
    method: 'post',
    data
  })
}

export function updateBorrow(data) {
  return request({
    url: '/borrowRecord',
    method: 'put',
    data
  })
}

export function deleteBorrow(id) {
  return request({
    url: `/borrowRecord/${id}`,
    method: 'delete'
  })
}
