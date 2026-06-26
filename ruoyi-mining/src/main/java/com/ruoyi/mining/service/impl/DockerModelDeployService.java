package com.ruoyi.mining.service.impl;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.config.MiningDockerProperties;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.service.IMiningModelImageService;

@Service
public class DockerModelDeployService
{
    private static final int DEFAULT_SERVICE_PORT = 8000;
    private static final String DEFAULT_HEALTH_PATH = "/health";
    private static final String DEFAULT_PREDICT_PATH = "/predict";

    @Autowired
    private MiningDockerProperties dockerProperties;

    @Autowired
    private IMiningModelImageService imageService;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    private final RestTemplate restTemplate = new RestTemplate();

    public DeployResult deploy(Long modelId)
    {
        if (!dockerProperties.isEnabled())
        {
            throw new ServiceException("Docker deployment is disabled");
        }

        StringBuilder deployLog = new StringBuilder();
        DockerCommandExecutor.CommandResult dockerInfo = runCommand("docker", "--version");
        appendCommandLog(deployLog, dockerInfo);
        ensureSuccess(dockerInfo, deployLog);

        dockerInfo = runCommand("docker", "info");
        appendCommandLog(deployLog, dockerInfo);
        if (dockerInfo.getExitCode() != 0)
        {
            throw new ServiceException("Docker unavailable: " + commandError(dockerInfo)
                    + "\ndeployLog:\n" + deployLog);
        }

        MiningModelImage image = findReadyImage(modelId);
        String fullImage = buildFullImage(image);
        int servicePort = image.getPort() != null ? image.getPort() : DEFAULT_SERVICE_PORT;
        int hostPort = dockerProperties.getBasePort() + modelId.intValue();
        String containerName = containerName(modelId);
        String healthPath = normalizePath(image.getHealthCheckPath(), DEFAULT_HEALTH_PATH);
        String predictPath = normalizePath(image.getPredictPath(), DEFAULT_PREDICT_PATH);
        String serviceUrl = "http://127.0.0.1:" + hostPort;
        String apiUrl = serviceUrl + predictPath;

        DockerCommandExecutor.CommandResult remove = runCommand("docker", "rm", "-f", containerName);
        appendCommandLog(deployLog, remove);

        if (!"local".equals(image.getRegistry()))
        {
            DockerCommandExecutor.CommandResult pull = runCommand("docker", "pull", fullImage);
            appendCommandLog(deployLog, pull);
            ensureSuccess(pull, deployLog);
        }

        List<String> runCommand = new ArrayList<>();
        runCommand.add("docker");
        runCommand.add("run");
        runCommand.add("-d");
        runCommand.add("--name");
        runCommand.add(containerName);
        if (dockerProperties.getNetwork() != null && !dockerProperties.getNetwork().isEmpty())
        {
            runCommand.add("--network");
            runCommand.add(dockerProperties.getNetwork());
        }
        runCommand.add("-p");
        runCommand.add(hostPort + ":" + servicePort);
        runCommand.add(fullImage);

        DockerCommandExecutor.CommandResult run = runCommand(runCommand.toArray(new String[0]));
        appendCommandLog(deployLog, run);
        ensureSuccess(run, deployLog);

        waitHealthy(serviceUrl + healthPath, deployLog);

        DeployResult result = new DeployResult();
        result.setImageId(image.getId());
        result.setVersionId(image.getVersionId());
        result.setFullImage(fullImage);
        result.setContainerName(containerName);
        result.setHostPort(hostPort);
        result.setServiceUrl(serviceUrl);
        result.setApiUrl(apiUrl);
        result.setDeployLog(deployLog.toString());
        return result;
    }

    public DockerCommandExecutor.CommandResult undeploy(Long modelId)
    {
        return runCommand("docker", "rm", "-f", containerName(modelId));
    }

    public DeployResult stop(Long modelId)
    {
        DockerCommandExecutor.CommandResult command = runCommand("docker", "stop", containerName(modelId));
        ensureSuccess(command, new StringBuilder());
        DeployResult result = new DeployResult();
        result.setContainerName(containerName(modelId));
        result.setDeployLog(commandLog(command));
        return result;
    }

    public DeployResult start(Long modelId)
    {
        MiningModelImage image = findReadyImage(modelId);
        int hostPort = dockerProperties.getBasePort() + modelId.intValue();
        String serviceUrl = "http://127.0.0.1:" + hostPort;
        String healthPath = normalizePath(image.getHealthCheckPath(), DEFAULT_HEALTH_PATH);
        String predictPath = normalizePath(image.getPredictPath(), DEFAULT_PREDICT_PATH);
        DockerCommandExecutor.CommandResult command = runCommand("docker", "start", containerName(modelId));
        StringBuilder log = new StringBuilder();
        appendCommandLog(log, command);
        ensureSuccess(command, log);
        waitHealthy(serviceUrl + healthPath, log);
        DeployResult result = new DeployResult();
        result.setContainerName(containerName(modelId));
        result.setHostPort(hostPort);
        result.setServiceUrl(serviceUrl);
        result.setApiUrl(serviceUrl + predictPath);
        result.setDeployLog(log.toString());
        return result;
    }

