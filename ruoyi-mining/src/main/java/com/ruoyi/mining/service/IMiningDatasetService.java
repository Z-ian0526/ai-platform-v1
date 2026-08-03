package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningDataset;

public interface IMiningDatasetService
{
    public MiningDataset selectMiningDatasetById(Long id);

    public List<MiningDataset> selectMiningDatasetList(MiningDataset miningDataset);

    public int insertMiningDataset(MiningDataset miningDataset);

    public int updateMiningDataset(MiningDataset miningDataset);

    public com.ruoyi.mining.domain.MiningTask createParseTask(Long id, String createBy);

    public void changeStatus(Long id, String newStatus, String updateBy);
    public void purgeDataset(Long id, String updateBy);

    public void updateCurrentVersion(Long datasetId, Long versionId, String updateBy);

    public void processDatasetParseTask(String bizType, Long bizId, String updateBy);

    /**
     * Parse the file associated with the given dataset by its storage_location.
     * Records parse_status and parse_fail_reason on the corresponding MiningFileRecord.
     */
    public void tryParseFile(MiningDataset dataset, String createBy);
}
