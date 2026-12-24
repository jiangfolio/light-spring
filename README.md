<div align="center">

# light-spring

**基于 Spring Boot 的国密友好全栈脚手架**

组织与权限 · 登录与审计 · 国密传输 · 可扩展业务服务 · 门户端公开站点

产品形态对齐 [light-gozero](https://github.com/jiangfolio/light-gozero)

[![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5-red)](https://baomidou.com/)
[![Sa-Token](https://img.shields.io/badge/Sa--Token-1.44-blue)](https://sa-token.cc/)
[![Redis](https://img.shields.io/badge/Redis-Session-DC382D?logo=redis&logoColor=white)](https://redis.io/)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](./LICENSE)

</div>

---

## 界面预览

<div align="center">

**登录页**

![登录页](docs/screenshots/login.png)

</div>

| 首页 | 用户管理 |
|:---:|:---:|
| ![首页](docs/screenshots/home.png) | ![用户管理](docs/screenshots/user.png) |

| 角色管理 | 操作日志 |
|:---:|:---:|
| ![角色管理](docs/screenshots/role.png) | ![操作日志](docs/screenshots/oper-log.png) |

**门户端**

| 门户首页 | 个人中心 |
|:---:|:---:|
| ![门户首页](docs/screenshots/portal-home.png) | ![个人中心](docs/screenshots/portal-profile.png) |

## 开箱能力

- 账号与登录：账密/邮箱验证码、忘记密码、验证码、失败锁定、密码策略、空闲超时、并发会话上限、会话踢出；传输国密密文，存储 bcrypt；Sa-Token + Redis
- 组织与权限：资源树（目录 / 菜单 / 按钮）、RBAC、数据范围
- 系统管理：组织、用户、角色、资源、字典、动态配置、通知公告、对象存储（本地签名 URL，运营项热更新）
- 门户端：公开站点 + 自助注册 + 个人中心；独立 `biz_user` 体系
- 通知公告：管理端 CRUD；登录用户可读已发布列表与详情
- 审计：登录日志、操作日志、中文摘要、敏感字段脱敏、CSV 导出
- 运行时防护：公开接口限流（含门户注册）；敏感操作二次确认（`X-Reauth-Ticket`）
- 管理端：登录、工作台、个人中心；侧边 / 顶部布局；菜单与按钮权限跟资源树走
- 扩展：`dev-system` 底座 + `dev-portal` 门户 + `demoservice` 示例；公共能力在 `dev-shared/`；前端在 `web/admin`、`web/portal`

## 安全情况

主要业务服务为 `system`（管理端）和 `portal`（门户）。`demoservice` 仅为扩服务示例，生产环境应限制其访问范围。

- 身份认证：账密或邮箱验证码一步登录；图形验证码；密码策略/历史/过期/弱口令拒绝；失败锁定（锁定即吊销会话）；忘记密码邮箱找回；个人中心绑定邮箱
- 会话控制：绝对有效期 + 空闲超时 + 并发上限；可配 IP/UA 绑定；敏感操作需密码二次确认（`X-Reauth-Ticket`）
- 权限控制：RBAC、数据范围；三员角色种子（`sys_admin` / `sec_admin` / `audit_admin`）；用户解锁
- 审计追踪：登录/操作日志、敏感字段脱敏、CSV 导出、SM3 哈希链与完整性巡检；应用**不提供**审计删改接口
- 数据传输：敏感字段国密（SM2）密文传输；TLS 由前置网关终止
- 访问防护：公开鉴权/发码/找回限流、批量上限

部署时需结合实际环境配置数据库更新和安全验证，相关脚本位于 `deploy/sql/` 与 `scripts/`。商用密码产品证书、国密 TLS、主机加固、集中告警等由运行环境负责。

## 技术选型

- 后端：JDK 25 · [Spring Boot 4.2](https://spring.io/projects/spring-boot) · MyBatis-Plus · Sa-Token · MySQL · Redis · Hutool · Lombok
- 前端：Vue 3 · TypeScript · Vite · Pinia · [antdv-next](https://antdv-next.com/)（管理端 + 门户端，pnpm workspace）
- 工程：Maven 多模块；约定见 [`.cursor/rules`](.cursor/rules/)

```text
.
├── dev-shared/          跨应用共享能力（响应、异常、分页、存储、国密等）
├── deploy/sql/          最终初始化 DDL（含种子账号）
├── docs/apis/           HTTP API 契约说明
├── scripts/             e2e / 冒烟脚本
├── web/
│   ├── admin/           管理端
│   └── portal/          门户端（公开站点 + 个人中心）
└── dev-service/
    ├── dev-system/      账号、权限、字典、配置、审计、文件
    ├── dev-portal/      门户后端（注册、登录、资料、改密）
    └── demoservice/     扩服务时的最小样例
```

## 本地体验

本机需要 JDK 25、Maven、MySQL、Redis，以及 Node（pnpm）。演示库名 `light_spring`。

```bash
git clone git@github.com:jiangfolio/light-spring.git
cd light-spring
git submodule update --init --recursive
make hooks              # 启用分支切换后的空目录清理

export JAVA_HOME=/path/to/jdk-25
export PATH="$JAVA_HOME/bin:$PATH"

# 管理端
make init-sql          # 导入库表与种子数据（默认 docker 容器名 mysql）
make run-system        # 后端  :8888
make web-install
make web-dev           # 管理端 :8081

# 门户端（另开终端）
make run-portal        # 门户后端 :8890
make portal-web-dev    # 门户前端 :8082
```

- 管理端 http://127.0.0.1:8081 ，演示账号 `superadmin` / `Admin@123456`
- 门户端 http://127.0.0.1:8082 ，游客可访问公开页，注册后进入个人中心

仓库内密钥仅供本地演示。更多命令见 `make help`。

全量接口回归：`bash scripts/e2e_all.sh`（需已启动 system / portal + MySQL / Redis）。

主配置：[`dev-service/dev-system/dev-system-app/src/main/resources/application.yml`](dev-service/dev-system/dev-system-app/src/main/resources/application.yml)；运营存储等配置在 `sys_config`，可热更新。

## License

[Apache License 2.0](LICENSE) · 版权声明见 [NOTICE](NOTICE)

对齐产品形态：[light-gozero](https://github.com/jiangfolio/light-gozero) · 基于 [Spring Boot](https://spring.io/projects/spring-boot)
