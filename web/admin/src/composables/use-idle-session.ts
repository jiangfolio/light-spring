import { Modal, message } from 'antdv-next'
import { onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'

import { fetchPublicConfig } from '@/api/system/config'
import { listShortcut } from '@/api/system/shortcut'
import { resetDynamicRoutes } from '@/router/guard'
import { useUserStore } from '@/stores/user'

const IDLE_KEY = 'auth.idle_timeout_seconds'
const WARN_BEFORE_MS = 60_000
const CHECK_EVERY_MS = 5_000
const ACTIVITY_EVENTS = [
  'mousemove',
  'mousedown',
  'keydown',
  'touchstart',
  'scroll',
  'click',
] as const

/**
 * 管理端空闲会话提示：临近超时弹窗，超时后本地登出；「继续」时轻量鉴权请求续期服务端会话。
 */
export function useIdleSession() {
  const userStore = useUserStore()
  const router = useRouter()

  let idleMs = 0
  let lastActive = Date.now()
  let timer: ReturnType<typeof setInterval> | null = null
  let warning = false
  let disposed = false

  function markActive() {
    lastActive = Date.now()
  }

  async function loadIdlePolicy() {
    try {
      const data = await fetchPublicConfig()
      const items = (data?.items ?? data?.Items ?? []) as Array<{
        config_key?: string
        config_value?: string
      }>
      for (const it of items) {
        if (it?.config_key === IDLE_KEY) {
          const sec = Number(it.config_value)
          idleMs = Number.isFinite(sec) && sec > 0 ? sec * 1000 : 0
          return
        }
      }
      idleMs = 1800 * 1000
    } catch {
      idleMs = 1800 * 1000
    }
  }

  async function forceLogout(reason: string) {
    warning = false
    Modal.destroyAll()
    resetDynamicRoutes(router)
    await userStore.logout(false)
    message.warning(reason)
    const path = router.currentRoute.value.fullPath
    await router.replace(`/login?redirect=${encodeURIComponent(path)}`)
  }

  async function continueSession() {
    warning = false
    markActive()
    try {
      // 轻量鉴权请求，触发后端滑动续期
      await listShortcut()
    } catch {
      // 续期失败则交由后续 401 处理
    }
  }

  function showWarning() {
    if (warning || disposed) return
    warning = true
    Modal.confirm({
      title: '会话即将超时',
      content: '长时间无操作，即将自动退出登录。是否继续使用？',
      okText: '继续使用',
      cancelText: '退出登录',
      centered: true,
      onOk: () => continueSession(),
      onCancel: () => forceLogout('已退出登录'),
    })
  }

  function tick() {
    if (!userStore.isLogin || idleMs <= 0 || disposed) return
    const elapsed = Date.now() - lastActive
    if (elapsed >= idleMs) {
      void forceLogout('会话已空闲超时，请重新登录')
      return
    }
    if (elapsed >= idleMs - WARN_BEFORE_MS) {
      showWarning()
    }
  }

  function start() {
    if (timer) return
    markActive()
    for (const ev of ACTIVITY_EVENTS) {
      window.addEventListener(ev, markActive, { passive: true })
    }
    timer = setInterval(tick, CHECK_EVERY_MS)
  }

  function stop() {
    if (timer) {
      clearInterval(timer)
      timer = null
    }
    for (const ev of ACTIVITY_EVENTS) {
      window.removeEventListener(ev, markActive)
    }
    warning = false
  }

  onMounted(async () => {
    await loadIdlePolicy()
    if (userStore.isLogin && idleMs > 0) start()
  })

  watch(
    () => userStore.isLogin,
    async (ok) => {
      stop()
      if (!ok) return
      await loadIdlePolicy()
      if (idleMs > 0) start()
    },
  )

  onUnmounted(() => {
    disposed = true
    stop()
  })
}
