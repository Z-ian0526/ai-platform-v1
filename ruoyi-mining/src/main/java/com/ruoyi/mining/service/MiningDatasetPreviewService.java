package com.ruoyi.mining.service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.poi.ss.usermodel.*;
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
    private static final int SAMPLE_IMAGE_FILES  = 6;
    private static final int SAMPLE_TEXT_FILES   = 3;
    private static final int SAMPLE_TEXT_LINES   = 50;
    private static final int MAX_TABLE_ROWS      = 100;
    private static final int MAX_TABLE_COLUMNS   = 30;

    @Autowired
    private IMiningDatasetVersionService versionService;

    @Autowired
    private IMiningFileRecordService fileRecordService;

    @Autowired
    private IOssService ossService;

    @Autowired
    private MiningDatasetVersionFileTreeMapper fileTreeMapper;

    @Autowired
    private IDatasetArchiveService datasetArchiveService;

    // ======== 数据集级预览 ========

    public Map<String, Object> previewDataset(Long datasetId, Long versionId)
    {
        MiningDatasetVersion version = versionService.selectVersion(versionId);
        if (version == null || !datasetId.equals(version.getDatasetId()))
            throw new ServiceException("版本不存在");

        List<MiningDatasetVersionFileTree> fileTree =
                fileTreeMapper.selectByVersionId(versionId);
        if (fileTree.isEmpty())
        {
            Long archiveId = version.getArchiveFileId() != null
                    ? version.getArchiveFileId() : version.getFileRecordId();
            if (archiveId != null && ("zip".equalsIgnoreCase(version.getFileExt())
                    || version.getArchiveFileId() != null))
            {
                try
                {
                    datasetArchiveService.rebuildArchiveFromFileRecord(archiveId, versionId,
                            version.getUpdatedBy() != null ? version.getUpdatedBy() : version.getCreatedBy());
                    version = versionService.selectVersion(versionId);
                    fileTree = fileTreeMapper.selectByVersionId(versionId);
                }
                catch (Exception e)
                {
                    throw new ServiceException("预览文件树重建失败：" + e.getMessage());
                }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("versionId", version.getId());
        result.put("versionNo", version.getVersionNo());
        result.put("fileCount", version.getFileCount());
        result.put("totalSize", version.getTotalSize());
        result.put("hasArchive", version.getArchiveFileId() != null);
        result.put("fileTree", fileTree);
        result.put("extensionStats", buildExtensionStats(fileTree));
        result.put("samples", buildSamples(fileTree));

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
        try (InputStream input = ossService.download(node.getObjectKey()))
        {
            if (isImageExt(ext))
            {
                result.put("previewType", "IMAGE");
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

    private Map<String, Object> buildSamples(List<MiningDatasetVersionFileTree> tree)
    {
        Map<String, Object> samples = new LinkedHashMap<>();

        // 图片样本
        List<MiningDatasetVersionFileTree> images = tree.stream()
                .filter(n -> "FILE".equals(n.getEntryType()) && n.getFileExt() != null
                        && isImageExt(n.getFileExt().toLowerCase()))
                .limit(SAMPLE_IMAGE_FILES).collect(Collectors.toList());
        if (!images.isEmpty())
        {
            List<Map<String, Object>> imgSamples = new ArrayList<>();
            for (MiningDatasetVersionFileTree img : images)
            {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("name", img.getEntryName());
                m.put("path", img.getEntryPath());
                m.put("fileTreeId", img.getId());
                imgSamples.add(m);
            }
            samples.put("images", imgSamples);
        }

        // 文本样本
        List<MiningDatasetVersionFileTree> texts = tree.stream()
                .filter(n -> "FILE".equals(n.getEntryType()) && n.getFileExt() != null
                        && isTextExt(n.getFileExt().toLowerCase()))
                .limit(SAMPLE_TEXT_FILES).collect(Collectors.toList());
        if (!texts.isEmpty())
        {
            List<Map<String, Object>> textSamples = new ArrayList<>();
            for (MiningDatasetVersionFileTree txt : texts)
            {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("name", txt.getEntryName());
                m.put("path", txt.getEntryPath());
                try (InputStream is = ossService.download(txt.getObjectKey()))
                {
                    m.put("preview", readText(is));
                }
                catch (Exception e)
                {
                    m.put("preview", "(读取失败) " + e.getMessage());
                }
                textSamples.add(m);
            }
            samples.put("texts", textSamples);
        }

        return samples;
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

    // ---- 类型判断 ----

    private boolean isImageExt(String e)
    {
        return Set.of("jpg","jpeg","png","gif","webp","bmp","tif","tiff").contains(e);
    }

    private boolean isTextExt(String e)
    {
        return Set.of("txt","json","jsonl","xml","yaml","yml","md","conll","conllu",
                "ann","brat","rst","cfg").contains(e);
    }
}
