<script setup lang="ts">
/**
 * 根配置：主题 token 同步到组件树与静态 message/Modal，并暴露 CSS 变量给自定义样式。
 */
import { ConfigProvider, theme } from 'antdv-next'
import zhCN from 'antdv-next/locale/zh_CN'
import { computed, watchEffect } from 'vue'

const colorPrimary = '#1677ff'
const borderRadius = 6

const themeConfig = computed(() => ({
  algorithm: theme.defaultAlgorithm,
  token: {
    colorPrimary,
    borderRadius,
    borderRadiusLG: borderRadius,
    borderRadiusSM: borderRadius,
    borderRadiusXS: borderRadius,
    borderRadiusOuter: borderRadius,
  },
}))

watchEffect(() => {
  const root = document.documentElement
  root.style.setProperty('--app-primary', colorPrimary)
  root.style.setProperty('--app-border-radius', `${borderRadius}px`)
  ConfigProvider.config({ theme: themeConfig.value })
})
</script>

<template>
  <AConfigProvider :locale="zhCN" :theme="themeConfig">
    <router-view />
  </AConfigProvider>
</template>
