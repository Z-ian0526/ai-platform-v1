# API 接口文档

> 面向复杂山区矿产开采全生命周期监管的 AI+ 综合场景建设与应用平台

## 全局约定

- **Base URL**: `http://localhost:8080`
- **认证方式**: Bearer Token（RuoYi JWT）
- **请求头**: `Authorization: Bearer {token}`
- **分页参数**: `pageNum` / `pageSize`（Query 方式）
- **响应格式**: `AjaxResult { code, msg, data }`, 分页 `TableDataInfo { code, msg, rows, total }`
- **日期格式**: `yyyy-MM-dd HH:mm:ss`

## 权限前缀

| 模块 | 前缀 |
|---|---|
| 首页 | `mining:home:` |
| 数据集 | `mining:dataset:` |
| 模型 | `mining:model:` |
| 模型测试 | `mining:model-test:` |
| 文件 | `mining:file:` |
| 场景 | `mining:scenario:` |
| 智能体 | `mining:agent:` |

## 一、首页

### GET /mining/home/summary

权限: `mining:home:view`

**响应**:

```json
{
  "datasetCount": 0,
  "modelCount": 0,
  "agentCount": 1,
  "todayTestCount": 0,
  "rollingMessages": ["消息1", "消息2"],
  "sceneCards": [
    {"sceneCode":"AI_PROSPECTING","sceneName":"AI 找矿","description":"...","path":"/mining/scenario/dashboard?sceneCode=AI_PROSPECTING","sort":1},
    {"sceneCode":"MINING_MONITOR","sceneName":"采矿监测","description":"...","path":"...","sort":2},
    {"sceneCode":"SHALE_GAS_WARNING","sceneName":"页岩气预警","description":"...","path":"...","sort":3}
  ]
}
```

## 二、数据集管理

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/mining/dataset/list` | `dataset:list` | 数据集列表（分页） |
| GET | `/mining/dataset/{id}` | `dataset:query` | 数据集详情 |
| POST | `/mining/dataset` | `dataset:add` | 新增 |
| PUT | `/mining/dataset` | `dataset:edit` | 编辑 |
| DELETE | `/mining/dataset/{id}` | `dataset:remove` | 删除 |
| PUT | `/mining/dataset/{id}/status?status=ACTIVE` | `dataset:edit` | 状态变更 |
| POST | `/mining/dataset/{id}/parse` | `dataset:parse` | 发起解析任务 |
| GET | `/mining/dataset/{id}/preview` | `dataset:query` | 预览 |
| GET | `/mining/dataset/{id}/versions` | `dataset:query` | 版本列表 |
| GET | `/mining/dataset/{id}/call-records` | `dataset:query` | 调用记录 |

## 三、模型管理

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/mining/model/list` | `model:list` | 模型列表 |
| GET | `/mining/model/{id}` | `model:query` | 模型详情 |
| POST | `/mining/model/upload` | `model:upload` | 新增模型 |
| PUT | `/mining/model` | `model:edit` | 编辑 |
| DELETE | `/mining/model/{id}` | `model:remove` | 删除 |
| PUT | `/mining/model/{id}/status?status=DEPLOYED` | `model:edit` | 状态变更 |
| POST | `/mining/model/{id}/parse` | `model:parse` | 发起解析 |
| POST | `/mining/model/{id}/image` | `model:image:validate` | 登记镜像 |
| GET | `/mining/model/{id}/images` | `model:query` | 镜像列表 |
| GET | `/mining/model/{id}/api-config` | `model:query` | 获取API配置 |
| PUT | `/mining/model/{id}/api-config` | `model:edit` | 保存API配置 |
| GET | `/mining/model/{id}/io-template` | `model:query` | 获取IO模板 |
| PUT | `/mining/model/{id}/io-template` | `model:edit` | 保存IO模板 |
| POST | `/mining/model/{id}/deploy` | `model:deploy` | 发起部署 |
| POST | `/mining/model/{id}/undeploy` | `model:undeploy` | 发起卸载 |
| POST | `/mining/model/{id}/redeploy` | `model:redeploy` | 发起重部署 |

### POST /mining/model/{id}/image

**Query参数**:

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| registry | String | 是 | Harbor地址 |
| project | String | 是 | Harbor项目名 |
| imageName | String | 是 | 镜像名称 |
| tag | String | 是 | 镜像标签 |
| port | Integer | 否 | 服务端口 |
| healthCheckPath | String | 否 | 健康检查路径 |
| predictPath | String | 否 | 推理路径 |

### PUT /mining/model/{id}/api-config

**Body**:

```json
{
  "versionId": 1,
  "apiUrl": "http://mining-worker:8080/api/v1/models/1/predict",
  "method": "POST",
  "authType": "NONE",
  "timeoutMs": 60000,
  "retryTimes": 1,
  "status": "ENABLED"
}
```

## 四、模型测试

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/mining/model-test/realtime` | `model-test:realtime` | 实时推理 |
| POST | `/mining/model-test/batch` | `model-test:batch` | 批量推理 |
| GET | `/mining/model-test/records` | `model-test:query` | 测试记录列表 |
| GET | `/mining/model-test/records/{id}` | `model-test:query` | 测试记录详情 |

### POST /mining/model-test/realtime

```json
{
  "modelId": 1,
  "datasetId": 1,
  "inputJson": "{\"image\":\"base64...\"}",
  "paramsJson": "{\"threshold\":0.9}"
}
```

## 五、文件管理

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/mining/file/upload` | `file:upload` | 文件上传(multipart) |
| GET | `/mining/file/{id}` | `file:query` | 文件元数据 |
| GET | `/mining/file/{id}/download` | `file:download` | 流式下载 |
| GET | `/mining/file/{id}/url` | `file:download` | Presigned URL |
| POST | `/mining/file/{id}/delete` | `file:remove` | 删除 |

### POST /mining/file/upload

multipart/form-data: `file` + `bizType` + `bizId`

## 六、场景

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/mining/scenario/cards` | `scenario:list` | 场景入口卡片 |
