FROM ultralytics/ultralytics:8.4.84-cpu

WORKDIR /app

# 设置模型任务类型（目标检测）
ENV MODEL_TASK=detect

# 模型文件路径
ENV MODEL_PATH=/app/yolov8n.pt

# 写入路径（避免权限问题）
ENV YOLO_CONFIG_DIR=/tmp/ultralytics

# 复制推理服务和模型文件
COPY app.py /app/app.py
COPY yolov8n.pt /app/yolov8n.pt

# 对外端口（平台约定 8000）
EXPOSE 8000

# 健康检查
HEALTHCHECK --interval=15s --timeout=5s --retries=3 \
    CMD python -c "import urllib.request; urllib.request.urlopen('http://localhost:8000/health')" || exit 1

CMD ["python", "/app/app.py"]
