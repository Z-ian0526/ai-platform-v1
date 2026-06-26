package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningDataset;
import com.ruoyi.mining.domain.MiningDatasetVersion;
import com.ruoyi.mining.mapper.MiningDatasetMapper;
import com.ruoyi.mining.mapper.MiningDatasetVersionMapper;
import com.ruoyi.mining.service.IMiningDatasetVersionService;

@Service
public class MiningDatasetVersionServiceImpl implements IMiningDatasetVersionService
{
    @Autowired
    private MiningDatasetVersionMapper miningDatasetVersionMapper;

    @Autowired
    private MiningDatasetMapper miningDatasetMapper;

    @Override
    public List<MiningDatasetVersion> listVersions(Long datasetId)
    {
        return miningDatasetVersionMapper.selectMiningDatasetVersionByDatasetId(datasetId);
    }

    @Override
    public MiningDatasetVersion createVersion(Long datasetId, String versionNo, String createdBy)
    {
        return createVersion(datasetId, versionNo, null, null, null, createdBy);
    }

    private static final String VERSION_NO_PATTERN = "^v\\d+\\.\\d+$";

    @Override
    public MiningDatasetVersion createVersion(Long datasetId, String versionNo, Long fileRecordId,
            String checksum, String remark, String createdBy)
    {
        if (versionNo != null && !versionNo.matches(VERSION_NO_PATTERN))
        {
            throw new ServiceException("版本号格式不正确，必须为 v主.次 格式（如 v1.0、v2.3）");
        }
        MiningDatasetVersion version = new MiningDatasetVersion();
        version.setDatasetId(datasetId);
        version.setVersionNo(versionNo);
        version.setFileRecordId(fileRecordId);
        version.setChecksum(checksum);
        version.setStatus("PENDING");
        version.setCreatedBy(createdBy);
        version.setRemark(remark);
        version.setArchiveFileId(null);
        version.setFileCount(0);
        version.setTotalSize(0L);
        miningDatasetVersionMapper.insertMiningDatasetVersion(version);
        return version;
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
        if (version == null || !datasetId.equals(version.getDatasetId()) || "DELETED".equals(version.getStatus()))
        {
            throw new ServiceException("数据集版本不存在");
        }
        MiningDataset update = new MiningDataset();
        update.setId(datasetId);
        update.setCurrentVersionId(versionId);
        update.setStorageLocation(String.valueOf(version.getFileRecordId()));
        update.setUpdateBy(updateBy);
        miningDatasetMapper.updateMiningDataset(update);
    }

    @Override
    public void deleteVersion(Long datasetId, Long versionId, String updateBy)
    {
        MiningDataset dataset = miningDatasetMapper.selectMiningDatasetById(datasetId);
        if (dataset == null)
        {
            throw new ServiceException("数据集不存在");
        }
        if (versionId.equals(dataset.getCurrentVersionId()))
        {
            throw new ServiceException("当前版本不能删除，请先切换当前版本");
        }
        MiningDatasetVersion version = miningDatasetVersionMapper.selectMiningDatasetVersionById(versionId);
        if (version == null || !datasetId.equals(version.getDatasetId()))
        {
            throw new ServiceException("数据集版本不存在");
        }
        version.setStatus("DELETED");
        version.setUpdatedBy(updateBy);
        miningDatasetVersionMapper.updateMiningDatasetVersion(version);
    }
}
