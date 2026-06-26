import json
import math
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer


INPUT_SCHEMA = {
    "type": "object",
    "required": ["values"],
    "properties": {
        "values": {
            "type": "array",
            "title": "监测指标序列",
            "description": "输入至少三个连续监测值",
            "items": {"type": "number"},
            "minItems": 3,
            "maxItems": 20,
            "default": [10.1, 9.9, 10.2, 25.0],
        },
        "threshold": {
            "type": "number",
            "title": "异常阈值",
            "description": "绝对 Z-Score 超过该值视为异常",
            "minimum": 0.1,
            "default": 1.5,
        },
    },
}
OUTPUT_SCHEMA = {
    "type": "object",
    "properties": {
        "is_anomaly": {"type": "boolean", "title": "是否存在异常"},
        "anomaly_indices": {"type": "array", "title": "异常位置", "items": {"type": "integer"}},
        "z_scores": {"type": "array", "title": "标准分数", "items": {"type": "number"}},
        "summary": {
            "type": "object",
            "title": "统计摘要",
            "properties": {
                "count": {"type": "integer", "title": "数据量"},
                "mean": {"type": "number", "title": "平均值"},
                "std": {"type": "number", "title": "标准差"},
                "threshold": {"type": "number", "title": "异常阈值"},
            },
        },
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
            self.send_json(200, {"status": "ok"})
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
            values = [float(value) for value in body["values"]]
            threshold = float(body.get("threshold", 1.5))
            if len(values) < 3:
                raise ValueError("values must contain at least 3 numbers")
            mean = sum(values) / len(values)
            variance = sum((value - mean) ** 2 for value in values) / len(values)
            std = math.sqrt(variance)
            z_scores = [0.0 if std == 0 else (value - mean) / std for value in values]
            indices = [index for index, score in enumerate(z_scores) if abs(score) > threshold]
            self.send_json(200, {
                "is_anomaly": bool(indices),
                "anomaly_indices": indices,
                "z_scores": [round(score, 4) for score in z_scores],
                "summary": {"count": len(values), "mean": round(mean, 4), "std": round(std, 4), "threshold": threshold},
            })
        except (KeyError, TypeError, ValueError, json.JSONDecodeError) as error:
            self.send_json(400, {"error": str(error)})

    def log_message(self, _format, *_args):
        return


ThreadingHTTPServer(("0.0.0.0", 8000), Handler).serve_forever()
