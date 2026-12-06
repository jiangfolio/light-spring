<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

function go(path: string) {
  router.push(path)
}
</script>

<template>
  <footer class="portal-footer">
    <div class="footer-inner">
      <div class="footer-brand">
        <div class="footer-logo">LIGHT</div>
        <p class="footer-desc">基于 go-zero 的一站式前后端分离快速开发平台</p>
      </div>
      <div class="footer-links">
        <div class="footer-col">
          <div class="footer-col-title">产品</div>
          <button type="button" class="footer-link" @click="go('/home')">首页</button>
          <button type="button" class="footer-link" @click="go('/product')">产品</button>
          <button type="button" class="footer-link" @click="go('/solution')">解决方案</button>
        </div>
        <div class="footer-col">
          <div class="footer-col-title">支持</div>
          <button type="button" class="footer-link" @click="go('/docs')">文档</button>
          <button type="button" class="footer-link" @click="go('/about')">关于我们</button>
          <a
            class="footer-link"
            href="https://github.com/jiangfolio/light-gozero"
            target="_blank"
            rel="noopener"
            >GitHub</a
          >
        </div>
        <div class="footer-col">
          <div class="footer-col-title">联系</div>
          <span class="footer-text">邮箱：admin@example.com</span>
          <span class="footer-text">QQ：123456789</span>
        </div>
      </div>
    </div>
    <div class="footer-bottom">
      <span>Copyright © 2026 LIGHT. All rights reserved.</span>
    </div>
  </footer>
</template>

<style scoped lang="less">
.portal-footer {
  flex-shrink: 0;
  width: 100%;
  max-width: 100%;
  overflow-x: clip;
  background: #111111;
  color: rgba(255, 255, 255, 0.85);
  padding: 48px 24px 0;
  box-sizing: border-box;
}

.footer-inner {
  display: flex;
  max-width: 1200px;
  margin: 0 auto;
  gap: 64px;
  padding-bottom: 40px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.footer-brand {
  flex-shrink: 0;
  max-width: 320px;
}

.footer-logo {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;
}

.footer-desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.55);
}

.footer-links {
  display: flex;
  flex: 1;
  gap: 48px;
  justify-content: flex-end;
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.footer-col-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.footer-link {
  border: 0;
  background: transparent;
  padding: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
  cursor: pointer;
  text-align: left;
  text-decoration: none;
  transition: color 0.2s;

  &:hover {
    color: #fff;
  }
}

.footer-text {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.65);
  line-height: 1.7;
}

.footer-bottom {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 0;
  text-align: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.45);
}

@media (max-width: 640px) {
  .portal-footer {
    padding: 32px 16px 0;
  }

  .footer-inner {
    flex-direction: column;
    gap: 32px;
  }

  .footer-links {
    justify-content: flex-start;
    gap: 32px;
    flex-wrap: wrap;
  }
}
</style>
