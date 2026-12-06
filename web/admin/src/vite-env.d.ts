/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_APP_TITLE: string
  readonly VITE_DEV_HOST?: string
  readonly VITE_DEV_PORT?: string
  readonly VITE_PROXY_SYSTEM?: string
  readonly VITE_PROXY_DEMO?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, any>
  export default component
}

declare module 'sm-crypto' {
  export const sm2: {
    doEncrypt: (msg: string, publicKey: string, cipherMode?: number) => string
    doDecrypt: (cipher: string, privateKey: string, cipherMode?: number) => string
  }
}
