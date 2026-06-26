package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningDatasetCallRecord;

public interface MiningDatasetCallRecordMapper
{
    public MiningDatasetCallRecord selectMiningDatasetCallRecordById(Long id);
    public List<MiningDatasetCallRecord> selectMiningDatasetCallRecordByDatasetId(Long datasetId);
    public int insertMiningDatasetCallRecord(MiningDatasetCallRecord record);
}
