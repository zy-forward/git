const TOKEN_KEY = 'survey_token'
const USER_KEY = 'survey_user'
const GUEST_EXPIRE_KEY = 'survey_guest_expire'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

export function getUser() {
  const userStr = localStorage.getItem(USER_KEY)
  if (!userStr) return null
  try {
    return JSON.parse(userStr)
  } catch {
    return null
  }
}

export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
  // 如果是游客，记录24小时过期时间
  if (user.role === 'GUEST') {
    const expireTime = Date.now() + 24 * 60 * 60 * 1000
    localStorage.setItem(GUEST_EXPIRE_KEY, String(expireTime))
  }
}

export function removeUser() {
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(GUEST_EXPIRE_KEY)
}

export function isGuest() {
  const user = getUser()
  return user ? user.role === 'GUEST' : false
}

export function isAdmin() {
  const user = getUser()
  return user ? user.role === 'ADMIN' : false
}

export function isAuthenticated() {
  // 游客身份过期检查
  if (isGuest()) {
    const expireTime = localStorage.getItem(GUEST_EXPIRE_KEY)
    if (expireTime && Date.now() > Number(expireTime)) {
      removeToken()
      removeUser()
      return false
    }
  }
  return !!getToken()
}
