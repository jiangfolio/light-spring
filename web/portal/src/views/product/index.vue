<script setup lang="ts">
/**
 * 产品页：完整官网页结构（Hero + 能力总览 + 图文详情 + CTA）。
 */
import { useRouter } from 'vue-router'

import imgHome from '@/assets/images/home/home.png'
import imgRole from '@/assets/images/home/role.png'
import imgUser from '@/assets/images/home/user.png'

defineOptions({ name: 'PortalProduct' })

const router = useRouter()

const features = [
  { title: '统一认证', desc: '账号密码、短信、扫码等多种登录方式，支持单点登录与会话管理。' },
  { title: '权限管理', desc: 'RBAC 角色权限 + 数据权限，菜单、按钮、接口三级管控。' },
  { title: '配置中心', desc: '系统参数、业务字典、功能开关统一维护，动态生效。' },
  { title: '审计日志', desc: '登录日志、操作日志全量留痕，支持检索与导出。' },
  { title: '组织架构', desc: '公司、部门、岗位树形管理，支持多维度人员归属。' },
  { title: '消息通知', desc: '站内信、公告通知，支持已读未读与定向推送。' },
]

const sections = [
  {
    key: 'secure',
    title: '安全可靠',
    subtitle: '国密加密、会话管理、操作审计',
    desc: '内置 SM2 国密加解密，保障前后端数据传输安全；支持登录锁定、强制改密、操作留痕等企业级安全能力。',
    image: imgHome,
    tone: '#1677ff',
    reverse: false,
  },
  {
    key: 'fast',
    title: '极速响应',
    subtitle: 'go-zero 微服务架构',
    desc: '基于 go-zero 高性能微服务框架，接口毫秒级响应；支持水平扩展，轻松应对高并发场景。',
    image: imgUser,
    tone: '#13c2c2',
    reverse: true,
  },
  {
    key: 'simple',
    title: '简单易用',
    subtitle: '现代化 UI、移动端自适应',
    desc: '简洁大气的界面设计，注重每一行代码细节；支持多端访问，开箱即用，降低学习成本。',
    image: imgRole,
    tone: '#52c41a',
    reverse: false,
  },
]

function go(path: string) {
  router.push(path)
}
</script>

<template>
  <div class="page">
    <section class="band white">
      <div class="hero">
        <div class="badge">LIGHT 产品能力</div>
        <h1 class="hero-title">开箱即用的后台基础能力</h1>
        <p class="hero-desc">
          统一认证、权限、配置、审计等企业级功能内置，<br />
          无需重复造轮子，专注业务开发。
        </p>
        <div class="hero-actions">
          <AButton type="primary" size="large" @click="go('/register')">立即体验</AButton>
          <AButton size="large" @click="go('/docs')">查看文档</AButton>
        </div>
      </div>
    </section>

    <section class="band">
      <div class="section">
        <div class="section-head">
          <h2 class="section-title">核心功能</h2>
          <p class="section-subtitle">覆盖后台系统 80% 通用场景</p>
        </div>
        <div class="grid">
          <div v-for="f in features" :key="f.title" class="card">
            <div class="card-title">{{ f.title }}</div>
            <p class="card-desc">{{ f.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <section
      v-for="(item, index) in sections"
      :key="item.key"
      class="band"
      :class="{ white: index % 2 === 0 }"
    >
      <div class="feature" :class="{ reverse: item.reverse }">
        <div class="visual">
          <img :src="item.image" :alt="item.title" class="visual-img" />
        </div>
        <div class="content">
          <h3 class="feature-title">{{ item.title }}</h3>
          <div class="accent" :style="{ background: item.tone }" />
          <div class="feature-subtitle">{{ item.subtitle }}</div>
          <p class="feature-desc">{{ item.desc }}</p>
        </div>
      </div>
    </section>

    <section class="band white">
      <div class="cta">
        <h2 class="cta-title">开始使用 LIGHT</h2>
        <p class="cta-desc">注册账号，立即体验完整的后台基础能力。</p>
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
  margin: 0 0 32px;
  font-size: 16px;
  line-height: 1.8;
  color: #64748b;
}

.hero-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  justify-content: center;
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
  grid-template-columns: repeat(3, 1fr);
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

.feature {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 64px;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
  padding: 64px 24px;

  &.reverse .visual {
    order: 2;
  }

  @media (max-width: 900px) {
    grid-template-columns: 1fr;
    gap: 32px;

    &.reverse .visual {
      order: 0;
    }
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
}

.feature-subtitle {
  font-size: 17px;
  font-weight: 600;
  color: #475569;
}

.feature-desc {
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: #64748b;
  max-width: 480px;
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
