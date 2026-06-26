package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.domain.MiningDatasetCallRecord;
import com.ruoyi.mining.mapper.MiningDatasetCallRecordMapper;
import com.ruoyi.mining.service.IMiningDatasetCallRecordService;

@Service
public class MiningDatasetCallRecordServiceImpl implements IMiningDatasetCallRecordService
{
    @Autowired
    private MiningDatasetCallRecordMapper miningDatasetCallRecordMapper;

    @Override
    public List<MiningDatasetCallRecord> listCallRecords(Long datasetId)
    {
        return miningDatasetCallRecordMapper.selectMiningDatasetCallRecordByDatasetId(datasetId);
    }

    @Override
    public int recordCall(Long datasetId, Long modelId, String callModule, String status, String failReason)
    {
        MiningDatasetCallRecord record = new MiningDatasetCallRecord();
        record.setDatasetId(datasetId);
        record.setModelId(modelId);
        record.setCallModule(callModule);
        record.setStatus(status);
        record.setFailReason(failReason);
        return miningDatasetCallRecordMapper.insertMiningDatasetCallRecord(record);
    }
}
