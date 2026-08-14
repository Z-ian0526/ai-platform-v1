package com.ruoyi.mining.controller;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.mining.mapper.MiningDatasetVersionFileTreeMapper;
import com.ruoyi.mining.mapper.MiningDatasetVersionMapper;
import com.ruoyi.mining.service.IOssService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningDataset;
import com.ruoyi.mining.domain.MiningDatasetCallRecord;
import com.ruoyi.mining.domain.MiningDatasetVersion;
import com.ruoyi.mining.domain.MiningDatasetVersionFileTree;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.service.IDatasetArchiveService;
import com.ruoyi.mining.service.IMiningDatasetCallRecordService;
import com.ruoyi.mining.service.IMiningDatasetService;
import com.ruoyi.mining.service.IMiningDatasetVersionService;
import com.ruoyi.mining.service.IMiningTaskService;
import com.ruoyi.mining.service.MiningDatasetPreviewService;

@RestController
@RequestMapping("/mining/dataset")
public class MiningDatasetController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(MiningDatasetController.class);
    private static final int PREVIEW_URL_EXPIRE_SECONDS = 1800;
    private static final String PREVIEW_TOKEN_ALGORITHM = "HmacSHA256";

    @Value("${token.secret}")
    private String tokenSecret;

    @Autowired
    private com.ruoyi.mining.service.IMiningFileRecordService miningFileRecordService;

    @Autowired
    private IMiningDatasetService miningDatasetService;

    @Autowired
    private IMiningDatasetVersionService miningDatasetVersionService;

    @Autowired
    private IMiningTaskService miningTaskService;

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
    public TableDataInfo list(MiningDataset miningDataset,
                              @RequestParam(value = "archiveView", defaultValue = "active") String archiveView)
    {
        miningDataset.getParams().put("archiveView", archiveView);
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
    /** Purge archived dataset and its files */
    @PreAuthorize("@ss.hasPermi('mining:dataset:remove')")
    @Log(title = "Dataset purge", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}/purge")
    public AjaxResult purge(@PathVariable Long id)
    {
        miningDatasetService.purgeDataset(id, getUsername());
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
                                     @RequestParam(value = "subsetType", required = false) String subsetType,
                                     @RequestParam(value = "remark", required = false) String remark)
    {
        if (!isZipFile(file))
        {
            return error("Dataset version file only supports .zip");
        }
        if (!hasReadableZipContent(file))
        {
            return error("Dataset version file is not a readable ZIP archive");
        }
        MiningDataset dataset = miningDatasetService.selectMiningDatasetById(id);
        if (dataset == null)
        {
            return error("Dataset does not exist");
        }

        String resolvedNo = versionNo == null || versionNo.trim().isEmpty()
                ? miningDatasetVersionService.suggestNextVersionNo(id) : versionNo.trim();

        if (!resolvedNo.matches("^v\\d+\\.\\d+$"))
        {
            return error("Version number must match v{major}.{minor}, for example v1.0");
        }
        String resolvedSubsetType;
        try
        {
            resolvedSubsetType = normalizeSubsetType(subsetType);
        }
        catch (IllegalArgumentException e)
        {
            return error("Invalid dataset subset type");
        }

        MiningDatasetVersion version = null;
        try
        {
            version = miningDatasetVersionService.createVersion(
                    id, resolvedNo, null, null, remark, resolvedSubsetType, getUsername());
            MiningFileRecord archiveRecord = miningFileRecordService.uploadFile(
                    file, "DATASET_VERSION_ARCHIVE", version.getId(), getUsername());
            version.setFileRecordId(archiveRecord.getId());
            version.setArchiveFileId(archiveRecord.getId());
            version.setStatus(MiningConstants.VERSION_STATUS_PENDING);
            version.setUpdatedBy(getUsername());
            miningDatasetVersionMapper.updateMiningDatasetVersion(version);

            MiningDataset dsUpdate = new MiningDataset();
            dsUpdate.setId(id);
            dsUpdate.setStatus(MiningConstants.DATASET_STATUS_PENDING_PARSE);
            dsUpdate.setUpdateBy(getUsername());
            miningDatasetService.updateMiningDataset(dsUpdate);
            miningDatasetVersionService.setCurrentVersion(id, version.getId(), getUsername());

            miningTaskService.createTask(MiningConstants.TASK_DATASET_PARSE,
                    "DATASET_VERSION", version.getId(), getUsername());
            return success(version);
        }
        catch (ServiceException e)
        {
            return error(e.getMessage());
        }
        catch (Exception e)
        {
            log.error("Dataset version upload failed: {}", e.getMessage(), e);
            if (version != null)
            {
                miningDatasetVersionMapper.updateStatus(version.getId(), MiningConstants.VERSION_STATUS_PARSE_FAILED);
            }
            return error("Dataset processing failed: " + e.getMessage());
        }
    }
    private boolean isZipFile(MultipartFile file)
    {
        String originalName = file == null ? null : file.getOriginalFilename();
        return originalName != null && originalName.toLowerCase().endsWith(".zip");
    }
    private boolean hasReadableZipContent(MultipartFile file)
    {
        if (file == null || file.isEmpty())
        {
            return false;
        }
        try (ZipInputStream zipInputStream = new ZipInputStream(file.getInputStream()))
        {
            ZipEntry entry;
            while ((entry = zipInputStream.getNextEntry()) != null)
            {
                if (!entry.isDirectory())
                {
                    return true;
                }
            }
        }
        catch (Exception e)
        {
            log.warn("Invalid dataset version zip file: {}", e.getMessage());
            return false;
        }
        return false;
    }
    /** Make a version current */
    @PreAuthorize("@ss.hasPermi('mining:dataset:edit')")
    @PutMapping("/{id}/current-version/{versionId}")
    public AjaxResult setCurrentVersion(@PathVariable Long id, @PathVariable Long versionId)
    {
        miningDatasetVersionService.setCurrentVersion(id, versionId, getUsername());
        return success();
    }

    /** Preview a version */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/{versionId}/preview")
    public AjaxResult previewVersion(@PathVariable Long id, @PathVariable Long versionId)
    {
        return success(previewService.preview(id, versionId));
    }

    /** Suggest the next available dataset version number */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/next-no")
    public AjaxResult nextVersionNo(@PathVariable Long id)
    {
        return success(miningDatasetVersionService.suggestNextVersionNo(id));
    }

    /** List dataset versions */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions")
    public AjaxResult versions(@PathVariable Long id,
                               @RequestParam(value = "includeDeleted", defaultValue = "false") boolean includeDeleted,
                               @RequestParam(value = "subsetType", required = false) String subsetType)
    {
        List<MiningDatasetVersion> versions = subsetType == null || subsetType.trim().isEmpty()
                || "ALL".equalsIgnoreCase(subsetType)
                ? miningDatasetVersionService.listVersions(id, includeDeleted)
                : miningDatasetVersionService.listVersions(id, normalizeSubsetType(subsetType));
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
    //  v2 闂備礁鎼崐鐟邦熆濮椻偓璺柛鎰靛枛缁犳娊鏌曟径鍫濆姎缂?
    // ===========================

    /** Dataset preview with file tree, statistics and samples. */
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
            return error("Dataset version does not exist");
        }
        Long fileRecordId = version.getArchiveFileId() != null
                ? version.getArchiveFileId() : version.getFileRecordId();
        if (fileRecordId == null)
        {
            return error("No archive file is available for preview rebuild");
        }
        try
        {
            return success(datasetArchiveService.rebuildArchiveFromFileRecord(
                    fileRecordId, versionId, getUsername()));
        }
        catch (Exception e)
        {
            log.error("闂傚倷鐒﹁ぐ鍐矓鐎靛摜纾介柟鎹愵嚙閺嬩線鏌ｅΔ鈧悧鍡欑矈閿曞倹鈷掗柛鈩冾殕椤ャ垺銇勯敐鍌涙珖闁瑰弶鎸冲畷鐓庘攽閸曨亝婢€闂? {}", e.getMessage(), e);
            return error("Rebuild preview failed: " + e.getMessage());
        }
    }

    /** 濠碘槅鍋呭妯尖偓姘煎灦閿濈偛顓兼径濠冾棟闂佹悶鍎婚梽鍕敃娴犲鐓涚€广儱妫楅悘锝夋煠閸偄鐏寸€规洩绻濆鏉戭潩鐠虹儤鐤傞梻浣告惈閸婄煤閿濆應鏋庨柕蹇嬪€栭崕宥夋煕閺囥劌浜滈柡浣哥埣閹?*/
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
            return error("File does not exist");
        }
        return success(previewService.previewSingleFile(fileTreeId));
    }

    /** 闂備礁鍚嬮崕鎶藉床閼艰翰浜归柛銉墯閸嬪鏌涢銈呮瀾闁圭兘浜堕弻锟犲磼濮橆厾鐓戝┑鐐叉閸ㄨ棄顕?*/
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/{versionId}/files")
    public AjaxResult getFileTree(@PathVariable Long id, @PathVariable Long versionId,
                                  @RequestParam(value = "parentId", required = false) Long parentId,
                                  @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                                  @RequestParam(value = "pageSize", defaultValue = "100") int pageSize)
    {
        return success(previewService.listFileTreeChildren(id, versionId, parentId, pageNum, pageSize));
    }

    /** 濠电偞鍨堕幐鎼侇敄閸緷褰掑炊椤掆偓閺嬩胶绱撻崼銏犫枅闁搞倕顑夐弻锝呂旈埀顒勬偋婵犲偊鑰垮ù鐓庣摠閺咁剟鏌涢锝囩煂闁哥姵锕㈤弻娑滅疀閹捐泛鈪茬紓浣虹帛閸ㄥ灝鐣烽崼鏇熷€烽柟缁樺笚閺嬬偓绻?ZIP闂?*/
    @PreAuthorize("@ss.hasAnyPermi('mining:file:download,mining:dataset:query')")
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
            log.error("濠电偞鍨堕幐鎼侇敄閸緷褰掑炊椤掍礁浜遍梺鍓插亞閸犳劙骞忛崡鐑嗙唵闁诡垱澹嗙花鍧楁偡? {}", e.getMessage(), e);
            response.setStatus(500);
        }
    }

    /** Signed media URL for native image/audio/video preview */
    @PreAuthorize("@ss.hasPermi('mining:dataset:query')")
    @GetMapping("/{id}/versions/{versionId}/files/{fileTreeId}/content-url")
    public AjaxResult previewFileContentUrl(@PathVariable Long id, @PathVariable Long versionId,
                                            @PathVariable Long fileTreeId)
    {
        MiningDatasetVersion version = miningDatasetVersionService.selectVersion(versionId);
        MiningDatasetVersionFileTree node = fileTreeMapper.selectById(fileTreeId);
        if (version == null || !id.equals(version.getDatasetId()) || node == null
                || !"FILE".equals(node.getEntryType()) || !versionId.equals(node.getVersionId()))
        {
            return error("File does not exist");
        }
        if (!isObjectAvailable(node.getObjectKey()))
        {
            return error("File is not available");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        String presignedUrl = null;
        try
        {
            presignedUrl = ossService.presignedUrl(node.getObjectKey(), PREVIEW_URL_EXPIRE_SECONDS);
        }
        catch (Exception e)
        {
            log.debug("Object storage presigned URL is not available: {}", e.getMessage());
        }

        if (presignedUrl != null && !presignedUrl.trim().isEmpty())
        {
            result.put("url", presignedUrl);
            result.put("proxy", false);
        }
        else
        {
            long expiresAt = System.currentTimeMillis() + PREVIEW_URL_EXPIRE_SECONDS * 1000L;
            String token = signPreviewToken(id, versionId, fileTreeId, expiresAt);
            result.put("url", "/mining/dataset/" + id + "/versions/" + versionId
                    + "/files/" + fileTreeId + "/content?expires=" + expiresAt + "&previewToken=" + token);
            result.put("proxy", true);
        }
        result.put("expiresIn", PREVIEW_URL_EXPIRE_SECONDS);
        return success(result);
    }

    /** Inline file content for dataset preview */
    @Anonymous
    @GetMapping("/{id}/versions/{versionId}/files/{fileTreeId}/content")
    public void previewFileContent(@PathVariable Long id, @PathVariable Long versionId,
                                    @PathVariable Long fileTreeId,
                                    @RequestParam(value = "expires", required = false) Long expires,
                                    @RequestParam(value = "previewToken", required = false) String previewToken,
                                    jakarta.servlet.http.HttpServletRequest request,
                                    jakarta.servlet.http.HttpServletResponse response)
    {
        if (!isValidPreviewToken(id, versionId, fileTreeId, expires, previewToken))
        {
            response.setStatus(403);
            return;
        }
        MiningDatasetVersion version = miningDatasetVersionService.selectVersion(versionId);
        MiningDatasetVersionFileTree node = fileTreeMapper.selectById(fileTreeId);
        if (version == null || !id.equals(version.getDatasetId()) || node == null
                || !"FILE".equals(node.getEntryType()) || !versionId.equals(node.getVersionId()))
        {
            response.setStatus(404);
            return;
        }
        if (!isObjectAvailable(node.getObjectKey()))
        {
            response.setStatus(404);
            return;
        }
        try (InputStream input = ossService.download(node.getObjectKey()))
        {
            String mime = resolvePreviewMimeType(node);
            writeInlineContent(input, node, mime, request, response);
        }
        catch (Exception e)
        {
            log.error("濠碘槅鍋呭妯尖偓姘煎灦閿濈偛顓兼径濠冾棟闂佹悶鍎婚梽鍕敃娴犲鐓曢柟閭﹀墯閸ｈ銇勯弮鈧崝鏍ь嚗閸曨剚缍囨い鎰╁剾? {}", e.getMessage(), e);
            response.setStatus(500);
        }
    }

    /** 濠电偞鍨堕幐鎼侇敄閸緷褰掑炊椤掆偓濡﹢鏌涢妷顖炴妞ゆ劒绮欓弻鈥愁吋閸℃浠梺鐓庣仛閸ㄥ潡骞嗛崘顔肩妞ゆ劑鍨婚ˇ鐗堢箾閹寸偞鎯勫ù婊勭箞瀵悂宕橀埡鍐炬祫?*/
    @PreAuthorize("@ss.hasAnyPermi('mining:file:download,mining:dataset:query')")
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
        MiningDatasetVersion version = miningDatasetVersionService.selectVersion(versionId);
        if (version == null || !id.equals(version.getDatasetId())
                || !isObjectAvailable(node.getObjectKey()))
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
            log.error("濠电偞鍨堕幐鎼侇敄閸緷褰掑炊椤掆偓濡﹢鏌涢妷顖炴妞ゆ劘妫勯…鍧楀箚閹殿喚缈遍柣? {}", e.getMessage(), e);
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

    private String normalizeSubsetType(String subsetType)
    {
        if (subsetType == null || subsetType.trim().isEmpty())
        {
            return "TRAIN";
        }
        String value = subsetType.trim().toUpperCase();
        if (!"TRAIN".equals(value) && !"TEST".equals(value))
        {
            throw new IllegalArgumentException("Invalid dataset subset type");
        }
        return value;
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

    private boolean isObjectAvailable(String objectKey)
    {
        if (objectKey == null || objectKey.trim().isEmpty())
        {
            return false;
        }
        try
        {
            return ossService.exists(objectKey);
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private String signPreviewToken(Long datasetId, Long versionId, Long fileTreeId, long expiresAt)
    {
        return hmacPreviewPayload(previewPayload(datasetId, versionId, fileTreeId, expiresAt));
    }

    private boolean isValidPreviewToken(Long datasetId, Long versionId, Long fileTreeId,
                                        Long expiresAt, String previewToken)
    {
        if (expiresAt == null || previewToken == null || previewToken.trim().isEmpty())
        {
            return false;
        }
        if (expiresAt < System.currentTimeMillis())
        {
            return false;
        }
        String expected = signPreviewToken(datasetId, versionId, fileTreeId, expiresAt);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                previewToken.getBytes(StandardCharsets.UTF_8));
    }

    private String previewPayload(Long datasetId, Long versionId, Long fileTreeId, long expiresAt)
    {
        return datasetId + ":" + versionId + ":" + fileTreeId + ":" + expiresAt;
    }

    private String hmacPreviewPayload(String payload)
    {
        try
        {
            Mac mac = Mac.getInstance(PREVIEW_TOKEN_ALGORITHM);
            mac.init(new SecretKeySpec(tokenSecret.getBytes(StandardCharsets.UTF_8),
                    PREVIEW_TOKEN_ALGORITHM));
            byte[] digest = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        }
        catch (Exception e)
        {
            throw new ServiceException("Failed to sign preview URL");
        }
    }

    private void writeInlineContent(InputStream input, MiningDatasetVersionFileTree node, String mime,
                                    jakarta.servlet.http.HttpServletRequest request,
                                    jakarta.servlet.http.HttpServletResponse response) throws Exception
    {
        long fileSize = node.getFileSize() == null ? -1L : node.getFileSize();
        String filename = java.net.URLEncoder.encode(node.getEntryName(), "UTF-8");
        response.setContentType(mime);
        response.setHeader("Accept-Ranges", "bytes");
        response.setHeader("Content-Disposition", "inline; filename=\"" + filename + "\"");

        String range = request.getHeader("Range");
        if (fileSize <= 0 || range == null || !range.startsWith("bytes="))
        {
            if (fileSize > 0)
            {
                response.setContentLengthLong(fileSize);
            }
            org.apache.commons.io.IOUtils.copy(input, response.getOutputStream());
            response.flushBuffer();
            return;
        }

        long[] bounds = parseRange(range, fileSize);
        if (bounds == null)
        {
            response.setStatus(416);
            response.setHeader("Content-Range", "bytes */" + fileSize);
            return;
        }

        long start = bounds[0];
        long end = bounds[1];
        long length = end - start + 1;
        response.setStatus(206);
        response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileSize);
        response.setContentLengthLong(length);
        copyRange(input, response.getOutputStream(), start, length);
        response.flushBuffer();
    }

    private long[] parseRange(String range, long fileSize)
    {
        String spec = range.substring("bytes=".length()).trim();
        int comma = spec.indexOf(',');
        if (comma >= 0)
        {
            spec = spec.substring(0, comma);
        }
        int dash = spec.indexOf('-');
        if (dash < 0)
        {
            return null;
        }
        try
        {
            String startText = spec.substring(0, dash).trim();
            String endText = spec.substring(dash + 1).trim();
            long start;
            long end;
            if (startText.isEmpty())
            {
                long suffixLength = Long.parseLong(endText);
                if (suffixLength <= 0)
                {
                    return null;
                }
                start = Math.max(fileSize - suffixLength, 0);
                end = fileSize - 1;
            }
            else
            {
                start = Long.parseLong(startText);
                end = endText.isEmpty() ? fileSize - 1 : Long.parseLong(endText);
            }
            if (start < 0 || end < start || start >= fileSize)
            {
                return null;
            }
            return new long[] { start, Math.min(end, fileSize - 1) };
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    private void copyRange(InputStream input, java.io.OutputStream output, long start, long length)
            throws Exception
    {
        long skipped = 0;
        while (skipped < start)
        {
            long current = input.skip(start - skipped);
            if (current <= 0)
            {
                if (input.read() == -1)
                {
                    return;
                }
                current = 1;
            }
            skipped += current;
        }

        byte[] buffer = new byte[8192];
        long remaining = length;
        while (remaining > 0)
        {
            int read = input.read(buffer, 0, (int) Math.min(buffer.length, remaining));
            if (read == -1)
            {
                break;
            }
            output.write(buffer, 0, read);
            remaining -= read;
        }
    }
}
