package com.ruoyi.mining.deploy;

import com.ruoyi.mining.service.IMiningModelService.DeploymentProgressListener;

public interface ModelDeployProvider
{
    DeployResult deploy(Long modelId);

    default DeployResult deploy(Long modelId, DeploymentProgressListener listener)
    {
        return deploy(modelId);
    }

    DeployResult stop(Long modelId);

    DeployResult undeploy(Long modelId);

    DeployResult restart(Long modelId);

    DeployStatusResult status(Long modelId);
}
