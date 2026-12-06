<script setup lang="ts">
import { computed } from 'vue'

import { useIdleSession } from '@/composables/use-idle-session'
import { LAYOUT_ENUM } from '@/constants/layout'
import { useAppConfigStore } from '@/stores/app-config'

import SideExpandLayout from './side-expand-layout.vue'
import SideLayout from './side-layout.vue'
import TopExpandLayout from './top-expand-layout.vue'
import TopLayout from './top-layout.vue'

const appConfig = useAppConfigStore()
const layout = computed(() => appConfig.state.layout)

// 登录后布局内启用空闲超时提示（后端仍强制校验）
useIdleSession()
</script>

<template>
  <SideLayout v-if="layout === LAYOUT_ENUM.SIDE" />
  <SideExpandLayout v-else-if="layout === LAYOUT_ENUM.SIDE_EXPAND" />
  <TopLayout v-else-if="layout === LAYOUT_ENUM.TOP" />
  <TopExpandLayout v-else />
</template>
