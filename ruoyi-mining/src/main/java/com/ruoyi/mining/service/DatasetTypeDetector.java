package com.ruoyi.mining.service;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;
import com.ruoyi.mining.domain.MiningDatasetVersionFileTree;

/**
 * 数据集类型检测器 v2。
 * 根据版本文件树的目录结构和文件后缀分布推断数据集的内容类型，
 * 返回 IMAGE | TEXT | TABLE | AUDIO | OTHER。
 * <p>
 * 旧版的单文件扩展名推断已废弃，改为由 {@link IDatasetArchiveService#suggestDataType}
 * 在 ZIP 解压后统一调用。
 */
@Component
public class DatasetTypeDetector
{
    public String detect(List<MiningDatasetVersionFileTree> fileTree)
    {
        if (fileTree == null || fileTree.isEmpty()) return "OTHER";

        Set<String> dirNames = new LinkedHashSet<>();
        Map<String, Integer> extCount = new LinkedHashMap<>();

        for (MiningDatasetVersionFileTree n : fileTree)
        {
            if ("DIR".equals(n.getEntryType()) && n.getEntryName() != null)
            {
                dirNames.add(n.getEntryName().toLowerCase());
            }
            else if (n.getFileExt() != null)
            {
                extCount.merge(n.getFileExt().toLowerCase(), 1, Integer::sum);
            }
        }

        // ---- 目录结构规则（高置信度） ----
        boolean hasImages = dirNames.stream().anyMatch(d ->
                containsAny(d, "image", "img", "jpeg", "jpegimages", "pic", "photo", "picture"));
        boolean hasLabels = dirNames.stream().anyMatch(d ->
                containsAny(d, "label", "annot", "annotation", "xml", "gt", "groundtruth"));
        boolean hasAudio  = dirNames.stream().anyMatch(d ->
                containsAny(d, "wav", "audio", "voice", "speech", "sound", "mp3"));
        boolean hasTrans  = dirNames.stream().anyMatch(d ->
                containsAny(d, "transcript", "trans", "text", "txt", "ref"));

        if (hasImages && hasLabels) return "IMAGE";
        if (hasAudio && hasTrans) return "AUDIO";

        // ---- 后缀占比规则 ----
        long totalFiles = extCount.values().stream().mapToInt(Integer::intValue).sum();
        if (totalFiles == 0) return "OTHER";

        long imageCount = sumExt(extCount, "jpg","jpeg","png","gif","webp","bmp","tif","tiff");
        long audioCount = sumExt(extCount, "wav","mp3","flac","ogg","m4a","aac","opus","pcm");
        long textCount  = sumExt(extCount, "txt","json","jsonl","conll","conllu","ann","brat",
                "xml","yaml","yml","md");
        long tableCount = sumExt(extCount, "csv","tsv","xlsx","xls","parquet");

        if (imageCount > totalFiles * 0.35) return "IMAGE";
        if (audioCount > totalFiles * 0.35) return "AUDIO";
        if (textCount  > totalFiles * 0.35) return "TEXT";
        if (tableCount > totalFiles * 0.35) return "TABLE";

        return "OTHER";
    }

    // ---- helpers ----

    private boolean containsAny(String input, String... keywords)
    {
        for (String kw : keywords)
            if (input.contains(kw)) return true;
        return false;
    }

    private long sumExt(Map<String, Integer> map, String... exts)
    {
        long s = 0;
        for (String e : exts) s += map.getOrDefault(e, 0);
        return s;
    }
}
