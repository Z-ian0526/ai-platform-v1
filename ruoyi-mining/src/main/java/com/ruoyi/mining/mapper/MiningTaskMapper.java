package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningTask;

public interface MiningTaskMapper
{
    public MiningTask selectMiningTaskById(Long id);

    public List<MiningTask> selectMiningTaskList(MiningTask miningTask);

    public int insertMiningTask(MiningTask miningTask);

    public int updateMiningTask(MiningTask miningTask);

    public int retryMiningTask(Long id);
}
