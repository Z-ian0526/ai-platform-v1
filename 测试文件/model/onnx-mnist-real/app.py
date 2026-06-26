from fastapi import FastAPI, HTTPException
import numpy as np
import onnxruntime as ort

MODEL_FILE = "mnist-8.onnx"
MODEL_SOURCE = "ONNX Model Zoo: validated/vision/classification/mnist"
MODEL_SHA256 = "2f06e72de813a8635c9bc0397ac447a601bdbfa7df4bebc278723b958831c9bf"

app = FastAPI()
session = ort.InferenceSession(MODEL_FILE, providers=["CPUExecutionProvider"])
input_meta = session.get_inputs()[0]


def default_digit_one():
    image = np.zeros((28, 28), dtype=np.float32)
    image[5:23, 13:16] = 255.0
    image[21:24, 9:20] = 255.0
    return image


@app.get("/health")
def health():
    return {
        "status": "ok",
        "model": MODEL_FILE,
        "input": input_meta.name,
        "source": MODEL_SOURCE,
        "sha256": MODEL_SHA256,
    }


@app.post("/predict")
def predict(payload: dict):
    pixels = payload.get("pixels")
    if pixels is None:
        image = default_digit_one()
        input_source = "built-in digit-one sample"
    else:
        if not isinstance(pixels, list) or len(pixels) != 784:
            raise HTTPException(status_code=400, detail="pixels must contain exactly 784 numbers")
        image = np.asarray(pixels, dtype=np.float32).reshape(28, 28)
        input_source = "request pixels"

    tensor = image.reshape(1, 1, 28, 28)
    output = session.run(None, {input_meta.name: tensor})[0]
    scores = np.asarray(output).reshape(-1)
    prediction = int(np.argmax(scores))
    return {
        "prediction": prediction,
        "inputSource": input_source,
        "model": MODEL_FILE,
        "scores": [float(value) for value in scores[:10]],
    }
