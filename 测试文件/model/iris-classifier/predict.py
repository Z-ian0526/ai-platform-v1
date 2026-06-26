import json
import sys

def predict(features, model):
    """Simple logistic regression prediction using model coefficients."""
    scores = []
    for cls in model["coefficients"]:
        score = cls["intercept"]
        for i, f in enumerate(features):
            score += cls["coef"][i] * f
        scores.append((score, cls["class"]))
    # softmax-like argmax
    pred_class = max(scores, key=lambda x: x[0])[1]
    # normalize scores to pseudo-confidence
    exp_scores = [2.718 ** s[0] for s in scores]
    total = sum(exp_scores)
    confidences = [round(s / total, 4) for s in exp_scores]
    return {"prediction": pred_class, "confidence": max(confidences)}

if __name__ == "__main__":
    with open("model.json", "r") as f:
        model = json.load(f)

    input_data = json.loads(sys.stdin.read())
    result = predict(input_data["features"], model)
    print(json.dumps(result, indent=2))
