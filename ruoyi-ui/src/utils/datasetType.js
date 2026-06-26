/**
 * 客户端简易类型检测（仅用于上传前即时反馈）。
 * 注意：准确的类型检测由后端 DatasetArchiveService.suggestDataType 完成。
 */
export function detectDatasetType(file) {
  if (!file) return 'OTHER'
  const name = (file.name || '').toLowerCase()
  // ZIP/压缩包：类型由后端解压后判断
  if (name.endsWith('.zip') || name.endsWith('.tar') || name.endsWith('.gz')
      || name.endsWith('.tgz') || name.endsWith('.7z') || name.endsWith('.rar')
      || name.endsWith('.bz2'))
    return 'OTHER'
  // 单文件回退逻辑
  const ext = name.includes('.') ? name.split('.').pop() : ''
  if (['jpg','jpeg','png','gif','webp','bmp','tif','tiff'].includes(ext)) return 'IMAGE'
  if (['txt','json','jsonl','xml','yaml','yml','md','conll','conllu'].includes(ext)) return 'TEXT'
  if (['csv','tsv','xlsx','xls','parquet'].includes(ext)) return 'TABLE'
  if (['wav','mp3','flac','ogg','m4a','aac','opus'].includes(ext)) return 'AUDIO'
  return 'OTHER'
}
