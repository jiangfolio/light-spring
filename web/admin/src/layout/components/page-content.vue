<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

import { useTabsStore } from '@/stores/tabs'

const route = useRoute()
const tabsStore = useTabsStore()

/** 仅缓存标记了 keepAlive 的已开页签，避免无缓存菜单被误缓存导致脏数据 */
const keepAliveIncludes = computed(() => {
  return tabsStore.tabs.filter((t) => Boolean(t.name) && Boolean(t.keepAlive)).map((t) => t.name)
})
</script>

<template>
  <div class="page-host">
    <router-view v-slot="{ Component }">
      <keep-alive :include="keepAliveIncludes">
        <component :is="Component" :key="route.name" />
      </keep-alive>
    </router-view>
  </div>
</template>

<style scoped>
.page-host {
  display: flex;
  height: 100%;
  min-height: 0;
  flex: 1;
  flex-direction: column;
  overflow: hidden;
}

/*
 * keep-alive 无 DOM；只约束页面根定高与可收缩。
 * 不强制 flex-direction：列表页 .page 自管 column，分栏页 .page-split 自管 row。
 */
.page-host > :deep(*) {
  height: 100%;
  min-height: 0;
  flex: 1;
  box-sizing: border-box;
}
</style>
