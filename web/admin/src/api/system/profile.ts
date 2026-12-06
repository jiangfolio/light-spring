import { http } from '@/lib/http'

/** 当前登录用户个人资料（仅 Auth，无用户管理权限要求）。 */
export function fetchProfileMe() {
  return http.get('/api/v1/profile/me') as Promise<any>
}

/** 更新当前登录用户昵称（与头像接口分离）。 */
export function updateProfile(data: { nickname: string }) {
  return http.post('/api/v1/profile/update', data) as Promise<any>
}
