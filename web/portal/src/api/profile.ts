import { http } from '@/lib/http'

export function fetchMe() {
  return http.get('/api/v1/profile/me') as Promise<any>
}

/** 更新当前登录用户昵称（与头像接口分离）。 */
export function updateProfile(data: { nickname: string }) {
  return http.post('/api/v1/profile/update', data) as Promise<any>
}

/** 更新当前登录用户头像 object_key（独立接口）。 */
export function updateProfileAvatar(avatar: string) {
  return http.post('/api/v1/profile/avatar/update', { avatar }) as Promise<any>
}

/** 公开头像读图 URL。 */
export function profileAvatarUrl(userId: string, version?: string) {
  const q = new URLSearchParams({ id: userId })
  if (version) q.set('v', version)
  return `/api/v1/profile/avatar?${q.toString()}`
}
