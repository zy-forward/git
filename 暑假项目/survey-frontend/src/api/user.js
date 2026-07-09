import { post, get, put, del } from './request'
import service from './request'

export function login(data) {
  return post('/user/login', data)
}

export function register(data) {
  return post('/user/register', data)
}

export function guestLogin() {
  return post('/user/guest-login')
}

export function getUserInfo() {
  return get('/user/info')
}

export function updateProfile(data) {
  return put('/user/profile', data)
}

export function changePassword(data) {
  return put('/user/password', data)
}

export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return service.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 管理员接口
export function getUserList() {
  return get('/user/list')
}

export function deleteUser(userId) {
  return del(`/user/${userId}`)
}

export function resetPassword(userId, newPassword) {
  return put(`/user/${userId}/reset-password`, { newPassword })
}
