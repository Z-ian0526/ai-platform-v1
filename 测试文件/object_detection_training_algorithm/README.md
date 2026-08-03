# 目标检测训练算法包

这是一个基于 Ultralytics YOLO 的目标检测训练算法包，用于训练自定义目标检测数据集。实现参考了 Ultralytics 官方目标检测数据集格式、训练模式，以及 YOLOv5 自定义数据训练流程。

## 文件说明

| 文件 | 作用 |
|---|---|
| `train.py` | 训练入口，包含数据集配置检查和 YOLO 检测模型训练 |
| `algorithm.yaml` | 平台算法包 manifest，声明任务类型、入口、可接受数据集格式和产物规则 |
| `dataset.yaml` | 数据集配置模板 |
| `configs/default_train.yaml` | 默认训练参数参考 |
| `export.py` | 将训练好的 `.pt` 权重导出为 ONNX / TorchScript 等格式 |
| `predict.py` | 使用训练后的模型进行图片、视频或目录推理 |
| `requirements.txt` | Python 依赖 |

## 数据集格式

推荐使用 YOLO 检测数据集格式：

```txt
my_detection_dataset/
├── images/
│   ├── train/
│   │   ├── 000001.jpg
│   │   └── 000002.jpg
│   └── val/
│       └── 000003.jpg
└── labels/
    ├── train/
    │   ├── 000001.txt
    │   └── 000002.txt
    └── val/
        └── 000003.txt
```

图片和标签文件名必须一一对应，例如：

```txt
images/train/000001.jpg
labels/train/000001.txt
```

标签内容每行一个目标：

```txt
class_id x_center y_center width height
```

注意：

- `class_id` 从 0 开始。
- 坐标必须是 0 到 1 之间的归一化值。
- `x_center` 和 `width` 除以图片宽度。
- `y_center` 和 `height` 除以图片高度。
- 如果图片没有目标，可以不创建对应标签文件。

## 安装依赖

建议在 Python 3.10+ 虚拟环境中运行：

```bash
pip install -r requirements.txt
```

## 配置数据集

修改 `dataset.yaml`：

```yaml
path: D:/datasets/my_detection_dataset
train: images/train
val: images/val
test:

names:
  0: person
  1: vehicle
  2: helmet
```

## 训练命令

使用在线模型名训练：

```bash
python train.py --data dataset.yaml --model yolo11n.pt --epochs 100 --imgsz 640 --batch 16
```

使用本项目已有本地权重训练：

```bash
python train.py --data dataset.yaml --model "../model/real-yolo26-detector/yolo26n.pt" --epochs 100 --imgsz 640 --batch 16
```

仅检查数据集配置：

```bash
python train.py --data dataset.yaml --precheck-only
```

## 常用参数

| 参数 | 说明 | 示例 |
|---|---|---|
| `--data` | 数据集 YAML 路径 | `dataset.yaml` |
| `--model` | 预训练权重或模型名 | `yolo11n.pt` |
| `--epochs` | 训练轮数 | `100` |
| `--imgsz` | 输入图片尺寸 | `640` |
| `--batch` | 批大小，显存不足时调小 | `8` |
| `--device` | 训练设备 | `0` 或 `cpu` |
| `--cache` | 缓存图片以提升训练速度 | 无值开关 |
| `--resume` | 恢复中断训练 | 无值开关 |

## 推理测试

```bash
python predict.py --weights runs/detect/train/weights/best.pt --source path/to/test.jpg
```

推理结果默认保存到：

```txt
runs/predict/detect/
```

## 导出模型

导出 ONNX：

```bash
python export.py --weights runs/detect/train/weights/best.pt --format onnx --imgsz 640
```

导出 TorchScript：

```bash
python export.py --weights runs/detect/train/weights/best.pt --format torchscript --imgsz 640
```

## 训练建议

- 小数据集先用 `yolo11n.pt` 或项目内已有的轻量权重试跑。
- 类别少、数据少时优先增大数据质量，不要盲目换大模型。
- 验证集至少覆盖不同光照、角度、遮挡和背景。
- 显存不足时优先减小 `--batch`，其次减小 `--imgsz`。
- 训练完成后优先查看 `runs/detect/train/results.png`、`confusion_matrix.png` 和验证集预测图。

## 参考资料

- Ultralytics Object Detection Datasets: https://docs.ultralytics.com/datasets/detect
- Ultralytics Train Mode: https://docs.ultralytics.com/modes/train
- YOLOv5 Train Custom Data: https://github.com/ultralytics/yolov5/wiki/Train-Custom-Data
