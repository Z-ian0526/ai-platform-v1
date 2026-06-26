package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningTaskLog;

public interface MiningTaskLogMapper
{
    public MiningTaskLog selectMiningTaskLogById(Long id);

    public List<MiningTaskLog> selectMiningTaskLogList(MiningTaskLog miningTaskLog);

    public int insertMiningTaskLog(MiningTaskLog miningTaskLog);

    public List<MiningTaskLog> selectMiningTaskLogByTaskId(Long taskId);
}
