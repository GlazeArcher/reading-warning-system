import request from '../utils/request'

export function getBookPage(params) {
  return request({
    url: '/book/page',
    method: 'get',
    params
  })
}

export function getBookById(id) {
  return request({
    url: `/book/${id}`,
    method: 'get'
  })
}

export function addBook(data) {
  return request({
    url: '/book',
    method: 'post',
    data
  })
}

export function updateBook(data) {
  return request({
    url: '/book',
    method: 'put',
    data
  })
}

export function deleteBook(id) {
  return request({
    url: `/book/${id}`,
    method: 'delete'
  })
}

export function getBookList() {
  return request({
    url: '/book/list',
    method: 'get'
  })
}

export function getBookCategories() {
  return request({
    url: '/book/categories',
    method: 'get'
  })
}

export function getBookAuthors() {
  return request({
    url: '/book/authors',
    method: 'get'
  })
}

export function uploadBookCover(file) {
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/book/uploadCover',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
