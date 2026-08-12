package com.ruoyi.mining.service.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.enums.FileType;
import com.ruoyi.mining.parser.FileParser;
import com.ruoyi.mining.parser.FileParserFactory;
import com.ruoyi.mining.domain.MiningDataset;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.domain.ResourceCategoryStandard;
import com.ruoyi.mining.mapper.MiningDatasetMapper;
import com.ruoyi.mining.domain.MiningDatasetVersion;
import com.ruoyi.mining.mapper.MiningDatasetVersionMapper;
import com.ruoyi.mining.mapper.MiningFileRecordMapper;
import com.ruoyi.mining.mapper.ResourceCategoryStandardMapper;
import com.ruoyi.mining.service.IDatasetArchiveService;
import com.ruoyi.mining.service.IMiningDatasetService;
import com.ruoyi.mining.service.IMiningDatasetVersionService;
import com.ruoyi.mining.service.IMiningTaskService;
import com.ruoyi.mining.service.IOssService;

@Service
public class MiningDatasetServiceImpl implements IMiningDatasetService
{
    private static final Logger log = LoggerFactory.getLogger(MiningDatasetServiceImpl.class);

    @Autowired
    private MiningDatasetMapper miningDatasetMapper;

    @Autowired
    private ResourceCategoryStandardMapper categoryStandardMapper;

    @Autowired
    private MiningFileRecordMapper miningFileRecordMapper;

    @Autowired
    private IOssService ossService;

    @Autowired
    private FileParserFactory fileParserFactory;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private IMiningDatasetVersionService miningDatasetVersionService;

    @Autowired
    private IDatasetArchiveService datasetArchiveService;

    @Autowired
    private MiningDatasetVersionMapper miningDatasetVersionMapper;

    @Override
    public MiningDataset selectMiningDatasetById(Long id)
    {
        return miningDatasetMapper.selectMiningDatasetById(id);
    }

    @Override
    public List<MiningDataset> selectMiningDatasetList(MiningDataset miningDataset)
    {
        return miningDatasetMapper.selectMiningDatasetList(miningDataset);
    }

    @Override
    @Transactional
    public int insertMiningDataset(MiningDataset miningDataset)
    {
        if (miningDataset.getDatasetName() == null || miningDataset.getDatasetName().trim().isEmpty())
        {
            throw new ServiceException("Dataset name cannot be empty");
        }
        if (miningDataset.getDatasetSceneId() == null)
        {
            throw new ServiceException("Please select dataset specialty");
        }
        validateSpecialty(miningDataset.getDatasetSceneId());
        validateCategoryCode("SCENE", miningDataset.getTaskScene(), "Please select a valid task scene");
        validateCategoryCode("CATEGORY", miningDataset.getDataType(), "Please select a valid data type");
        if (miningDataset.getTaskScene() != null)
        {
            miningDataset.setTaskScene(miningDataset.getTaskScene().trim());
        }
        if (miningDataset.getDataType() != null)
        {
            miningDataset.setDataType(miningDataset.getDataType().trim());
        }
        if (miningDataset.getDataTypeSource() == null || miningDataset.getDataTypeSource().isEmpty())
        {
            miningDataset.setDataTypeSource("AUTO");
        }
        if (miningDataset.getStatus() == null || miningDataset.getStatus().isEmpty())
        {
            miningDataset.setStatus(MiningConstants.DATASET_STATUS_PENDING_PARSE);
        }
        int rows = miningDatasetMapper.insertMiningDataset(miningDataset);
        Long fileRecordId = resolveFileRecordId(miningDataset.getStorageLocation());
        if (rows > 0 && fileRecordId != null)
        {
            MiningFileRecord file = miningFileRecordMapper.selectMiningFileRecordById(fileRecordId);
            MiningDatasetVersion version = miningDatasetVersionService.createVersion(
                    miningDataset.getId(), "v1.0", fileRecordId,
                    file == null ? null : file.getChecksum(), "Initial version",
                    normalizeSubsetType(miningDataset.getSubsetType()), miningDataset.getCreateBy());
            updateCurrentVersion(miningDataset.getId(), version.getId(), miningDataset.getCreateBy());
            if (file != null && "zip".equalsIgnoreCase(file.getFileExt()))
            {
                miningTaskService.createTask(MiningConstants.TASK_DATASET_PARSE,
                        "DATASET_VERSION", version.getId(), miningDataset.getCreateBy());
            }
            else
            {
                miningDatasetVersionMapper.updateStatus(version.getId(), MiningConstants.VERSION_STATUS_AVAILABLE);
                MiningDataset statusUpdate = new MiningDataset();
                statusUpdate.setId(miningDataset.getId());
                statusUpdate.setStatus(MiningConstants.DATASET_STATUS_AVAILABLE);
                statusUpdate.setUpdateBy(miningDataset.getCreateBy());
                miningDatasetMapper.updateMiningDataset(statusUpdate);
            }
        }
        return rows;
    }

