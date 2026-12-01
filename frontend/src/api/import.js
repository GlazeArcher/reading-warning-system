import request from '../utils/request'

export function importStudents(formData) {
  return request({
    url: '/import/student',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 120000
  })
}

export function importBooks(formData) {
  return request({
    url: '/import/book',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 120000
  })
}

export function importBorrows(formData) {
  return request({
    url: '/import/borrowRecord',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 120000
  })
}
