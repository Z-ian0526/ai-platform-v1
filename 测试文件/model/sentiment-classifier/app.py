import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer


POSITIVE = {"好", "优秀", "满意", "喜欢", "成功", "稳定", "great", "good", "excellent", "love"}
NEGATIVE = {"差", "失败", "错误", "危险", "不满", "糟糕", "bad", "error", "fail", "hate"}
INPUT_SCHEMA = {
    "type": "object",
    "required": ["text"],
    "properties": {
        "text": {
            "type": "string",
            "title": "待分析文本",
            "description": "输入中文或英文文本",
            "format": "textarea",
            "default": "模型运行稳定，测试效果很好",
        }
    },
}
OUTPUT_SCHEMA = {
    "type": "object",
    "properties": {
        "label": {"type": "string", "title": "情感分类"},
        "confidence": {"type": "number", "title": "置信度"},
        "scores": {
            "type": "object",
            "title": "分类得分",
            "properties": {
                "positive": {"type": "number", "title": "正向得分"},
                "negative": {"type": "number", "title": "负向得分"},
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
            text = str(body["text"]).lower()
            positive = sum(1 for word in POSITIVE if word in text)
            negative = sum(1 for word in NEGATIVE if word in text)
            total = positive + negative
            positive_score = (positive + 1) / (total + 2)
            negative_score = 1 - positive_score
            label = "positive" if positive_score >= 0.5 else "negative"
            self.send_json(200, {
                "label": label,
                "confidence": round(max(positive_score, negative_score), 4),
                "scores": {"positive": round(positive_score, 4), "negative": round(negative_score, 4)},
            })
        except (KeyError, TypeError, ValueError, json.JSONDecodeError) as error:
            self.send_json(400, {"error": str(error)})

    def log_message(self, _format, *_args):
        return


ThreadingHTTPServer(("0.0.0.0", 8000), Handler).serve_forever()
