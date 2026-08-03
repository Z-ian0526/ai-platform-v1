# AI监管平台系统管理设置中心设计方案

## 结论

系统管理界面采用“设置中心”形态：视觉参考附件中的左侧分类、右侧设置项结构；功能上不重写若依系统管理，而是在 `AI监管平台` 业务入口下聚合现有用户、角色、菜单、参数、GPU、Harbor、日志等能力。

第一版目标是完成 `/mining/system` 的个性化设置中心，并预留后续按登录人身份控制的扩展点。

## 背景

当前项目基于 RuoYi-Vue：

- 前端：Vue 2、Vuex、Vue Router、Element UI。
- 后端：Spring Security、JWT、RuoYi 权限体系。
- 登录信息：`/getInfo` 返回 `user`、`roles`、`permissions`。
- 菜单路由：`/getRouters` 根据当前用户返回动态路由。
- 前端权限：已有 `v-hasPermi`、`v-hasRole`。
- 后端权限：已有大量 `@PreAuthorize("@ss.hasPermi(...)")`。
- 当前 `/mining/system` 还是预留页，适合改造为业务化设置中心。

## 设计原则

1. 复用 RuoYi 已有权限体系，不新造登录、角色、菜单、权限模型。
2. 系统管理入口要贴合矿产 AI 监管平台，而不是直接暴露通用后台体验。
3. 前端展示和后端接口权限同时控制，前端隐藏只做体验优化。
4. 先做聚合与权限过滤，后续再逐步补个人偏好、业务规则等新接口。
5. 不在第一版引入大型依赖或复杂状态管理。

## 页面结构

页面路径：

```txt
/mining/system
```

页面布局：

```txt
系统管理设置中心
├─ 左侧设置分类
│  ├─ 个人
│  │  ├─ 常规
│  │  ├─ 个人资料
│  │  └─ 外观偏好
│  ├─ 平台
│  │  ├─ 账号与权限
│  │  ├─ 角色策略
│  │  └─ 菜单权限
│  ├─ 资源
│  │  ├─ GPU资源
│  │  ├─ Harbor配置
│  │  ├─ 存储配置
│  │  └─ 运行环境
│  ├─ 安全
│  │  ├─ 登录策略
│  │  ├─ 操作日志
│  │  └─ 登录日志
│  └─ 业务
│     ├─ 数据集规则
│     ├─ 模型部署规则
│     ├─ 模型试验场配置
│     └─ 智能体配置
└─ 右侧设置内容
   ├─ 登录人身份摘要
   ├─ 设置分组
   └─ 设置项列表
```

视觉参考：

- 左侧为轻量灰底设置导航。
- 当前分类高亮，使用图标加标题。
- 右侧使用大标题、分组标题、白色圆角设置卡片。
- 设置项采用“标题 + 描述 + 控件/入口按钮”的行结构。
- 管理型入口使用“进入管理”按钮或跳转链接，不在首屏堆叠复杂表格。
- 危险操作放到“安全”分组，避免和常规配置混用。

## 功能分组

### 个人

面向所有登录用户。

- 常规：默认首页、列表密度、默认展开侧边栏。
- 个人资料：跳转或嵌入现有个人中心。
- 外观偏好：主题色、侧边栏主题、页面尺寸。

第一版可以先使用本地缓存和现有设置项；后续再落库保存。

### 平台

面向平台管理员和超级管理员。

- 账号与权限：进入用户管理。
- 角色策略：进入角色管理。
- 菜单权限：进入菜单管理。
- 部门岗位：可根据需要放入二级入口。

复用现有页面：

```txt
/system/user
/system/role
/system/menu
/system/dept
/system/post
```

### 资源

面向平台管理员、模型工程师、运维类角色。

- GPU资源：复用现有 `system:gpu:*` 权限。
- Harbor配置：复用 `mining:harbor:login`。
- 存储配置：展示 MinIO/本地存储模式，第一版只读。
- 运行环境：展示 Docker、K8s、Redis Stream 等配置摘要，第一版只读。

### 安全

面向平台管理员和审计员。

- 登录策略：复用参数配置中密码策略相关配置。
- 操作日志：复用 `monitor:operlog:list`。
- 登录日志：复用 `monitor:logininfor:list`。
- 在线用户：后续可复用 `monitor:online:list`。

### 业务

面向业务管理员。

- 数据集规则：数据类型、场景分类、默认上传限制。
- 模型部署规则：默认 CPU、内存、GPU、部署超时。
- 模型试验场配置：实时推理、批量推理入口权限。
- 智能体配置：场景查看和智能体问答权限摘要。

第一版以入口和只读摘要为主，不新增复杂规则编辑。

## 权限模型

新增设置中心入口权限：

```txt
mining:system:view
```

建议新增设置分组权限：

```txt
mining:system:personal
mining:system:appearance
mining:system:user
mining:system:role
mining:system:resource
mining:system:security
mining:system:business
```

