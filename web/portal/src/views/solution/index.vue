<script setup lang="ts">
/**
 * 解决方案页：完整官网页结构（Hero + 方案图文 + 场景卡片 + CTA）。
 */
import { useRouter } from 'vue-router'

import imgHome from '@/assets/images/home/home.png'
import imgRole from '@/assets/images/home/role.png'
import imgUser from '@/assets/images/home/user.png'

defineOptions({ name: 'PortalSolution' })

const router = useRouter()

const solutions = [
  {
    key: 'portal',
    title: '企业门户',
    subtitle: '官网 + 管理后台一体化',
    desc: '一套代码同时支撑对外官网与内部管理后台，统一账号体系与权限模型，降低维护成本。',
    image: imgHome,
    tone: '#1677ff',
    reverse: false,
  },
  {
    key: 'saas',
    title: 'SaaS 平台',
    subtitle: '多租户、套餐、计费',
    desc: '基于多租户架构，支持租户隔离、套餐配置与计费对接，快速搭建标准化 SaaS 产品。',
    image: imgUser,
    tone: '#13c2c2',
    reverse: true,
  },
  {
    key: 'admin',
    title: '中后台系统',
    subtitle: 'ERP / CRM / 进销存',
    desc: '提供组织架构、权限、审计等底座能力，让团队聚焦业务模块开发，缩短交付周期。',
    image: imgRole,
    tone: '#52c41a',
    reverse: false,
  },
]

const scenes = [
  { title: '初创团队', desc: '快速验证业务，低成本上线' },
  { title: '中小企业', desc: '规范化管理，提升协作效率' },
  { title: '大型企业', desc: '多系统集成，统一权限审计' },
  { title: '外包交付', desc: '标准底座，缩短项目周期' },
]

function go(path: string) {
  router.push(path)
}
</script>

<template>
  <div class="page">
    <section class="band white">
      <div class="hero">
        <div class="badge">LIGHT 解决方案</div>
        <h1 class="hero-title">覆盖多场景的一站式开发平台</h1>
        <p class="hero-desc">
          无论企业门户、SaaS 还是内部中后台，<br />
          基于统一底座快速搭建，灵活扩展。
        </p>
        <div class="hero-actions">
          <AButton type="primary" size="large" @click="go('/register')">开始搭建</AButton>
          <AButton size="large" @click="go('/about')">联系我们</AButton>
        </div>
      </div>
    </section>

    <section
      v-for="(item, index) in solutions"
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
      <div class="section">
        <div class="section-head">
          <h2 class="section-title">适用场景</h2>
          <p class="section-subtitle">不同规模、不同阶段的团队都能快速落地</p>
        </div>
        <div class="grid">
          <div v-for="s in scenes" :key="s.title" class="card">
            <div class="card-title">{{ s.title }}</div>
            <p class="card-desc">{{ s.desc }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="band">
      <div class="cta">
        <h2 class="cta-title">没有找到匹配的方案？</h2>
        <p class="cta-desc">告诉我们你的业务场景，一起探讨如何基于 LIGHT 落地。</p>
        <AButton type="primary" size="large" @click="go('/about')">联系我们</AButton>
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
