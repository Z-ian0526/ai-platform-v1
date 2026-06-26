package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelDeploy;

public interface MiningModelDeployMapper
{
    public MiningModelDeploy selectById(Long id);
    public MiningModelDeploy selectByModelId(Long modelId);
    public List<MiningModelDeploy> selectListByModelId(Long modelId);
    public int insertMiningModelDeploy(MiningModelDeploy deploy);
    public int updateMiningModelDeploy(MiningModelDeploy deploy);
}