    @Override
    public int updateMiningDataset(MiningDataset miningDataset)
    {
        if (miningDataset.getDataType() != null)
        {
            validateCategoryCode("CATEGORY", miningDataset.getDataType(), "闂佽桨鑳舵晶妤€鐣垫担铏瑰暗閻犲洩灏欓埀顒傚厴瀵噣鎮╅搹顐ｇ彙");
            miningDataset.setDataType(miningDataset.getDataType().trim());
            miningDataset.setDataTypeSource("MANUAL");
        }
        return miningDatasetMapper.updateMiningDataset(miningDataset);
    }

    @Override
    public MiningTask createParseTask(Long id, String createBy)
    {
        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(id);
        if (dataset == null)
        {
            throw new ServiceException("Dataset does not exist");
        }

        // Update status
        MiningDataset update = new MiningDataset();
        update.setId(id);
        update.setStatus(MiningConstants.DATASET_STATUS_PENDING_PARSE);
        update.setUpdateBy(createBy);
        miningDatasetMapper.updateMiningDataset(update);

        // Create task; the worker performs the actual archive parsing.
        return miningTaskService.createTask(MiningConstants.TASK_DATASET_PARSE, "DATASET", id, createBy);
    }

    @Override
    public void processDatasetParseTask(String bizType, Long bizId, String updateBy)
    {
        MiningDatasetVersion version = resolveVersionForParseTask(bizType, bizId);
        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(version.getDatasetId());
        if (dataset == null)
        {
            throw new ServiceException("Dataset does not exist");
        }

        Long fileRecordId = version.getArchiveFileId() != null
                ? version.getArchiveFileId() : version.getFileRecordId();
        if (fileRecordId == null)
        {
            fileRecordId = resolveFileRecordId(dataset.getStorageLocation());
        }
        if (fileRecordId == null)
        {
            failDatasetParse(dataset.getId(), version.getId(), updateBy);
            throw new ServiceException("Dataset archive file does not exist");
        }

        MiningFileRecord file = miningFileRecordMapper.selectMiningFileRecordById(fileRecordId);
        if (file == null || !"zip".equalsIgnoreCase(file.getFileExt()))
        {
            failDatasetParse(dataset.getId(), version.getId(), updateBy);
            throw new ServiceException("Dataset archive file is not a valid ZIP record");
        }

        try
        {
            Map<String, Object> archiveResult = datasetArchiveService.rebuildArchiveFromFileRecord(
                    fileRecordId, version.getId(), updateBy);
            applyArchiveParseResult(dataset, version, archiveResult, updateBy);
        }
        catch (Exception e)
        {
            failDatasetParse(dataset.getId(), version.getId(), updateBy);
            throw new ServiceException("Dataset archive parse failed: " + e.getMessage())
                    .setDetailMessage(e.toString());
        }
    }

