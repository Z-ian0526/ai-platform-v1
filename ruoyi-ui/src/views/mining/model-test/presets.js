export const MODEL_TASK_PRESETS = {
  auto: {
    value: 'auto',
    label: '自动识别',
    description: '优先读取模型服务 /schema 或 /openapi.json。'
  },
  generic_json: {
    value: 'generic_json',
    label: '通用 JSON',
    description: '适合自定义 JSON 请求和结构化返回。',
    inputSchema: {
      type: 'object',
      'x-task-type': 'generic_json',
      'x-template-source': 'preset',
      properties: {}
    },
    outputSchema: {
      type: 'object',
      'x-task-type': 'generic_json',
      'x-template-source': 'preset',
      properties: {}
    },
    exampleRequest: {},
    exampleResponse: {}
  },
  object_detection: {
    value: 'object_detection',
    label: '目标检测',
    description: '上传图片，返回检测框、类别和置信度。',
    inputSchema: {
      type: 'object',
      'x-task-type': 'object_detection',
      'x-template-source': 'preset',
      properties: {
        image: {
          type: 'string',
          title: '图像',
          description: '上传一张待检测图片',
          contentEncoding: 'base64',
          contentMediaType: 'image/*',
          'x-role': 'input_image'
        },
        threshold: {
          type: 'number',
          title: '置信度阈值',
          default: 0.25,
          minimum: 0,
          maximum: 1,
          multipleOf: 0.05
        }
      },
      required: ['image']
    },
    outputSchema: {
      type: 'object',
      'x-task-type': 'object_detection',
      'x-template-source': 'preset',
      'x-visualization': 'image_overlay',
      'x-bbox-format': 'xyxy',
      properties: {
        count: { type: 'integer', title: '检测数量' },
        detections: {
          type: 'array',
          title: '检测结果',
          'x-role': 'detections',
          items: {
            type: 'object',
            properties: {
              bbox: { type: 'array', title: '检测框', items: { type: 'number' } },
              label: { type: 'string', title: '类别' },
              score: { type: 'number', title: '置信度' },
              class_id: { type: 'integer', title: '类别 ID' }
            }
          }
        }
      }
    },
    exampleRequest: { image: '', threshold: 0.25 },
    exampleResponse: {
      count: 1,
      detections: [{ bbox: [20, 30, 180, 220], label: 'person', score: 0.92, class_id: 0 }]
    }
  },
  image_classification: {
    value: 'image_classification',
    label: '图像分类',
    description: '上传图片，返回类别和置信度。',
    inputSchema: {
      type: 'object',
      'x-task-type': 'image_classification',
      'x-template-source': 'preset',
      properties: {
        image: {
          type: 'string',
          title: '图像',
          description: '上传一张待分类图片',
          contentEncoding: 'base64',
          contentMediaType: 'image/*',
          'x-role': 'input_image'
        }
      },
      required: ['image']
    },
    outputSchema: {
      type: 'object',
      'x-task-type': 'image_classification',
      'x-template-source': 'preset',
      'x-visualization': 'classification',
      properties: {
        label: { type: 'string', title: '类别' },
        score: { type: 'number', title: '置信度' },
        classes: {
          type: 'array',
          title: 'Top-K',
          items: {
            type: 'object',
            properties: {
              label: { type: 'string', title: '类别' },
              score: { type: 'number', title: '置信度' }
            }
          }
        }
      }
    },
    exampleRequest: { image: '' },
    exampleResponse: { label: 'cat', score: 0.96, classes: [{ label: 'cat', score: 0.96 }] }
  },
  image_segmentation: {
    value: 'image_segmentation',
    label: '图像分割',
    description: '上传图片，返回 mask 并叠加显示。',
    inputSchema: {
      type: 'object',
      'x-task-type': 'image_segmentation',
      'x-template-source': 'preset',
      properties: {
        image: {
          type: 'string',
          title: '图像',
          description: '上传一张待分割图片',
          contentEncoding: 'base64',
          contentMediaType: 'image/*',
          'x-role': 'input_image'
        }
      },
      required: ['image']
    },
    outputSchema: {
      type: 'object',
      'x-task-type': 'image_segmentation',
      'x-template-source': 'preset',
      'x-visualization': 'mask_overlay',
      properties: {
        mask: {
          type: 'string',
          title: '分割掩膜',
          contentEncoding: 'base64',
          contentMediaType: 'image/png'
        }
      }
    },
    exampleRequest: { image: '' },
    exampleResponse: { mask: '' }
  },
  text_classification: {
    value: 'text_classification',
    label: '文本分类',
    description: '输入文本，返回类别和置信度。',
    inputSchema: {
      type: 'object',
      'x-task-type': 'text_classification',
      'x-template-source': 'preset',
      properties: {
        text: { type: 'string', title: '文本', format: 'textarea' }
      },
      required: ['text']
    },
    outputSchema: {
      type: 'object',
      'x-task-type': 'text_classification',
      'x-template-source': 'preset',
      properties: {
        label: { type: 'string', title: '类别' },
        score: { type: 'number', title: '置信度' }
      }
    },
    exampleRequest: { text: '' },
    exampleResponse: { label: 'positive', score: 0.9 }
  },
  regression: {
    value: 'regression',
    label: '回归预测',
    description: '输入结构化特征，返回预测数值。',
    inputSchema: {
      type: 'object',
      'x-task-type': 'regression',
      'x-template-source': 'preset',
      properties: {}
    },
    outputSchema: {
      type: 'object',
      'x-task-type': 'regression',
      'x-template-source': 'preset',
      properties: {
        prediction: { type: 'number', title: '预测值' }
      }
    },
    exampleRequest: {},
    exampleResponse: { prediction: 0 }
  }
}

export const MODEL_TASK_OPTIONS = Object.values(MODEL_TASK_PRESETS)

export function clonePreset(value) {
  const preset = MODEL_TASK_PRESETS[value] || MODEL_TASK_PRESETS.generic_json
  return JSON.parse(JSON.stringify(preset))
}

export function schemaTaskType(schema) {
  return schema && (schema['x-task-type'] || schema.taskType) || ''
}

export function schemaTemplateSource(schema) {
  return schema && (schema['x-template-source'] || schema.templateSource) || ''
}
