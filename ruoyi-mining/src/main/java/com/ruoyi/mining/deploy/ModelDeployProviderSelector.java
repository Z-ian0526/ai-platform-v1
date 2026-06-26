package com.ruoyi.mining.deploy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.config.MiningDeployProperties;

@Component
public class ModelDeployProviderSelector
{
    private static final String MODE_DOCKER = "docker";
    private static final String MODE_K8S = "k8s";

    @Autowired
    private MiningDeployProperties deployProperties;

    @Autowired
    private DockerModelDeployProvider dockerProvider;

    @Autowired
    private K8sModelDeployProvider k8sProvider;

    public ModelDeployProvider currentProvider()
    {
        String mode = currentMode();
        if (MODE_DOCKER.equals(mode))
        {
            return dockerProvider;
        }
        if (MODE_K8S.equals(mode))
        {
            return k8sProvider;
        }
        throw new ServiceException("Unsupported mining.deploy.mode: " + deployProperties.getMode());
    }

    public String currentMode()
    {
        String mode = deployProperties.getMode();
        return mode == null || mode.trim().isEmpty() ? MODE_DOCKER : mode.trim().toLowerCase();
    }

    public String currentNamespace()
    {
        if (MODE_K8S.equals(currentMode()))
        {
            return deployProperties.getK8s().getNamespace();
        }
        return "local-docker";
    }

    public String serviceName(Long modelId)
    {
        return "mining-model-" + modelId;
    }
}
