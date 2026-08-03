export const CATEGORY_TYPE = {
  SPECIALTY: 'SPECIALTY',
  SCENE: 'SCENE',
  CATEGORY: 'CATEGORY'
}

export const DATA_CATEGORY_OPTIONS = [
  { label: '图像', value: 'IMAGE' },
  { label: '其他', value: 'OTHER' },
  { label: '表格', value: 'TABLE' },
  { label: '文本', value: 'TEXT' },
  { label: '语音', value: 'AUDIO' }
]

export const MODEL_CATEGORY_OPTIONS = DATA_CATEGORY_OPTIONS.filter(item => item.value !== 'TABLE' && item.value !== 'OTHER')

export const TASK_SCENE_OPTIONS = [
  { label: '目标检测', value: 'object_detection' },
  { label: '语义分割', value: 'image_segmentation' },
  { label: '回归预测', value: 'regression' },
  { label: '文本分类', value: 'text_classification' },
  { label: '图像分类', value: 'image_classification' }
]

export function toCategoryOptions(rows) {
  return (rows || []).map(item => ({
    id: item.id,
    label: item.categoryName || item.label || item.sceneName,
    value: item.categoryCode || item.value || item.sceneCode,
    raw: item
  })).filter(item => item.label && item.value)
}

export function toSpecialtyOptions(rows) {
  return (rows || []).map(item => ({
    id: item.id,
    label: item.categoryName || item.sceneName || item.label,
    value: item.id,
    code: item.categoryCode || item.sceneCode || item.value,
    raw: item
  })).filter(item => item.label && item.value != null)
}

export function optionLabel(options, value) {
  const item = (options || []).find(option => option.value === value)
  return item ? item.label : (value || '-')
}

export function categoryName(value, options) {
  return optionLabel(options && options.length ? options : DATA_CATEGORY_OPTIONS, value)
}

export function taskSceneName(value, options) {
  return optionLabel(options && options.length ? options : TASK_SCENE_OPTIONS, value)
}