设置项按钮继续复用已有权限：

```txt
system:user:list
system:user:add
system:user:edit
system:user:remove
system:user:resetPwd
system:role:list
system:role:add
system:role:edit
system:role:remove
system:menu:list
system:menu:edit
system:config:list
system:config:edit
system:gpu:list
system:gpu:add
system:gpu:edit
system:gpu:remove
mining:harbor:login
monitor:operlog:list
monitor:logininfor:list
```

## 角色矩阵

| 角色 | 角色标识 | 可见范围 |
| --- | --- | --- |
| 超级管理员 | `admin` | 全部 |
| 平台管理员 | `platform_admin` | 平台、资源、安全、业务、个人 |
| 数据管理员 | `data_manager` | 数据集规则、个人 |
| 模型工程师 | `model_engineer` | 模型部署规则、GPU只读、Harbor只读、个人 |
| 审计员 | `auditor` | 安全审计只读、个人 |
| 普通用户 | `common` | 个人、可访问业务入口摘要 |

后端仍以 `permissions` 为准，角色只用于快速分配权限包。

## 前端实现设计

建议拆分组件：

```txt
ruoyi-ui/src/views/mining/system/
├─ index.vue
├─ components/
│  ├─ SettingSidebar.vue
│  ├─ SettingSection.vue
│  └─ SettingItem.vue
└─ sections/
   ├─ PersonalSection.vue
   ├─ PlatformSection.vue
   ├─ ResourceSection.vue
   ├─ SecuritySection.vue
   └─ BusinessSection.vue
```

权限过滤方式：

- 根据 `this.$store.getters.permissions` 判断每个分组是否展示。
- 根据 `v-hasPermi` 控制行级按钮。
- `admin` 或 `*:*:*` 默认可见全部。
- 无权限分组不渲染，避免空分组。

需要同步调整：

- 当前 `ruoyi-ui/src/layout/components/Sidebar/index.vue` 中 mining 侧边栏是硬编码列表。
- 后续应按 `permissions` 过滤 `miningSidebarRouters`，或者直接使用后端 `/getRouters` 返回的 mining 菜单。
- 否则无权限用户可能仍看到 `/mining/system` 入口。

## 后端实现设计

第一版不新增业务后端，优先复用：

```txt
SysLoginController#getInfo
SysUserController
SysRoleController
SysMenuController
SysConfigController
SysProfileController
MiningGpuResourceController
```

如果后续要保存跨设备个人偏好，再新增：

```txt
GET /system/preference
PUT /system/preference
```

建议表结构：

```txt
sys_user_preference
├─ preference_id
├─ user_id
├─ preference_key
├─ preference_value
├─ create_time
└─ update_time
```

个人偏好只能操作本人数据。管理员下发默认偏好属于后续能力，不放入第一版。

## 数据与菜单脚本

建议在 SQL 中增加：

- `/mining/system` 菜单记录。
- `mining:system:*` 权限按钮记录。
- 预设角色和权限关系可以单独脚本维护，避免污染基础初始化脚本。

菜单建议：

```txt
AI监管平台
└─ 系统管理
   ├─ 设置中心查看 mining:system:view
   ├─ 个人设置 mining:system:personal
   ├─ 平台管理 mining:system:user / mining:system:role
   ├─ 资源配置 mining:system:resource
   ├─ 安全审计 mining:system:security
   └─ 业务配置 mining:system:business
```

## 分阶段落地

### 第一阶段

- 改造 `/mining/system/index.vue` 为设置中心。
- 根据 `permissions` 过滤设置分类和设置项。
- 入口跳转复用已有系统页面。
- 修正 mining 侧边栏权限过滤问题。

### 第二阶段

- 增加个人偏好保存接口和表。
- 支持主题、密度、默认首页等跨设备保存。

### 第三阶段

- 增加业务规则配置能力。
- 支持数据集规则、模型部署默认参数、模型试验场默认参数。

## 验证方案

前端：

```bash
cd ruoyi-ui
npm run build:prod
```

后端：

```bash
mvn -DskipTests package
```

手动验证：

1. 使用 `admin` 登录，确认设置中心全部分组可见。
2. 使用普通角色登录，确认只显示个人类设置。
3. 给普通角色分配 `system:gpu:list` 后，确认资源分组出现但编辑按钮不出现。
4. 移除 `mining:system:view` 后，确认侧边栏不显示系统管理入口。
5. 直接访问无权限接口，后端返回无权限，而不是只靠前端隐藏。

## 风险

- 当前 mining 侧边栏硬编码，必须补权限过滤，否则菜单展示会和真实权限不一致。
- README 和部分源码注释存在编码显示异常，设计和实现时不要基于乱码标题做硬匹配。
- 第一版不建议新增大量平台配置项，否则容易把“设置中心”做成新的复杂后台。
