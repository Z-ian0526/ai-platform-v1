package com.ruoyi.mining.service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.*;
import com.ruoyi.mining.mapper.MiningDatasetVersionFileTreeMapper;

/**
 * 数据集预览服务 v2。
 * 从"单文件预览"升级为"数据集级预览"——返回文件树、后缀统计、代表性样本。
 * 同时保留单文件内容预览能力（点击文件树中某个文件）。
 */
@Service
public class MiningDatasetPreviewService
{
    private static final int SAMPLE_IMAGE_FILES  = 2;
    private static final int SAMPLE_TEXT_FILES   = 2;
    private static final int SAMPLE_FILES_PER_TYPE = 2;
    private static final int SAMPLE_TEXT_LINES   = 30;
    private static final int MAX_TABLE_ROWS      = 100;
    private static final int MAX_TABLE_COLUMNS   = 30;
    private static final int MAX_FILE_TREE_RESPONSE_NODES = 2000;

    @Autowired
    private IMiningDatasetVersionService versionService;

    @Autowired
    private IMiningFileRecordService fileRecordService;

    @Autowired
    private IOssService ossService;

    @Autowired
    private MiningDatasetVersionFileTreeMapper fileTreeMapper;

    // ======== 数据集级预览 ========

    public Map<String, Object> previewDataset(Long datasetId, Long versionId)
    {
        MiningDatasetVersion version = versionService.selectVersion(versionId);
        if (version == null || !datasetId.equals(version.getDatasetId()))
            throw new ServiceException("版本不存在");

        List<MiningDatasetVersionFileTree> rootNodes =
                fileTreeMapper.selectChildren(versionId, null, 0, MAX_FILE_TREE_RESPONSE_NODES);

        int rootCount = fileTreeMapper.countChildren(versionId, null);
        boolean fileTreeLimited = rootCount > rootNodes.size();
        markFileAvailability(rootNodes, false);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("versionId", version.getId());
        result.put("versionNo", version.getVersionNo());
        result.put("fileCount", version.getFileCount());
        result.put("totalSize", version.getTotalSize());
        result.put("hasArchive", version.getArchiveFileId() != null);
        result.put("fileTree", rootNodes);
        result.put("fileTreeLimited", fileTreeLimited);
        result.put("returnedFileTreeNodes", rootNodes.size());
        result.put("maxFileTreeNodes", MAX_FILE_TREE_RESPONSE_NODES);
        result.put("extensionStats", buildExtensionStats(versionId));
        result.put("samples", buildSamples(rootNodes));

        return result;
    }

    public Map<String, Object> listFileTreeChildren(Long datasetId, Long versionId,
            Long parentId, int pageNum, int pageSize)
    {
        MiningDatasetVersion version = versionService.selectVersion(versionId);
        if (version == null || !datasetId.equals(version.getDatasetId()))
        {
            throw new ServiceException("版本不存在");
        }
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 500);
        int offset = (safePageNum - 1) * safePageSize;
        List<MiningDatasetVersionFileTree> rows =
                fileTreeMapper.selectChildren(versionId, parentId, offset, safePageSize);
        markFileAvailability(rows, false);
        int total = fileTreeMapper.countChildren(versionId, parentId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("rows", rows);
        result.put("total", total);
        result.put("pageNum", safePageNum);
        result.put("pageSize", safePageSize);
        result.put("hasMore", offset + rows.size() < total);
        return result;
    }

    // ======== 单文件预览 ========

