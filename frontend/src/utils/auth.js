export function getToken() {
  return localStorage.getItem('token')
}

export function setToken(token) {
  localStorage.setItem('token', token)
}

export function removeToken() {
  localStorage.removeItem('token')
}

export function getUser() {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : null
}

export function setUser(user) {
  localStorage.setItem('user', JSON.stringify(user))
}

export function removeUser() {
  localStorage.removeItem('user')
}

export function clearAuth() {
  removeToken()
  removeUser()
}

export function normalizeRole(role) {
  return String(role || '')
    .replace('ROLE_', '')
    .toLowerCase()
}

export function getUserRole() {
  const user = getUser()
  return normalizeRole(user?.role || localStorage.getItem('role'))
}

export function getRoleHomePath(role) {
  const r = normalizeRole(role)

  if (r === 'student') {
    return '/student-home'
  }

  return '/home'
}
