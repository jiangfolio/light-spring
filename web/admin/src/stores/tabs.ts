import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export type TabItem = {
  path: string
  fullPath: string
  name: string
  title: string
  /** 菜单图标名，与 route.meta.icon / 侧栏 MenuIcon 一致 */
  icon?: string
  affix?: boolean
  /** 是否纳入 keep-alive，来自 route.meta.keepAlive */
  keepAlive?: boolean
}

/**
 * 多页签：affix 与动态分列存储，展示时 affix 始终在左。
 */
export const useTabsStore = defineStore('tabs', () => {
  const affixTabs = ref<TabItem[]>([])
  const dynamicTabs = ref<TabItem[]>([])
  const activePath = ref('')

  /** 对外合并列表：affix 在左，动态在右 */
  const tabs = computed(() => [...affixTabs.value, ...dynamicTabs.value])

  function findExisting(path: string): TabItem | undefined {
    return (
      affixTabs.value.find((t) => t.path === path) || dynamicTabs.value.find((t) => t.path === path)
    )
  }

  function patchTab(exist: TabItem, tab: TabItem) {
    if (tab.title) exist.title = tab.title
    if (tab.fullPath) exist.fullPath = tab.fullPath
    if (tab.icon) exist.icon = tab.icon
    if (tab.keepAlive !== undefined) exist.keepAlive = tab.keepAlive
  }

  function openTab(tab: TabItem) {
    // 1. 两边按 path 查重，已存在则回写元数据
    const exist = findExisting(tab.path)
    if (exist) {
      patchTab(exist, tab)
      activePath.value = tab.path
      return
    }
    // 2. 按 affix 落入对应列表，保证固定页签不会混进动态区
    if (tab.affix) {
      affixTabs.value.push(tab)
    } else {
      dynamicTabs.value.push(tab)
    }
    activePath.value = tab.path
  }

  function closeTab(path: string) {
    // 1. 只允许关闭动态页签
    const idx = dynamicTabs.value.findIndex((t) => t.path === path)
    if (idx < 0) return
    dynamicTabs.value.splice(idx, 1)
    // 2. 关闭的是当前页时，优先同下标邻居，再动态末项，再最后一个 affix
    if (activePath.value === path) {
      const next =
        dynamicTabs.value[idx] ||
        dynamicTabs.value[idx - 1] ||
        dynamicTabs.value[dynamicTabs.value.length - 1] ||
        affixTabs.value[affixTabs.value.length - 1]
      activePath.value = next?.path || ''
    }
  }

  function closeOthers(path: string) {
    // 保留全部 affix；动态区只留当前 path（若它在动态中）
    dynamicTabs.value = dynamicTabs.value.filter((t) => t.path === path)
    activePath.value = path
  }

  function closeAll() {
    // 只清动态，affix 保留在左侧
    dynamicTabs.value = []
    activePath.value = affixTabs.value[0]?.path || ''
  }

  /** 清理缓存：只清动态页签，不动 affix */
  function reset() {
    dynamicTabs.value = []
    const stillActive = tabs.value.some((t) => t.path === activePath.value)
    if (!stillActive) {
      activePath.value = affixTabs.value[0]?.path || ''
    }
  }

  /** 登出：两边全部清空 */
  function resetAll() {
    affixTabs.value = []
    dynamicTabs.value = []
    activePath.value = ''
  }

  return {
    tabs,
    activePath,
    openTab,
    closeTab,
    closeOthers,
    closeAll,
    reset,
    resetAll,
  }
})
