import request from '@/utils/request'

/** 登录（双角色通用）：{ username, password, accountType: 'USER' | 'ADMIN' } */
export const login = data => request.post('/login', data)

/** 用户注册（仅普通用户）：{ username, password, confirmPassword, nickname? } */
export const register = data => request.post('/user/register', data)

/** 获取当前登录用户信息 */
export const getCurrentUser = () => request.get('/login/current')
