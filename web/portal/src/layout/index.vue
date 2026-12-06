<script setup lang="ts">
import LayoutFooter from './components/layout-footer.vue'
import LayoutHeader from './components/layout-header.vue'
</script>

<template>
  <div class="portal-layout">
    <LayoutHeader />

    <main class="portal-main">
      <div class="portal-main-inner">
        <router-view />
      </div>
    </main>

    <LayoutFooter />
  </div>
</template>

<style scoped lang="less">
.portal-layout {
  display: flex;
  flex-direction: column;
  min-height: 100%;
  min-height: 100dvh;
  width: 100%;
  max-width: 100%;
  overflow-x: clip;
}

.portal-main {
  flex: 1;
  min-height: 0;
  -webkit-overflow-scrolling: touch;
}

.portal-main-inner {
  width: 100%;
}
</style>
