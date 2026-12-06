<script setup lang="ts">
/**
 * 关于我们页：完整官网页结构（Hero + 介绍图文 + 价值观 + 联系 + CTA）。
 */
import { useRouter } from 'vue-router'

import imgHome from '@/assets/images/home/home.png'

defineOptions({ name: 'PortalAbout' })

const router = useRouter()

const values = [
  { title: '轻量', desc: '保持简单，拒绝过度设计' },
  { title: '简洁', desc: '界面干净，交互直观' },
  { title: '安全', desc: '国密加密，权限可控' },
  { title: '高效', desc: '开箱即用，快速交付' },
]

const contacts = [
  { label: '邮箱', value: 'admin@example.com' },
  { label: 'QQ', value: '123456789' },
]

function go(path: string) {
  router.push(path)
}
</script>

<template>
  <div class="page">
    <section class="band white">
      <div class="hero">
        <div class="badge">关于 LIGHT</div>
        <h1 class="hero-title">轻量 · 简洁 · 安全的一站式开发平台</h1>
        <p class="hero-desc">
          基于 go-zero 与 Vue3 构建，<br />
          为团队提供开箱即用的企业级后台基础能力。
        </p>
      </div>
    </section>

    <section class="band">
      <div class="feature">
        <div class="visual">
          <img :src="imgHome" alt="LIGHT" class="visual-img" />
        </div>
        <div class="content">
          <h3 class="feature-title">为什么做 LIGHT</h3>
          <div class="accent" />
          <p class="feature-desc">
            后台系统开发中存在大量重复工作：登录、权限、配置、审计…… LIGHT
            把这些通用能力沉淀为统一底座，让团队专注业务创新， 而不是重复造轮子。
          </p>
        </div>
      </div>
    </section>

    <section class="band white">
      <div class="section">
        <div class="section-head">
          <h2 class="section-title">我们的价值观</h2>
          <p class="section-subtitle">指导产品设计与技术选型的基本原则</p>
        </div>
        <div class="grid">
          <div v-for="v in values" :key="v.title" class="card">
            <div class="card-title">{{ v.title }}</div>
            <p class="card-desc">{{ v.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="band">
      <div class="section">
        <div class="section-head">
          <h2 class="section-title">联系我们</h2>
          <p class="section-subtitle">商务合作、技术交流或问题反馈</p>
        </div>
        <div class="contact">
          <p v-for="c in contacts" :key="c.label" class="contact-item">
            <span class="label">{{ c.label }}：</span>{{ c.value }}
          </p>
        </div>
      </div>
    </section>

    <section class="band white">
      <div class="cta">
        <h2 class="cta-title">开始使用 LIGHT</h2>
        <p class="cta-desc">注册账号，体验完整的后台基础能力。</p>
        <AButton type="primary" size="large" @click="go('/register')">免费注册</AButton>
      </div>
    </section>
  </div>
</template>

<style scoped lang="less">
.page {
  width: 100%;
  overflow-x: clip;
}

.band {
  width: 100%;

  &.white {
    background: #fff;
  }
}

.hero {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 64px 24px 80px;
}

.badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 14px;
  margin-bottom: 20px;
  border-radius: 999px;
  background: rgba(22, 119, 255, 0.06);
  border: 1px solid rgba(22, 119, 255, 0.12);
  font-size: 13px;
  font-weight: 500;
  color: #1677ff;
}

.hero-title {
  margin: 0 0 16px;
  font-size: 40px;
  font-weight: 700;
  line-height: 1.2;
  color: #1e293b;
}

.hero-desc {
  margin: 0;
  font-size: 16px;
  line-height: 1.8;
  color: #64748b;
}

.feature {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 64px;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 64px 24px;

  @media (max-width: 900px) {
    grid-template-columns: 1fr;
    gap: 32px;
  }
}

.visual {
  display: flex;
  justify-content: center;
}

.visual-img {
  display: block;
  max-width: 100%;
  height: auto;
  border-radius: 12px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
}

.content {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
}

.feature-title {
  margin: 0;
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.accent {
  width: 48px;
  height: 4px;
  border-radius: 2px;
  background: #1677ff;
}

.feature-desc {
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: #64748b;
  max-width: 480px;
}

.section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 64px 24px;
}

.section-head {
  text-align: center;
  margin-bottom: 48px;
}

.section-title {
  margin: 0 0 12px;
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
}

.section-subtitle {
  margin: 0;
  font-size: 16px;
  color: #64748b;
}

.grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;

  @media (max-width: 900px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 600px) {
    grid-template-columns: 1fr;
  }
}

.card {
  padding: 24px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  background: #fff;
  text-align: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
}

.card-desc {
  margin: 0;
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
}

.contact {
  max-width: 400px;
  margin: 0 auto;
  text-align: center;
}

.contact-item {
  margin: 0 0 12px;
  font-size: 15px;
  color: #64748b;
}

.label {
  font-weight: 500;
  color: #1e293b;
}

.cta {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 64px 24px;
}

.cta-title {
  margin: 0 0 12px;
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
}

.cta-desc {
  margin: 0 0 24px;
  font-size: 16px;
  color: #64748b;
}
</style>
