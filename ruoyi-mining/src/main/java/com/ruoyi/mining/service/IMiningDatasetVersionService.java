package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningDatasetVersion;

public interface IMiningDatasetVersionService
{
    public List<MiningDatasetVersion> listVersions(Long datasetId);
    public MiningDatasetVersion createVersion(Long datasetId, String versionNo, String createdBy);
    public MiningDatasetVersion createVersion(Long datasetId, String versionNo, Long fileRecordId,
            String checksum, String remark, String createdBy);
    public int updateStatus(Long versionId, String status);
    public MiningDatasetVersion selectVersion(Long versionId);
    public void setCurrentVersion(Long datasetId, Long versionId, String updateBy);
    public void deleteVersion(Long datasetId, Long versionId, String updateBy);
}
