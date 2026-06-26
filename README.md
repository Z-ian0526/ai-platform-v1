# 面向复杂山区矿产开采全生命周期监管的 AI+ 综合场景建设与应用平台

基于 RuoYi-Vue 3.9.2（前后端分离），建设矿产开采全生命周期 AI 监管平台。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Java 21 / Spring Boot 3 / Spring Security / JWT / MyBatis |
| 前端 | Vue 2 / Vue Router / Vuex / Element UI / Axios |
| 数据库 | PostgreSQL 16（预留 PostGIS） |
| 缓存/队列 | Redis 7 / Redis Stream |
| 对象存储 | MinIO / S3（开发模式：本地文件系统） |
| 镜像仓库 | Harbor（开发模式：模拟） |
| 容器编排 | Docker / Kubernetes API（部署模式：deploy-service-api） |

## 项目结构

```
├── ruoyi-admin/          RuoYi 主服务（Spring Boot）
├── ruoyi-common/         RuoYi 通用模块
├── ruoyi-framework/      RuoYi 框架模块
├── ruoyi-system/         RuoYi 系统管理
├── ruoyi-generator/      RuoYi 代码生成
├── ruoyi-quartz/         RuoYi 定时任务
├── ruoyi-mining/         矿产监管业务模块 ★
│   ├── constants/        业务常量
│   ├── config/           配置（OSS/Redis Stream）
│   ├── domain/           领域对象（17 张业务表）
│   ├── mapper/           数据访问
│   ├── service/          业务服务
│   ├── controller/       REST 接口
│   └── worker/           Worker 任务消费者
├── ruoyi-ui/             前端（Vue 2 + Element UI）
│   └── src/views/mining/ 矿产监管页面
├── sql/postgresql/       数据库脚本
│   ├── ruoyi_system.sql
│   ├── quartz.sql
│   ├── 01_mining_schema.sql
│   └── 02_mining_seed.sql
└── docs/                 📖 技术文档
    ├── API接口文档.md
    ├── 上传接口规范.md
    ├── 队列任务设计.md
    ├── 模型包规范.md
    └── 部署运维手册.md
```

## 功能模块

| 模块 | 说明 | 状态 |
|---|---|---|
| 首页 | 左侧导航 + 统计滚动 + 三场景入口卡片 | ✅ |
| 数据集管理 | 新增/编辑/删除/解析/版本/调用记录 | ✅ |
| 模型管理 | 上传/解析/镜像登记/API配置/IO模板 | ✅ |
| 模型部署 | Harbor校验/部署/卸载/重部署（Worker模拟） | ✅ |
| 模型测试 | 实时推理/批量推理/测试记录 | ✅ |
| 文件管理 | 统一上传/MinIO或本地存储/SHA-256校验 | ✅ |
| 任务管理 | Redis Stream投递/Worker消费/状态流转/重试 | ✅ |
| 智能体集群 | 三场景入口卡片→仪表盘→旁侧智能体问答 | ✅ |
| 场景仪表盘 | AI找矿/采矿监测/页岩气预警（预置模拟数据） | ✅ |

## 快速启动

```bash
# 1. 启动 PostgreSQL + Redis
D:\PostgreSQL\启动PostgreSQL.bat
redis-server

# 2. 启动后端
cd ruoyi-admin
mvn spring-boot:run

# 3. 启动前端
cd ruoyi-ui
npm install && npm run dev
```

访问 http://localhost, 默认账号 admin/admin123

## 开发阶段

| 阶段 | 内容 |
|---|---|
| 1 | RuoYi-Vue 基座 + PostgreSQL 适配 |
| 2 | 数据库核心表 + 数据字典 |
| 3 | 统一文件上传 + MinIO/S3 存储 |
| 4 | Redis Stream + Java Worker |
| 5 | 数据集管理（CRUD/版本/调用记录） |
| 6 | 模型管理（镜像/API配置/IO模板） |
| 7 | Harbor 校验 + 自动部署（Worker模拟） |
| 8 | 模型测试（实时/批量推理） |
| 9 | 首页 + 智能体集群 + 场景仪表盘 |
| 10 | 验收文档（API/上传/队列/模型包/运维） |

## 验证

```bash
# 后端编译
mvn clean compile

# 后端测试
mvn test -pl ruoyi-mining -Dtest=MiningTaskServiceImplTest

# 前端构建
cd ruoyi-ui && npm run build:prod
```
