package com.ruoyi.mining.deploy;

public interface ModelDeployProvider
{
    DeployResult deploy(Long modelId);

    DeployResult stop(Long modelId);

    DeployResult restart(Long modelId);

    DeployStatusResult status(Long modelId);
}
