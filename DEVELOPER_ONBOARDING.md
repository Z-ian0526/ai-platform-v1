# AI+矿产监管平台 —— 开发者接手文档

## 一、项目概览

**项目全称**：面向复杂山区矿产开采全生命周期监管的 AI+ 综合场景建设与应用平台

**一句话描述**：基于 RuoYi-Vue 3.9.2（若依前后端分离框架）二次开发的矿产开采 AI 监管平台，涵盖数据集管理、模型生命周期管理（上传/校验/部署/推理）、场景仪表盘、智能体集群等业务模块。

**代码仓库位置**：`ai-platform-v1/`

**许可证**：MIT（继承自若依框架）

**默认登录**：`admin / admin123`

---

## 二、技术栈（全貌）

| 层 | 技术 | 版本 |
|---|---|---|
| 后端语言 | Java | 21（编译目标 17） |
| 后端框架 | Spring Boot 3 | 3.4.0 |
| 安全框架 | Spring Security + JWT | jjwt 0.9.1 |
| ORM | MyBatis (Spring Boot Starter) | 4.0.1 |
| 连接池 | Druid (Alibaba) | 1.2.28 |
| 分页 | PageHelper (PostgreSQL 方言) | 4.1.0 |
| API 文档 | SpringDoc OpenAPI (Swagger) | 3.0.3 |
| 前端框架 | Vue 2 | 2.6.12 |
| 前端路由 | Vue Router（history 模式） | 3.4.9 |
| 状态管理 | Vuex | 3.6.0 |
| UI 组件库 | Element UI | 2.15.14 |
| HTTP 客户端 | Axios | 0.30.3 |
| 数据库 | PostgreSQL | 16 |
| 缓存/消息队列 | Redis（含 Redis Stream） | 7 |
| 对象存储 | MinIO / S3（开发模式可切本地文件系统） | minio 8.5.17 |
| 容器编排 | Docker / Kubernetes API | — |
| 镜像仓库 | Harbor（开发模式有 Mock） | — |
| 构建工具 | Maven（后端）/ Vue CLI 4.4.6（前端） | — |
| 图表 | ECharts | 5.4.0 |

---

## 三、项目目录结构

```
ai-platform-v1/
│
├── pom.xml                     # 根 Maven POM（多模块）
├── README.md                   # 项目自述文件
│
├── ruoyi-admin/                # ★ Spring Boot 主入口模块
│   └── src/main/
│       ├── java/com/ruoyi/
│       │   ├── RuoYiApplication.java         # 启动类
│       │   └── web/controller/               # 系统管理 Controller
│       └── resources/
│           ├── application.yml               # ★ 主配置文件
│           ├── application-druid.yml          # 数据源配置
│           └── logback.xml
│
├── ruoyi-framework/            # 框架层（安全、拦截器、AOP、全局异常）
├── ruoyi-system/               # 系统管理（用户/角色/菜单/部门等）
├── ruoyi-common/               # 通用模块（注解、工具类、枚举、基础类）
├── ruoyi-generator/            # 代码生成器（Velocity 模板）
├── ruoyi-quartz/               # 定时任务管理
│
├── ruoyi-mining/               # ★★★ 核心业务模块（你主要在这里开发）
│   └── src/main/java/com/ruoyi/mining/
│       ├── config/             # 业务配置（存储/队列/部署属性）
│       ├── constants/          # 业务常量
│       ├── controller/         # REST 接口（7 个 Controller）
│       ├── deploy/             # 部署策略（Docker/K8s/选择器）
│       ├── domain/             # 实体类（20+ 张业务表 + VO）
│       ├── enums/              # 枚举（如 FileType）
│       ├── mapper/             # MyBatis Mapper 接口（21 个）
│       ├── parser/             # 文件解析器（CSV/XLSX/JSONL/ZIP）
│       ├── service/            # 服务接口（17 个）
│       │   └── impl/           # 服务实现（16 个）
│       └── worker/             # Redis Stream 任务消费者
│   └── src/main/resources/mapper/mining/
│       └── *.xml               # MyBatis XML（21 个）
│
├── ruoyi-ui/                   # ★ 前端项目
│   ├── package.json            # 前端依赖
│   ├── vue.config.js           # Webpack 配置（含代理）
│   └── src/
│       ├── main.js             # Vue 入口
│       ├── App.vue             # 根组件
│       ├── permission.js       # ★ 路由守卫 + 权限逻辑
│       ├── api/                # 后端接口封装
│       │   └── mining/         # 矿产业务 API（9 个文件）
│       ├── components/         # 公共组件
│       ├── directive/          # 自定义指令（权限/拖拽/剪贴板）
│       ├── layout/             # 布局组件（侧边栏/顶栏/标签页）
│       ├── plugins/            # Vue 插件（认证/缓存/下载/模态框/标签页）
│       ├── router/
│       │   └── index.js        # ★ 路由定义
│       ├── store/              # Vuex 状态管理（7 个模块）
│       ├── utils/
│       │   ├── auth.js         # Token 工具
│       │   └── request.js      # ★ Axios 封装（拦截器/请求封装）
│       └── views/
│           └── mining/         # ★ 矿产业务页面（所有前端页面在这）
│               ├── home/       # 首页
│               ├── agent/      # 智能体集群
│               ├── dataset/    # 数据集管理
│               ├── model/      # 模型管理
│               ├── model-test/ # 模型试验场
│               ├── scenario/   # 场景仪表盘
│               ├── harbor/     # Harbor 镜像仓库
│               ├── system/     # 系统管理
│               └── training-algorithm/  # 训练算法管理
│
├── sql/
│   └── ai_platform_full_postgresql.sql   # 完整建库脚本
│
└── docs/                       # ★ 技术文档（重要！）
    ├── API接口文档.md
    ├── 上传接口规范.md
    ├── 队列任务设计.md
    ├── 模型包规范.md
    └── 部署运维手册.md
```