    private MiningDatasetVersion resolveVersionForParseTask(String bizType, Long bizId)
    {
        if (bizId == null)
        {
            throw new ServiceException("Parse task has no business id");
        }
        if ("DATASET_VERSION".equalsIgnoreCase(bizType))
        {
            MiningDatasetVersion version = miningDatasetVersionMapper.selectMiningDatasetVersionById(bizId);
            if (version == null)
            {
                throw new ServiceException("Dataset version does not exist");
            }
            return version;
        }

        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(bizId);
        if (dataset == null || dataset.getCurrentVersionId() == null)
        {
            throw new ServiceException("Dataset has no current version to parse");
        }
        MiningDatasetVersion version = miningDatasetVersionMapper.selectMiningDatasetVersionById(
                dataset.getCurrentVersionId());
        if (version == null)
        {
            throw new ServiceException("Dataset version does not exist");
        }
        return version;
    }

    private void applyArchiveParseResult(MiningDataset dataset, MiningDatasetVersion version,
            Map<String, Object> archiveResult, String updateBy)
    {
        String suggestedType = (String) archiveResult.get("dataType");
        if (suggestedType != null && !"OTHER".equals(suggestedType)
                && (dataset.getDataType() == null || "OTHER".equals(dataset.getDataType())))
        {
            MiningDataset update = new MiningDataset();
            update.setId(dataset.getId());
            update.setDataType(suggestedType);
            update.setDataTypeSource("AUTO");
            update.setUpdateBy(updateBy);
            miningDatasetMapper.updateMiningDataset(update);
        }

        MiningDataset statusUpdate = new MiningDataset();
        statusUpdate.setId(dataset.getId());
        statusUpdate.setStatus(MiningConstants.DATASET_STATUS_AVAILABLE);
        statusUpdate.setUpdateBy(updateBy);
        miningDatasetMapper.updateMiningDataset(statusUpdate);
        updateCurrentVersion(dataset.getId(), version.getId(), updateBy);
    }

    private void failDatasetParse(Long datasetId, Long versionId, String updateBy)
    {
        miningDatasetVersionMapper.updateStatus(versionId, MiningConstants.VERSION_STATUS_PARSE_FAILED);
        MiningDataset statusUpdate = new MiningDataset();
        statusUpdate.setId(datasetId);
        statusUpdate.setStatus(MiningConstants.DATASET_STATUS_PARSE_FAILED);
        statusUpdate.setUpdateBy(updateBy);
        miningDatasetMapper.updateMiningDataset(statusUpdate);
    }
    @Override
    public void tryParseFile(MiningDataset dataset, String createBy)
    {
        String storageLocation = dataset.getStorageLocation();
        if (storageLocation == null || !storageLocation.matches("\\d+"))
        {
            log.info("Dataset {} has no valid file record id, skipping parse", dataset.getId());
            return;
        }
        Long fileRecordId = Long.parseLong(storageLocation);
        MiningFileRecord fileRecord = miningFileRecordMapper.selectMiningFileRecordById(fileRecordId);
        if (fileRecord == null)
        {
            log.warn("File record {} not found for dataset {}", fileRecordId, dataset.getId());
            return;
        }
        if (fileRecord.getFileType() == null)
        {
            log.warn("File record {} has no file_type, dataset {}", fileRecordId, dataset.getId());
            return;
        }
        FileType ft;
        try
        {
            ft = FileType.valueOf(fileRecord.getFileType());
        }
        catch (IllegalArgumentException e)
        {
            log.warn("Unknown file type {} for dataset {}", fileRecord.getFileType(), dataset.getId());
            return;
        }
        if (ft == null)
        {
            log.warn("Unsupported file type {} for dataset {}", fileRecord.getFileExt(), dataset.getId());
            return;
        }

        FileParser parser = fileParserFactory.getParser(ft);
        if (parser == null)
        {
            log.error("No parser found for file type {}", ft);
            return;
        }

        MiningFileRecord updateRecord = new MiningFileRecord();
        updateRecord.setId(fileRecordId);
        try (InputStream input = ossService.download(fileRecord.getObjectKey()))
        {
            parser.parse(input, fileRecord.getOriginalName());
            updateRecord.setParseStatus(MiningConstants.FILE_PARSE_SUCCESS);
            log.info("File {} parsed successfully for dataset {}", fileRecordId, dataset.getId());
        }
        catch (Exception e)
        {
            log.error("Parse failed for file {}: {}", fileRecordId, e.getMessage(), e);
            updateRecord.setParseStatus(MiningConstants.FILE_PARSE_FAILED);
            updateRecord.setParseFailReason(truncate(e.getMessage(), 4000));
        }
        miningFileRecordMapper.updateMiningFileRecord(updateRecord);
    }

