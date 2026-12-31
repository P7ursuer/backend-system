# backend system（停车场服务端 + 管理后台）

单体 Spring Boot 应用：提供管理端 REST API、移动端 `/api/app` 接口与场端开放接口 `/api/open`，并内嵌 Vue 3 管理后台。数据库唯一事实来源为 MySQL，结构由 Flyway 管理。

## 1. 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| 语言 / 运行时 | Java | 17 |
| 框架 | Spring Boot | 3.5.9 |
| Web / 安全 | Spring Web MVC、Spring Security | 随 Boot |
| 认证 | JJWT（api / impl / jackson） | 0.12.6 |
| 参数校验 | Bean Validation | 随 Boot |
| 持久层 | MyBatis Spring Boot Starter（注解式，无 XML） | 3.0.4 |
| 数据库 | MySQL | 8.x |
| 迁移 | Flyway（core + mysql） | 随 Boot |
| 接口文档 | springdoc-openapi（Swagger UI） | 2.8.9 |
| 简化代码 | Lombok | 随 Boot |
| 构建 | Maven Wrapper | — |
| 管理端 | Vue 3 + Vite 6 + Element Plus 2.9 + Pinia + ECharts 5 | — |

规模：33 个 Controller、195 个接口、40 张业务表、98 个权限点、35 个前端页面（10 个一级菜单）。

## 2. 目录结构

```
backend system/
├── src/main/java/com/backend/backend_system/
│   ├── controller/     # 管理端、/api/app、/api/open 控制器
│   ├── service/        # 业务逻辑（进出场结算、月卡、室内配置、报表等）
│   ├── mapper/         # MyBatis 注解式 Mapper
│   ├── entity/ dto/    # 实体与传输对象（dto/app 为移动端专用）
│   ├── security/       # JWT、开放接口签名、鉴权异常处理
│   ├── config/         # SecurityConfig、WebMvcConfig（SPA 回退与上传目录）
│   └── common/         # Result/PageResult、全局异常、错误码、导出、操作日志
├── src/main/resources/
│   ├── application.yml # 数据源、JWT、登录锁定、短信、上传、开放接口、支付、月卡
│   ├── db/
│   │   ├── migration/  # Flyway 脚本，当前仅 V1__init_schema.sql
│   │   ├── legacy/     # V2–V12 历史脚本，仅留档，不执行
│   │   ├── schema.sql  # 与 V1 结构一致，仅供人工参考
│   │   └── data.sql    # 与 V1 初始数据一致，仅供人工参考
│   └── static/         # 前端构建产物（Vite 输出）
├── frontend/           # Vue 3 管理后台源码
│   ├── src/api/        # 按业务域拆分的接口封装
│   ├── src/views/      # 登录、看板、车场、设备、车辆、计费、导航、运营、系统管理
│   ├── src/router/     # 根据后端菜单树注册动态路由
│   ├── src/store/      # Pinia 用户状态
│   ├── src/directives/ # v-perm 权限指令
│   └── vite.config.js  # /api 代理 + 构建输出到 static
└── pom.xml
```

## 3. 功能清单

### 管理端（JWT + RBAC）

- **系统管理**：用户、角色、菜单、字典、参数、操作日志；用户可绑定车场（`sys_user_lot`），未绑定视为全部车场。
- **停车资源**：停车场、区域/楼层、车位；车场 App 展示配置（价格描述、标签、入口名称、电子围栏、入口楼层、导航开关）。
- **导航配置**：楼层平面图与比例尺、路网节点/有向边、连通性校验与发布、信标台账与 CSV 导入。
- **计费订单**：计费规则与模板、停车订单（含人工建单/补录/优惠/确认出场）、支付流水与人工确认收款、退款审批、发票开票/驳回。
- **车辆管理**：车辆档案、黑白名单、月租卡（开卡/续费/自动续费/到期提醒/续费记录）、进出记录与人工纠错。
- **导航寻车**：余位服务、反向寻车、车位推荐。
- **运营中心**：车主账号查询/禁用、车位预约查看/强制取消。
- **异常处理**：异常记录、人工放行、工单。
- **数据看板**：运营总览、收入分析、实时大屏。
- **数据导出**：订单、支付、退款、进出记录、月卡、续费记录、预约、车主、车辆 CSV 导出（权限点 `export:data`，单次上限 5000 行）。

