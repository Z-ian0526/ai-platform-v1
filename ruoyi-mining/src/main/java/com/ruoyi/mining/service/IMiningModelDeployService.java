package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelDeploy;

public interface IMiningModelDeployService
{
    public MiningModelDeploy findById(Long id);
    public MiningModelDeploy findByModelId(Long modelId);
    public List<MiningModelDeploy> listByModelId(Long modelId);
    public int create(MiningModelDeploy deploy);
    public int update(MiningModelDeploy deploy);
    public void stopForDelete(Long modelId);
    public void removeForDelete(Long modelId);
}
