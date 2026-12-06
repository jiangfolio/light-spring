import { createRouter, createWebHistory } from 'vue-router'

import { setupRouterGuard } from './guard'
import { constantRoutes } from './routes'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: constantRoutes,
  scrollBehavior: () => ({ left: 0, top: 0 }),
})

setupRouterGuard(router)

// 避免未捕获导航错误触发 VUE_ROUTER_R0010 警告
router.onError((err) => {
  console.error('[router]', err)
})

export default router
