import base64
import json
import os
import tempfile
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

from ultralytics import YOLO

MODEL_TASK = os.environ.get("MODEL_TASK", "semantic")
MODEL_PATH = os.environ.get("MODEL_PATH", "/app/yolo26n-sem.pt")
MODEL = YOLO(MODEL_PATH)

INPUT_SCHEMA = {
    "type": "object",
    "required": ["image"],
    "properties": {
        "image": {
            "type": "string",
            "title": "图像数据",
            "description": "Base64 编码图片，支持 JPEG/PNG。",
            "format": "base64",
            "contentMediaType": "image/*",
            "default": ""
        }
    }
}

OUTPUT_SCHEMA = {
    "type": "object",
    "properties": {
        "segments": {
            "type": "array",
            "items": {
                "type": "object",
                "properties": {
                    "label": {"type": "string"},
                    "class_id": {"type": "integer"},
                    "score": {"type": "number"},
                    "pixel_ratio": {"type": "number"},
                    "pixel_count": {"type": "integer"}
                }
            }
        },
        "mask": {
            "type": "object",
            "properties": {
                "width": {"type": "integer"},
                "height": {"type": "integer"},
                "encoding": {"type": "string"}
            }
        },
        "raw_summary": {"type": "array", "items": {"type": "object"}},
        "model": {"type": "string"}
    }
}


def decode_image(image_text):
    if image_text.startswith("data:"):
        image_text = image_text.split(",", 1)[1]
    data = base64.b64decode(image_text)
    temp = tempfile.NamedTemporaryFile(delete=False, suffix=".jpg")
    temp.write(data)
    temp.close()
    return temp.name


def to_jsonable(value):
    try:
        json.dumps(value)
        return value
    except TypeError:
        return str(value)


def predict_semantic(image_path):
    result = MODEL.predict(image_path, verbose=False)[0]
    names = getattr(result, "names", {}) or {}
    segments = []
    mask_info = {"width": 0, "height": 0, "encoding": "model-output-summary"}

    sem = getattr(result, "sem", None)
    if sem is not None and hasattr(sem, "data"):
        data = sem.data.cpu()
        mask_info = {"width": int(data.shape[-1]), "height": int(data.shape[-2]), "encoding": "class-index-mask"}
        for class_id in data.unique().tolist():
            class_id = int(class_id)
            segments.append({
                "label": names.get(class_id, str(class_id)),
                "class_id": class_id,
                "score": 1.0,
                "pixel_count": int((data == class_id).sum().item())
            })

    masks = getattr(result, "masks", None)
    boxes = getattr(result, "boxes", None)
    if not segments and masks is not None and hasattr(masks, "data"):
        data = masks.data.cpu()
        mask_info = {"width": int(data.shape[-1]), "height": int(data.shape[-2]), "encoding": "binary-mask-stack"}
        for index, mask in enumerate(data):
            class_id = int(boxes.cls[index].item()) if boxes is not None else index
            score = float(boxes.conf[index].item()) if boxes is not None else 1.0
            segments.append({
                "label": names.get(class_id, str(class_id)),
                "class_id": class_id,
                "score": score,
                "pixel_count": int((mask > 0).sum().item())
            })

    raw_summary = []
    if hasattr(result, "summary"):
        raw_summary = [to_jsonable(item) for item in result.summary()]
        if not segments and raw_summary:
            height, width = getattr(result, "orig_shape", (0, 0)) or (0, 0)
            mask_info = {"width": int(width), "height": int(height), "encoding": "class-ratio-summary"}
            total_pixels = int(width) * int(height)
            for item in raw_summary:
                if not isinstance(item, dict):
                    continue
                class_id = int(item.get("class", -1))
                pixel_ratio = float(item.get("pixel_ratio", 0))
                segments.append({
                    "label": str(item.get("name", names.get(class_id, class_id))),
                    "class_id": class_id,
                    "score": pixel_ratio,
                    "pixel_ratio": pixel_ratio,
                    "pixel_count": int(total_pixels * pixel_ratio) if total_pixels else 0
                })

    return {
        "segments": segments,
        "mask": mask_info,
        "raw_summary": raw_summary,
        "model": os.path.basename(MODEL_PATH)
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
            self.send_json(200, {"status": "ok", "task": MODEL_TASK, "model": os.path.basename(MODEL_PATH)})
        elif self.path == "/schema":
            self.send_json(200, {"inputSchema": INPUT_SCHEMA, "outputSchema": OUTPUT_SCHEMA})
        else:
            self.send_json(404, {"error": "not found"})

    def do_POST(self):
        if self.path != "/predict":
            self.send_json(404, {"error": "not found"})
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            body = json.loads(self.rfile.read(length) or b"{}")
            image = body.get("image")
            if not image:
                self.send_json(400, {"error": "image is required"})
                return
            image_path = decode_image(image)
            try:
                self.send_json(200, predict_semantic(image_path))
            finally:
                if os.path.exists(image_path):
                    os.unlink(image_path)
        except Exception as exc:
            self.send_json(500, {"error": str(exc)})

    def log_message(self, _format, *_args):
        return


ThreadingHTTPServer(("0.0.0.0", 8000), Handler).serve_forever()
