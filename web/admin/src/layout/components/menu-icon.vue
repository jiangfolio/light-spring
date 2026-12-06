<script setup lang="ts">
/**
 * 菜单 icon 字段存 IconPark outline 名（如 setting-two），按名取本地 SVG body 渲染。
 */
import { computed, ref, watchEffect } from 'vue'

import { resolveIconPark } from '@/lib/icon-park'

const props = defineProps<{ name?: string; size?: number | string }>()

const resolved = computed(() => resolveIconPark(props.name))

const px = computed(() => {
  const n = Number(props.size)
  return Number.isFinite(n) && n > 0 ? n : 16
})

const svgEl = ref<SVGSVGElement | null>(null)

// 将本地 IconPark SVG path 写入节点
watchEffect(() => {
  if (svgEl.value) {
    svgEl.value.innerHTML = resolved.value.body
  }
})
</script>

<template>
  <svg
    ref="svgEl"
    class="menu-icon"
    xmlns="http://www.w3.org/2000/svg"
    :width="px"
    :height="px"
    :viewBox="`0 0 ${resolved.w} ${resolved.h}`"
  />
</template>

<style scoped>
.menu-icon {
  display: inline-block;
  vertical-align: middle;
  flex-shrink: 0;
  fill: currentColor;
}
</style>
