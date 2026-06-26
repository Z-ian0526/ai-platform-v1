FROM python:3.11-slim

WORKDIR /app
COPY requirements.txt /app/
RUN pip install --no-cache-dir -r requirements.txt

COPY app.py /app/app.py
COPY config.json /app/config.json
COPY preprocessor_config.json /app/preprocessor_config.json
COPY model_quantized.onnx /app/model_quantized.onnx

EXPOSE 8000
CMD ["python", "/app/app.py"]
