import { AntdvNextResolver } from '@antdv-next/auto-import-resolver'
import tailwindcss from '@tailwindcss/vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'
import AutoImport from 'unplugin-auto-import/vite'
import IconsResolver from 'unplugin-icons/resolver'
import Icons from 'unplugin-icons/vite'
import Components from 'unplugin-vue-components/vite'
import { defineConfig, loadEnv } from 'vite'

export default defineConfig(({ mode }) => {
  // 1. 读取 .env.[mode]（仅 VITE_ 前缀）
  const env = loadEnv(mode, process.cwd(), 'VITE_')
  const host = env.VITE_DEV_HOST || '127.0.0.1'
  const port = Number(env.VITE_DEV_PORT) || 8081
  const proxySystem = env.VITE_PROXY_SYSTEM || 'http://127.0.0.1:8888'

  return {
    plugins: [
      vue(),
      tailwindcss(),
      // Vue / Router / Pinia API 自动导入
      AutoImport({
        imports: ['vue', 'vue-router', 'pinia'],
        dts: 'src/auto-imports.d.ts',
        vueTemplate: true,
      }),
      // antdv-next 组件 + IconPark（Iconify JSON，npm 离线）按需自动导入
      Components({
        dts: 'src/components.d.ts',
        resolvers: [
          AntdvNextResolver(),
          IconsResolver({
            prefix: 'Icon',
            // IconParkHome → @iconify-json/icon-park-outline
            alias: {
              park: 'icon-park-outline',
              parkSolid: 'icon-park-solid',
              parkFilled: 'icon-park',
            },
            enabledCollections: ['icon-park-outline', 'icon-park-solid', 'icon-park'],
          }),
        ],
      }),
      // 禁止运行时联网拉 icon；仅用已安装的 @iconify-json/*
      Icons({
        compiler: 'vue3',
        autoInstall: false,
      }),
    ],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url)),
      },
    },
    server: {
      fs: {
        allow: ['..'],
      },
      host,
      port,
      proxy: {
        // 应用 API 统一 /api/v1/... → system
        '/api': {
          target: proxySystem,
          changeOrigin: true,
        },
      },
    },
  }
})
