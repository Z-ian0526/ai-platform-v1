package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelCallLog;

public interface MiningModelCallLogMapper
{
    public MiningModelCallLog selectById(Long id);
    public List<MiningModelCallLog> selectByModelId(Long modelId);
    public List<MiningModelCallLog> selectLogList(MiningModelCallLog log);
    public int insert(MiningModelCallLog log);
}
