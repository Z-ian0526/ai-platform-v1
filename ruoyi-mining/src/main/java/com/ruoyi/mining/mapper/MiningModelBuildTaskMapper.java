package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelBuildTask;

public interface MiningModelBuildTaskMapper
{
    public MiningModelBuildTask selectById(Long id);
    public List<MiningModelBuildTask> selectByModelId(Long modelId);
    public int insert(MiningModelBuildTask task);
    public int update(MiningModelBuildTask task);
}
