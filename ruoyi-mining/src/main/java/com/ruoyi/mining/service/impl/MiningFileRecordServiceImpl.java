package com.ruoyi.mining.service.impl;

import java.io.InputStream;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.utils.file.FileTypeUtils;
import com.ruoyi.mining.enums.FileType;
import com.ruoyi.mining.config.StorageProperties;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.mapper.MiningFileRecordMapper;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.service.DatasetTypeDetector;

@Service
public class MiningFileRecordServiceImpl implements IMiningFileRecordService
{
    private static final Logger log = LoggerFactory.getLogger(MiningFileRecordServiceImpl.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final int PRESIGNED_URL_EXPIRY = 3600;

    @Autowired
    private MiningFileRecordMapper miningFileRecordMapper;

    @Autowired
    private IOssService ossService;

    @Autowired
    private StorageProperties storageProperties;

    @Autowired
    private DatasetTypeDetector datasetTypeDetector;

    @Override
    public MiningFileRecord selectMiningFileRecordById(Long id)
    {
        return miningFileRecordMapper.selectMiningFileRecordById(id);
    }

    @Override
    public List<MiningFileRecord> selectMiningFileRecordList(MiningFileRecord miningFileRecord)
    {
        return miningFileRecordMapper.selectMiningFileRecordList(miningFileRecord);
    }

    @Override
    public int insertMiningFileRecord(MiningFileRecord miningFileRecord)
    {
        return miningFileRecordMapper.insertMiningFileRecord(miningFileRecord);
    }

    @Override
    public int updateMiningFileRecord(MiningFileRecord miningFileRecord)
    {
        return miningFileRecordMapper.updateMiningFileRecord(miningFileRecord);
    }

    @Override
    public MiningFileRecord uploadFile(MultipartFile file, String bizType, Long bizId, String createBy)
    {
        try
        {
            String originalName = file.getOriginalFilename();
            if (originalName == null) originalName = "unknown";
            String ext = FileTypeUtils.getFileType(originalName);
            String checksum = sha256Hex(file.getInputStream());
            long fileSize = file.getSize();

            // Generate object key: {bizType}/{yyyy/MM/dd}/{uuid}.{ext}
            String uuid = UUID.randomUUID().toString().replace("-", "").toLowerCase();
            String datePath = LocalDate.now().format(DATE_FMT);
            String objectKey = (bizType != null ? bizType : "general") + "/" + datePath + "/" + uuid + (ext.isEmpty() ? "" : "." + ext);

            ossService.upload(objectKey, file.getInputStream(), fileSize, file.getContentType());
            String storageType = storageProperties.isMinioAvailable() ? "MINIO" : "LOCAL";

            // Create record
            MiningFileRecord record = new MiningFileRecord();
            record.setBizType(bizType);
            record.setBizId(bizId);
            record.setOriginalName(originalName);
            record.setStorageType(storageType);
            record.setBucketName(storageProperties.getBucket());
            record.setObjectKey(objectKey);
            record.setFileSize(fileSize);
            record.setFileExt(ext);
           record.setMimeType(file.getContentType());
            record.setMimeType(resolveMimeType(ext, file.getContentType()));
            record.setChecksum(checksum);
            record.setUploadStatus("UPLOADED");
            FileType ft = FileType.fromExtension(ext);
            record.setFileType(ft != null ? ft.name() : null);
            record.setSuggestedDataType(detectSimpleType(ext, record.getMimeType()));
            record.setCreateBy(createBy);
            miningFileRecordMapper.insertMiningFileRecord(record);
            return record;
        }
        catch (Exception e)
        {
            log.error("Upload failed: {}", e.getMessage(), e);
            MiningFileRecord record = new MiningFileRecord();
            record.setOriginalName(file.getOriginalFilename());
            record.setBizType(bizType);
            record.setBizId(bizId);
            record.setStorageType(storageProperties.isMinioAvailable() ? "MINIO" : "LOCAL");
            record.setBucketName(storageProperties.getBucket());
           record.setObjectKey("");
            record.setObjectKey("failed/" + UUID.randomUUID().toString().replace("-", "").toLowerCase() + "_" + sanitizeFilename(file.getOriginalFilename()));
            record.setFileSize(0L);
            record.setUploadStatus("FAILED");
            record.setFileType(null);
          record.setFailReason(e.getMessage());
            record.setFailReason(truncateReason(e));
            record.setCreateBy(createBy);
            miningFileRecordMapper.insertMiningFileRecord(record);
            throw new RuntimeException("File upload failed: " + e.getMessage(), e);
        }
    }

    @Override
    public Resource downloadFile(Long id)
    {
        MiningFileRecord record = miningFileRecordMapper.selectMiningFileRecordById(id);
        if (record == null)
        {
            throw new RuntimeException("File record not found: " + id);
        }
        InputStream stream = ossService.download(record.getObjectKey());
        return new InputStreamResource(stream);
    }

    @Override
    public String presignedUrl(Long id)
    {
        MiningFileRecord record = miningFileRecordMapper.selectMiningFileRecordById(id);
        if (record == null)
        {
            throw new RuntimeException("File record not found: " + id);
        }
        String url = ossService.presignedUrl(record.getObjectKey(), PRESIGNED_URL_EXPIRY);
        if (url == null)
        {
            throw new RuntimeException("Presigned URL not available for local storage");
        }
        return url;
    }

    @Override
    public int deleteMiningFileRecordById(Long id)
    {
        MiningFileRecord record = miningFileRecordMapper.selectMiningFileRecordById(id);
        if (record != null && record.getObjectKey() != null)
        {
            try
            {
                ossService.delete(record.getObjectKey());
            }
            catch (Exception e)
            {
                log.warn("Failed to delete file from storage: {}", e.getMessage());
            }
        }
        return miningFileRecordMapper.deleteMiningFileRecordById(id);
    }

    /**
     * Truncate exception detail to fit TEXT column, preserving the stack trace root cause.
     */
    private String resolveMimeType(String ext, String browserMime)
    {
        if (ext == null) return browserMime != null ? browserMime : "application/octet-stream";
        String lower = ext.toLowerCase();
        switch (lower)
        {
            case "csv":   return "text/csv";
            case "jsonl": return "application/json";
            case "xlsx":  return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "zip":   return "application/zip";
            default:      return browserMime != null ? browserMime : "application/octet-stream";
        }
    }

    private String sanitizeFilename(String name)
    {
        if (name == null) return "unknown";
        return name.replaceAll("[^a-zA-Z0-9._\\-]", "_");
    }

    private String truncateReason(Throwable e)
    {
        String msg = e.getMessage();
        if (msg == null) msg = e.getClass().getName();
        // Find deepest cause message
        Throwable cause = e.getCause();
        while (cause != null && cause.getMessage() != null)
        {
            msg = cause.getMessage();
            cause = cause.getCause();
        }
        if (msg.length() > 2000) msg = msg.substring(0, 2000);
        String full = e.getClass().getName() + ": " + msg;
        return full.length() > 4000 ? full.substring(0, 4000) : full;
    }

    private String sha256Hex(InputStream input) throws Exception
    {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] buffer = new byte[8192];
        int len;
        while ((len = input.read(buffer)) != -1)
        {
            digest.update(buffer, 0, len);
        }
        StringBuilder hex = new StringBuilder();
        for (byte b : digest.digest())
        {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    /** 简易单文件类型检测，兼容旧逻辑。数据集级类型由 DatasetArchiveService 推断。 */
    private String detectSimpleType(String ext, String mimeType)
    {
        String e = ext == null ? "" : ext.toLowerCase();
        switch (e)
        {
            case "jpg": case "jpeg": case "png": case "gif": case "webp": case "bmp":
                return "IMAGE";
            case "txt": case "md": case "json": case "jsonl": case "xml": case "yaml": case "yml":
                return "TEXT";
            case "csv": case "xls": case "xlsx":
                return "TABLE";
            case "wav": case "mp3": case "flac": case "ogg": case "m4a": case "aac": case "opus":
                return "AUDIO";
            default:
                if (mimeType != null && mimeType.toLowerCase().startsWith("image/"))
                    return "IMAGE";
                return "OTHER";
        }
    }
}
