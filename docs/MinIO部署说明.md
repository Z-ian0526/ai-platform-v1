# MinIO 部署说明

## 结论

当前项目已经内置 MinIO SDK 和 `MinioOssService`，切换 MinIO 不需要修改 Java 代码。只要 `platform.storage.type` 为 `minio`，并且 `access-key`、`secret-key`、`endpoint` 都不是空值，后端启动时会自动使用 MinIO 存储。

本项目的默认开发配置已经指向本地 MinIO：

```yaml
platform:
  storage:
    type: ${PLATFORM_STORAGE_TYPE:minio}
    endpoint: ${MINIO_ENDPOINT:http://127.0.0.1:9000}
    bucket: ${MINIO_BUCKET:mining-platform}
    access-key: ${MINIO_ACCESS_KEY:minioadmin}
    secret-key: ${MINIO_SECRET_KEY:minioadmin123}
    local-path: ${MINING_LOCAL_STORAGE_PATH:}
```

## 部署 MinIO

在 Windows PowerShell 或 Cmd 中执行：

```powershell
docker pull minio/minio
```

```powershell
docker run -d `
  --name mining-minio `
  -p 9000:9000 `
  -p 9001:9001 `
  -e MINIO_ROOT_USER=minioadmin `
  -e MINIO_ROOT_PASSWORD=minioadmin123 `
  -v D:\minio-data:/data `
  minio/minio server /data --console-address ":9001"
```

启动后访问 MinIO 控制台：

```txt
http://localhost:9001
```

默认登录账号：

```txt
用户名: minioadmin
密码: minioadmin123
```

## 后端配置

开发环境可以直接使用默认配置。后端启动后，如果日志出现以下内容，说明已经切换到 MinIO：

```txt
Initializing MinIO OSS service
```

生产或测试环境建议通过环境变量覆盖默认值：

```txt
PLATFORM_STORAGE_TYPE=minio
MINIO_ENDPOINT=http://127.0.0.1:9000
MINIO_BUCKET=mining-platform
MINIO_ACCESS_KEY=your-access-key
MINIO_SECRET_KEY=your-secret-key
```

## 验证步骤

1. 打开 `http://localhost:9001`，确认 MinIO 控制台可以登录。
2. 启动后端，确认日志中出现 `Initializing MinIO OSS service`。
3. 在前端上传一个数据集文件。
4. 回到 MinIO 控制台，检查 `mining-platform` bucket 中是否出现上传文件。

如果 `mining-platform` bucket 不存在，`MinioOssService` 会在后端启动时自动创建。

## 迁移已有本地数据

旧的本地文件默认位于：

```txt
D:\桌面\实习工作\平台项目\ai-platform-v1\upload\mining
```

启动 MinIO 后，在项目根目录执行：

```powershell
.\scripts\migrate-local-storage-to-minio.ps1
```

脚本会使用 `minio/mc` 容器把本地目录镜像到 `mining-platform` bucket。迁移过程只上传文件，不删除本地旧数据。

## 本地存储回退

当前项目只保留 MinIO 链路，不再自动回退到本地存储。

如果 `platform.storage.type` 不是 `minio`，或者 `endpoint`、`access-key`、`secret-key` 为空，后端会直接启动失败。这样可以避免上传文件悄悄写回 `upload/mining`。

## 注意事项

- 旧的本地文件不会自动迁移到 MinIO。之前写入 `upload/mining/` 或本地上传目录的数据，需要单独迁移。
- MinIO 不可用时，后端文件相关功能会失败；当前代码不会自动降级到本地存储。
- `presignedUrl()` 在 MinIO 下可以生成临时下载链接。
