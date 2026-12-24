# DDD 六边形架构 · 分层与包放置规范

> 本规范描述 `light-spring` 的「一个仓库 · 多个应用」DDD 六边形结构。
> 新增功能、迁移旧代码、排查依赖时，先对照本文决定「代码放在哪个目录、以什么状态出现、由谁调用」。

---

## 1. 心智模型

把每个应用看成一个六边形：

- **中心（domain）**：业务规则与模型，只知道「要做什么」，不关心数据库/HTTP/第三方 SDK。
- **端口（port）**：domain 声明的「我需要什么能力」，只有接口。
- **适配器（adapter）**：infrastructure 用具体技术实现端口；trigger 把外部请求送进用例层。
- **用例层（case，包 `cases`）**：用例编排、事务边界、DTO 与领域对象的转换。
- **组装根（app）**：启动、配置、Bean 装配。

依赖方向只有一条铁律：

```text
外层依赖内层；内层绝不依赖外层。
domain ← case ← trigger
domain ← infrastructure
trigger / infrastructure ← app
```

---

## 2. 模块清单

### 2.1 共享层 `shared/`

单一 Maven 模块，一个 `src`，按职责分包：

| 包 | 职责 | 何时新增 |
|---|---|---|
| `types` | 全局类型（`BizException`、`ApiResponse` 等）+ **跨应用端口契约**（`types.port`） | 多个应用都要用的纯类型/契约放这里 |
| `infrastructure.security` | 国密 SM2、BCrypt 密码策略、OTP、审计链哈希 | 安全相关基础能力 |
| `infrastructure.web` | 全局异常、Jackson、CSV | Web 通用能力 |
| `infrastructure.mybatis` | MyBatis-Plus 装配、分页插件 | 持久化基础能力 |
| `infrastructure.cache` | Caffeine/Redis、`sys_config` 代际缓存 | 缓存/动态配置 |
| `infrastructure.storage` | local/S3 对象存储、文件类型校验 | 对象存储 |
| `infrastructure.auth` | Sa-Token、`CurrentUser` | 认证会话 |

> 共享层只放「技术能力/纯类型」，不放任何业务上下文（订单、用户、权限等）。各应用统一依赖 artifact `shared`。

### 2.2 用例层 `service/{system|portal}/`（每个应用七模块）

| 模块 | 一句话 | 依赖 |
|---|---|---|
| `{app}-types` | 本应用私有常量/枚举（`Perm`、`ApiPaths`、realm） | `shared`（`types`） |
| `{app}-api` | 对外 HTTP DTO + 接口 `I{X}Api`（Controller 实现） | `shared`（`types`） |
| `{app}-domain` | 实体/值对象/聚合/领域服务/端口接口 | `{app}-types` + `shared`（`types`） |
| `{app}-case` | **仅复杂编排**：跨上下文/多写/长流程用例 + 事务 + DTO↔Entity；简单 CRUD/只读不建 case | `{app}-domain` + `{app}-api`（横切能力见 §11） |
| `{app}-infrastructure` | 出站适配器：PO/Mapper/仓储实现/端口实现/gateway | `{app}-domain` + `shared` |
| `{app}-trigger` | 入站适配器：Controller/Job/Listener/AOP/Interceptor | `{app}-case` + `{app}-api` + web/auth |
| `{app}-app` | 启动类 + config + resources | `{app}-trigger` + `{app}-infrastructure` |

---

## 3. 完整包树

