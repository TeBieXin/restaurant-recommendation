export const USER_TOKEN_KEY = 'user_token'
export const ADMIN_TOKEN_KEY = 'admin_token'
export const LEGACY_TOKEN_KEY = 'token'

export function getTokenKeyByRole(role) {
  return role === 'ADMIN' ? ADMIN_TOKEN_KEY : USER_TOKEN_KEY
}

export function getTokenByPath(path = '') {
  if (path.startsWith('/admin')) {
    return localStorage.getItem(ADMIN_TOKEN_KEY) || localStorage.getItem(LEGACY_TOKEN_KEY) || ''
  }

  if (path.startsWith('/user')) {
    return localStorage.getItem(USER_TOKEN_KEY) || localStorage.getItem(LEGACY_TOKEN_KEY) || ''
  }

  return (
    localStorage.getItem(USER_TOKEN_KEY) ||
    localStorage.getItem(ADMIN_TOKEN_KEY) ||
    localStorage.getItem(LEGACY_TOKEN_KEY) ||
    ''
  )
}

export function saveTokenByRole(role, token) {
  const tokenKey = getTokenKeyByRole(role)
  localStorage.setItem(tokenKey, token)
  localStorage.removeItem(LEGACY_TOKEN_KEY)
}

export function removeTokenByRole(role) {
  const tokenKey = getTokenKeyByRole(role)
  localStorage.removeItem(tokenKey)
}
