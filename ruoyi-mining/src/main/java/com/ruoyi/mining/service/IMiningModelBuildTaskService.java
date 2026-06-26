package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelBuildTask;

public interface IMiningModelBuildTaskService
{
    public MiningModelBuildTask selectById(Long id);
    public List<MiningModelBuildTask> selectByModelId(Long modelId);
    public int create(MiningModelBuildTask task);
    public int update(MiningModelBuildTask task);
}