```text
{base} = io.github.jiangbyte.light.{system|portal}

{base}.types                          # {app}-types
{base}.api.{ctx}.dto                  # {app}-api

{base}.domain.{ctx}                   # {app}-domain
  ├── model/entity                    领域实体
  ├── model/valobj                    值对象
  ├── model/aggregate                 聚合（含工厂/不变量）
  ├── service                         I{X}Service + {X}Service
  ├── adapter/repository              I{X}Repository（仓储端口）
  ├── adapter/port                    应用专属出站端口（外部系统能力）
  └── event                           领域事件定义
{base}.domain.shared.adapter.port     # 跨上下文共享端口

{base}.cases.{ctx}              # {app}-case
  ├── service                         {X}CaseService（按用例组织）
  └── convert                         Entity→DTO（MapStruct）

{base}.infrastructure                 # {app}-infrastructure
  ├── dao.{ctx}                       MyBatis Mapper 接口 + xml/
  ├── dao.{ctx}.po                    PO（@TableName）
  ├── adapter/repository              {X}Repository 实现（PO↔Entity）
  ├── adapter/port                    出站端口实现
  ├── convert                         PO↔Entity（MapStruct）
  ├── gateway                         外部 HTTP/RPC/SDK 客户端与协议 DTO
  └── support                         横切能力助手（配置/权限/会话/审计/存储元数据等）

{base}.trigger                        # {app}-trigger
  ├── http.{ctx}                      Controller
  ├── job                             定时任务
  ├── listener                        MQ/事件消费者
  ├── aop                             切面（如操作日志）
  └── interceptor                     拦截器（如限流）

{base}.config                         # {app}-app：Application + 配置类
```

> **上下文命名沿用两级**：`biz.user` 写作 `domain.biz.user`、`dao.biz.user`、`trigger.http.biz.user`，不要合并成 `bizuser`。未来 `biz.xxx` 同样按 `biz.{name}` 嵌套。

---

## 4. 领域层 `domain`（业务大脑）

### 4.1 `model/entity` — 实体

**何时出现**：对象有唯一标识、有生命周期、状态会被追踪（改字段后仍是「同一个东西」）。

**负责**：承载业务状态与行为；可包含自洽的校验方法；不关心如何持久化。

**示例**：`domain.biz.user.model.entity.BizUserEntity`、`domain.notice.model.entity.NoticeEntity`。

**规则**：

- 纯 Java 对象，`@Data` 即可；**禁止** `@TableName`/`@TableId`/MyBatis 注解。
- 字段名尽量与 PO 对齐（便于 MapStruct 自动映射），但语义以业务为准。
- 不放 SQL、Mapper、HTTP、Spring 事务注解。

### 4.2 `model/valobj` — 值对象

**何时出现**：无独立身份、由属性描述、通常不可变、`equals` 由属性决定（金额、状态、令牌、资源节点等）。

**负责**：表达一个业务概念并封装其合法性；可带小方法（如 `enabled()`、`of(int)`）。

**示例**：`UserStatus`、`ResourceType`、`LoginStatus`、`Shortcut` 的资源只读节点。

**规则**：

- 优先用 `enum` 或不可变 `record`；避免可变值对象。
- 不要把「订单状态」这类强业务枚举放进 `types`，应放对应 `domain.{ctx}.model.valobj`。

### 4.3 `model/aggregate` — 聚合

**何时出现**：一组实体/值对象必须在**同一一致性边界**内一起创建/修改，否则业务会坏（例如「创建订单」需要用户、商品、订单一起校验）。

**负责**：聚合根 + 内部对象 + 工厂方法/不变量；保证跨对象的一致性。

**规则**：

- 只在确有跨对象一致性时创建；**单个实体不要硬造聚合**。
- 聚合只在 domain 内使用；持久化经仓储端口由适配器分别落地。

### 4.4 `service` — 领域服务

**何时出现**：业务过程跨多个实体/值对象，或规则不适合放进单个实体（如「用户名唯一」「密码历史防复用」「完整性哈希链校验」）。

**负责**：纯业务规则与不变量；只依赖仓储端口/出站端口/其他 domain 类型。

**命名**：接口 `I{X}Service`，实现 `{X}Service`（`@Service`）。

**规则**：

- **禁止** import Mapper/PO/`infrastructure.*`/`com.baomidou.*`。
- **不打** `@Transactional`（事务在用例层）。
- 不做 HTTP 参数解析、不写日志审计摘要。
- 需要「先查库再判断」时，通过 `I{X}Repository` 端口查询，而不是直接查 Mapper。

### 4.5 `adapter/repository` — 仓储端口（出站）

**何时出现**：domain 需要读写「本上下文的领域对象」到持久化介质。

**负责**：声明领域视角的存取方法，参数/返回值都是**领域实体/值对象**。分页查询直接使用 MyBatis-Plus `Page`，业务记录转换保留原 Page 的分页信息。

**示例**：`IBizUserRepository.save/findById/findByUsername/page/updatePassword...`。

**规则**：