    private String truncate(String s, int maxLen)
    {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) : s;
    }

    private Long resolveFileRecordId(String storageLocation)
    {
        if (storageLocation == null || !storageLocation.matches("\\d+")) return null;
        try
        {
            return Long.parseLong(storageLocation);
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }

    private void validateSpecialty(Long specialtyId)
    {
        ResourceCategoryStandard standard = categoryStandardMapper.selectResourceCategoryStandardById(specialtyId);
        if (standard == null || !"SPECIALTY".equals(standard.getCategoryType()))
        {
            throw new ServiceException("Dataset specialty does not exist");
        }
    }

    private void validateCategoryCode(String categoryType, String categoryCode, String message)
    {
        String code = categoryCode == null ? "" : categoryCode.trim();
        if (code.isEmpty() || categoryStandardMapper.selectByTypeAndCode(categoryType, code) == null)
        {
            throw new ServiceException(message);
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
            throw new ServiceException("Invalid dataset subset type");
        }
        return value;
    }


    @Override
    public void updateCurrentVersion(Long datasetId, Long versionId, String updateBy)
    {
        MiningDatasetVersion version = miningDatasetVersionMapper.selectMiningDatasetVersionById(versionId);
        MiningDataset dataset = new MiningDataset();
        dataset.setId(datasetId);
        dataset.setCurrentVersionId(versionId);
        if (version != null && "TEST".equals(version.getSubsetType()))
        {
            dataset.setCurrentTestVersionId(versionId);
        }
        else
        {
            dataset.setCurrentTrainVersionId(versionId);
        }
        dataset.setUpdateBy(updateBy);
        miningDatasetMapper.updateMiningDataset(dataset);
    }
    @Override
    public void changeStatus(Long id, String newStatus, String updateBy)
    {
        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(id);
        if (dataset == null)
        {
            throw new ServiceException("Dataset does not exist");
        }

        MiningDataset update = new MiningDataset();
        update.setId(id);
        update.setStatus(newStatus);
        update.setUpdateBy(updateBy);
        miningDatasetMapper.updateMiningDataset(update);
        log.info("Dataset {} status changed: {} -> {}", id, dataset.getStatus(), newStatus);
    }

    @Override
    @Transactional
    public void purgeDataset(Long id, String updateBy)
    {
        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(id);
        if (dataset == null || "PURGED".equals(dataset.getStatus()))
        {
            throw new ServiceException("Dataset does not exist");
        }
        if (!"DELETED".equals(dataset.getStatus()))
        {
            throw new ServiceException("Please archive dataset before purge");
        }
        List<MiningDatasetVersion> versions = miningDatasetVersionService.listVersions(id, true);
        for (MiningDatasetVersion version : versions)
        {
            miningDatasetVersionService.purgeVersionForDatasetPurge(id, version.getId(), updateBy);
        }
        miningDatasetMapper.purgeMiningDataset(id);
        log.info("Dataset {} purged with {} versions", id, versions.size());
    }
}
