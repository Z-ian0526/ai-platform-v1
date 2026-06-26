from fastapi import FastAPI
from pydantic import BaseModel
import joblib

app = FastAPI()
model = joblib.load("model.pkl")

class PredictRequest(BaseModel):
    features: list[float]

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/predict")
def predict(req: PredictRequest):
    prediction = int(model.predict([req.features])[0])
    names = ["setosa", "versicolor", "virginica"]
    return {
        "prediction": prediction,
        "label": names[prediction],
        "features": req.features
    }
