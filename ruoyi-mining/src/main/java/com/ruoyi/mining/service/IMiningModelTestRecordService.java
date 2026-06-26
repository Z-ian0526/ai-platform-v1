package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelTestRecord;

public interface IMiningModelTestRecordService
{
    public MiningModelTestRecord getById(Long id);
    public List<MiningModelTestRecord> listByModelId(Long modelId);
    public List<MiningModelTestRecord> list(MiningModelTestRecord record);
    public int create(MiningModelTestRecord record);
    public int update(MiningModelTestRecord record);
}
