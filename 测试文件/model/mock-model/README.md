# Mock Model

模拟测试模型。用于平台模型上传、部署和调用功能的端到端测试。

## 功能
- 验证模型上传接口
- 验证模型部署流程
- 验证模型调用链路
- 验证模型状态管理

## 调用方式
POST /api/models/mock-model/predict
Content-Type: application/json

`json
{
  "data": [...]
}
`