- 只放接口；实现必须在 `infrastructure.adapter.repository`。
- 方法语义面向业务（`findByUsername`），不要暴露 `LambdaQueryWrapper`/SQL。
- 一个上下文可以有多个仓储接口（按聚合拆分），但避免一个 Mapper 对应一个「透传」仓储。

### 4.6 `adapter/port` — 应用专属出站端口

**何时出现**：domain/应用需要调用**外部系统能力**（第三方 API、消息、文件存储的抽象等），且该能力不属于本上下文的仓储。

**负责**：声明「我需要什么能力」；实现放 `infrastructure.adapter.port` 或 `gateway`。

**与 repository 的区别**：

| 能力 | 优先 |
|---|---|
| 本领域对象的持久化/缓存 | `adapter/repository` |
| 外部系统/第三方/跨上下文能力 | `adapter/port` |

**示例**：审计上下文 `IAuditHashPort`（domain 声明，infrastructure 委托共享 `AuditHash`）。

### 4.7 `event` — 领域事件

**何时出现**：某些业务事实需要被异步/解耦地感知（发布后由 listener 处理），如「支付成功」「公告发布」。

**负责**：事件定义（字段、构造辅助）。

**分工**：

| 位置 | 职责 |
|---|---|
| `domain.{ctx}.event` | 事件是什么、怎么构造 |
| `infrastructure.adapter.repository` | 落库成功后发布（如需） |
| `trigger.listener` | 收到后做什么（可再调用例服务） |

**规则**：没有消费者就不要创建事件目录。

### 4.8 `domain.shared.adapter.port` — 跨上下文共享端口

**何时出现**：多个上下文都需要同一项「非持久化」能力（密码、配置、审计摘要、当前用户）。

**负责**：跨上下文共享的端口契约；实现集中在 `infrastructure.adapter.port`。

现有端口：

| 端口 | 能力 | 实现 |
|---|---|---|
| `IPasswordPort` | decrypt / hash / matches / validatePolicy | `PasswordPort`（SM2 + BCrypt + `PasswordPolicy`） |
| `IAppConfigPort` | getString/getInt/getBool/invalidate/listByKeys | `AppConfigPort`（委托 `AppConfigService`） |
| `IAuditPort` | setSummary（可选 get/clear） | `AuditPort`（委托 `AuditSummary`） |
| `ICurrentUserPort` | userId | `CurrentUserPort`（委托 Sa-Token Kit） |
| `ICaptchaPort` | issue / verify | `CaptchaPort`（委托 `CaptchaSupport`） |
| `IOtpPort` | send / verify / verifyCapped / normalizeEmail / validEmail | `OtpPort` |
| `IReauthPort` | issue / require / validateIfPresent | `ReauthPort` |
| `IAdminSessionMetaStorePort` | put / delete / isIdleExpiredAndTouch | `AdminSessionMetaStorePort` |
| `IFileMetaStorePort` | save / find | `FileMetaStorePort` |
| `IRbacCachePort` | 权限代际/缓存读写/失效 | `RbacCachePort` |
| `IAuditSupportPort` | 登录/操作审计写入、完整性校验、结果名 | `AuditSupportPort` |
| `IConfigValidationPort` | 密钥脱敏、值/边界/枚举/存储安全校验 | `ConfigValidationPort` |
| `IDataScopePort` | resolve / assertAllow* / listDescendantIds + `DataScopeResult` | `DataScopePort` |
| `ISessionRegistryPort` | 在线登记簿读写/统计 + `TokenEntry/OnlineAgg/OnlinePage` | `SessionRegistryPort` |
| `IProtectPort` | 保护账号/角色/权限天花板（入参 `RoleRef`） | `ProtectPort` |

---

## 5. 用例层 `case`（包 `cases`，用例编排）

> **每个 Controller 都经 case**：Controller 实现 `I{X}Api`，调用 `I{X}Case`。
> 复杂上下文（auth/session/file/user/role/shortcut/audit/config 等）的 case 承载真实编排（事务、跨上下文、长流程）；简单 CRUD/只读上下文的 case 是**薄用例**，直接委托领域服务，不重复业务规则。`Entity→DTO` 转换统一放 `trigger.http.{ctx}.convert`。

### 5.1 `service` — 用例服务（Case Service）

