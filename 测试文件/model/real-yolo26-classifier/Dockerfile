FROM ultralytics/ultralytics:8.4.84-cpu

WORKDIR /app
ENV MODEL_TASK=classify
ENV MODEL_PATH=/app/yolo26n-cls.pt
ENV YOLO_CONFIG_DIR=/tmp/ultralytics

COPY app.py /app/app.py
COPY yolo26n-cls.pt /app/yolo26n-cls.pt

EXPOSE 8000
CMD ["python", "/app/app.py"]
