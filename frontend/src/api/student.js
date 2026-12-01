import request from '../utils/request'

export function getStudentPage(params) {
  return request({
    url: '/student/page',
    method: 'get',
    params
  })
}

export function getStudentById(id) {
  return request({
    url: `/student/${id}`,
    method: 'get'
  })
}

export function addStudent(data) {
  return request({
    url: '/student',
    method: 'post',
    data
  })
}

export function updateStudent(data) {
  return request({
    url: '/student',
    method: 'put',
    data
  })
}

export function deleteStudent(id) {
  return request({
    url: `/student/${id}`,
    method: 'delete'
  })
}

export function getStudentList() {
  return request({
    url: '/student/list',
    method: 'get'
  })
}

export function getMyStudent() {
  return request({
    url: '/student/me',
    method: 'get'
  })
}

export function getStudentGrades() {
  return request({
    url: '/student/grades',
    method: 'get'
  })
}

export function getStudentClasses() {
  return request({
    url: '/student/classes',
    method: 'get'
  })
}