**何时出现**：一个**用例**（Create/Update/Page/Detail/Delete/解锁/登录/上传…）。

**负责**：

- 编排：解密入参 → 调领域服务校验 → 调仓储端口持久化 → 写审计摘要 → 组装 DTO。
- **事务边界**：多写操作的方法打 `@Transactional(rollbackFor = Exception.class)`。
- 跨上下文只调「本上下文仓储」或「其他用例服务」，不直接碰 Mapper/PO。

**命名**：接口 `I{X}Case`，实现 `{X}Case`（`@Service implements I{X}Case`）。多个用例按特性命名，如 `IAuthSessionCase`/`AuthSessionCase`、`IFileUploadCase`/`FileUploadCase`。

**规则**：

- 业务规则尽量下沉 `domain.service`；用例服务只做编排与边界转换。
- 入参/出参直接使用 `api` 的 DTO（不额外引入第四类 command/query 对象）。
- 不写 SQL；`CurrentUser`→`ICurrentUserPort`，`AuditSummary`→`IAuditPort`。

### 5.2 `convert` — DTO 转换

**何时出现**：需要把领域实体转换为对外 DTO（列表行/详情）。

**负责**：MapStruct `Entity → DTO`（`componentModel = SPRING`，数字字段用 `NumberStringConvert`）。

**规则**：

- 只做展示层字段映射与字符串化；不做业务判断。
- PO→Entity 的转换不在这里，在 `infrastructure.convert`。

---

## 6. 基础设施层 `infrastructure`（手脚）

### 6.1 `dao.{ctx}` / `dao.{ctx}.po` — 数据库访问

**何时出现**：仓储端口需要落库，或需要读写某张表。

**负责**：

| 目录 | 放什么 |
|---|---|
| `dao.{ctx}` | MyBatis Mapper 接口（`BaseMapper<PO>`）+ 特殊 SQL 的 `xml/` |
| `dao.{ctx}.po` | 与表字段一一对应的 PO，保留 `@TableName`/`@TableId` |

**规则**：

- PO **不出** infrastructure；case/domain 不得 import。
- Mapper 由 `@MapperScan("...infrastructure.dao")` 统一扫描。
- XML `namespace` 指向新 Mapper 全限定名。

### 6.2 `adapter/repository` — 仓储实现

**何时出现**：domain 声明了 `I{X}Repository`。

**负责**：实现端口；把 `LambdaQueryWrapper`/`selectPage`/`insert`/`update`/`delete` 等全部查询逻辑收在这里；用 `convert` 做 PO↔Entity。

**规则**：

- 可注入**任意上下文的 Mapper**（跨上下文读表由适配器承担），但对外只暴露领域实体。
- 不写业务判断；状态副作用（如停用递增 `auth_version`）作为持久化细节在此实现。
- `@Repository`。

### 6.3 `adapter/port` — 出站端口实现

**何时出现**：domain 声明了应用专属端口或共享端口。

**负责**：用具体技术实现端口（安全、缓存、会话、配置、审计摘要等），内部可复用 `shared` 的 `infrastructure.*`。

**规则**：`@Component`；domain 只看到接口。

### 6.4 `convert` — PO↔Entity

**何时出现**：存在 PO 与领域实体。

**负责**：MapStruct `PO → Entity`、`Entity → PO`；字段同名时无需手写。

**规则**：只做结构映射，不做业务逻辑、不查库。

### 6.5 `gateway` — 外部调用封装

**何时出现**：需要调用外部 HTTP/RPC/SDK（非本应用数据库、非本仓库共享能力）。

**负责**：外部客户端、协议 DTO、重试/超时/签名等细节。

**规则**：

- 外部协议 DTO 放 `gateway.dto`；把外部结果转成领域对象的工作放在 `adapter.port` 实现里。
- domain 只依赖 `domain.{ctx}.adapter.port` 接口，不感知 gateway。

### 6.6 `support` — 横切能力助手

**何时出现**：多个上下文共用、且不属于某一业务持久化的基础能力（配置读取、验证码、OTP、二次确认、RBAC 缓存、数据范围、保护校验、会话登记、审计写入、文件元数据）。

**负责**：提供可注入的基础设施服务。

