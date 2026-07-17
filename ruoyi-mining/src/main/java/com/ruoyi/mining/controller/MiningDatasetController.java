package com.ruoyi.mining.controller;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import com.ruoyi.mining.mapper.MiningDatasetVersionFileTreeMapper;
import com.ruoyi.mining.mapper.MiningDatasetVersionMapper;
import com.ruoyi.mining.service.IOssService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.mining.domain.MiningDataset;
import com.ruoyi.mining.domain.MiningDatasetCallRecord;
import com.ruoyi.mining.domain.MiningDatasetVersion;
import com.ruoyi.mining.domain.MiningDatasetVersionFileTree;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.service.IDatasetArchiveService;
import com.ruoyi.mining.service.IMiningDatasetCallRecordService;
import com.ruoyi.mining.service.IMiningDatasetService;
import com.ruoyi.mining.service.IMiningDatasetVersionService;
import com.ruoyi.mining.service.MiningDatasetPreviewService;

@RestController
@RequestMapping("/mining/dataset")
public class MiningDatasetController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(MiningDatasetController.class);

    @Autowired
    private com.ruoyi.mining.service.IMiningFileRecordService miningFileRecordService;

    @Autowired
    private IMiningDatasetService miningDatasetService;

    @Autowired
    private IMiningDatasetVersionService miningDatasetVersionService;

    @Autowired
    private IMiningDatasetCallRecordService miningDatasetCallRecordService;

    @Autowired
    private MiningDatasetPreviewService previewService;

    @Autowired
    private IDatasetArchiveService datasetArchiveService;

    @Autowired
    private MiningDatasetVersionFileTreeMapper fileTreeMapper;

    @Autowired
    private MiningDatasetVersionMapper miningDatasetVersionMapper;

    @Autowired
    private IOssService ossService;

    /** List datasets with filters */
    @PreAuthorize("@ss.hasPermi('mining:dataset:list')")
    @GetMapping("/list")
    public TableDataInfo list(MiningDataset miningDataset)
    {
        startPage();
        List<MiningDataset> list = miningDatasetService.selectMiningDatasetList(miningDataset);
        enrichWithFileInfo(list);
        return getDataTable(list);
    }

    /** Get dataset detail */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        MiningDataset ds = miningDatasetService.selectMiningDatasetById(id);
        if (ds != null) enrichWithFileInfo(java.util.Collections.singletonList(ds));
        return success(ds);
    }

    /** Create dataset */
    private void enrichWithFileInfo(java.util.List<MiningDataset> list)
    {
        for (MiningDataset ds : list)
        {
            Long fileId = resolveFileRecordId(ds.getStorageLocation());
            if (fileId == null) continue;
            com.ruoyi.mining.domain.MiningFileRecord fr =
                    miningFileRecordService.selectMiningFileRecordById(fileId);
            if (fr != null)
            {
                ds.setFileExt(fr.getFileExt());
                ds.setOriginalName(fr.getOriginalName());
            }
        }
    }

    private Long resolveFileRecordId(String storageLocation)
    {
        if (storageLocation == null || !storageLocation.matches("\\d+")) return null;
        try { return Long.parseLong(storageLocation); } catch (NumberFormatException e) { return null; }
    }

    @PreAuthorize("@ss.hasPermi('mining:dataset:add')")
    @Log(title = "Dataset", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MiningDataset miningDataset)
    {
        miningDataset.setCreateBy(getUsername());
        return toAjax(miningDatasetService.insertMiningDataset(miningDataset));
    }

    /** Update dataset */
    @PreAuthorize("@ss.hasPermi('mining:dataset:edit')")
    @Log(title = "Dataset", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MiningDataset miningDataset)
    {
        miningDataset.setUpdateBy(getUsername());
        return toAjax(miningDatasetService.updateMiningDataset(miningDataset));
    }

    /** Delete dataset */
    @PreAuthorize("@ss.hasPermi('mining:dataset:remove')")
    @Log(title = "Dataset", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        miningDatasetService.changeStatus(id, "DELETED", getUsername());
        return success();
    }

    /** Change dataset status */
    @PreAuthorize("@ss.hasPermi('mining:dataset:edit')")
    @Log(title = "Dataset status", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/status")
    public AjaxResult changeStatus(@PathVariable Long id, @RequestParam String status)
    {
        miningDatasetService.changeStatus(id, status, getUsername());
        return success();
    }

    /** Start parsing task */
    @PreAuthorize("@ss.hasPermi('mining:dataset:parse')")
    @Log(title = "Dataset parse", businessType = BusinessType.OTHER)
    @PostMapping("/{id}/parse")
    public AjaxResult parse(@PathVariable Long id)
    {
        return success(miningDatasetService.createParseTask(id, getUsername()));
    }

    /** Get dataset preview info */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/preview")
    public AjaxResult preview(@PathVariable Long id)
    {
        return success(miningDatasetService.selectMiningDatasetById(id));
    }

    /** Upload a new version (ZIP/archive), auto-extract and build file tree */
    @PreAuthorize("@ss.hasPermi('mining:dataset:upload')")
    @PostMapping("/{id}/versions")
    public AjaxResult uploadVersion(@PathVariable Long id,
                                    @RequestParam("file") MultipartFile file,
                                    @RequestParam(value = "versionNo", required = false) String versionNo,
                                    @RequestParam(value = "remark", required = false) String remark)
    {
        MiningDataset dataset = miningDatasetService.selectMiningDatasetById(id);
        if (dataset == null)
        {
            return error("数据集不存在");
        }

        List<MiningDatasetVersion> versions = miningDatasetVersionService.listVersions(id);
        String resolvedNo = versionNo == null || versionNo.trim().isEmpty()
                ? "v1." + versions.size() : versionNo.trim();

        // 校验版本号格式：必须是 v主.次 格式（如 v1.0、v2.3）
        if (!resolvedNo.matches("^v\\d+\\.\\d+$"))
        {
            return error("版本号格式不正确，必须为 v主.次 格式（如 v1.0、v2.3）");
        }

        // 先创建版本记录（状态 PENDING）
        MiningDatasetVersion version = miningDatasetVersionService.createVersion(
                id, resolvedNo, getUsername());
        version.setStatus("PENDING");
        miningDatasetVersionMapper.updateStatus(version.getId(), "PENDING");

        try
        {
            // 解压 ZIP → 逐文件存 OSS → 建文件树
            Map<String, Object> archiveResult = datasetArchiveService.processArchive(
                    file, version.getId(), getUsername());

            // 更新版本统计
            version.setArchiveFileId((Long) archiveResult.get("archiveFileId"));
            version.setFileCount(((Number) archiveResult.get("fileCount")).intValue());
            version.setTotalSize(((Number) archiveResult.get("totalSize")).longValue());
            version.setStatus("AVAILABLE");
            miningDatasetVersionMapper.updateMiningDatasetVersion(version);

            // 如果数据集 dataType 为空或为 OTHER，用自动推荐值更新
            String suggestedType = (String) archiveResult.get("dataType");
            if (suggestedType != null && !"OTHER".equals(suggestedType)
                    && (dataset.getDataType() == null || "OTHER".equals(dataset.getDataType())))
            {
                MiningDataset updateDs = new MiningDataset();
                updateDs.setId(id);
                updateDs.setDataType(suggestedType);
                updateDs.setDataTypeSource("AUTO");
                updateDs.setUpdateBy(getUsername());
                miningDatasetService.updateMiningDataset(updateDs);
            }

            miningDatasetVersionService.setCurrentVersion(id, version.getId(), getUsername());
            return success(version);
        }
        catch (Exception e)
        {
            log.error("版本上传处理失败: {}", e.getMessage(), e);
            miningDatasetVersionMapper.updateStatus(version.getId(), "PARSE_FAILED");
            return error("数据处理失败：" + e.getMessage());
        }
    }

    /** Make a version current */
    @PreAuthorize("@ss.hasPermi('mining:dataset:edit')")
    @PutMapping("/{id}/current-version/{versionId}")
    public AjaxResult setCurrentVersion(@PathVariable Long id, @PathVariable Long versionId)
    {
        miningDatasetVersionService.setCurrentVersion(id, versionId, getUsername());
        return success();
    }

    /** Soft delete a version */
    @PreAuthorize("@ss.hasPermi('mining:dataset:remove')")
    @PutMapping("/{id}/versions/{versionId}/delete")
    public AjaxResult deleteVersion(@PathVariable Long id, @PathVariable Long versionId)
    {
        miningDatasetVersionService.deleteVersion(id, versionId, getUsername());
        return success();
    }

    /** Preview a version */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/{versionId}/preview")
    public AjaxResult previewVersion(@PathVariable Long id, @PathVariable Long versionId)
    {
        return success(previewService.preview(id, versionId));
    }

    /** List dataset versions */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions")
    public AjaxResult versions(@PathVariable Long id)
    {
        List<MiningDatasetVersion> versions = miningDatasetVersionService.listVersions(id);
        return success(versions);
    }

    /** List call records for a dataset */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/call-records")
    public AjaxResult callRecords(@PathVariable Long id)
    {
        List<MiningDatasetCallRecord> records = miningDatasetCallRecordService.listCallRecords(id);
        return success(records);
    }

    // ===========================
    //  v2 新增接口
    // ===========================

    /** 数据集级预览（文件树 + 统计 + 样本）*/
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/{versionId}/preview-v2")
    public AjaxResult previewDataset(@PathVariable Long id, @PathVariable Long versionId)
    {
        return success(previewService.previewDataset(id, versionId));
    }

    /** Rebuild file tree for an existing dataset version archive */
    @PreAuthorize("@ss.hasPermi('mining:dataset:upload')")
    @PutMapping("/{id}/versions/{versionId}/rebuild-preview")
    public AjaxResult rebuildPreview(@PathVariable Long id, @PathVariable Long versionId)
    {
        MiningDatasetVersion version = miningDatasetVersionService.selectVersion(versionId);
        if (version == null || !id.equals(version.getDatasetId()))
        {
            return error("数据集版本不存在");
        }
        Long fileRecordId = version.getArchiveFileId() != null
                ? version.getArchiveFileId() : version.getFileRecordId();
        if (fileRecordId == null)
        {
            return error("该版本没有可用于重建预览的压缩包文件");
        }
        try
        {
            return success(datasetArchiveService.rebuildArchiveFromFileRecord(
                    fileRecordId, versionId, getUsername()));
        }
        catch (Exception e)
        {
            log.error("重建数据集预览失败: {}", e.getMessage(), e);
            return error("重建预览失败：" + e.getMessage());
        }
    }

    /** 预览文件树中单个文件的内容 */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/{versionId}/files/{fileTreeId}/preview")
    public AjaxResult previewSingleFile(@PathVariable Long id, @PathVariable Long versionId,
                                         @PathVariable Long fileTreeId)
    {
        MiningDatasetVersion version = miningDatasetVersionService.selectVersion(versionId);
        MiningDatasetVersionFileTree node = fileTreeMapper.selectById(fileTreeId);
        if (version == null || !id.equals(version.getDatasetId()) || node == null
                || !"FILE".equals(node.getEntryType()) || !versionId.equals(node.getVersionId()))
        {
            return error("文件不存在");
        }
        return success(previewService.previewSingleFile(fileTreeId));
    }

    /** 获取版本文件树 */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/{versionId}/files")
    public AjaxResult getFileTree(@PathVariable Long id, @PathVariable Long versionId)
    {
        return success(datasetArchiveService.getFileTree(versionId));
    }

    /** 下载整个版本（优先返回原始 ZIP） */
    @PreAuthorize("@ss.hasPermi('mining:file:download')")
    @GetMapping("/{id}/versions/{versionId}/download")
    public void downloadVersion(@PathVariable Long id, @PathVariable Long versionId,
                                 jakarta.servlet.http.HttpServletResponse response)
    {
        MiningDatasetVersion version = miningDatasetVersionService.selectVersion(versionId);
        if (version == null || !id.equals(version.getDatasetId()))
        {
            response.setStatus(404);
            return;
        }
        try
        {
            InputStream input;
            String filename;
            if (version.getArchiveFileId() != null)
            {
                input = datasetArchiveService.downloadArchive(versionId);
                MiningFileRecord fr = miningFileRecordService.selectMiningFileRecordById(
                        version.getArchiveFileId());
                filename = fr != null ? fr.getOriginalName() : "dataset.zip";
            }
            else
            {
                input = datasetArchiveService.packVersion(versionId);
                filename = "dataset_v" + version.getVersionNo() + ".zip";
            }
            response.setContentType("application/zip");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" +
                    java.net.URLEncoder.encode(filename, "UTF-8") + "\"");
            org.apache.commons.io.IOUtils.copy(input, response.getOutputStream());
            response.flushBuffer();
        }
        catch (Exception e)
        {
            log.error("下载版本失败: {}", e.getMessage(), e);
            response.setStatus(500);
        }
    }

    /** Inline file content for dataset preview */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/{versionId}/files/{fileTreeId}/content")
    public void previewFileContent(@PathVariable Long id, @PathVariable Long versionId,
                                    @PathVariable Long fileTreeId,
                                    jakarta.servlet.http.HttpServletResponse response)
    {
        MiningDatasetVersion version = miningDatasetVersionService.selectVersion(versionId);
        MiningDatasetVersionFileTree node = fileTreeMapper.selectById(fileTreeId);
        if (version == null || !id.equals(version.getDatasetId()) || node == null
                || !"FILE".equals(node.getEntryType()) || !versionId.equals(node.getVersionId()))
        {
            response.setStatus(404);
            return;
        }
        try (InputStream input = ossService.download(node.getObjectKey()))
        {
            String mime = resolvePreviewMimeType(node);
            response.setContentType(mime);
            if (node.getFileSize() != null)
            {
                response.setContentLengthLong(node.getFileSize());
            }
            response.setHeader("Accept-Ranges", "bytes");
            response.setHeader("Content-Disposition",
                    "inline; filename=\"" +
                    java.net.URLEncoder.encode(node.getEntryName(), "UTF-8") + "\"");
            org.apache.commons.io.IOUtils.copy(input, response.getOutputStream());
            response.flushBuffer();
        }
        catch (Exception e)
        {
            log.error("预览文件内容失败: {}", e.getMessage(), e);
            response.setStatus(500);
        }
    }

    /** 下载文件树中的单个文件 */
    @PreAuthorize("@ss.hasPermi('mining:file:download')")
    @GetMapping("/{id}/versions/{versionId}/files/{fileTreeId}/download")
    public void downloadSingleFile(@PathVariable Long id, @PathVariable Long versionId,
                                    @PathVariable Long fileTreeId,
                                    jakarta.servlet.http.HttpServletResponse response)
    {
        MiningDatasetVersionFileTree node = fileTreeMapper.selectById(fileTreeId);
        if (node == null || !"FILE".equals(node.getEntryType())
                || !versionId.equals(node.getVersionId()))
        {
            response.setStatus(404);
            return;
        }
        try (InputStream input = ossService.download(node.getObjectKey()))
        {
            String mime = node.getMimeType() != null
                    ? node.getMimeType() : "application/octet-stream";
            response.setContentType(mime);
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" +
                    java.net.URLEncoder.encode(node.getEntryName(), "UTF-8") + "\"");
            org.apache.commons.io.IOUtils.copy(input, response.getOutputStream());
            response.flushBuffer();
        }
        catch (Exception e)
        {
            log.error("下载文件失败: {}", e.getMessage(), e);
            response.setStatus(500);
        }
    }

    private String guessMimeType(String ext)
    {
        if (ext == null)
        {
            return "application/octet-stream";
        }
        switch (ext.toLowerCase())
        {
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "webp":
                return "image/webp";
            case "bmp":
                return "image/bmp";
            case "svg":
                return "image/svg+xml";
            case "txt":
                return "text/plain;charset=UTF-8";
            case "json":
                return "application/json;charset=UTF-8";
            case "csv":
                return "text/csv;charset=UTF-8";
            case "wav":
                return "audio/wav";
            case "mp3":
                return "audio/mpeg";
            case "flac":
                return "audio/flac";
            case "ogg":
            case "opus":
                return "audio/ogg";
            case "m4a":
                return "audio/mp4";
            case "aac":
                return "audio/aac";
            case "webm":
                return "audio/webm";
            case "mp4":
            case "m4v":
                return "video/mp4";
            case "mov":
                return "video/quicktime";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "doc":
                return "application/msword";
            default:
                return "application/octet-stream";
        }
    }

    private String resolvePreviewMimeType(MiningDatasetVersionFileTree node)
    {
        String mime = node.getMimeType();
        if (mime == null || mime.trim().isEmpty()
                || "application/octet-stream".equalsIgnoreCase(mime.trim()))
        {
            return guessMimeType(node.getFileExt());
        }
        return mime;
    }
}