    public Map<String, Object> previewSingleFile(Long fileTreeId)
    {
        MiningDatasetVersionFileTree node = fileTreeMapper.selectById(fileTreeId);
        if (node == null || !"FILE".equals(node.getEntryType()))
            throw new ServiceException("文件不存在");

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("entryName", node.getEntryName());
        result.put("entryPath", node.getEntryPath());
        result.put("fileExt", node.getFileExt());
        result.put("fileSize", node.getFileSize());

        String ext = node.getFileExt() == null ? "" : node.getFileExt().toLowerCase();
        if (!isFileAvailable(node))
        {
            throw new ServiceException("文件已丢失，可尝试重建预览");
        }
        try (InputStream input = ossService.download(node.getObjectKey()))
        {
            if (isImageExt(ext))
            {
                result.put("previewType", "IMAGE");
                result.put("fileTreeId", node.getId());
            }
            else if (isAudioExt(ext))
            {
                result.put("previewType", "AUDIO");
                result.put("fileTreeId", node.getId());
            }
            else if (isVideoExt(ext))
            {
                result.put("previewType", "VIDEO");
                result.put("fileTreeId", node.getId());
            }
            else if ("csv".equals(ext))
            {
                result.put("previewType", "TABLE");
                result.put("rows", readCsv(input));
            }
            else if ("xlsx".equals(ext) || "xls".equals(ext))
            {
                result.put("previewType", "TABLE");
                result.put("rows", readWorkbook(input));
            }
            else if (isTextExt(ext))
            {
                result.put("previewType", "TEXT");
                result.put("text", readText(input));
            }
            else if ("docx".equals(ext))
            {
                result.put("previewType", "WORD");
                result.put("text", readDocx(input));
            }
            else if ("doc".equals(ext))
            {
                result.put("previewType", "WORD");
                result.put("text", "");
                result.put("message", "DOC 格式暂不支持在线解析，可下载文件查看。");
            }
            else
            {
                result.put("previewType", "FILE");
            }
            return result;
        }
        catch (Exception e)
        {
            throw new ServiceException("文件预览失败：" + e.getMessage());
        }
    }

    // ======== 兼容旧接口 ========

    public Map<String, Object> preview(Long datasetId, Long versionId)
    {
        return previewDataset(datasetId, versionId);
    }

    // ======== 私有方法 ========

    private Map<String, Long> buildExtensionStats(List<MiningDatasetVersionFileTree> tree)
    {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (MiningDatasetVersionFileTree n : tree)
        {
            if ("FILE".equals(n.getEntryType()) && n.getFileExt() != null)
                stats.merge(n.getFileExt().toLowerCase(), 1L, Long::sum);
        }
        return stats.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    private Map<String, Long> buildExtensionStats(Long versionId)
    {
        Map<String, Long> stats = new LinkedHashMap<>();
        for (Map<String, Object> row : fileTreeMapper.selectExtensionStats(versionId))
        {
            Object ext = row.get("file_ext");
            Object count = row.get("file_count");
            if (ext != null && count instanceof Number)
            {
                stats.put(String.valueOf(ext).toLowerCase(), ((Number) count).longValue());
            }
        }
        return stats;
    }

    private void markFileAvailability(List<MiningDatasetVersionFileTree> tree, boolean checkObjectStorage)
    {
        if (tree == null) return;
        for (MiningDatasetVersionFileTree node : tree)
        {
            if (!"FILE".equals(node.getEntryType()))
            {
                continue;
            }
            node.setAvailable(checkObjectStorage ? isFileAvailable(node) : hasObjectKey(node));
        }
    }

    private boolean hasObjectKey(MiningDatasetVersionFileTree node)
    {
        return node != null && node.getObjectKey() != null && !node.getObjectKey().trim().isEmpty();
    }

    private boolean isFileAvailable(MiningDatasetVersionFileTree node)
    {
        if (node == null || node.getObjectKey() == null || node.getObjectKey().trim().isEmpty())
        {
            return false;
        }
        try
        {
            return ossService.exists(node.getObjectKey());
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private Map<String, Object> buildSamples(List<MiningDatasetVersionFileTree> tree)
    {
        Map<String, Object> samples = new LinkedHashMap<>();
        List<Map<String, Object>> items = new ArrayList<>();
        Map<String, Integer> typeCounts = new LinkedHashMap<>();

        for (MiningDatasetVersionFileTree node : tree)
        {
            if (!"FILE".equals(node.getEntryType()) || node.getFileExt() == null)
            {
                continue;
            }
            String type = resolveSampleType(node.getFileExt());
            int count = typeCounts.getOrDefault(type, 0);
            if (count >= SAMPLE_FILES_PER_TYPE)
            {
                continue;
            }
            typeCounts.put(type, count + 1);
            items.add(buildSampleItem(node, type));
        }

        samples.put("items", items);
        samples.put("images", items.stream()
                .filter(item -> "IMAGE".equals(item.get("type")))
                .limit(SAMPLE_IMAGE_FILES)
                .collect(Collectors.toList()));
        samples.put("texts", items.stream()
                .filter(item -> "TEXT".equals(item.get("type")))
                .limit(SAMPLE_TEXT_FILES)
                .collect(Collectors.toList()));
        return samples;
    }

    private Map<String, Object> buildSampleItem(MiningDatasetVersionFileTree node, String type)
    {
        Map<String, Object> sample = new LinkedHashMap<>();
        sample.put("type", type);
        sample.put("ext", node.getFileExt());
        sample.put("name", node.getEntryName());
        sample.put("path", node.getEntryPath());
        sample.put("fileTreeId", node.getId());
        sample.put("fileSize", node.getFileSize());
        sample.put("available", node.getAvailable());
        if (Boolean.FALSE.equals(node.getAvailable()))
        {
            sample.put("preview", "(文件已丢失，可尝试重建预览)");
            return sample;
        }
        if ("TEXT".equals(type))
        {
            try (InputStream is = ossService.download(node.getObjectKey()))
            {
                sample.put("preview", readText(is));
            }
            catch (Exception e)
            {
                sample.put("preview", "(读取失败) " + e.getMessage());
            }
        }
        else if ("TABLE".equals(type))
        {
            try (InputStream is = ossService.download(node.getObjectKey()))
            {
                String ext = node.getFileExt() == null ? "" : node.getFileExt().toLowerCase();
                sample.put("rows", "csv".equals(ext) ? readCsv(is) : readWorkbook(is));
            }
            catch (Exception e)
            {
                sample.put("preview", "(读取失败) " + e.getMessage());
            }
        }
        return sample;
    }

    private String resolveSampleType(String ext)
    {
        String e = ext == null ? "" : ext.toLowerCase();
        if (isImageExt(e)) return "IMAGE";
        if (isAudioExt(e)) return "AUDIO";
        if (isVideoExt(e)) return "VIDEO";
        if (isTableExt(e)) return "TABLE";
        if (isTextExt(e)) return "TEXT";
        if (isWordExt(e)) return "WORD";
        return "FILE";
    }

    // ---- 文件读取 ----

    private List<List<String>> readCsv(InputStream input) throws Exception
    {
        List<List<String>> rows = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8)))
        {
            String line;
            while (rows.size() < MAX_TABLE_ROWS && (line = r.readLine()) != null)
                rows.add(Arrays.asList(line.split(",", -1)));
        }
        return rows;
    }

