import request from '../utils/request'

export function exportStudents(params) {
  return request({
    url: '/export/student',
    method: 'get',
    params,
    responseType: 'blob',
    timeout: 60000
  })
}

export function exportBooks(params) {
  return request({
    url: '/export/book',
    method: 'get',
    params,
    responseType: 'blob',
    timeout: 60000
  })
}

export function exportBorrows(params) {
  return request({
    url: '/export/borrowRecord',
    method: 'get',
    params,
    responseType: 'blob',
    timeout: 60000
  })
}

export function exportWarnings(params) {
  return request({
    url: '/export/warning',
    method: 'get',
    params,
    responseType: 'blob',
    timeout: 60000
  })
}
