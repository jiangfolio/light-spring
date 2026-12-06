<script setup lang="ts">
/**
 * 门户首页：小诺风格官网落地页。
 * Hero + 多个交错 section（左图右文 / 左文右图）+ 公告/信息。
 */
import { useRouter } from 'vue-router'

import imgHome from '@/assets/images/home/home.png'
import imgRole from '@/assets/images/home/role.png'
import imgUser from '@/assets/images/home/user.png'

defineOptions({ name: 'PortalHome' })

const router = useRouter()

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
  <div class="home-page">
    <!-- Hero：白底全宽 -->
    <section class="hero-band">
      <div class="hero">
        <div class="hero-badge">
          <IconParkFire :size="14" style="margin-right: 4px" />
          企业级微服务门户
        </div>
        <h1 class="hero-title">LIGHT</h1>
        <h2 class="hero-subtitle">基于 go-zero 的一站式前后端分离快速开发平台</h2>
        <p class="hero-desc">
          内置 SM2 国密加密、会话管理、操作审计等企业级安全能力，<br />
          支持多租户、多应用统一认证，助力业务快速上线。
        </p>
        <div class="hero-actions">
          <AButton type="primary" size="large" @click="go('/login')">
            <template #icon><IconParkRight :size="16" /></template>
            登录
          </AButton>
          <AButton size="large" @click="go('/register')">注册</AButton>
        </div>
      </div>
    </section>

    <!-- 交错 Section：奇数白底、偶数透出 body 灰底 -->
    <section
      v-for="(item, index) in sections"
      :key="item.key"
      class="feature-band"
      :class="{ white: index % 2 === 0 }"
    >
      <div class="feature-section" :class="{ reverse: item.reverse }">
        <div class="section-visual">
          <div class="visual-frame">
            <img :src="item.image" :alt="item.title" class="visual-img" />
          </div>
        </div>
        <div class="section-content">
          <h3 class="section-title">{{ item.title }}</h3>
          <div class="section-accent" :style="{ background: item.tone }" />
          <div class="section-subtitle">{{ item.subtitle }}</div>
          <p class="section-desc">{{ item.desc }}</p>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped lang="less">
.home-page {
  display: flex;
  width: 100%;
  max-width: 100%;
  min-width: 0;
  flex-direction: column;
  gap: 0;
  padding: 0;
  overflow-x: clip;
}

/* 全宽色带：避免 100vw 导致横向滚动 */
.hero-band {
  width: 100%;
  background: #fff;
}

.feature-band {
  width: 100%;

  &.white {
    background: #fff;
  }
}

/* Hero */
.hero {
  display: flex;
  box-sizing: border-box;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 48px 32px 64px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  padding: 6px 14px;
  margin-bottom: 28px;
  border-radius: 999px;
  background: rgba(22, 119, 255, 0.06);
  border: 1px solid rgba(22, 119, 255, 0.12);
  font-size: 13px;
  font-weight: 500;
  color: #1677ff;
}

.hero-title {
  margin: 0 0 16px;
  font-size: 48px;
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: -1px;
  color: #1677ff;
}

.hero-subtitle {
  margin: 0 0 20px;
  font-size: 24px;
  font-weight: 600;
  line-height: 1.3;
  color: #1e293b;
}

.hero-desc {
  margin: 0 0 36px;
  font-size: 16px;
  line-height: 1.8;
  color: #64748b;
}

.hero-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  justify-content: center;

  :deep(.ant-btn) {
    height: 40px;
    padding: 0 24px;
    font-size: 15px;
  }
}

/* 交错 Section 内容区 */
.feature-section {
  display: grid;
  box-sizing: border-box;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 64px;
  align-items: center;
  padding: 64px 32px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;

  &.reverse {
    .section-visual {
      order: 2;
    }

    .section-content {
      order: 1;
    }
  }
}

.section-visual {
  display: flex;
  justify-content: center;
}

.visual-frame {
  display: flex;
  justify-content: center;
  width: 100%;
}

.visual-img {
  display: block;
  max-width: 100%;
  height: auto;
  border-radius: 12px;
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
}

.section-content {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
}

.section-title {
  margin: 0;
  font-size: 32px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.2;
}

.section-accent {
  width: 48px;
  height: 4px;
  border-radius: 2px;
}

.section-subtitle {
  font-size: 17px;
  font-weight: 600;
  color: #475569;
}

.section-desc {
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: #64748b;
  max-width: 480px;
}

/* 响应式 */
@media (max-width: 900px) {
  .feature-section {
    grid-template-columns: 1fr;
    gap: 32px;
    padding: 48px 24px;

    &.reverse {
      .section-visual {
        order: 0;
      }

      .section-content {
        order: 1;
      }
    }
  }

  .section-content {
    align-items: center;
    text-align: center;
  }
}

@media (max-width: 640px) {
  .hero {
    padding: 32px 16px 40px;
  }

  .hero-title {
    font-size: 32px;
  }

  .hero-subtitle {
    font-size: 18px;
  }

  .hero-desc {
    font-size: 14px;
    margin-bottom: 28px;
  }

  .hero-actions {
    gap: 12px;

    :deep(.ant-btn) {
      height: 36px;
      padding: 0 20px;
      font-size: 14px;
    }
  }

  .section-title {
    font-size: 24px;
  }

  .section-subtitle {
    font-size: 15px;
  }

  .section-desc {
    font-size: 14px;
  }
}
</style>
