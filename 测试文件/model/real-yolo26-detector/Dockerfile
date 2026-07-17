FROM ultralytics/ultralytics:8.4.84-cpu

WORKDIR /app
ENV MODEL_TASK=detect
ENV MODEL_PATH=/app/yolo26n.pt
ENV YOLO_CONFIG_DIR=/tmp/ultralytics

COPY app.py /app/app.py
COPY yolo26n.pt /app/yolo26n.pt

EXPOSE 8000
CMD ["python", "/app/app.py"]
