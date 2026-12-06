import { http } from '@/lib/http'

/** 公开安全策略白名单（密码/验证码），与 system /config/public 对齐 */
export function fetchPublicConfig() {
  return http.get('/api/v1/config/public') as Promise<any>
}
