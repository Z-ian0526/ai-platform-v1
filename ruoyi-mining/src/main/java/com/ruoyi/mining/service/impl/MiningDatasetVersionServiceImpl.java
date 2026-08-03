package com.ruoyi.mining.service.impl;

import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningDataset;
import com.ruoyi.mining.domain.MiningDatasetVersion;
import com.ruoyi.mining.domain.MiningDatasetVersionFileTree;
import com.ruoyi.mining.mapper.MiningDatasetMapper;
import com.ruoyi.mining.mapper.MiningDatasetVersionMapper;
import com.ruoyi.mining.mapper.MiningDatasetVersionFileTreeMapper;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.service.IMiningDatasetVersionService;

@Service
public class MiningDatasetVersionServiceImpl implements IMiningDatasetVersionService
{
    private static final Logger log = LoggerFactory.getLogger(MiningDatasetVersionServiceImpl.class);

    @Autowired
    private MiningDatasetVersionMapper miningDatasetVersionMapper;

    @Autowired
    private MiningDatasetMapper miningDatasetMapper;

    @Autowired
    private MiningDatasetVersionFileTreeMapper fileTreeMapper;

    @Autowired
    private IMiningFileRecordService fileRecordService;

    @Autowired
    private IOssService ossService;

    @Override
    public List<MiningDatasetVersion> listVersions(Long datasetId)
    {
        return listVersions(datasetId, false);
    }

    @Override
    public List<MiningDatasetVersion> listVersions(Long datasetId, boolean includeDeleted)
    {
        if (includeDeleted)
        {
            return miningDatasetVersionMapper.selectMiningDatasetVersionByDatasetIdIncludingDeleted(datasetId);
        }
        return miningDatasetVersionMapper.selectMiningDatasetVersionByDatasetId(datasetId);
    }

    @Override
    public String suggestNextVersionNo(Long datasetId)
    {
        List<String> versionNos = miningDatasetVersionMapper.selectAllVersionNosByDatasetId(datasetId);
        int maxMajor = 1;
        int maxMinor = -1;
        for (String item : versionNos)
        {
            if (item == null)
            {
                continue;
            }
            Matcher matcher = VERSION_NO_PATTERN_OBJECT.matcher(item.trim());
            if (!matcher.matches())
            {
                continue;
            }
            int major = Integer.parseInt(matcher.group(1));
            int minor = Integer.parseInt(matcher.group(2));
            if (major > maxMajor || (major == maxMajor && minor > maxMinor))
            {
                maxMajor = major;
                maxMinor = minor;
            }
        }
        return "v" + maxMajor + "." + (maxMinor + 1);
    }

    @Override
    public MiningDatasetVersion createVersion(Long datasetId, String versionNo, String createdBy)
    {
        return createVersion(datasetId, versionNo, null, null, null, "TRAIN", createdBy);
    }

    @Override
    public MiningDatasetVersion createVersion(Long datasetId, String versionNo, String subsetType, String createdBy)
    {
        return createVersion(datasetId, versionNo, null, null, null, subsetType, createdBy);
    }

    private static final String VERSION_NO_PATTERN = "^v(\\d+)\\.(\\d+)$";
    private static final Pattern VERSION_NO_PATTERN_OBJECT = Pattern.compile(VERSION_NO_PATTERN);

    @Override
    public MiningDatasetVersion createVersion(Long datasetId, String versionNo, Long fileRecordId,
            String checksum, String remark, String createdBy)
    {
        return createVersion(datasetId, versionNo, fileRecordId, checksum, remark, "TRAIN", createdBy);
    }

    @Override
    public MiningDatasetVersion createVersion(Long datasetId, String versionNo, Long fileRecordId,
            String checksum, String remark, String subsetType, String createdBy)
    {
        String resolvedVersionNo = versionNo == null ? null : versionNo.trim();
        if (resolvedVersionNo == null || resolvedVersionNo.isEmpty())
        {
            resolvedVersionNo = suggestNextVersionNo(datasetId);
        }
        if (!resolvedVersionNo.matches(VERSION_NO_PATTERN))
        {
            throw new ServiceException("版本号格式不正确，必须为 v主.次 格式（如 v1.0、v2.3）");
        }
        MiningDatasetVersion existingVersion = miningDatasetVersionMapper.selectByDatasetIdAndVersionNo(
                datasetId, resolvedVersionNo);
        if (existingVersion != null)
        {
            throw new ServiceException(buildDuplicateVersionMessage(resolvedVersionNo, existingVersion));
        }
        String resolvedSubsetType = normalizeSubsetType(subsetType);
        MiningDatasetVersion version = new MiningDatasetVersion();
        version.setDatasetId(datasetId);
        version.setVersionNo(resolvedVersionNo);
        version.setFileRecordId(fileRecordId);
        version.setChecksum(checksum);
        version.setStatus("PENDING");
        version.setSubsetType(resolvedSubsetType);
        version.setCreatedBy(createdBy);
        version.setRemark(remark);
        version.setArchiveFileId(null);
        version.setFileCount(0);
        version.setTotalSize(0L);
        try
        {
            miningDatasetVersionMapper.insertMiningDatasetVersion(version);
        }
        catch (DuplicateKeyException e)
        {
            MiningDatasetVersion conflictedVersion = miningDatasetVersionMapper.selectByDatasetIdAndVersionNo(
                    datasetId, resolvedVersionNo);
            throw new ServiceException(buildDuplicateVersionMessage(resolvedVersionNo, conflictedVersion));
        }
        return version;
    }

