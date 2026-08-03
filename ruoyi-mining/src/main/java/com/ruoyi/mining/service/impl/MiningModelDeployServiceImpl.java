package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.deploy.DeployResult;
import com.ruoyi.mining.deploy.ModelDeployProviderSelector;
import com.ruoyi.mining.domain.MiningModelDeploy;
import com.ruoyi.mining.mapper.MiningModelDeployMapper;
import com.ruoyi.mining.service.IMiningModelDeployService;

@Service
public class MiningModelDeployServiceImpl implements IMiningModelDeployService
{
    @Autowired
    private MiningModelDeployMapper mapper;

    @Autowired
    private ModelDeployProviderSelector deployProviderSelector;

    @Override
    public MiningModelDeploy findById(Long id)
    {
        return mapper.selectById(id);
    }

    @Override
    public MiningModelDeploy findByModelId(Long modelId)
    {
        return mapper.selectByModelId(modelId);
    }

    @Override
    public List<MiningModelDeploy> listByModelId(Long modelId)
    {
        return mapper.selectListByModelId(modelId);
    }

    @Override
    public int create(MiningModelDeploy deploy)
    {
        return mapper.insertMiningModelDeploy(deploy);
    }

    @Override
    public int update(MiningModelDeploy deploy)
    {
        return mapper.updateMiningModelDeploy(deploy);
    }

    @Override
    public void stopForDelete(Long modelId)
    {
        List<MiningModelDeploy> deploys = mapper.selectListByModelId(modelId);
        boolean active = false;
        for (MiningModelDeploy deploy : deploys)
        {
            String status = deploy.getDeployStatus();
            if (MiningConstants.STATUS_PENDING.equals(status)
                    || MiningConstants.MODEL_STATUS_DEPLOYING.equals(status)
                    || MiningConstants.MODEL_STATUS_RUNNING.equals(status))
            {
                active = true;
                break;
            }
        }
        if (!active)
        {
            return;
        }
        DeployResult result = deployProviderSelector.currentProvider().stop(modelId);
        if (!Boolean.TRUE.equals(result.getSuccess()))
        {
            String reason = result.getFailReason() != null ? result.getFailReason() : result.getMessage();
            throw new ServiceException("Unable to stop model deployment: " + reason);
        }
    }

    @Override
    public void removeForDelete(Long modelId)
    {
        DeployResult result = deployProviderSelector.currentProvider().undeploy(modelId);
        if (!Boolean.TRUE.equals(result.getSuccess()))
        {
            String reason = result.getFailReason() != null ? result.getFailReason() : result.getMessage();
            throw new ServiceException("Unable to remove model deployment: " + reason);
        }
    }
}
