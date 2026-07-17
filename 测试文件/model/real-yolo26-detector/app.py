import base64
import json
import os
import tempfile
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

from ultralytics import YOLO

MODEL_TASK = os.environ.get("MODEL_TASK", "detect")
MODEL_PATH = os.environ.get("MODEL_PATH", "/app/yolo26n.pt")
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
        },
        "confidence": {
            "type": "number",
            "title": "置信度阈值",
            "default": 0.25,
            "minimum": 0,
            "maximum": 1
        }
    }
}

OUTPUT_SCHEMA = {
    "type": "object",
    "properties": {
        "detections": {
            "type": "array",
            "items": {
                "type": "object",
                "properties": {
                    "label": {"type": "string"},
                    "class_id": {"type": "integer"},
                    "score": {"type": "number"},
                    "bbox": {"type": "array", "items": {"type": "number"}}
                }
            }
        },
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


def predict_detect(image_path, confidence):
    result = MODEL.predict(image_path, conf=confidence, verbose=False)[0]
    detections = []
    names = getattr(result, "names", {}) or {}
    boxes = getattr(result, "boxes", None)
    if boxes is not None:
        for box in boxes:
            class_id = int(box.cls[0].item())
            detections.append({
                "label": names.get(class_id, str(class_id)),
                "class_id": class_id,
                "score": float(box.conf[0].item()),
                "bbox": [float(v) for v in box.xyxy[0].tolist()]
            })
    return {"detections": detections, "model": os.path.basename(MODEL_PATH)}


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
                self.send_json(200, predict_detect(image_path, float(body.get("confidence", 0.25))))
            finally:
                if os.path.exists(image_path):
                    os.unlink(image_path)
        except Exception as exc:
            self.send_json(500, {"error": str(exc)})

    def log_message(self, _format, *_args):
        return


ThreadingHTTPServer(("0.0.0.0", 8000), Handler).serve_forever()
