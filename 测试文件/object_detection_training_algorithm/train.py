"""
Object detection training entrypoint based on Ultralytics YOLO.

Dataset format:
    dataset/
      images/train/*.jpg
      images/val/*.jpg
      labels/train/*.txt
      labels/val/*.txt

Each label row uses normalized YOLO xywh format:
    class_id x_center y_center width height
"""

from __future__ import annotations

import argparse
import json
import os
import shutil
from pathlib import Path
from typing import Any

import yaml
from ultralytics import YOLO


IMAGE_SUFFIXES = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}
COCO80_NAMES = [
    "person", "bicycle", "car", "motorcycle", "airplane", "bus", "train", "truck", "boat",
    "traffic light", "fire hydrant", "stop sign", "parking meter", "bench", "bird", "cat", "dog",
    "horse", "sheep", "cow", "elephant", "bear", "zebra", "giraffe", "backpack", "umbrella",
    "handbag", "tie", "suitcase", "frisbee", "skis", "snowboard", "sports ball", "kite",
    "baseball bat", "baseball glove", "skateboard", "surfboard", "tennis racket", "bottle",
    "wine glass", "cup", "fork", "knife", "spoon", "bowl", "banana", "apple", "sandwich",
    "orange", "broccoli", "carrot", "hot dog", "pizza", "donut", "cake", "chair", "couch",
    "potted plant", "bed", "dining table", "toilet", "tv", "laptop", "mouse", "remote",
    "keyboard", "cell phone", "microwave", "oven", "toaster", "sink", "refrigerator", "book",
    "clock", "vase", "scissors", "teddy bear", "hair drier", "toothbrush",
]


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Train a YOLO object detection model.")
    parser.add_argument("--data", type=Path, default=None, help="Path to YOLO dataset yaml.")
    parser.add_argument("--model", default=None, help="Pretrained model path or model name.")
    parser.add_argument("--epochs", type=int, default=100, help="Training epochs.")
    parser.add_argument("--imgsz", type=int, default=640, help="Input image size.")
    parser.add_argument("--batch", type=int, default=16, help="Batch size. Use -1 for auto batch.")
    parser.add_argument("--device", default=None, help="Device, for example 0, 0,1 or cpu.")
    parser.add_argument("--workers", type=int, default=4, help="Data loader workers.")
    parser.add_argument("--project", default=None, help="Output project directory.")
    parser.add_argument("--name", default="train", help="Output experiment name.")
    parser.add_argument("--patience", type=int, default=30, help="Early stopping patience.")
    parser.add_argument("--seed", type=int, default=42, help="Random seed.")
    parser.add_argument("--cache", action="store_true", help="Cache images for faster training.")
    parser.add_argument("--resume", action="store_true", help="Resume the latest interrupted training.")
    parser.add_argument("--precheck-only", action="store_true", help="Only check dataset config and exit.")
    return parser.parse_args()


def load_platform_params() -> dict[str, Any]:
    params_file = os.getenv("MINING_PARAMS_FILE")
    if not params_file:
        return {}
    path = Path(params_file)
    if not path.exists():
        return {}
    with path.open("r", encoding="utf-8") as file:
        data = json.load(file)
    return data if isinstance(data, dict) else {}


def apply_params(args: argparse.Namespace, params: dict[str, Any]) -> argparse.Namespace:
    for name in ("model", "epochs", "imgsz", "batch", "device", "workers", "project", "name", "patience", "seed"):
        if name in params and params[name] not in (None, ""):
            setattr(args, name, params[name])
    if params.get("cache") is not None:
        args.cache = bool(params["cache"])
    if params.get("resume") is not None:
        args.resume = bool(params["resume"])
    return args


def load_dataset_yaml(data_yaml: Path) -> dict[str, Any]:
    if not data_yaml.exists():
        raise FileNotFoundError(f"Dataset yaml not found: {data_yaml}")
    with data_yaml.open("r", encoding="utf-8") as file:
        data = yaml.safe_load(file) or {}
    if not isinstance(data, dict):
        raise ValueError(f"Dataset yaml must be a mapping: {data_yaml}")
    return data


def resolve_split_path(data_yaml: Path, data: dict[str, Any], split: str) -> Path | None:
    value = data.get(split)
    if not value:
        return None
    if isinstance(value, list):
        value = value[0]
    if not isinstance(value, str):
        raise ValueError(f"{split} must be a path string or a list of path strings.")

    dataset_root = data.get("path")
    base = Path(dataset_root) if dataset_root else data_yaml.parent
    if not base.is_absolute():
        base = (data_yaml.parent / base).resolve()

    split_path = Path(value)
    if not split_path.is_absolute():
        split_path = (base / split_path).resolve()
    return split_path


def count_images(path: Path | None) -> int:
    if path is None:
        return 0
    if path.is_file() and path.suffix.lower() == ".txt":
        return sum(1 for line in path.read_text(encoding="utf-8").splitlines() if line.strip())
    if path.is_dir():
        return sum(1 for item in path.rglob("*") if item.suffix.lower() in IMAGE_SUFFIXES)
    return 0


def find_dataset_yaml(data_dir: Path) -> Path | None:
    for item in data_dir.rglob("*"):
        if item.is_file() and item.suffix.lower() in {".yaml", ".yml"}:
            try:
                data = load_dataset_yaml(item)
            except Exception:
                continue
            if data.get("train") and data.get("val") and data.get("names"):
                return item
    return None