    private MiningModelImage findReadyImage(Long modelId)
    {
        List<MiningModelImage> images = imageService.selectMiningModelImageByModelId(modelId);
        for (MiningModelImage image : images)
        {
            if (MiningConstants.IMAGE_STATUS_IMAGE_READY.equals(image.getStatus()))
            {
                return image;
            }
        }
        throw new ServiceException("No IMAGE_READY image registered for model " + modelId);
    }

    private String buildFullImage(MiningModelImage image)
    {
        if ("local".equals(image.getRegistry()))
        {
            return image.getImageName() + ":" + image.getTag();
        }
        return trimSlash(image.getRegistry()) + "/" + trimSlash(image.getProject()) + "/"
                + image.getImageName() + ":" + image.getTag();
    }

    private String commandLog(DockerCommandExecutor.CommandResult command)
    {
        return "$ " + command.getCommand() + "\nexitCode: " + command.getExitCode() + "\n"
                + (command.getStdout() == null ? "" : command.getStdout())
                + (command.getStderr() == null ? "" : command.getStderr());
    }

    private void waitHealthy(String healthUrl, StringBuilder deployLog)
    {
        long timeoutAt = System.currentTimeMillis()
                + Duration.ofSeconds(dockerProperties.getDeployTimeoutSeconds()).toMillis();
        Exception lastError = null;
        while (System.currentTimeMillis() < timeoutAt)
        {
            try
            {
                ResponseEntity<String> response = restTemplate.getForEntity(URI.create(healthUrl), String.class);
                deployLog.append("health check GET ").append(healthUrl)
                        .append(" -> ").append(response.getStatusCode().value()).append('\n');
                if (response.getStatusCode().is2xxSuccessful())
                {
                    return;
                }
            }
            catch (Exception e)
            {
                lastError = e;
                deployLog.append("health check GET ").append(healthUrl)
                        .append(" failed: ").append(e.getMessage()).append('\n');
            }

            try
            {
                Thread.sleep(2000);
            }
            catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
                throw new ServiceException("Health check interrupted");
            }
        }
        throw new ServiceException("Health check timeout: " + healthUrl
                + (lastError != null ? "; last error: " + lastError.getMessage() : ""));
    }

    private DockerCommandExecutor.CommandResult runCommand(String... command)
    {
        return dockerCommandExecutor.execute(dockerProperties.getDeployTimeoutSeconds(), command);
    }

    private void ensureSuccess(DockerCommandExecutor.CommandResult command, StringBuilder deployLog)
    {
        if (command.getExitCode() != 0)
        {
            throw new ServiceException("Docker command failed: " + command.getCommand()
                    + "\nstderr: " + command.getStderr()
                    + "\nstdout: " + command.getStdout()
                    + "\ndeployLog:\n" + deployLog);
        }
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

    private void appendCommandLog(StringBuilder deployLog, DockerCommandExecutor.CommandResult command)
    {
        deployLog.append("$ ").append(command.getCommand()).append('\n');
        deployLog.append("exitCode: ").append(command.getExitCode()).append('\n');
        if (command.getStdout() != null && !command.getStdout().isEmpty())
        {
            deployLog.append("stdout:\n").append(command.getStdout());
        }
        if (command.getStderr() != null && !command.getStderr().isEmpty())
        {
            deployLog.append("stderr:\n").append(command.getStderr());
        }
    }

    private String normalizePath(String path, String defaultPath)
    {
        String value = path == null || path.isEmpty() ? defaultPath : path;
        return value.startsWith("/") ? value : "/" + value;
    }

    private String trimSlash(String value)
    {
        if (value == null)
        {
            return "";
        }
        return value.replaceAll("^/+", "").replaceAll("/+$", "");
    }

    public String containerName(Long modelId)
    {
        return "mining-model-" + modelId;
    }

    public static class DeployResult
    {
        private Long imageId;
        private Long versionId;
        private String fullImage;
        private String containerName;
        private Integer hostPort;
        private String serviceUrl;
        private String apiUrl;
        private String deployLog;

        public Long getImageId() { return imageId; }
        public void setImageId(Long imageId) { this.imageId = imageId; }
        public Long getVersionId() { return versionId; }
        public void setVersionId(Long versionId) { this.versionId = versionId; }
        public String getFullImage() { return fullImage; }
        public void setFullImage(String fullImage) { this.fullImage = fullImage; }
        public String getContainerName() { return containerName; }
        public void setContainerName(String containerName) { this.containerName = containerName; }
        public Integer getHostPort() { return hostPort; }
        public void setHostPort(Integer hostPort) { this.hostPort = hostPort; }
        public String getServiceUrl() { return serviceUrl; }
        public void setServiceUrl(String serviceUrl) { this.serviceUrl = serviceUrl; }
        public String getApiUrl() { return apiUrl; }
        public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }
        public String getDeployLog() { return deployLog; }
        public void setDeployLog(String deployLog) { this.deployLog = deployLog; }
    }

}
