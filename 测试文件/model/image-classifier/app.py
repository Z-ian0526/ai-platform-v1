import base64
import io
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

import numpy as np
import onnxruntime as ort
from PIL import Image, ImageOps

MODEL_FILE = "model_quantized.onnx"
MODEL_SOURCE = "HuggingFace: Xenova/vit-base-patch16-224 (quantized ONNX)"
MODEL_ORIGIN = "google/vit-base-patch16-224 — ViT-Base, 86M params, Apache 2.0"
IMAGE_SIZE = 224

# --- Load ImageNet labels from config.json ---
with open("config.json", "r") as f:
    _cfg = json.load(f)
LABELS = _cfg["id2label"]  # { "0": "tench", "1": "goldfish", ... }

# --- Load ONNX model ---
session = ort.InferenceSession(MODEL_FILE, providers=["CPUExecutionProvider"])
INPUT_NAME = session.get_inputs()[0].name

# --- JSON Schema ---
INPUT_SCHEMA = {
    "type": "object",
    "required": ["image"],
    "properties": {
        "image": {
            "type": "string",
            "title": "图像数据",
            "description": "Base64 编码的图片（支持 JPEG/PNG）",
            "format": "base64",
            "default": "",
        }
    },
}
OUTPUT_SCHEMA = {
    "type": "object",
    "properties": {
        "predictions": {
            "type": "array",
            "title": "分类预测",
            "items": {
                "type": "object",
                "properties": {
                    "label": {"type": "string", "title": "类别名"},
                    "score": {"type": "number", "title": "置信度"},
                },
            },
        },
        "top_label": {"type": "string", "title": "最佳预测类别"},
        "top_score": {"type": "number", "title": "最佳预测置信度"},
    },
}


class Handler(BaseHTTPRequestHandler):
    def send_json(self, status, body):
        data = json.dumps(body, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def do_GET(self):
        if self.path == "/health":
            self.send_json(200, {"status": "ok", "model": MODEL_FILE, "source": MODEL_SOURCE})
        elif self.path == "/schema":
            self.send_json(200, {"inputSchema": INPUT_SCHEMA, "outputSchema": OUTPUT_SCHEMA, "modelOrigin": MODEL_ORIGIN})
        else:
            self.send_json(404, {"error": "not found"})

    def do_POST(self):
        if self.path != "/predict":
            self.send_json(404, {"error": "not found"})
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            body = json.loads(self.rfile.read(length) or b"{}")
            image_b64 = body["image"]
            # Strip data:image prefix if present
            if "," in image_b64:
                image_b64 = image_b64.split(",", 1)[1]

            image_bytes = base64.b64decode(image_b64)
            image = Image.open(io.BytesIO(image_bytes)).convert("RGB")
            image = ImageOps.fit(image, (IMAGE_SIZE, IMAGE_SIZE))

            # Normalize with ImageNet stats
            img_array = np.array(image, dtype=np.float32) / 255.0
            mean = np.array([0.485, 0.456, 0.406], dtype=np.float32)
            std = np.array([0.229, 0.224, 0.225], dtype=np.float32)
            img_array = (img_array - mean) / std
            input_tensor = img_array.transpose(2, 0, 1)[np.newaxis, ...]

            output = session.run(None, {INPUT_NAME: input_tensor})[0]
            scores = output[0]
            top_k = 5
            top_indices = scores.argsort()[::-1][:top_k].tolist()
            predictions = []
            for idx in top_indices:
                predictions.append({
                    "label": LABELS[str(idx)],
                    "score": round(float(scores[idx]), 4),
                })

            self.send_json(200, {
                "predictions": predictions,
                "top_label": predictions[0]["label"],
                "top_score": predictions[0]["score"],
            })
        except (KeyError, TypeError, ValueError, json.JSONDecodeError) as error:
            self.send_json(400, {"error": str(error)})

    def log_message(self, _format, *_args):
        return


ThreadingHTTPServer(("0.0.0.0", 8000), Handler).serve_forever()