    private List<List<String>> readWorkbook(InputStream input) throws Exception
    {
        List<List<String>> rows = new ArrayList<>();
        try (Workbook wb = WorkbookFactory.create(input))
        {
            Sheet sheet = wb.getNumberOfSheets() == 0 ? null : wb.getSheetAt(0);
            if (sheet != null)
            {
                for (Row r : sheet)
                {
                    if (rows.size() >= MAX_TABLE_ROWS) break;
                    List<String> row = new ArrayList<>();
                    int cols = Math.min(r.getLastCellNum(), MAX_TABLE_COLUMNS);
                    for (int i = 0; i < cols; i++)
                    {
                        Cell c = r.getCell(i);
                        row.add(c == null ? "" : c.toString());
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    private String readText(InputStream input) throws Exception
    {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8)))
        {
            String line;
            int count = 0;
            while (count++ < SAMPLE_TEXT_LINES && (line = r.readLine()) != null)
                sb.append(line).append('\n');
        }
        return sb.toString();
    }

    private String readDocx(InputStream input) throws Exception
    {
        StringBuilder sb = new StringBuilder();
        try (XWPFDocument doc = new XWPFDocument(input))
        {
            int count = 0;
            for (XWPFParagraph paragraph : doc.getParagraphs())
            {
                if (count++ >= SAMPLE_TEXT_LINES) break;
                String text = paragraph.getText();
                if (text != null && !text.isBlank())
                {
                    sb.append(text).append('\n');
                }
            }
        }
        return sb.length() == 0 ? "(DOCX 中未读取到可预览文本)" : sb.toString();
    }

    // ---- 类型判断 ----

    private boolean isImageExt(String e)
    {
        return Set.of("jpg","jpeg","png","gif","webp","bmp","tif","tiff").contains(e);
    }

    private boolean isAudioExt(String e)
    {
        return Set.of("wav","mp3","flac","ogg","m4a","aac","opus","webm").contains(e);
    }

    private boolean isVideoExt(String e)
    {
        return Set.of("mp4","m4v","mov","webm").contains(e);
    }

    private boolean isTableExt(String e)
    {
        return Set.of("csv","xlsx","xls").contains(e);
    }

    private boolean isTextExt(String e)
    {
        return Set.of("txt","json","jsonl","xml","yaml","yml","md","conll","conllu",
                "ann","brat","rst","cfg").contains(e);
    }

    private boolean isWordExt(String e)
    {
        return Set.of("docx","doc").contains(e);
    }
}