---

## 四、本地运行步骤

**前置依赖**：JDK 21+、Maven 3.8+、Node.js 22+、PostgreSQL 16、Redis 7+

```bash
# 1. 确保 PostgreSQL 和 Redis 运行中
# PostgreSQL: localhost:5432, 数据库 ry-vue, 用户 ry / ruoyi123
# Redis: localhost:6379

# 2. 启动后端（项目根目录）
cd ai-platform-v1
mvn spring-boot:run -pl ruoyi-admin

# 3. 启动前端（新终端）
cd ai-platform-v1/ruoyi-ui
npm install        # 仅首次
npm run dev        # 启动后访问 http://localhost
```

前端开发服务器运行在 **80 端口**，通过 `/dev-api` 前缀代理到后端 `localhost:8080`（配置见 `vue.config.js`）。

---

## 五、架构总览

### 5.1 整体分层

```
浏览器 (Vue 2 + Element UI)
    │  HTTP (Axios, JWT Token 在 Cookie: Admin-Token)
    ▼
Spring Boot (ruoyi-admin, 端口 8080)
    ├── 安全层：JwtAuthenticationTokenFilter → Spring Security
    ├── 系统管理：ruoyi-system（用户/角色/菜单/部门）
    ├── 框架层：ruoyi-framework（AOP 日志/数据权限/限流/全局异常）
    └── 业务层：ruoyi-mining（矿产监管核心业务）
            │
            ├── MyBatis → PostgreSQL 16
            ├── Redis（缓存 + Stream 任务队列）
            ├── MinIO / 本地文件系统（对象存储）
            ├── Docker API / K8s API（模型部署）
            └── Harbor API（镜像校验）
```

### 5.2 核心数据流（以"数据集上传→解析"为例）

```
用户上传文件
    → MiningFileController.upload()
    → 文件存到 MinIO / 本地
    → 写入 mining_file_record 表
    → 创建 MiningTask（type=DATASET_PARSE, status=PENDING）
    → 投递到 Redis Stream（key: mining:task:stream）
    → TaskWorkerService（@Scheduled 每 5 秒轮询）消费
    → 调用对应 parser（CSV/XLSX/JSONL/ZIP）
    → 更新任务状态 → SUCCESS/FAILED
    → 前端轮询或刷新查看结果
```

### 5.3 任务队列设计

使用 **Redis Stream** 实现异步任务队列：

- **Stream Key**: `mining:task:stream`
- **Consumer Group**: `mining-worker-group`
- **消费方式**：Spring `@Scheduled(fixedDelay=5000)` 定时轮询
- **任务类型**（定义在 `MiningTask` 实体）：
  - `DATASET_PARSE` — 数据集文件解析
  - `MODEL_PACKAGE_PARSE` — 模型包解析
  - `IMAGE_VALIDATE` — 镜像校验
  - `MODEL_DEPLOY` / `MODEL_UNDEPLOY` / `MODEL_REDEPLOY` — 模型部署生命周期
  - `MODEL_REALTIME_INFER` / `MODEL_BATCH_INFER` — 推理任务
