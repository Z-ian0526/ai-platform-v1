import json
import time
from http.server import HTTPServer, BaseHTTPRequestHandler

class MockModelHandler(BaseHTTPRequestHandler):
    def do_POST(self):
        content_length = int(self.headers['Content-Length'])
        post_data = self.rfile.read(content_length)
        
        time.sleep(0.015)  # simulate 15ms processing
        
        response = {
            "prediction": "mock_result",
            "confidence": 0.95,
            "processing_time_ms": 15,
            "input_length": len(post_data)
        }
        
        self.send_response(200)
        self.send_header('Content-Type', 'application/json')
        self.end_headers()
        self.wfile.write(json.dumps(response).encode())

if __name__ == '__main__':
    server = HTTPServer(('0.0.0.0', 8080), MockModelHandler)
    print('Mock model server running on port 8080...')
    server.serve_forever()