    private String buildDuplicateVersionMessage(String versionNo, MiningDatasetVersion existingVersion)
    {
        if (existingVersion != null && "DELETED".equals(existingVersion.getStatus()))
        {
            return "版本号 " + versionNo + " 已存在（已归档），请使用新的版本号";
        }
        return "版本号 " + versionNo + " 已存在，请使用新的版本号";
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
            throw new ServiceException("数据用途无效");
        }
        return value;
    }

    @Override
    public int updateStatus(Long versionId, String status)
    {
        MiningDatasetVersion version = new MiningDatasetVersion();
        version.setId(versionId);
        version.setStatus(status);
        return miningDatasetVersionMapper.updateMiningDatasetVersion(version);
    }

    @Override
    public MiningDatasetVersion selectVersion(Long versionId)
    {
        return miningDatasetVersionMapper.selectMiningDatasetVersionById(versionId);
    }

    @Override
    @Transactional
    public void setCurrentVersion(Long datasetId, Long versionId, String updateBy)
    {
        MiningDatasetVersion version = miningDatasetVersionMapper.selectMiningDatasetVersionById(versionId);
        if (version == null || !datasetId.equals(version.getDatasetId()) || "DELETED".equals(version.getStatus()) || "PURGED".equals(version.getStatus()))
        {
            throw new ServiceException("数据集版本不存在");
        }
        MiningDataset update = new MiningDataset();
        update.setId(datasetId);
        update.setCurrentVersionId(versionId);
        Long storageFileId = version.getArchiveFileId() != null
                ? version.getArchiveFileId() : version.getFileRecordId();
        update.setStorageLocation(storageFileId == null ? null : String.valueOf(storageFileId));
        update.setUpdateBy(updateBy);
        miningDatasetMapper.updateMiningDataset(update);
    }

    @Override
    public void deleteVersion(Long datasetId, Long versionId, String updateBy)
    {
        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(datasetId);
        MiningDatasetVersion version = assertVersionForDelete(dataset, datasetId, versionId, false);
        version.setStatus("DELETED");
        version.setUpdatedBy(updateBy);
        miningDatasetVersionMapper.updateMiningDatasetVersion(version);
    }

    @Override
    public void restoreVersion(Long datasetId, Long versionId, String updateBy)
    {
        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(datasetId);
        if (dataset == null || "PURGED".equals(dataset.getStatus()))
        {
            throw new ServiceException("数据集不存在");
        }
        MiningDatasetVersion version = miningDatasetVersionMapper.selectMiningDatasetVersionById(versionId);
        if (version == null || !datasetId.equals(version.getDatasetId()) || "PURGED".equals(version.getStatus()))
        {
            throw new ServiceException("数据集版本不存在");
        }
        if (!"DELETED".equals(version.getStatus()))
        {
            throw new ServiceException("该版本未归档，无需恢复");
        }
        version.setStatus("AVAILABLE");
        version.setUpdatedBy(updateBy);
        miningDatasetVersionMapper.updateMiningDatasetVersion(version);
    }

    @Override
    @Transactional
    public void purgeVersion(Long datasetId, Long versionId, String updateBy)
    {
        purgeVersionInternal(datasetId, versionId, updateBy, false);
    }

    @Override
    public void purgeVersionForDatasetPurge(Long datasetId, Long versionId, String updateBy)
    {
        purgeVersionInternal(datasetId, versionId, updateBy, true);
    }

    private void purgeVersionInternal(Long datasetId, Long versionId, String updateBy, boolean allowCurrent)
    {
        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(datasetId);
        MiningDatasetVersion version = assertVersionForDelete(dataset, datasetId, versionId, allowCurrent);
        if (!allowCurrent && !"DELETED".equals(version.getStatus()))
        {
            throw new ServiceException("请先归档版本，再执行删除");
        }
        List<MiningDatasetVersionFileTree> tree = fileTreeMapper.selectByVersionId(versionId);
        for (MiningDatasetVersionFileTree node : tree)
        {
            if ("FILE".equals(node.getEntryType()))
            {
                deleteObjectQuietly(node.getObjectKey());
            }
        }
        fileTreeMapper.deleteByVersionId(versionId);

        Set<Long> fileIds = new LinkedHashSet<>();
        if (version.getFileRecordId() != null) fileIds.add(version.getFileRecordId());
        if (version.getArchiveFileId() != null) fileIds.add(version.getArchiveFileId());
        for (Long fileId : fileIds)
        {
            fileRecordService.deleteMiningFileRecordById(fileId);
        }

        String purgedVersionNo = version.getVersionNo() + "#purged-" + version.getId();
        miningDatasetVersionMapper.purgeVersion(versionId, purgedVersionNo, updateBy);
    }

    private MiningDatasetVersion assertVersionForDelete(MiningDataset dataset, Long datasetId,
            Long versionId, boolean allowCurrent)
    {
        if (dataset == null)
        {
            throw new ServiceException("数据集不存在");
        }
        if (!allowCurrent && versionId.equals(dataset.getCurrentVersionId()))
        {
            throw new ServiceException("当前版本不能删除，请先切换当前版本");
        }
        MiningDatasetVersion version = miningDatasetVersionMapper.selectMiningDatasetVersionById(versionId);
        if (version == null || !datasetId.equals(version.getDatasetId()) || "PURGED".equals(version.getStatus()))
        {
            throw new ServiceException("数据集版本不存在");
        }
        return version;
    }

    private void deleteObjectQuietly(String objectKey)
    {
        if (objectKey == null || objectKey.trim().isEmpty()) return;
        try
        {
            ossService.delete(objectKey);
        }
        catch (Exception e)
        {
            log.warn("Failed to delete dataset version object {}: {}", objectKey, e.getMessage());
        }
    }
}