- **状态流转**：`PENDING → QUEUED → RUNNING → SUCCESS / FAILED / TIMEOUT / CANCELLED`

### 5.4 对象存储策略

通过 `IOssService` 接口抽象，当前有两种实现：

| 实现 | 适用场景 |
|---|---|
| `MinioOssService` | 生产环境，S3 兼容存储 |
| `LocalOssService` | 开发环境，存储在本地文件系统 |

通过配置 `platform.storage.type` 切换（`minio` 或 `local`）。

### 5.5 模型部署策略

通过 `ModelDeployProvider` 接口抽象：

| 实现 | 适用场景 |
|---|---|
| `DockerModelDeployProvider` | 单机 Docker 部署 |
| `K8sModelDeployProvider` | Kubernetes 集群部署 |
| `MockDeployerService` | 开发模式，模拟部署过程 |

通过配置 `mining.deploy.mode` 切换（`docker` / `k8s`）。

---

## 六、数据库核心表

数据库 **ry-vue**（PostgreSQL 16, schema: public），分为三层表：

**系统层（若依自带）**：`sys_user`, `sys_role`, `sys_menu`, `sys_dept`, `sys_config`, `sys_dict_data` 等

**业务层（矿产监管，前缀 `mining_`）**：

| 表名 | 说明 |
|---|---|
| `mining_file_record` | 统一文件记录（SHA-256 校验） |
| `mining_dataset` | 数据集元信息 |
| `mining_dataset_version` | 数据集版本 |
| `mining_dataset_version_file_tree` | 数据集版本文件树（JSONB） |
| `mining_dataset_call_record` | 数据集调用记录 |
| `mining_dataset_scene` | 数据集与场景关联 |
| `mining_model` | 模型元信息 |
| `mining_model_version` | 模型版本 |
| `mining_model_image` | 模型镜像（Harbor 关联） |
| `mining_model_deploy` | 模型部署实例 |
| `mining_model_api_config` | 模型 API 配置 |
| `mining_model_io_template` | 模型输入输出模板 |
| `mining_model_call_log` | 模型调用日志 |
| `mining_model_test_record` | 模型测试记录 |
| `mining_task` | 异步任务（队列用） |
| `mining_task_log` | 任务执行日志 |
| `mining_gpu_resource` | GPU 资源 |
| `mining_map_feature` | 地图要素（GIS） |
| `mining_alert` | 预警记录 |

**定时任务层**：`qrtz_*` 系列表（Quartz）

---

## 七、后端 API 接口一览

### 7.1 系统管理接口（若依自带）

基础路径 `/system/*`、`/monitor/*`、`/tool/gen/*`，提供用户/角色/菜单/部门/字典/通知/日志/监控/代码生成等标准 CRUD。

### 7.2 矿产业务接口（核心）

所有接口前缀 `/mining/`，具体如下：

| Controller | 路由前缀 | 主要功能 |
|---|---|---|
| `MiningHomeController` | `/mining/home` | 首页统计、场景卡片、资源概览 |
| `MiningFileController` | `/mining/file` | 统一文件上传/下载（支持分片） |
| `MiningDatasetSceneController` | `/mining/dataset` | 数据集 CRUD、版本管理、文件解析、数据预览、调用记录 |
| `MiningDeployController` | `/mining/model` | 模型上传、镜像校验、API 配置、IO 模板、部署/卸载/重部署 |
| `MiningModelTestController` | `/mining/model-test` | 实时推理、批量推理、测试记录 |
| `MiningScenarioController` | `/mining/scenario` | 三大场景仪表盘数据（AI找矿/采矿监测/页岩气预警） |
| `MiningCallLogController` | `/mining/call-log` | 调用日志查询 |

详细接口规范请阅读 `docs/API接口文档.md`。

---

## 八、前端开发指南

### 8.1 路由系统

路由文件：`ruoyi-ui/src/router/index.js`

- **constantRoutes**：所有用户都可访问的路由（登录/注册/404/首页/矿产业务页面）
- **dynamicRoutes**：按角色/权限动态加载的路由（分配角色/分配用户/字典数据/数据集预览等）

矿产业务路由全部挂载在 `/mining/` 路径下：