**使用约定**：用例层/领域层通过 `domain.shared.adapter.port` 端口使用横切能力，由 `infrastructure.adapter.port` 适配为现有 `infrastructure.support` 实现；**业务数据访问仍走仓储端口**。

---

## 7. 入口层 `trigger`（耳朵和嘴）

### 7.1 `http.{ctx}` — 控制器

**何时出现**：新增/迁移一个 HTTP 端点。

**负责**：实现 `I{X}Api`（对外契约，接口放在 `{app}-api`，不含 Spring 注解）；解析参数 → `@Valid` 校验 → 调 `I{X}Case` → 包装 `ApiResponse`；保留 `@SaCheckPermission`/`@SaCheckLogin`。

**规则**：

- 控制器越薄越好：**不写业务编排、不碰 Mapper/PO/领域实体**（只接触 api DTO）。
- 保持 URL、HTTP 方法、DTO 字段、响应结构与原契约一致。
- `@RestController` + `@RequestMapping`。

### 7.2 `job` — 定时任务

**何时出现**：需要定时补偿/扫描/清理（如过期上传会话回收）。

**负责**：定时触发，内部调用用例服务或仓储端口；不放复杂业务规则。

### 7.3 `listener` — 消息/事件消费者

**何时出现**：需要消费 MQ/领域事件。

**负责**：收到消息后做后续动作，通常转调用例服务。

### 7.4 `aop` / `interceptor` — 切面/拦截器

**何时出现**：横切 Web 逻辑（操作日志、限流、鉴权元数据）。

**负责**：`@Aspect` 切面、`HandlerInterceptor` 等；读审计摘要经 `IAuditPort` 或共享安全能力。

---

## 8. 组装根 `app`

**位置**：`{app}-app` → `{base}.config` + `{base}.Application` + `resources`。

**负责**：

- `@SpringBootApplication(scanBasePackages = "io.github.jiangbyte.light")`、`@MapperScan`、`@EnableScheduling`。
- 第三方 Client Bean（SM2、存储、Redis 等）、`*Properties`。
- `application.yml`、Mapper XML 资源打包。

**规则**：

- **不放**任何业务代码（Controller/Service/Repository/PO）。
- 新增 Bean/配置时才改这里；一般用例扩展不需要动 `app`。

---

## 9. `types` 与共享层

### 9.1 `{app}-types`

**何时出现**：本应用私有、非业务实体语义的常量/枚举（权限码 `Perm`、路径常量 `ApiPaths`、realm 常量）。

**规则**：保持弱业务语义；强业务状态放 `domain.{ctx}.model.valobj`。

### 9.2 `shared` 的 `types`

**何时出现**：多个应用共享的纯类型、统一响应/分页/异常、以及**跨应用端口契约**（`types.port`）。

**规则**：不放业务实体、不放 MyBatis/Web 实现；实现类落在 `shared` 的 `infrastructure.*`。

---

## 10. 对象三层分离与转换

| 层 | 位置 | 特征 | 谁能看见 |
|---|---|---|---|
| **PO** | `infrastructure.dao.{ctx}.po` | 表映射，带 MyBatis-Plus 注解 | 仅 infrastructure |
| **领域 Entity/VO** | `domain.{ctx}.model` | 纯 Java，无持久化注解 | domain / case |
| **API DTO** | `{app}-api` | 前后端契约，字段名即 JSON | trigger / case |

转换只发生在边界：

```text
DB ⇄ PO ⇄(infrastructure.convert)⇄ Entity ⇄(cases.convert)⇄ DTO ⇄ HTTP
```

- 禁止把 PO 返回给前端；禁止让 domain 依赖 DTO；禁止在 Controller 里写 SQL。

---

## 11. 依赖与横切约定

- `domain` **禁止** import：`com.baomidou.*`、`org.apache.ibatis.*`、`infrastructure.*`、`trigger.*`、`cases.*`。
- `case` 依赖 `domain` + `api`（另可直接依赖共享 `shared` 库的 `infrastructure.*`，如 storage/security/auth）；**不依赖 `{app}-infrastructure`**。横切能力一律经 `domain.shared.adapter.port` 端口；业务持久化经仓储端口。
- `trigger` 依赖 `case` + `api`；不直接调仓储实现。
- `@Transactional` 只出现在 `case`（多写方法）。
- 领域服务可用 `@Service` 交给 Spring 扫描；若追求完全纯净，可改为在 `app/config` 显式声明 Bean。
- `@MapperScan` 覆盖 `{base}.infrastructure.dao`（含 `dao.biz.user` 等子包）。

