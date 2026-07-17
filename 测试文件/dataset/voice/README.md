# 语音测试数据集

## 已下载

### Free Spoken Digit Dataset (FSDD)

- 本地目录：`D:\桌面\实习工作\平台项目\ai-platform-v1\测试文件\dataset\voice\free-spoken-digit-dataset-master`
- 音频目录：`D:\桌面\实习工作\平台项目\ai-platform-v1\测试文件\dataset\voice\free-spoken-digit-dataset-master\recordings`
- 原始压缩包：`D:\桌面\实习工作\平台项目\ai-platform-v1\测试文件\dataset\voice\free-spoken-digit-dataset-master.zip`
- 数据内容：英文数字 0-9 的语音 wav 文件
- 文件数量：3000 个 `.wav`
- 采样率：8kHz
- 文件命名：`{数字}_{说话人}_{序号}.wav`，例如 `7_jackson_32.wav`
- 许可：Creative Commons Attribution-ShareAlike 4.0 International
- 来源：https://github.com/Jakobovski/free-spoken-digit-dataset
- 下载地址：https://github.com/Jakobovski/free-spoken-digit-dataset/archive/refs/heads/master.zip

## 手动测试建议

任选几个 wav 上传即可，例如：

```txt
D:\桌面\实习工作\平台项目\ai-platform-v1\测试文件\dataset\voice\free-spoken-digit-dataset-master\recordings\0_george_0.wav
D:\桌面\实习工作\平台项目\ai-platform-v1\测试文件\dataset\voice\free-spoken-digit-dataset-master\recordings\7_jackson_32.wav
```

如果测试的是语音识别，预期结果应接近文件名前缀数字，例如 `0_george_0.wav` 对应数字 `0`。

## 可选大数据集

这些没有下载到本地，原因是体积较大，适合后续按需下载。

| 数据集 | 适合用途 | 体积 | 许可 | 下载/说明 |
|---|---|---:|---|---|
| Mini LibriSpeech | ASR 回归测试、英文朗读语音 | dev-clean-2 约 126MB，train-clean-5 约 332MB | CC BY 4.0 | https://openslr.org/31/ |
| TensorFlow Speech Commands | 关键词识别、短词分类 | 下载约 2.37GiB，解压约 8.17GiB | 页面内容 CC BY 4.0，数据集以官方说明为准 | https://www.tensorflow.org/datasets/catalog/speech_commands |

Mini LibriSpeech 中国镜像入口：

```txt
https://openslr.magicdatatech.com/31/dev-clean-2.tar.gz
https://openslr.magicdatatech.com/31/train-clean-5.tar.gz
```