| 路由路径 | 页面 | 说明 |
|---|---|---|
| `/mining/home` | `views/mining/home/index.vue` | 首页仪表盘 |
| `/mining/model-test` | `views/mining/model-test/index.vue` | 模型试验场 |
| `/mining/dataset` | `views/mining/dataset/index.vue` | 数据集列表 |
| `/mining/dataset/:id/preview` | `views/mining/dataset/preview.vue` | 数据集预览（动态路由） |
| `/mining/model` | `views/mining/model/index.vue` | 模型管理 |
| `/mining/training-algorithm` | `views/mining/training-algorithm/index.vue` | 训练算法管理 |
| `/mining/agent` | `views/mining/agent/index.vue` | 智能体集群 |
| `/mining/system` | `views/mining/system/index.vue` | 系统管理 |
| `/mining/scenario/dashboard` | `views/mining/scenario/dashboard.vue` | 场景仪表盘 |

### 8.2 权限控制

权限流程（关键文件：`src/permission.js`）：

1. 路由跳转前检查是否有 Token（Cookie: `Admin-Token`）
2. 白名单路由（`/login`、`/register`）直接放行
3. 有 Token → 调用 `getInfo()` 获取用户信息+角色+权限 → 调用 `getRouters()` 获取后端菜单 → 动态生成路由
4. 页面内按钮/元素通过 `v-hasPermi` 指令控制显示

### 8.3 API 调用模式

API 文件位于 `src/api/mining/`，每个业务模块一个文件：

| 文件 | 说明 |
|---|---|
| `home.js` | 首页统计 |
| `agent.js` | 智能体集群 |
| `dataset.js` | 数据集管理 |
| `datasetScene.js` | 数据集场景关联 |
| `file.js` | 文件上传 |
| `model.js` | 模型管理 |
| `modelTest.js` | 模型测试 |
| `scenario.js` | 场景仪表盘 |
| `harbor.js` | Harbor 镜像仓库 |

所有请求经过 `src/utils/request.js` 的 Axios 实例发出，自动携带 `Authorization: Bearer {token}` 请求头，并统一处理错误码。

### 8.4 Vuex Store 模块

| 模块 | 文件 | 职责 |
|---|---|---|
| `user` | `store/modules/user.js` | Token、用户信息、角色、权限；Login/Logout |
| `permission` | `store/modules/permission.js` | 动态路由生成 |
| `app` | `store/modules/app.js` | 侧边栏、设备类型、主题 |
| `settings` | `store/modules/settings.js` | 页面标题、布局设置 |
| `tagsView` | `store/modules/tagsView.js` | 标签页导航 |
| `dict` | `store/modules/dict.js` | 数据字典缓存 |
| `lock` | `store/modules/lock.js` | 锁屏状态 |

### 8.5 组件组织模式

每个业务页面通常包含在 `views/mining/` 下，复杂页面有 `components/` 子目录存放子组件：

```
views/mining/
├── agent/
│   └── index.vue                    # 智能体集群主页
│       └── components/
│           ├── HeroSection.vue      # 顶部区域
│           └── SceneCardsRow.vue    # 场景卡片行
├── model-test/
│   └── index.vue                    # 模型试验场主页
│       └── components/
│           ├── ModelCardGrid.vue        # 模型卡片网格
│           ├── ModelTestWorkspace.vue   # 测试工作区
│           ├── DynamicSchemaForm.vue    # 动态表单
│           ├── DynamicResultRenderer.vue # 动态结果渲染
│           └── presets.js              # 预置配置
```

---

## 九、关键业务概念

### 9.1 数据集

- 用户上传文件（CSV/XLSX/JSONL/ZIP）→ 系统异步解析 → 记录文件结构 → 版本管理
- 每个数据集可有多个版本，每个版本记录完整的文件树（JSONB 存储）
- 数据集与"场景"关联（AI找矿/采矿监测/页岩气预警）

### 9.2 模型

- 模型以"包"的形式上传 → 解析获取模型元信息
- 模型镜像需要与 Harbor 仓库关联校验
- 部署后生成 API 地址，配置 IO 模板（输入输出 Schema）
- 通过"模型试验场"页面进行实时推理或批量推理测试

### 9.3 三大业务场景

| 场景 | 说明 |
|---|---|
| AI 找矿 | 利用 AI 模型分析地质数据，辅助矿产资源勘探 |
| 采矿监测 | 监测开采活动，识别异常行为 |
| 页岩气预警 | 页岩气开采相关风险预警 |

每个场景有独立的仪表盘页面（`scenario/dashboard.vue`）。

### 9.4 智能体集群

