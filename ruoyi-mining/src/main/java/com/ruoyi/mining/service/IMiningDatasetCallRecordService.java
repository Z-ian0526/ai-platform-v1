package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningDatasetCallRecord;

public interface IMiningDatasetCallRecordService
{
    public List<MiningDatasetCallRecord> listCallRecords(Long datasetId);
    public int recordCall(Long datasetId, Long modelId, String callModule, String status, String failReason);
}