---

## 12. 目录「何时出现」速查表

| 你的诉求 / 触发条件 | 应出现的目录 | 职责 | 使用方式 |
|---|---|---|---|
| 有唯一标识、会变状态的对象 | `domain.{ctx}.model.entity` | 领域状态与行为 | 领域服务/用例服务使用 |
| 无身份、按属性比较的概念 | `domain.{ctx}.model.valobj` | 封装业务概念与合法性 | 实体/服务引用 |
| 多对象必须一起保持一致 | `domain.{ctx}.model.aggregate` | 聚合根 + 工厂/不变量 | 领域服务创建/修改 |
| 跨实体业务规则 | `domain.{ctx}.service` | 纯规则 | 用例服务调用 |
| 需要读写本领域对象 | `domain.{ctx}.adapter.repository` | 仓储端口 | 领域/用例服务依赖接口 |
| 需要外部系统能力 | `domain.{ctx}.adapter.port` | 出站端口 | 用例服务依赖接口 |
| 多上下文共享能力 | `domain.shared.adapter.port` | 共享端口 | 用例服务依赖接口 |
| 某业务事实需被解耦处理 | `domain.{ctx}.event` | 事件定义 | 仓储/监听器发布/消费 |
| 一个用户用例 | `cases.{ctx}.service` | 编排 + 事务 | Controller/Job 调用 |
| 简单 CRUD / 只读 | `cases.{ctx}.service` 薄 `I{X}Case`/`{X}Case`（委托领域服务） | 用例入口 | Controller 调 `I{X}Case` |
| 实体转对外 DTO | 有 case：`cases.{ctx}.convert`；无 case：`trigger.http.{ctx}.convert` | MapStruct Entity→DTO | 用例/Controller 使用 |
| 有表/持久化需求 | `infrastructure.dao.{ctx}` + `.po` | Mapper + PO | 仓储实现注入 |
| 实现仓储端口 | `infrastructure.adapter.repository` | PO↔Entity + 查询逻辑 | Spring 注入给应用/领域 |
| 实现出站端口 | `infrastructure.adapter.port` | 技术实现 | Spring 注入 |
| PO 与实体互转 | `infrastructure.convert` | MapStruct PO↔Entity | 仓储实现使用 |
| 调第三方 HTTP/RPC | `infrastructure.gateway` | 客户端 + 协议 DTO | 端口实现使用 |
| 共用基础能力 | `infrastructure.support`（实现） | 横切服务 | 适配为 `domain.shared.adapter.port` 端口后注入 |
| 新增 HTTP 端点 | `trigger.http.{ctx}` | 协议适配 | 路由到用例服务 |
| 定时补偿/清理 | `trigger.job` | 定时触发 | 调用例服务/仓储 |
| 消费 MQ/事件 | `trigger.listener` | 消息入口 | 调用例服务 |
| Web 横切逻辑 | `trigger.aop` / `trigger.interceptor` | 日志/限流 | Spring 自动织入 |
| 启动/第三方 Bean/配置 | `app.config` | 组装 | Spring 扫描 |
| 应用私有常量 | `{app}-types` | 常量/枚举 | 全局引用 |
| 跨应用纯类型/契约 | `shared` 的 `types` / `types.port` | 共享类型 | 各模块依赖 |

> **不要让目录空着**：没有对应诉求就不要创建目录；例如「只有单实体」就不要造 `aggregate`，「没有外部调用」就不要造 `gateway`。

---

## 13. 新增能力的推荐流程（由内向外）

以「新增退款能力」为例：

