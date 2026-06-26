# Iris Classifier

鸢尾花品种分类模型，使用多类 Logistic Regression。

## 输入

`json
{
  "features": [5.1, 3.5, 1.4, 0.2]
}
`

## 输出

`json
{
  "prediction": "setosa",
  "confidence": 0.98
}
`

## 框架

scikit-learn LogisticRegression
