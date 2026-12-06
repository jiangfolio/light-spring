<script setup lang="ts">
/**
 * 文档页：完整官网页结构（Hero + 快速开始 + 文档导航 + FAQ + CTA）。
 */
import { useRouter } from 'vue-router'

defineOptions({ name: 'PortalDocs' })

const router = useRouter()

const steps = [
  { title: '环境准备', desc: '安装 Go 1.22+、Node 20+、MySQL 8+，克隆仓库。' },
  { title: '启动后端', desc: '配置数据库连接，一键启动 system 与 portal 服务。' },
  { title: '启动前端', desc: '进入 web/admin 与 web/portal，pnpm dev 启动。' },
  { title: '部署上线', desc: 'Docker Compose 编排，CI/CD 自动构建发布。' },
]

const groups = [
  {
    title: '快速开始',
    items: ['环境准备', '一键启动', '目录结构', '开发规范'],
  },
  {
    title: '后端',
    items: ['API 定义', '服务调用', '中间件', '错误处理'],
  },
  {
    title: '前端',
    items: ['路由', '状态管理', '组件封装', '样式主题'],
  },
  {
    title: '部署运维',
    items: ['Docker', 'CI/CD', '日志监控', '性能调优'],
  },
]

const faqs = [
  {
    q: '如何新增一个业务模块？',
    a: '在 service 下新建 API/RPC 服务，定义 .api 文件，使用 goctl 生成代码。',
  },
  { q: '前后端如何联调？', a: '前端通过 vite proxy 转发到后端服务，统一使用 /api/xxx 前缀。' },
  { q: '权限如何控制？', a: '基于 RBAC 模型，在管理端配置角色与资源，前端按钮级控制。' },
  { q: '如何接入第三方登录？', a: '在 auth 模块扩展 OAuth2 协议，支持 GitHub、微信等。' },
]

function go(path: string) {
  router.push(path)
}
</script>

<template>
  <div class="page">
    <section class="band white">
      <div class="hero">
        <div class="badge">LIGHT 开发文档</div>
        <h1 class="hero-title">从环境到部署的一站式指引</h1>
        <p class="hero-desc">
          完整的开发指南、最佳实践与常见问题，<br />
          帮助团队快速上手并落地生产环境。
        </p>
        <div class="hero-actions">
          <AButton type="primary" size="large" @click="go('/register')">开始学习</AButton>
          <AButton size="large" href="https://github.com/jiangfolio/light-gozero" target="_blank">
            GitHub
          </AButton>
        </div>
      </div>
    </section>

    <section class="band">
      <div class="section">
        <div class="section-head">
          <h2 class="section-title">快速开始</h2>
          <p class="section-subtitle">四步完成从 0 到 1 的搭建</p>
        </div>
        <div class="steps">
          <div v-for="(s, i) in steps" :key="s.title" class="step">
            <div class="step-num">{{ i + 1 }}</div>
            <div class="step-body">
              <div class="step-title">{{ s.title }}</div>
              <p class="step-desc">{{ s.desc }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="band white">
      <div class="section">
        <div class="section-head">
          <h2 class="section-title">文档导航</h2>
          <p class="section-subtitle">按主题查找你需要的内容</p>
        </div>
        <div class="grid">
          <div v-for="g in groups" :key="g.title" class="card">
            <div class="card-title">{{ g.title }}</div>
            <ul class="links">
              <li v-for="it in g.items" :key="it">
                <a href="#" class="link">{{ it }}</a>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </section>

    <section class="band">
      <div class="section">
        <div class="section-head">
          <h2 class="section-title">常见问题</h2>
          <p class="section-subtitle">快速定位并解决问题</p>
        </div>
        <div class="faqs">
          <div v-for="f in faqs" :key="f.q" class="faq">
            <div class="faq-q">{{ f.q }}</div>
            <p class="faq-a">{{ f.a }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="band white">
      <div class="cta">
        <h2 class="cta-title">还有疑问？</h2>
        <p class="cta-desc">查阅源码或提交 Issue，社区会尽快回复。</p>
        <AButton
          type="primary"
          size="large"
          href="https://github.com/jiangfolio/light-gozero"
          target="_blank"
        >
          前往 GitHub
        </AButton>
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

.steps {
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-width: 720px;
  margin: 0 auto;
}

.step {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.step-num {
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #1677ff;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.step-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.step-desc {
  margin: 0;
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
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
  margin-bottom: 16px;
}

.links {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.link {
  font-size: 14px;
  color: #1677ff;
  text-decoration: none;

  &:hover {
    text-decoration: underline;
  }
}

.faqs {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-width: 800px;
  margin: 0 auto;
}

.faq {
  padding: 20px;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  background: #fff;
}

.faq-q {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 8px;
}

.faq-a {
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