1. **定上下文**：新建 `refund` 还是挂到已有上下文？跨上下文调用优先走端口/防腐。
2. **模型**：`domain.refund.model.{entity,valobj,aggregate}`。
3. **端口**：落库 → `adapter.repository`；调支付渠道 → `adapter.port`。
4. **领域服务**：`I{Refund}Service` + 实现（纯规则）。
5. **用例服务**：`cases.refund.service` 编排 + `@Transactional`；`cases.refund.convert` 出站 DTO。
6. **基础设施**：`dao.refund` + `po`、`adapter.repository` 实现、`convert`、`gateway`（如需外部调用）。
7. **入口**：`api.refund.dto` → `trigger.http.refund`（或 `job`/`listener`）。
8. **装配**：一般无需改 `app`，除非新增第三方 Client/配置。

> 顺序建议：**先 domain，再 infrastructure，再 trigger**，避免先堆 Controller 倒逼领域。

---

## 14. 常见错误与自查

| 错误做法 | 后果 | 正确做法 |
|---|---|---|
| Controller 里写完整业务流程 | 入口膨胀、难测 | 流程进 `case`，规则进 `domain.service` |
| domain 直接 `@Autowired` Mapper | 六边形被破坏 | domain 只依赖 `I{X}Repository`/端口 |
| 把 PO 返回给前端 | 持久化模型泄漏 | Entity→DTO 在 `cases.convert` 转换 |
| 在 infrastructure 写复杂业务 if-else | 规则散落 | 规则上收 domain |
| 一个 Mapper 透传成一个 Repository | 假的仓储抽象 | 仓储方法面向业务语义 |
| `@Transactional` 打在 domain/trigger | 事务边界错位 | 事务放 case |
| 把强业务状态枚举塞 `shared` 的 `types` | 公共层被业务污染 | 放 `domain.{ctx}.model.valobj` |
| 空目录/未使用端口/无消费者事件 | 结构噪声 | 有诉求才建目录 |
| `biz.user` 写成 `bizuser` | 与原层级不一致 | 两级嵌套 `biz.user` |

自查命令：

```bash
# domain 不应依赖持久化/基础设施
grep -rn "com.baomidou\|org.apache.ibatis\|\.infrastructure\." service/*/*-domain --include=*.java
# case 不应直接使用 PO/Mapper
grep -rn "\.infrastructure\.dao" service/*/*-case --include=*.java
# 旧包残留
grep -rn "\.modular\.\|light\.common\." service shared --include=*.java --include=*.xml
```

---

## 15. 命名与工程约定

- 领域服务：`I{X}Service` + `{X}Service`；用例服务：`I{X}Case` + `{X}Case`；HTTP 契约：`I{X}Api`（Controller 实现）。
- 仓储：端口 `I{X}Repository`，实现 `{X}Repository`；转换器 `{X}PoConvert` / `{X}Convert`。
- 普通数字按全局规则写出；分页接口直接返回 `Page` 的公开字段 `records/total/size/current/pages`，分页数字固定为 JSON 数值，ORM 查询配置不出站。
- 中文注释（见 `.cursor/rules/core/chinese-comments.mdc`），`google-java-format` 格式化。
- 上下文按两级命名：`biz.user` → `domain.biz.user`、`dao.biz.user`；新增 `biz.xxx` 同理。

---

## 16. 现状与横切取舍

- `system`（14 个上下文）与 `portal`（`audit/auth/biz.user/config/dict/file/profile`）均已完成七模块化；`*-app` 仅保留 `Application`、`config`、`resources`，无业务代码，无 `modular` 残留。
- 每个上下文均具备：领域实体/值对象/聚合、领域服务、仓储端口、基础设施适配器（PO + Mapper + MapStruct）、用例服务（编排 + 事务 + DTO 转换）。
- 持久化一律经仓储端口，`domain` 完全不依赖 MyBatis/PO/基础设施实现。
- **横切能力已端口化**：`case` 不再直接依赖 `{app}-infrastructure`。配置、验证码、OTP、二次确认、RBAC、数据范围、保护校验、会话登记、会话元数据、审计写入、配置校验、文件元数据等均通过 `domain.shared.adapter.port` 端口使用，`infrastructure.adapter.port` 适配现有 `infrastructure.support` 实现。
- 每个 Controller 都实现 `I{X}Api` 并经 `I{X}Case` 调用。复杂上下文 case 承载真实编排；`dict/notice/org/profile/resource`、portal `config/dict`、portal profile 昵称等简单用例使用**薄 case**（直接委托领域服务）；`Entity→DTO` 统一在 `trigger.http.{ctx}` 转换。
