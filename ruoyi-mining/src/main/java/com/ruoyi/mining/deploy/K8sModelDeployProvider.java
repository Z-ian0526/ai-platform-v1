package com.ruoyi.mining.deploy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.mining.config.MiningDeployProperties;

@Component
public class K8sModelDeployProvider implements ModelDeployProvider
{
    private static final String DEPLOY_MODE = "k8s";
    private static final String MESSAGE = "K8s 部署暂未启用或配置不完整";

    @Autowired
    private MiningDeployProperties deployProperties;

    @Override
    public DeployResult deploy(Long modelId)
    {
        return failedResult(modelId);
    }

    @Override
    public DeployResult stop(Long modelId)
    {
        return failedResult(modelId);
    }

    @Override
    public DeployResult undeploy(Long modelId)
    {
        return failedResult(modelId);
    }

    @Override
    public DeployResult restart(Long modelId)
    {
        return failedResult(modelId);
    }

    @Override
    public DeployStatusResult status(Long modelId)
    {
        DeployStatusResult result = new DeployStatusResult();
        fillFailure(result, modelId);
        result.setStatus("UNAVAILABLE");
        return result;
    }

    private DeployResult failedResult(Long modelId)
    {
        DeployResult result = new DeployResult();
        fillFailure(result, modelId);
        return result;
    }

    private void fillFailure(DeployResult result, Long modelId)
    {
        result.setSuccess(false);
        result.setMessage(MESSAGE);
        result.setDeployMode(DEPLOY_MODE);
        result.setServiceName("mining-model-" + modelId);
        result.setNamespace(deployProperties.getK8s().getNamespace());
        result.setDeployLog(MESSAGE);
        result.setFailReason(MESSAGE);
    }
}
