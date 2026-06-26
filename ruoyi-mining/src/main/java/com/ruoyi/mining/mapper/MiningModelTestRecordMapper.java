package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelTestRecord;

public interface MiningModelTestRecordMapper
{
    public MiningModelTestRecord selectById(Long id);
    public List<MiningModelTestRecord> selectByModelId(Long modelId);
    public List<MiningModelTestRecord> selectList(MiningModelTestRecord record);
    public int insert(MiningModelTestRecord record);
    public int update(MiningModelTestRecord record);
}
