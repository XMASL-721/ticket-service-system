import request from '../utils/request'

/** 用户登录 */
export function login(data) {
  return request.post('/auth/login', data)
}

/** 用户注册 */
export function register(data) {
  return request.post('/auth/register', data)
}

/** 刷新Token */
export function refreshToken() {
  return request.post('/auth/refresh')
}

/** 退出登录 */
export function logout() {
  return request.post('/auth/logout')
}

/** 获取用户信息 */
export function getUserInfo() {
  return request.get('/user/info')
}

/** 更新用户信息 */
export function updateUserInfo(data) {
  return request.put('/user/update', data)
}
