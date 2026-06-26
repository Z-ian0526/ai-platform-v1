package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelCallLog;

public interface IMiningModelCallLogService
{
    public MiningModelCallLog selectById(Long id);
    public List<MiningModelCallLog> selectByModelId(Long modelId);
    public List<MiningModelCallLog> selectLogList(MiningModelCallLog log);
    public int create(MiningModelCallLog log);
}