### 移动端 `/api/app`（App 会话令牌）

- 认证：短信验证码、图形验证码、注册、验证码登录、密码登录、退出。
- 配置：`bootstrap` 配置包（按 `rev` 增量）、`status` 车位状态包（ETag/304）、`me` 车主信息；`snapshot` 为旧的兼容接口。
- 预约：创建、取消、到达、确认入场（写入进出记录并自动建单）。
- 车辆：我的车辆列表、绑定、解绑。
- 月卡：我的月卡、开卡、续费、自动续费开关。
- 停车与缴费：当前停车查询、费用试算、出场前预缴、订单查询与支付。
- 消息与票据：站内消息、全部已读、发票申请与列表、退款申请与列表。

### 开放接口 `/api/open`（HMAC 签名）

| 接口 | 说明 |
|------|------|
| `POST /api/open/access` | 上报进出场记录，自动建单/结算 |
| `POST /api/open/space/status` | 上报车位状态 |
| `POST /api/open/device/heartbeat` | 设备心跳 |
| `POST /api/open/payment/callback` | 支付渠道异步回调 |
| `GET /api/open/available/{lotId}` | 余位查询 |

签名头：`X-Open-Timestamp`（毫秒）、`X-Open-Nonce`、`X-Open-Signature`；签名串为 `METHOD\nPATH\nCANONICAL_QUERY\nTIMESTAMP\nNONCE\nSHA256_HEX(BODY)`，算法 HMAC-SHA256。`open.api.signature.enabled=true` 时未配置密钥会直接拒绝请求。

## 4. 快速开始

### 4.1 环境要求

- JDK 17（`JAVA_HOME` 必须指向 JDK 17，JDK 8 会导致编译/测试失败）
- MySQL 8.x，库名 `parking_lot`，字符集 `utf8mb4`
- Node.js 20+（Vite 6 要求 18/20/22+）
- Maven 使用仓库自带 `mvnw`，无需单独安装

### 4.2 数据库

仓库默认数据源为 `localhost:3306/parking_lot`（root/123456），本机开发按需修改 `src/main/resources/application.yml`。

```sql
CREATE DATABASE IF NOT EXISTS parking_lot DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

首次启动时 Flyway 自动执行 `db/migration/V1__init_schema.sql`（建 40 张表 + 基础种子：1 个示例车场、2 个楼层、5 个车位、1 条计费规则、管理员/角色/菜单/字典）。

- **存量库**：已有表结构时首次启动以 `baseline-version=12` 建立基线并跳过 V1，之后只执行 V13 及以后的新脚本。
- **V2–V12**：已归档到 `db/legacy/`，**不要手工执行**；`schema.sql`、`data.sql` 仅作人工参考，`spring.sql.init.mode=never`。
- **新迁移**：从 `V13__xxx.sql` 开始编号；V1 已被基线/已执行库锁定，不要修改其内容。
- **注意**：V1 只含基础种子，不含室内路网/信标演示几何；需要室内导航演示时，在管理端「导航配置」录入或另行导入演示种子。

### 4.3 启动后端

```powershell
# 开发运行
.\mvnw.cmd spring-boot:run

# 打包（跳过测试）
.\mvnw.cmd clean package "-Dmaven.test.skip=true"
java -jar target\backend-system-0.0.1-SNAPSHOT.jar
```

- 默认地址：`http://localhost:8080`，可用环境变量 `SERVER_PORT` 覆盖。
- 上传文件目录：`uploads/`，通过 `/files/**` 访问。
- 默认管理员：`admin / admin123`（内置超级管理员，首次登录后请修改密码）。

### 4.4 前端开发与构建

```bash
cd frontend
npm install
npm run dev      # http://localhost:5173，/api 代理到 http://localhost:8080
npm run build    # 产物输出到 ../src/main/resources/static
```

