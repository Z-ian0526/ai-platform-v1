from __future__ import annotations

import argparse
from pathlib import Path

from ultralytics import YOLO


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Export a trained detection model.")
    parser.add_argument("--weights", type=Path, required=True, help="Path to trained best.pt or last.pt.")
    parser.add_argument("--format", default="onnx", choices=["onnx", "torchscript", "openvino", "engine"], help="Export format.")
    parser.add_argument("--imgsz", type=int, default=640, help="Input image size.")
    parser.add_argument("--device", default=None, help="Export device, for example 0 or cpu.")
    parser.add_argument("--half", action="store_true", help="Use FP16 when supported.")
    parser.add_argument("--dynamic", action="store_true", help="Enable dynamic axes for ONNX export.")
    return parser.parse_args()


def main() -> None:
    args = parse_args()
    if not args.weights.exists():
        raise FileNotFoundError(f"Weights not found: {args.weights}")

    model = YOLO(str(args.weights))
    exported = model.export(
        format=args.format,
        imgsz=args.imgsz,
        device=args.device,
        half=args.half,
        dynamic=args.dynamic,
    )
    print(f"Exported model: {exported}")


if __name__ == "__main__":
    main()
