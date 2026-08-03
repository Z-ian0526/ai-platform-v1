package com.ruoyi.mining.deploy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.mining.config.MiningDockerProperties;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.mapper.MiningModelMapper;
import com.ruoyi.mining.service.IMiningModelService.DeploymentProgressListener;
import com.ruoyi.mining.service.impl.DockerCommandExecutor;
import com.ruoyi.mining.service.impl.DockerModelDeployService;

@Component
public class DockerModelDeployProvider implements ModelDeployProvider
{
    private static final String DEPLOY_MODE = "docker";
    private static final String NAMESPACE = "local-docker";

    @Autowired
    private DockerModelDeployService dockerModelDeployService;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    @Autowired
    private MiningDockerProperties dockerProperties;

    @Autowired
    private MiningModelMapper modelMapper;

    @Override
    public DeployResult deploy(Long modelId)
    {
        return deploy(modelId, null);
    }

    @Override
    public DeployResult deploy(Long modelId, DeploymentProgressListener listener)
    {
        DeployResult result = baseResult(modelId);
        try
        {
            DockerModelDeployService.DeployResult apiResult = dockerModelDeployService.deploy(modelId, listener);
            result.setSuccess(true);
            result.setMessage("Docker run success");
            result.setFullImage(apiResult.getFullImage());
            result.setContainerName(apiResult.getContainerName());
            result.setServiceName(apiResult.getContainerName());
            result.setPort(apiResult.getHostPort());
            result.setServiceUrl(apiResult.getServiceUrl());
            result.setApiUrl(apiResult.getApiUrl());
            result.setDeployLog(apiResult.getDeployLog());
        }
        catch (Exception e)
        {
            result.setSuccess(false);
            result.setMessage("DOCKER_DEPLOY_FAILED");
            result.setFailReason(e.getMessage());
        }
        return result;
    }

    @Override
    public DeployResult stop(Long modelId)
    {
        DeployResult result = baseResult(modelId);
        try
        {
            DockerModelDeployService.DeployResult stopped = dockerModelDeployService.stop(modelId);
            result.setSuccess(true);
            result.setMessage("Docker stop success");
            result.setDeployLog(stopped.getDeployLog());
        }
        catch (Exception e)
        {
            result.setSuccess(false);
            result.setMessage("Docker stop failed");
            result.setFailReason(e.getMessage());
        }
        return result;
    }

    @Override
    public DeployResult undeploy(Long modelId)
    {
        DeployResult result = baseResult(modelId);
        DockerCommandExecutor.CommandResult command = dockerModelDeployService.undeploy(modelId);
        result.setDeployLog(commandLog(command));
        if (command.getExitCode() == 0 || isNoSuchContainer(command))
        {
            result.setSuccess(true);
            result.setMessage("Docker remove success");
            return result;
        }
        result.setSuccess(false);
        result.setMessage("Docker remove failed");
        result.setFailReason(commandError(command));
        return result;
    }

    @Override
    public DeployResult restart(Long modelId)
    {
        DeployResult result = baseResult(modelId);
        try
        {
            DockerModelDeployService.DeployResult started = dockerModelDeployService.start(modelId);
            result.setSuccess(true);
            result.setMessage("Docker start success");
            result.setContainerName(started.getContainerName());
            result.setServiceName(started.getContainerName());
            result.setPort(started.getHostPort());
            result.setServiceUrl(started.getServiceUrl());
            result.setApiUrl(started.getApiUrl());
            result.setDeployLog(started.getDeployLog());
        }
        catch (Exception e)
        {
            result.setSuccess(false);
            result.setMessage("Docker start failed");
            result.setFailReason(e.getMessage());
        }
        return result;
    }

    @Override
    public DeployStatusResult status(Long modelId)
    {
        DockerCommandExecutor.CommandResult command = dockerCommandExecutor.execute(
                dockerProperties.getDeployTimeoutSeconds(), "docker", "inspect", "-f",
                "{{.State.Status}}", dockerModelDeployService.containerName(modelId));
        DeployStatusResult result = new DeployStatusResult();
        copyBase(result, modelId);
        result.setDeployLog(commandLog(command));
        if (command.getExitCode() == 0)
        {
            result.setSuccess(true);
            result.setStatus(command.getStdout() == null ? "" : command.getStdout().trim());
            result.setMessage("Docker status success");
        }
        else
        {
            result.setSuccess(false);
            result.setMessage("Docker status failed");
            result.setFailReason(commandError(command));
        }
        return result;
    }

    private DeployResult baseResult(Long modelId)
    {
        DeployResult result = new DeployResult();
        copyBase(result, modelId);
        return result;
    }

    private void copyBase(DeployResult result, Long modelId)
    {
        String containerName = dockerModelDeployService.containerName(modelId);
        result.setDeployMode(DEPLOY_MODE);
        result.setNamespace(NAMESPACE);
        result.setHost(dockerProperties.getHost());
        result.setContainerName(containerName);
        result.setServiceName(containerName);
        result.setPort(dockerProperties.getBasePort() + modelId.intValue());
    }

    private String commandLog(DockerCommandExecutor.CommandResult command)
    {
        StringBuilder log = new StringBuilder();
        log.append("$ ").append(command.getCommand()).append('\n');
        log.append("exitCode: ").append(command.getExitCode()).append('\n');
        if (command.getStdout() != null && !command.getStdout().isEmpty())
        {
            log.append("stdout:\n").append(command.getStdout());
        }
        if (command.getStderr() != null && !command.getStderr().isEmpty())
        {
            log.append("stderr:\n").append(command.getStderr());
        }
        return log.toString();
    }

    private String commandError(DockerCommandExecutor.CommandResult command)
    {
        if (command.getStderr() != null && !command.getStderr().isEmpty())
        {
            return command.getStderr();
        }
        if (command.getStdout() != null && !command.getStdout().isEmpty())
        {
            return command.getStdout();
        }
        return "exitCode=" + command.getExitCode();
    }

    private boolean isNoSuchContainer(DockerCommandExecutor.CommandResult command)
    {
        String text = ((command.getStdout() == null ? "" : command.getStdout())
                + "\n" + (command.getStderr() == null ? "" : command.getStderr())).toLowerCase();
        return text.contains("no such container");
    }
}
