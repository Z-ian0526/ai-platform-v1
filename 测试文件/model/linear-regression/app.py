import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer


INPUT_SCHEMA = {
    "type": "object",
    "required": ["area", "rooms", "age"],
    "properties": {
        "area": {"type": "number", "title": "房屋面积", "description": "单位：平方米", "minimum": 1, "default": 90},
        "rooms": {"type": "integer", "title": "房间数量", "minimum": 1, "default": 3},
        "age": {"type": "number", "title": "房龄", "description": "单位：年", "minimum": 0, "default": 5},
    },
}
OUTPUT_SCHEMA = {
    "type": "object",
    "properties": {
        "predicted_price": {"type": "number", "title": "预测价格"},
        "unit": {"type": "string", "title": "价格单位"},
        "factors": {
            "type": "object",
            "title": "计算因子",
            "properties": {
                "area": {"type": "number", "title": "房屋面积"},
                "rooms": {"type": "integer", "title": "房间数量"},
                "age": {"type": "number", "title": "房龄"},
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
            area = float(body["area"])
            rooms = int(body["rooms"])
            age = float(body["age"])
            price = max(0, area * 1.25 + rooms * 8.0 - age * 0.65 + 18.0)
            self.send_json(200, {
                "predicted_price": round(price, 2),
                "unit": "万元",
                "factors": {"area": area, "rooms": rooms, "age": age},
            })
        except (KeyError, TypeError, ValueError, json.JSONDecodeError) as error:
            self.send_json(400, {"error": str(error)})

    def log_message(self, _format, *_args):
        return


ThreadingHTTPServer(("0.0.0.0", 8000), Handler).serve_forever()
