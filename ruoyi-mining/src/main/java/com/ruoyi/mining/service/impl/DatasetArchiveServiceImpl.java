package com.ruoyi.mining.service.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.config.StorageProperties;
import com.ruoyi.mining.domain.MiningDatasetVersion;
import com.ruoyi.mining.domain.MiningDatasetVersionFileTree;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.mapper.MiningDatasetVersionFileTreeMapper;
import com.ruoyi.mining.mapper.MiningDatasetVersionMapper;
import com.ruoyi.mining.service.FileSecurityValidator;
import com.ruoyi.mining.service.IDatasetArchiveService;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.service.IOssService;

@Service
public class DatasetArchiveServiceImpl implements IDatasetArchiveService
{
    private static final Logger log = LoggerFactory.getLogger(DatasetArchiveServiceImpl.class);

    @Autowired
    private IOssService ossService;

    @Autowired
    private StorageProperties storageProperties;

    @Autowired
    private IMiningFileRecordService fileRecordService;

    @Autowired
    private FileSecurityValidator securityValidator;

    @Autowired
    private MiningDatasetVersionFileTreeMapper fileTreeMapper;

    @Autowired
    private MiningDatasetVersionMapper versionMapper;

    @Override
    @Transactional
    public Map<String, Object> processArchive(MultipartFile zipFile,
            Long versionId, String createBy) throws Exception
    {
        String originalName = zipFile.getOriginalFilename();
        byte[] zipBytes = zipFile.getBytes();
        long fileSize = zipFile.getSize();

        // 上传原始 ZIP 到 OSS 作为归档文件（只上传一次）
        String archiveObjectKey = "datasets/" + versionId + "/archive/" + UUID.randomUUID()
                + "_" + (originalName != null ? originalName : "dataset.zip");
        ossService.upload(archiveObjectKey, new ByteArrayInputStream(zipBytes),
                fileSize, "application/zip");

        // 手动创建 MiningFileRecord（避免 uploadFile 重复读取 MultipartFile 流）
        MiningFileRecord archiveRecord = createArchiveFileRecord(
                originalName, fileSize, archiveObjectKey, versionId, createBy);

        return processArchiveBytes(zipBytes, versionId, archiveRecord, createBy);
    }

    /**
     * 创建归档文件的记录（直接用已有的 OSS key，不再重复上传）
     */
    private MiningFileRecord createArchiveFileRecord(String originalName, long fileSize,
            String objectKey, Long versionId, String createBy)
    {
        String ext = "zip";
        if (originalName != null)
        {
            int dot = originalName.lastIndexOf('.');
            if (dot >= 0) ext = originalName.substring(dot + 1).toLowerCase();
        }

        MiningFileRecord record = new MiningFileRecord();
        record.setBizType("DATASET_VERSION_ARCHIVE");
        record.setBizId(versionId);
        record.setOriginalName(originalName != null ? originalName : "dataset.zip");
        record.setStorageType(storageProperties.isMinioAvailable() ? "MINIO" : "LOCAL");
        record.setBucketName(storageProperties.getBucket());
        record.setObjectKey(objectKey);
        record.setFileSize(fileSize);
        record.setFileExt(ext);
        record.setMimeType("application/zip");
        record.setChecksum("");
        record.setUploadStatus("UPLOADED");
        record.setFileType("ZIP");
        record.setCreateBy(createBy);
        fileRecordService.insertMiningFileRecord(record);
        return record;
    }

    @Override
    @Transactional
    public Map<String, Object> rebuildArchiveFromFileRecord(Long fileRecordId,
            Long versionId, String updateBy) throws Exception
    {
        MiningFileRecord archiveRecord = fileRecordService.selectMiningFileRecordById(fileRecordId);
        if (archiveRecord == null)
        {
            throw new ServiceException("Archive file record does not exist");
        }
        try (InputStream input = ossService.download(archiveRecord.getObjectKey()))
        {
            return processArchiveBytes(IOUtils.toByteArray(input), versionId, archiveRecord, updateBy);
        }
    }

