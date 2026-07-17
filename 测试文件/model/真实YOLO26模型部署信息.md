# 真实 YOLO26 模型部署信息

以下三个镜像均为真实 Ultralytics YOLO26 nano 权重封装的 HTTP 推理服务，支持平台自动解析 `/schema`。

通用填写项：

| 表单项 | 填写值 |
|---|---|
| 镜像来源 | 上传压缩包 |
| CPU 数量 | 2.0 |
| GPU 数量 | 0 |
| 容器内端口 | 8000 |
| 健康检查 | /health |
| 推理路径 | /predict |

## 1. YOLO26 目标检测

| 表单项 | 填写值 |
|---|---|
| 模型名称 | YOLO26目标检测模型 |
| 使用场景 | 目标检测 |
| 版本号 | 1.0.0 |
| 镜像压缩包 | D:\桌面\实习工作\平台项目\ai-platform-v1\测试文件\model\real-yolo26-detector\real-yolo26-detector-1.0.0.tar |
| 镜像地址 | real-yolo26-detector:1.0.0 |
| 权重 | yolo26n.pt |
| 源码 | https://github.com/ultralytics/ultralytics |

说明：COCO 目标检测模型，返回 `detections`，每项包含 `label`、`class_id`、`score`、`bbox`。

## 2. YOLO26 语义分割

| 表单项 | 填写值 |
|---|---|
| 模型名称 | YOLO26语义分割模型 |
| 使用场景 | 语义分割 |
| 版本号 | 1.0.0 |
| 镜像压缩包 | D:\桌面\实习工作\平台项目\ai-platform-v1\测试文件\model\real-yolo26-semantic\real-yolo26-semantic-1.0.0.tar |
| 镜像地址 | real-yolo26-semantic:1.0.0 |
| 权重 | yolo26n-sem.pt |
| 源码 | https://github.com/ultralytics/ultralytics |

说明：Cityscapes 语义分割模型，返回 `segments`、`mask` 和 `raw_summary`。

## 3. YOLO26 图像分类

| 表单项 | 填写值 |
|---|---|
| 模型名称 | YOLO26图像分类模型 |
| 使用场景 | 图像分类 |
| 版本号 | 1.0.0 |
| 镜像压缩包 | D:\桌面\实习工作\平台项目\ai-platform-v1\测试文件\model\real-yolo26-classifier\real-yolo26-classifier-1.0.0.tar |
| 镜像地址 | real-yolo26-classifier:1.0.0 |
| 权重 | yolo26n-cls.pt |
| 源码 | https://github.com/ultralytics/ultralytics |

说明：ImageNet 图像分类模型，返回 `top_label`、`top_score`、`predictions`。

