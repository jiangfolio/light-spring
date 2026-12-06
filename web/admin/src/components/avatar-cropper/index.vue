<script setup lang="ts">
/**
 * 头像裁剪弹窗：选图后 1:1 裁剪，确认时导出 ≤256 JPEG Blob。
 */
import { message } from 'antdv-next'
import Cropper from 'cropperjs'
import { nextTick, onBeforeUnmount, ref, watch } from 'vue'
import 'cropperjs/dist/cropper.css'

const open = defineModel<boolean>('open', { default: false })
const emit = defineEmits<{ confirm: [blob: Blob] }>()

const imgRef = ref<HTMLImageElement | null>(null)
const fileInputRef = ref<HTMLInputElement | null>(null)
const previewUrl = ref('')
const confirming = ref(false)
let cropper: Cropper | null = null

function destroyCropper() {
  cropper?.destroy()
  cropper = null
}

function revokePreview() {
  if (previewUrl.value) {
    URL.revokeObjectURL(previewUrl.value)
    previewUrl.value = ''
  }
}

watch(open, async (v) => {
  if (!v) {
    destroyCropper()
    revokePreview()
  }
})

onBeforeUnmount(() => {
  destroyCropper()
  revokePreview()
})

function onPickFile(ev: Event) {
  const input = ev.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return
  if (!file.type.startsWith('image/')) {
    message.warning('请选择图片文件')
    return
  }
  destroyCropper()
  revokePreview()
  previewUrl.value = URL.createObjectURL(file)
  nextTick(() => {
    if (!imgRef.value) return
    // cover 后再略放大，保证可拖动画布上下/左右选区，而不是整图贴边只能裁中间一块
    cropper = new Cropper(imgRef.value, {
      aspectRatio: 1,
      viewMode: 1,
      dragMode: 'move',
      autoCropArea: 0.85,
      background: false,
      movable: true,
      zoomable: true,
      scalable: false,
      rotatable: false,
      cropBoxMovable: true,
      cropBoxResizable: true,
      ready() {
        // cropperjs ready 回调 this 为实例；类型声明误标为 Options
        const instance = this as unknown as Cropper
        const c = instance.getContainerData()
        const i = instance.getImageData()
        const cover = Math.max(c.width / i.naturalWidth, c.height / i.naturalHeight)
        instance.zoomTo(cover * 1.2)
        const size = Math.min(c.width, c.height) * 0.85
        instance.setCropBoxData({
          left: (c.width - size) / 2,
          top: (c.height - size) / 2,
          width: size,
          height: size,
        })
      },
    })
  })
}

async function onConfirm() {
  if (!cropper) {
    message.warning('请先选择图片')
    return
  }
  confirming.value = true
  try {
    // 1. 导出正方形画布并压成 JPEG
    const canvas = cropper.getCroppedCanvas({
      width: 256,
      height: 256,
      imageSmoothingEnabled: true,
      imageSmoothingQuality: 'high',
    })
    const blob = await new Promise<Blob | null>((resolve) =>
      canvas.toBlob((b) => resolve(b), 'image/jpeg', 0.9),
    )
    if (!blob) {
      message.error('裁剪失败')
      return
    }
    // 2. 交给外层上传
    emit('confirm', blob)
    open.value = false
  } finally {
    confirming.value = false
  }
}
</script>

<template>
  <AModal
    v-model:open="open"
    title="裁剪头像"
    :confirm-loading="confirming"
    ok-text="确定"
    cancel-text="取消"
    destroy-on-close
    width="520px"
    @ok="onConfirm"
  >
    <div class="crop-toolbar">
      <AButton @click="fileInputRef?.click()">选择图片</AButton>
      <input
        ref="fileInputRef"
        type="file"
        accept="image/*"
        class="hidden-input"
        @change="onPickFile"
      />
      <span class="hint">将裁剪为 1:1，输出约 256×256</span>
    </div>
    <div class="crop-stage">
      <img v-if="previewUrl" ref="imgRef" :src="previewUrl" alt="crop" />
      <div v-else class="crop-placeholder">请选择图片后开始裁剪</div>
    </div>
  </AModal>
</template>

<style scoped lang="less">
.crop-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.hidden-input {
  display: none;
}

.hint {
  color: #999;
  font-size: 12px;
}

.crop-stage {
  width: 100%;
  height: 360px;
  background: #f5f5f5;
  overflow: hidden;
}

.crop-stage img {
  display: block;
  width: 100%;
  max-width: 100%;
}

.crop-placeholder {
  display: flex;
  height: 100%;
  align-items: center;
  justify-content: center;
  color: #bbb;
  font-size: 13px;
}
</style>
