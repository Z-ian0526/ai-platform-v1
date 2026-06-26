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
import com.ruoyi.mining.mapper.MiningDatasetMapper;
import com.ruoyi.mining.domain.MiningDatasetScene;
import com.ruoyi.mining.domain.MiningDatasetVersion;
import com.ruoyi.mining.mapper.MiningDatasetSceneMapper;
import com.ruoyi.mining.mapper.MiningDatasetVersionMapper;
import com.ruoyi.mining.mapper.MiningFileRecordMapper;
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
    private MiningDatasetSceneMapper datasetSceneMapper;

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
            throw new ServiceException("数据集名称不能为空");
        }
        if (miningDataset.getDatasetSceneId() == null)
        {
            throw new ServiceException("请选择所属场景");
        }
        MiningDatasetScene scene = datasetSceneMapper.selectMiningDatasetSceneById(miningDataset.getDatasetSceneId());
        if (scene == null || !"0".equals(scene.getStatus()))
        {
            throw new ServiceException("所属场景不存在或已停用");
        }
        if (!isValidDataType(miningDataset.getDataType()))
        {
            throw new ServiceException("请选择有效的数据类型");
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
                    file == null ? null : file.getChecksum(), "初始版本", miningDataset.getCreateBy());
            if (file != null && "zip".equalsIgnoreCase(file.getFileExt()))
            {
                Map<String, Object> archiveResult;
                try
                {
                    archiveResult = datasetArchiveService.rebuildArchiveFromFileRecord(
                            fileRecordId, version.getId(), miningDataset.getCreateBy());
                }
                catch (Exception e)
                {
                    throw new ServiceException("数据集压缩包解析失败：" + e.getMessage())
                            .setDetailMessage(e.toString());
                }
                String suggestedType = (String) archiveResult.get("dataType");
                if (suggestedType != null && !"OTHER".equals(suggestedType)
                        && (miningDataset.getDataType() == null || "OTHER".equals(miningDataset.getDataType())))
                {
                    MiningDataset update = new MiningDataset();
                    update.setId(miningDataset.getId());
                    update.setDataType(suggestedType);
                    update.setDataTypeSource("AUTO");
                    update.setUpdateBy(miningDataset.getCreateBy());
                    miningDatasetMapper.updateMiningDataset(update);
                }
            }
            updateCurrentVersion(miningDataset.getId(), version.getId(), miningDataset.getCreateBy());
        }
        return rows;
    }

    @Override
    public int updateMiningDataset(MiningDataset miningDataset)
    {
        if (miningDataset.getDataType() != null)
        {
            if (!isValidDataType(miningDataset.getDataType()))
            {
                throw new ServiceException("数据类型无效");
            }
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

        // Trigger file parse
        tryParseFile(dataset, createBy);

        // Create task
        return miningTaskService.createTask(MiningConstants.TASK_DATASET_PARSE, "DATASET", id, createBy);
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

    private boolean isValidDataType(String dataType)
    {
        return "IMAGE".equals(dataType) || "TEXT".equals(dataType) || "TABLE".equals(dataType)
                || "AUDIO".equals(dataType) || "OTHER".equals(dataType);
    }


    @Override
    public void updateCurrentVersion(Long datasetId, Long versionId, String updateBy)
    {
        MiningDataset dataset = new MiningDataset();
        dataset.setId(datasetId);
        dataset.setCurrentVersionId(versionId);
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
}
