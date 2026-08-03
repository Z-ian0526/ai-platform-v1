package com.ruoyi.mining.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.enums.FileType;

@RestController
@RequestMapping("/mining/file")
public class MiningFileController extends BaseController
{
    @Autowired
    private IMiningFileRecordService miningFileRecordService;

    @PreAuthorize("@ss.hasPermi('mining:file:upload')")
    @Log(title = "File upload", businessType = BusinessType.INSERT)
    @PostMapping("/upload")
    public AjaxResult upload(@RequestParam("file") MultipartFile file,
                             @RequestParam(value = "bizType", required = false) String bizType,
                             @RequestParam(value = "bizId", required = false) Long bizId)
    {
        if ("DATASET".equalsIgnoreCase(bizType) && !isZipFile(file))
        {
            return error("数据集文件仅支持 .zip 格式");
        }
        MiningFileRecord record = miningFileRecordService.uploadFile(file, bizType, bizId, getUsername());
        return success(record);
    }

    private boolean isZipFile(MultipartFile file)
    {
        String originalName = file == null ? null : file.getOriginalFilename();
        return originalName != null && originalName.toLowerCase().endsWith(".zip");
    }

    @PreAuthorize("@ss.hasPermi('mining:file:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(miningFileRecordService.selectMiningFileRecordById(id));
    }

    @PreAuthorize("@ss.hasPermi('mining:file:download')")
    @GetMapping(value = "/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id)
    {
        MiningFileRecord record = miningFileRecordService.selectMiningFileRecordById(id);
        if (record == null)
        {
            return ResponseEntity.notFound().build();
        }
        Resource resource = miningFileRecordService.downloadFile(id);
        String contentType = resolveContentType(record);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resolveDownloadName(record) + "\"")
                .body(resource);
    }

    private String resolveContentType(MiningFileRecord record)
    {
        // 1. file_type enum (authoritative)
        FileType ft = null;
        if (record.getFileType() != null)
        {
            try { ft = FileType.valueOf(record.getFileType()); } catch (Exception ignored) {}
        }
        // 2. Infer from file_ext for historical null data
        if (ft == null && record.getFileExt() != null)
        {
            ft = FileType.fromExtension(record.getFileExt());
        }
        if (ft != null)
        {
            switch (ft)
            {
                case CSV:   return "text/csv";
                case JSONL: return "application/json";
                case XLSX:  return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                case ZIP:   return "application/zip";
                default:    break;
            }
        }
        // Fall back to stored mime_type
        String mime = record.getMimeType();
        if (mime != null && !mime.isEmpty()) return mime;
        // 4. Final fallback
        return "application/octet-stream";
    }

    private String resolveDownloadName(MiningFileRecord record)
    {
        // 1. original_name
        if (record.getOriginalName() != null && !record.getOriginalName().isEmpty())
        {
            return record.getOriginalName();
        }
        // 2. Extract filename from object_key
        String key = record.getObjectKey();
        if (key != null && !key.isEmpty())
        {
            int lastSlash = key.lastIndexOf('/');
            String name = (lastSlash >= 0) ? key.substring(lastSlash + 1) : key;
            if (!name.isEmpty()) return name;
        }
        // 3. Synthesize from file_ext
        String ext = record.getFileExt();
        if (ext != null && !ext.isEmpty())
        {
            return "download." + ext;
        }
        return "download";
    }

    @PreAuthorize("@ss.hasPermi('mining:file:download')")
    @GetMapping(value = "/{id}/url")
    public AjaxResult presignedUrl(@PathVariable Long id)
    {
        String url = miningFileRecordService.presignedUrl(id);
        return success(url);
    }

    @PreAuthorize("@ss.hasPermi('mining:file:remove')")
    @Log(title = "File delete", businessType = BusinessType.DELETE)
    @PostMapping("/{id}/delete")
    public AjaxResult delete(@PathVariable Long id)
    {
        return toAjax(miningFileRecordService.deleteMiningFileRecordById(id));
    }
}