def find_dataset_root(data_dir: Path) -> Path:
    if (data_dir / "images").is_dir() and (data_dir / "labels").is_dir():
        return data_dir
    for item in data_dir.rglob("*"):
        if item.is_dir() and (item / "images").is_dir() and (item / "labels").is_dir():
            return item
    return data_dir


def find_split_images(root: Path, split: str) -> Path | None:
    candidates = [
        root / "images" / split,
        root / "images" / f"{split}2017",
    ]
    if split == "val":
        candidates.append(root / "images" / "train2017")
        candidates.append(root / "images" / "train")
    for candidate in candidates:
        if count_images(candidate) > 0:
            return candidate
    images_dir = root / "images"
    if images_dir.is_dir():
        for item in images_dir.rglob("*"):
            if item.is_dir() and count_images(item) > 0:
                return item
    return None


def default_names(root: Path) -> dict[int, str]:
    if (root / "images" / "train2017").is_dir():
        return {index: name for index, name in enumerate(COCO80_NAMES)}
    return {0: "target"}


def create_dataset_yaml(data_dir: Path) -> Path:
    root = find_dataset_root(data_dir)
    train_images = find_split_images(root, "train")
    val_images = find_split_images(root, "val")
    if train_images is None:
        raise ValueError(f"No YOLO training images found under dataset directory: {data_dir}")
    if val_images is None:
        val_images = train_images

    dataset_yaml = data_dir / "dataset.yaml"
    content = {
        "path": str(root.resolve()).replace("\\", "/"),
        "train": str(train_images.relative_to(root)).replace("\\", "/"),
        "val": str(val_images.relative_to(root)).replace("\\", "/"),
        "test": None,
        "names": default_names(root),
    }
    with dataset_yaml.open("w", encoding="utf-8") as file:
        yaml.safe_dump(content, file, allow_unicode=True, sort_keys=False)
    return dataset_yaml


def resolve_data_yaml(args: argparse.Namespace, params: dict[str, Any]) -> Path:
    if args.data:
        return args.data.resolve()
    if params.get("data"):
        return Path(params["data"]).resolve()
    if params.get("datasetYaml"):
        return Path(params["datasetYaml"]).resolve()
    env_yaml = os.getenv("MINING_DATASET_YAML") or os.getenv("DATASET_YAML")
    if env_yaml:
        return Path(env_yaml).resolve()

    data_dir = os.getenv("MINING_DATA_DIR") or os.getenv("DATA_DIR")
    if data_dir:
        root = Path(data_dir).resolve()
        existing = find_dataset_yaml(root)
        return existing.resolve() if existing else create_dataset_yaml(root).resolve()

    return Path("dataset.yaml").resolve()


def validate_dataset(data_yaml: Path) -> dict[str, Any]:
    data = load_dataset_yaml(data_yaml)
    names = data.get("names")
    if not names:
        raise ValueError("Dataset yaml must define names, for example: names: {0: person}")
    if "train" not in data or "val" not in data:
        raise ValueError("Dataset yaml must define both train and val image paths.")

    train_path = resolve_split_path(data_yaml, data, "train")
    val_path = resolve_split_path(data_yaml, data, "val")
    train_count = count_images(train_path)
    val_count = count_images(val_path)
    if train_count <= 0:
        raise ValueError(f"No training images found from train path: {train_path}")
    if val_count <= 0:
        raise ValueError(f"No validation images found from val path: {val_path}")

    return {
        "data_yaml": str(data_yaml.resolve()),
        "train_path": str(train_path),
        "val_path": str(val_path),
        "train_images": train_count,
        "val_images": val_count,
        "classes": names,
    }


def main() -> None:
    args = parse_args()
    params = load_platform_params()
    args = apply_params(args, params)
    data_yaml = resolve_data_yaml(args, params)
    output_dir = Path(os.getenv("MINING_OUTPUT_DIR") or os.getenv("OUTPUT_DIR") or args.project or "runs/detect").resolve()
    args.model = args.model or "yolo11n.pt"
    args.project = str(Path(args.project).resolve()) if args.project else str(output_dir)
    summary = validate_dataset(data_yaml)
    print(json.dumps({"dataset_check": summary}, ensure_ascii=False, indent=2))

    if args.precheck_only:
        print("Precheck completed.")
        return

    model = YOLO(args.model)
    results = model.train(
        data=str(data_yaml),
        epochs=args.epochs,
        imgsz=args.imgsz,
        batch=args.batch,
        device=args.device,
        workers=args.workers,
        project=args.project,
        name=args.name,
        patience=args.patience,
        seed=args.seed,
        cache=args.cache,
        resume=args.resume,
        task="detect",
    )

    save_dir = Path(results.save_dir)
    best_weight = save_dir / "weights" / "best.pt"
    last_weight = save_dir / "weights" / "last.pt"
    copied_best = copy_if_exists(best_weight, output_dir / "best.pt")
    copied_last = copy_if_exists(last_weight, output_dir / "last.pt")
    output = {
        "save_dir": str(save_dir.resolve()),
        "best_weight": str(copied_best.resolve()) if copied_best else None,
        "last_weight": str(copied_last.resolve()) if copied_last else None,
    }
    output_dir.mkdir(parents=True, exist_ok=True)
    with (output_dir / "metrics.json").open("w", encoding="utf-8") as file:
        json.dump(output, file, ensure_ascii=False, indent=2)
    print(json.dumps({"training_result": output}, ensure_ascii=False, indent=2))


def copy_if_exists(source: Path, target: Path) -> Path | None:
    if not source.exists():
        return None
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(source, target)
    return target


if __name__ == "__main__":
    main()