当前为占位实现：三张硬编码场景卡片 + 顶部 Hero 区。规划中应包含：GIS 地图、图层叠加、驾驶舱、图数联动问答等能力。详见布局规划文档 `智能体集群页面布局规划.md`。

---

## 十、关键配置文件速查

| 文件 | 关键内容 |
|---|---|
| `application.yml` | 服务器端口 8080、Redis localhost:6379、JWT 密钥及 30min 过期、MinIO 连接信息、Redis Stream 队列配置、模型部署模式 |
| `application-druid.yml` | PostgreSQL 连接: `127.0.0.1:5432/ry-vue`，用户 `ry` / `ruoyi123` |
| `vue.config.js` | 前端 dev 端口 80，`/dev-api` 代理到 `http://localhost:8080` |
| `.env.development` | `VUE_APP_TITLE = AI+综合场景建设与应用平台` |
| `pom.xml`（根） | 多模块结构，Java 17 编译，Spring Boot 3.4.0 |

---

## 十一、文档清单

`docs/` 目录下的技术文档，接手前建议全部阅读：

| 文档 | 说明 |
|---|---|
| `API接口文档.md` | 完整 REST API 规格 |
| `上传接口规范.md` | 文件上传的分片、校验、存储流程 |
| `队列任务设计.md` | Redis Stream 任务队列的设计与状态机 |
| `模型包规范.md` | 模型包的标准结构定义 |
| `部署运维手册.md` | 生产部署与运维操作指南 |
| `MinIO部署说明.md` | MinIO 对象存储部署配置 |

---

## 十二、开发注意事项

### 12.1 代码风格与约定

- **后端**：遵循若依框架的分层规范。Controller 只做参数校验和结果封装，业务逻辑在 Service 层，数据访问在 Mapper 层。
- **前端**：页面使用 Element UI 组件。新增页面需要在 `router/index.js` 中注册路由。API 调用统一放在 `api/mining/` 下封装。
- **权限**：新功能如果需要权限控制，需要在数据库 `sys_menu` 表中添加菜单记录，并分配权限标识（如 `mining:xxx:list`）。

### 12.2 配置切换

- **对象存储**：`platform.storage.type` → `minio`（生产）或 `local`（开发）
- **部署模式**：`mining.deploy.mode` → `docker` 或 `k8s`
- **前端代理**：`vue.config.js` 中的 `devServer.proxy` 配置

### 12.3 新增业务模块步骤

1. **数据库**：在 `sql/` 中添加建表脚本
2. **后端实体**：在 `ruoyi-mining/domain/` 添加实体类
3. **后端 Mapper**：添加 Mapper 接口 + XML 映射文件
4. **后端 Service**：添加 Service 接口和实现类
5. **后端 Controller**：添加 REST Controller
6. **前端 API**：在 `ruoyi-ui/src/api/mining/` 添加接口封装
7. **前端页面**：在 `ruoyi-ui/src/views/mining/` 添加页面组件
8. **前端路由**：在 `ruoyi-ui/src/router/index.js` 添加路由定义
9. **菜单配置**：在数据库 `sys_menu` 表添加菜单记录

### 12.4 已知待完善项

- **智能体集群页面**：当前为占位实现（静态卡片），规划需增加 GIS 地图、驾驶舱、图数联动问答等能力
- **训练算法管理页面**：仅有路由占位，功能待开发
- **Harbor 集成**：开发模式使用 Mock，生产环境需配置真实 Harbor 连接
- **K8s 部署模式**：`mining.deploy.mode` 设置为 k8s 时需提供 K8s API 配置

---

## 十三、快速参考速查卡

| 你想做… | 去哪里 |
|---|---|
| 修改后端业务逻辑 | `ruoyi-mining/src/main/java/com/ruoyi/mining/service/` |
| 添加新 API 接口 | `ruoyi-mining/src/main/java/com/ruoyi/mining/controller/` |
| 修改数据库表结构 | `sql/` 目录 + `ruoyi-mining/domain/` 实体类 |
| 修改前端页面 | `ruoyi-ui/src/views/mining/` |
| 添加前端 API 调用 | `ruoyi-ui/src/api/mining/` |
| 修改路由 | `ruoyi-ui/src/router/index.js` |
| 修改配置 | 后端：`application.yml` / 前端：`vue.config.js` |
| 查看 API 文档 | 启动后端后访问 `http://localhost:8080/swagger-ui.html` |
| 查看技术设计 | `docs/` 目录 |
| 数据库建表 | `sql/ai_platform_full_postgresql.sql` |