生产形态是「前端构建产物 + 后端 jar」一起发布：先 `npm run build`，再重新执行 Maven 打包。后端已配置 SPA 回退，刷新子路由不会 404。

## 5. 关键配置（application.yml）

| 配置 | 默认值 | 说明 |
|------|--------|------|
| `server.port` | `${SERVER_PORT:8080}` | 服务端口 |
| `spring.datasource.url` | 仓库默认 3306，本机工作区为 3308 | MySQL 连接 |
| `flyway.baseline-version` | 12 | 存量库基线版本 |
| `jwt.secret` / `jwt.expiration` | 开发密钥 / 24h | 管理端 JWT |
| `app.login.fail-limit` / `lock-minutes` | 5 / 30 | 登录失败锁定 |
| `app.sms.sandbox-code` / `expose-code` | 246810 / true | 短信沙箱；生产必须关闭回显并替换 Provider |
| `app.reservation.hold-minutes` | 30 | 预约保留时长，随配置包下发 |
| `app.upload-dir` | uploads | 平面图等上传目录 |
| `open.api.signature.enabled` / `secret` | true / 开发密钥 | 开放接口签名 |
| `payment.sandbox.enabled` | true | 支付沙箱：开启时 App 支付直接置为已支付，生产必须关闭 |
| `monthly.renew.ahead-days` / `channel` | 3 / WECHAT | 自动续费提前天数与扣费渠道 |
| `monthly.remind.days` | 7 | 到期提醒提前天数 |
| `springdoc.api-docs.path` | /v3/api-docs | OpenAPI 契约，Swagger UI 为 `/swagger-ui.html` |

定时任务：预约过期释放每 60 秒；月卡自动续费 → 过期归档 → 到期提醒每 10 分钟，顺序固定，可在「月租卡管理 › 立即扫描」手动触发。

## 6. 业务闭环

1. 场端通过 `/api/open/access` 上报进出场，或 App 在预约页「确认入场」写入进出记录。
2. 进场生成待支付订单；出场按计费规则结算，月卡有效期内与免费时长内自动完成支付，并释放车位。
3. App 可试算、预缴、支付订单；后台可人工确认现金/线下收款、审批退款、处理开票。
4. 管理端配置车场展示字段、楼层平面图、路网、信标并发布后，App 通过 `bootstrap` 拉取配置、`status` 轮询车位状态（5 秒，ETag/304）。

## 7. 测试与验收

```powershell
# 单元/上下文测试（需要可连接的 MySQL，当前共 8 个用例）
.\mvnw.cmd test

# 零 mock 验收（在 backend system 目录执行；加 -SkipApi 只做源码检查）
powershell -ExecutionPolicy Bypass -File ..\scripts\verify-no-mock.ps1
```

接口契约以运行中的 `/v3/api-docs` 和 `/swagger-ui.html` 为准。

## 8. 生产部署检查清单

- 关闭 `payment.sandbox.enabled`，接入真实支付渠道回调。
- 设置 `app.sms.expose-code=false` 并替换短信 Provider。
- 更换 `jwt.secret`、`open.api.secret`，数据库账号改为最小权限账号。
- 将日志级别从 `debug` 调低，按需关闭或限制 Swagger UI 访问。
- 收紧 `SecurityConfig` 的 CORS 允许来源；前置 HTTPS 反向代理。
- 外部化数据源与密钥（环境变量或外部配置文件），不要依赖 jar 内嵌的本机配置。
- 备份 `parking_lot` 数据库与 `uploads/` 目录；新环境先用 Flyway 完成结构初始化。

## 9. 已知限制

- V1 不含室内演示几何，空库默认只有 1 个车场、5 个车位；室内导航演示需先配置并发布路网。
- 存量库以 baseline=12 跳过 V1，若线上结构已被人工改动，Flyway 不会自动纠正。
- 月卡、发票、车辆、计费规则、异常、工单、信标等列表尚未统一接入车场数据范围（`sys_user_lot`）。
- 支付、短信、道闸、信标均为沙箱/模拟接入，未对接真实渠道。
- 无接口限流、健康检查与容器化部署脚本；当前部署以 jar + 外部 MySQL 为主。