    private Map<String, Object> processArchiveBytes(byte[] zipBytes, Long versionId,
            MiningFileRecord archiveRecord, String updateBy) throws Exception
    {
        fileTreeMapper.deleteByVersionId(versionId);

        List<MiningDatasetVersionFileTree> treeNodes = new ArrayList<>();
        try (InputStream is = new ByteArrayInputStream(zipBytes);
             ZipInputStream zis = new ZipInputStream(is))
        {
            ZipEntry entry;
            int sort = 0;
            while ((entry = zis.getNextEntry()) != null)
            {
                String entryName = entry.getName().replace('\\', '/');
                if (entryName.endsWith("/"))
                    entryName = entryName.substring(0, entryName.length() - 1);
                if (entryName.isEmpty()) { zis.closeEntry(); continue; }

                securityValidator.validate(entryName);

                MiningDatasetVersionFileTree node = new MiningDatasetVersionFileTree();
                node.setVersionId(versionId);
                node.setEntryName(entryName.substring(entryName.lastIndexOf('/') + 1));
                node.setEntryPath(entryName);
                node.setSortOrder(sort++);

                if (entry.isDirectory())
                {
                    node.setEntryType("DIR");
                    node.setFileSize(0L);
                    treeNodes.add(node);
                }
                else
                {
                    node.setEntryType("FILE");
                    String ext = getExtension(entryName).toLowerCase();
                    node.setFileExt(ext);

                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = zis.read(buf)) != -1) bos.write(buf, 0, n);
                    byte[] content = bos.toByteArray();

                    String fileObjectKey = "datasets/" + versionId + "/files/"
                            + entryName.replaceAll("^/+", "");
                    ossService.upload(fileObjectKey, new ByteArrayInputStream(content),
                            (long) content.length, "application/octet-stream");
                    node.setObjectKey(fileObjectKey);
                    node.setFileSize((long) content.length);
                    treeNodes.add(node);
                }

                zis.closeEntry();
            }
        }

        if (!treeNodes.isEmpty())
        {
            fileTreeMapper.batchInsert(treeNodes);
        }

        List<MiningDatasetVersionFileTree> savedTree = fileTreeMapper.selectByVersionId(versionId);
        repairParentIds(savedTree);
        savedTree = fileTreeMapper.selectByVersionId(versionId);

        long totalFileCount = savedTree.stream()
                .filter(n -> "FILE".equals(n.getEntryType())).count();
        long totalSize = savedTree.stream()
                .filter(n -> "FILE".equals(n.getEntryType()))
                .mapToLong(n -> n.getFileSize() == null ? 0 : n.getFileSize()).sum();

        MiningDatasetVersion version = versionMapper.selectMiningDatasetVersionById(versionId);
        if (version != null)
        {
            version.setArchiveFileId(archiveRecord.getId());
            version.setFileRecordId(archiveRecord.getId());
            version.setFileCount((int) totalFileCount);
            version.setTotalSize(totalSize);
            version.setStatus("AVAILABLE");
            version.setUpdatedBy(updateBy);
            versionMapper.updateMiningDatasetVersion(version);
        }

        String suggestedType = suggestDataType(savedTree);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("archiveFileId", archiveRecord.getId());
        result.put("fileCount", totalFileCount);
        result.put("totalSize", totalSize);
        result.put("dataType", suggestedType);
        result.put("fileTree", savedTree);
        return result;
    }

    private void repairParentIds(List<MiningDatasetVersionFileTree> savedTree)
    {
        Map<String, Long> pathIdMap = new HashMap<>();
        for (MiningDatasetVersionFileTree node : savedTree)
        {
            pathIdMap.put(node.getEntryPath(), node.getId());
        }
        for (MiningDatasetVersionFileTree node : savedTree)
        {
            String entryPath = node.getEntryPath();
            if (entryPath == null) continue;
            int lastSlash = entryPath.lastIndexOf('/');
            if (lastSlash <= 0) continue;
            Long parentId = pathIdMap.get(entryPath.substring(0, lastSlash));
            if (parentId != null && !parentId.equals(node.getParentId()))
            {
                fileTreeMapper.updateParentId(node.getId(), parentId);
            }
        }
    }

    @Override
    public List<MiningDatasetVersionFileTree> getFileTree(Long versionId)
    {
        return fileTreeMapper.selectByVersionId(versionId);
    }

    @Override
    public String suggestDataType(List<MiningDatasetVersionFileTree> tree)
    {
        if (tree == null || tree.isEmpty()) return "OTHER";

        Set<String> dirNames = new LinkedHashSet<>();
        Map<String, Integer> extCount = new LinkedHashMap<>();

        for (MiningDatasetVersionFileTree n : tree)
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

    @Override
    public InputStream downloadArchive(Long versionId)
    {
        MiningDatasetVersion version = versionMapper.selectMiningDatasetVersionById(versionId);
        if (version == null || version.getArchiveFileId() == null)
            throw new ServiceException("This version has no archive file");

        MiningFileRecord record = fileRecordService.selectMiningFileRecordById(
                version.getArchiveFileId());
        if (record == null) throw new ServiceException("Archive file record does not exist");

        return ossService.download(record.getObjectKey());
    }

    @Override
    public InputStream packVersion(Long versionId)
    {
        // 从文件树中收集所有文件，在内存中打包成 ZIP
        List<MiningDatasetVersionFileTree> tree = fileTreeMapper.selectByVersionId(versionId);
        if (tree == null || tree.isEmpty())
        {
            throw new ServiceException("This version has no files to pack");
        }

        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(bos))
        {
            for (MiningDatasetVersionFileTree node : tree)
            {
                if (!"FILE".equals(node.getEntryType()) || node.getObjectKey() == null)
                {
                    continue;
                }
                try (InputStream fileInput = ossService.download(node.getObjectKey()))
                {
                    java.util.zip.ZipEntry entry = new java.util.zip.ZipEntry(
                            node.getEntryPath() != null ? node.getEntryPath() : node.getEntryName());
                    zos.putNextEntry(entry);
                    org.apache.commons.io.IOUtils.copy(fileInput, zos);
                    zos.closeEntry();
                }
                catch (Exception e)
                {
                    log.warn("Failed to pack file {} ({}): {}",
                            node.getEntryPath(), node.getObjectKey(), e.getMessage());
                }
            }
            zos.finish();
        }
        catch (Exception e)
        {
            throw new ServiceException("Failed to pack version: " + e.getMessage());
        }

        return new ByteArrayInputStream(bos.toByteArray());
    }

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

    private String getExtension(String filename)
    {
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1);
    }
}
