<script setup lang="ts">
/**
 * 个人中心：左侧功能菜单 + 右侧内容面板（对齐 admin）。
 * 未接入后端的模块用占位面板展示；移动端切换为顶部横向菜单。
 */
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'

import { useUserStore } from '@/stores/user'

import EmailPanel from './panels/email-panel.vue'
import PasswordPanel from './panels/password-panel.vue'
import PlaceholderPanel from './panels/placeholder-panel.vue'
import ProfilePanel from './panels/profile-panel.vue'

defineOptions({ name: 'PortalProfile' })

type PanelKey = 'profile' | 'password' | 'email' | 'message' | 'notice' | 'login-log' | 'oper-log'

const route = useRoute()
const userStore = useUserStore()

const menus: { key: PanelKey; label: string; icon: string }[] = [
  { key: 'profile', label: '个人中心', icon: 'user' },
  { key: 'password', label: '修改密码', icon: 'lock' },
  { key: 'email', label: '绑定邮箱', icon: 'mail' },
  { key: 'message', label: '我的消息', icon: 'mail' },
  { key: 'notice', label: '通知公告', icon: 'volume-notice' },
  { key: 'login-log', label: '登录日志', icon: 'log' },
  { key: 'oper-log', label: '操作日志', icon: 'history' },
]

/** 合法面板 key；非法值回退个人中心 */
function normalizeTab(raw: unknown): PanelKey {
  const hit = menus.find((m) => m.key === raw)
  return hit ? hit.key : 'profile'
}

const activeKey = ref<PanelKey>(normalizeTab(route.query.tab))

// 路由 query 变化时同步面板
watch(
  () => route.query.tab,
  (tab) => {
    if (tab != null) activeKey.value = normalizeTab(tab)
  },
)

// 强制改密时锁定到修改密码面板
watch(
  () => userStore.mustChangePassword,
  (must) => {
    if (must) activeKey.value = 'password'
  },
  { immediate: true },
)

const tip = computed(() =>
  userStore.mustChangePassword ? '首次登录或密码已过期，请先修改密码' : '',
)

const activeMenu = computed(() => menus.find((m) => m.key === activeKey.value))
</script>

<template>
  <div class="profile-page">
    <AAlert v-if="tip" type="warning" show-icon :message="tip" class="tip" />

    <ACard :bordered="false" class="profile-sider">
      <div class="sider-title">个人中心</div>
      <div
        v-for="m in menus"
        :key="m.key"
        class="sider-item"
        :class="{ active: m.key === activeKey }"
        @click="activeKey = m.key"
      >
        <IconParkUser v-if="m.icon === 'user'" :size="16" />
        <IconParkLock v-else-if="m.icon === 'lock'" :size="16" />
        <IconParkMail v-else-if="m.icon === 'mail'" :size="16" />
        <IconParkVolumeNotice v-else-if="m.icon === 'volume-notice'" :size="16" />
        <IconParkLog v-else-if="m.icon === 'log'" :size="16" />
        <IconParkHistory v-else-if="m.icon === 'history'" :size="16" />
        <span class="sider-label">{{ m.label }}</span>
      </div>
    </ACard>

    <div class="profile-main">
      <template v-if="activeKey === 'profile'">
        <ProfilePanel />
      </template>
      <template v-else-if="activeKey === 'password'">
        <PasswordPanel />
      </template>
      <template v-else-if="activeKey === 'email'">
        <EmailPanel />
      </template>
      <PlaceholderPanel
        v-else-if="activeKey === 'message'"
        title="我的消息"
        description="消息中心暂未接入"
      />
      <PlaceholderPanel
        v-else-if="activeKey === 'notice'"
        title="通知公告"
        description="通知公告暂未接入"
      />
      <PlaceholderPanel
        v-else-if="activeKey === 'login-log'"
        title="登录日志"
        description="登录日志暂未接入"
      />
      <PlaceholderPanel
        v-else-if="activeKey === 'oper-log'"
        title="操作日志"
        description="操作日志暂未接入"
      />
      <AEmpty v-else :description="activeMenu?.label" />
    </div>
  </div>
</template>

<style scoped lang="less">
.profile-page {
  display: flex;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  min-height: 0;
  gap: 12px;
  padding: 12px 12px 16px;
}

.tip {
  margin-bottom: 12px;
}

.profile-sider {
  width: 180px;
  flex-shrink: 0;

  :deep(.ant-card-body) {
    padding: 8px;
  }
}

.sider-title {
  padding: 6px 10px 10px;
  font-size: var(--ant-font-size-lg, 16px);
  font-weight: 600;
  color: var(--ant-color-text, rgba(0, 0, 0, 0.88));
}

.sider-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  cursor: pointer;
  border-radius: var(--ant-border-radius, var(--app-border-radius, 6px));
  color: var(--ant-color-text, rgba(0, 0, 0, 0.88));
  font-size: var(--ant-font-size, 14px);
  font-weight: 400;
  user-select: none;

  &:hover {
    background: var(--ant-color-fill-tertiary, rgba(0, 0, 0, 0.06));
  }

  &.active {
    background: var(--ant-color-primary-bg, #e6f4ff);
    color: var(--ant-color-primary, #1677ff);
  }
}

.profile-main {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
}

@media (max-width: 640px) {
  .profile-page {
    flex-direction: column;
    height: auto;
    gap: 12px;
    padding: 16px 16px 24px;
  }

  .profile-sider {
    width: 100%;

    :deep(.ant-card-body) {
      padding: 8px;
    }
  }

  .sider-title {
    display: none;
  }

  /* 移动端菜单横向滚动 */
  :deep(.ant-card-body) {
    display: flex;
    gap: 4px;
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }

  .sider-item {
    flex-shrink: 0;
    padding: 8px 12px;
    min-height: 36px;
  }
}
</style>
