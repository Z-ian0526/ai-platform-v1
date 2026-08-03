package com.ruoyi.mining.service.impl;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.config.MiningDockerProperties;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModelDeploy;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.mapper.MiningModelDeployMapper;
import com.ruoyi.mining.service.IMiningModelService.DeploymentProgressListener;
import com.ruoyi.mining.service.IMiningModelImageService;

@Service
public class DockerModelDeployService
{
    private static final int DEFAULT_SERVICE_PORT = 8000;
    private static final String DEFAULT_HEALTH_PATH = "/health";
    private static final String DEFAULT_PREDICT_PATH = "/predict";
    private static final Pattern EXPOSED_PORT_PATTERN = Pattern.compile("\"(\\d+)/(?:tcp|udp)\"");

    @Autowired
    private MiningDockerProperties dockerProperties;

    @Autowired
    private IMiningModelImageService imageService;

    @Autowired
    private MiningModelDeployMapper deployMapper;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    private final RestTemplate restTemplate = createHealthRestTemplate();

    public DeployResult deploy(Long modelId)
    {
        return deploy(modelId, null);
    }

    public DeployResult deploy(Long modelId, DeploymentProgressListener listener)
    {
        if (!dockerProperties.isEnabled())
        {
            throw new ServiceException("Docker deployment is disabled");
        }

        StringBuilder deployLog = new StringBuilder();
        progress(listener, "CHECKING_DOCKER", "Checking Docker CLI availability");
        DockerCommandExecutor.CommandResult dockerInfo = runCommand("docker", "--version");
        appendCommandLog(deployLog, dockerInfo);
        ensureSuccess(dockerInfo, deployLog);

        progress(listener, "CHECKING_DOCKER_DAEMON", "Checking Docker daemon availability");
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
        MiningModelDeploy deployOptions = deployMapper.selectByModelId(modelId);

        progress(listener, "REMOVING_OLD_CONTAINER", "Removing old container if exists: " + containerName);
        DockerCommandExecutor.CommandResult remove = runCommand("docker", "rm", "-f", containerName);
        appendCommandLog(deployLog, remove);

        progress(listener, "INSPECTING_IMAGE", "Inspecting local image: " + fullImage);
        DockerCommandExecutor.CommandResult localCheck = runCommand("docker", "image", "inspect", fullImage);
        if (localCheck.getExitCode() != 0)
        {
            String legacyLocalImage = buildLegacyLocalFullImage(image);
            if (legacyLocalImage != null)
            {
                DockerCommandExecutor.CommandResult legacyLocalCheck = runCommand("docker", "image", "inspect", legacyLocalImage);
                appendCommandLog(deployLog, legacyLocalCheck);
                if (legacyLocalCheck.getExitCode() == 0)
                {
                    deployLog.append("legacy local image ").append(legacyLocalImage)
                            .append(" found locally, use it for deployment\n");
                    fullImage = legacyLocalImage;
                    localCheck = legacyLocalCheck;
                }
            }
        }
        if (localCheck.getExitCode() != 0)
        {
            progress(listener, "PULLING_IMAGE", "Pulling image: " + fullImage);
            DockerCommandExecutor.CommandResult pull = runCommand("docker", "pull", fullImage);
            appendCommandLog(deployLog, pull);
            ensurePullSuccess(pull, fullImage, deployLog);
        }
        else
        {
            deployLog.append("image ").append(fullImage).append(" found locally, skip pull\n");
        }

        progress(listener, "INSPECTING_IMAGE_PORT", "Inspecting image exposed port");
        Integer exposedPort = inspectExposedPort(fullImage, deployLog);
        if (shouldUseDetectedPort(image.getPort(), exposedPort))
        {
            servicePort = exposedPort;
            updateImageRuntimeHints(image.getId(), servicePort, null, deployLog);
            deployLog.append("use detected exposed port: ").append(servicePort).append('\n');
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
        if (deployOptions != null && deployOptions.getCpuLimit() != null
                && deployOptions.getCpuLimit() > 0D)
        {
            runCommand.add("--cpus");
            runCommand.add(String.valueOf(deployOptions.getCpuLimit()));
        }
        if (deployOptions != null && deployOptions.getMemoryLimit() != null
                && !deployOptions.getMemoryLimit().isEmpty())
        {
            runCommand.add("--memory");
            runCommand.add(deployOptions.getMemoryLimit());
        }
        if (deployOptions != null && deployOptions.getGpuDeviceIds() != null
                && !deployOptions.getGpuDeviceIds().isEmpty())
        {
            runCommand.add("--gpus");
            runCommand.add("device=" + deployOptions.getGpuDeviceIds());
        }
        else if (deployOptions != null && deployOptions.getGpuCount() != null
                && deployOptions.getGpuCount() > 0)
        {
            runCommand.add("--gpus");
            runCommand.add(String.valueOf(deployOptions.getGpuCount()));
        }
        runCommand.add("-p");
        runCommand.add(hostPort + ":" + servicePort);
        runCommand.add(fullImage);

        progress(listener, "STARTING_CONTAINER", "Running container " + containerName
                + " on host port " + hostPort + " -> container port " + servicePort);
        DockerCommandExecutor.CommandResult run = runCommand(runCommand.toArray(new String[0]));
        appendCommandLog(deployLog, run);
        ensureSuccess(run, deployLog);

        progress(listener, "WAITING_HEALTH", "Waiting health check: " + serviceUrl + healthPath);
        String actualHealthPath = waitHealthy(serviceUrl, healthPath, containerName, servicePort, deployLog, listener);
        if (!actualHealthPath.equals(healthPath))
        {
            updateImageRuntimeHints(image.getId(), null, actualHealthPath, deployLog);
            healthPath = actualHealthPath;
        }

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

    private void progress(DeploymentProgressListener listener, String step, String message)
    {
        if (listener != null)
        {
            listener.onProgress(step, message);
        }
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
        int servicePort = image.getPort() != null ? image.getPort() : DEFAULT_SERVICE_PORT;
        String actualHealthPath = waitHealthy(serviceUrl, healthPath, containerName(modelId), servicePort, log, null);
        if (!actualHealthPath.equals(healthPath))
        {
            updateImageRuntimeHints(image.getId(), null, actualHealthPath, log);
        }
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
            String project = trimSlash(image.getProject());
            if ("archive".equals(project) && image.getDigest() != null && !image.getDigest().isEmpty())
            {
                project = "";
            }
            return (project.isEmpty() ? "" : project + "/") + image.getImageName() + ":" + image.getTag();
        }
        return trimSlash(image.getRegistry()) + "/" + trimSlash(image.getProject()) + "/"
                + image.getImageName() + ":" + image.getTag();
    }

    private String buildLegacyLocalFullImage(MiningModelImage image)
    {
        if (!"local".equals(image.getRegistry()))
        {
            return null;
        }
        String project = trimSlash(image.getProject());
        if (project.isEmpty() || "archive".equals(project))
        {
            return null;
        }
        return "local/" + project + "/" + image.getImageName() + ":" + image.getTag();
    }

    private String commandLog(DockerCommandExecutor.CommandResult command)
    {
        return "$ " + command.getCommand() + "\nexitCode: " + command.getExitCode() + "\n"
                + (command.getStdout() == null ? "" : command.getStdout())
                + (command.getStderr() == null ? "" : command.getStderr());
    }

    private String waitHealthy(String serviceUrl, String configuredHealthPath,
            String containerName, Integer servicePort, StringBuilder deployLog)
    {
        return waitHealthy(serviceUrl, configuredHealthPath, containerName, servicePort, deployLog, null);
    }

    private String waitHealthy(String serviceUrl, String configuredHealthPath,
            String containerName, Integer servicePort, StringBuilder deployLog, DeploymentProgressListener listener)
    {
        List<String> healthPaths = healthCheckPaths(configuredHealthPath);
        long timeoutAt = System.currentTimeMillis()
                + Duration.ofSeconds(dockerProperties.getDeployTimeoutSeconds()).toMillis();
        Exception lastError = null;
        while (System.currentTimeMillis() < timeoutAt)
        {
            String state = inspectContainerState(containerName, deployLog);
            progress(listener, "CHECKING_CONTAINER_STATE", "Container state: " + state);
            if (state.startsWith("exited|") || state.startsWith("dead|"))
            {
                String diagnostics = containerDiagnostics(containerName, servicePort);
                deployLog.append(diagnostics);
                throw new ServiceException("Container exited before health check passed. " + state
                        + diagnostics);
            }
            for (String healthPath : healthPaths)
            {
                String healthUrl = serviceUrl + healthPath;
                try
                {
                    progress(listener, "CHECKING_HEALTH", "GET " + healthUrl);
                    ResponseEntity<String> response = restTemplate.getForEntity(URI.create(healthUrl), String.class);
                    deployLog.append("health check GET ").append(healthUrl)
                            .append(" -> ").append(response.getStatusCode().value()).append('\n');
                    if (response.getStatusCode().is2xxSuccessful())
                    {
                        return healthPath;
                    }
                }
                catch (Exception e)
                {
                    lastError = e;
                    progress(listener, "HEALTH_CHECK_WAITING", "Health check not ready: "
                            + healthUrl + " -> " + e.getMessage());
                    deployLog.append("health check GET ").append(healthUrl)
                            .append(" failed: ").append(e.getMessage()).append('\n');
                }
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
        String diagnostics = containerDiagnostics(containerName, servicePort);
        deployLog.append(diagnostics);
        throw new ServiceException("Health check timeout. Tried paths: " + String.join(", ", healthPaths)
                + (lastError != null ? "; last error: " + lastError.getMessage() : "")
                + diagnostics);
    }

    private String containerDiagnostics(String containerName, Integer servicePort)
    {
        StringBuilder diagnostics = new StringBuilder();
        diagnostics.append("\nContainer diagnostics:\n");
        DockerCommandExecutor.CommandResult status = runCommand("docker", "inspect", "--format",
                "{{.State.Status}}|exitCode={{.State.ExitCode}}|oomKilled={{.State.OOMKilled}}|error={{.State.Error}}",
                containerName);
        diagnostics.append(commandLog(status)).append('\n');
        DockerCommandExecutor.CommandResult ports = runCommand("docker", "port", containerName);
        diagnostics.append(commandLog(ports)).append('\n');
        DockerCommandExecutor.CommandResult logs = runCommand("docker", "logs", "--tail", "50", containerName);
        diagnostics.append(commandLog(logs)).append('\n');

        String state = status.getStdout() == null ? "" : status.getStdout().trim();
        if (state.startsWith("exited|") || state.startsWith("dead|"))
        {
            diagnostics.append("Diagnosis: container exited after start. Check startup command, dependencies, and model server logs.\n");
        }
        else if (state.startsWith("running|"))
        {
            diagnostics.append("Diagnosis: container is running but health check is unreachable. ")
                    .append("Check container service port")
                    .append(servicePort == null ? "" : " " + servicePort)
                    .append(" and health check path.\n");
        }
        return diagnostics.toString();
    }

    private String inspectContainerState(String containerName, StringBuilder deployLog)
    {
        DockerCommandExecutor.CommandResult state = runCommand("docker", "inspect", "--format",
                "{{.State.Status}}|{{.State.ExitCode}}|{{.State.OOMKilled}}|{{.State.Error}}", containerName);
        if (state.getExitCode() != 0 || state.getStdout() == null)
        {
            deployLog.append("container state inspect unavailable: ").append(commandError(state)).append('\n');
            return "unknown";
        }
        String value = state.getStdout().trim();
        deployLog.append("container state: ").append(value).append('\n');
        return value;
    }

    private Integer inspectExposedPort(String fullImage, StringBuilder deployLog)
    {
        DockerCommandExecutor.CommandResult inspect = runCommand("docker", "image", "inspect",
                "--format", "{{json .Config.ExposedPorts}}", fullImage);
        appendCommandLog(deployLog, inspect);
        if (inspect.getExitCode() != 0 || inspect.getStdout() == null)
        {
            deployLog.append("image exposed port inspect unavailable, use configured/default port\n");
            return null;
        }
        Matcher matcher = EXPOSED_PORT_PATTERN.matcher(inspect.getStdout());
        if (matcher.find())
        {
            return Integer.valueOf(matcher.group(1));
        }
        deployLog.append("image has no EXPOSE declaration, use configured/default port\n");
        return null;
    }

    private boolean shouldUseDetectedPort(Integer configuredPort, Integer exposedPort)
    {
        if (exposedPort == null || exposedPort <= 0)
        {
            return false;
        }
        return configuredPort == null || DEFAULT_SERVICE_PORT == configuredPort;
    }

    private List<String> healthCheckPaths(String configuredHealthPath)
    {
        Set<String> paths = new LinkedHashSet<>();
        paths.add(normalizePath(configuredHealthPath, DEFAULT_HEALTH_PATH));
        paths.add(DEFAULT_HEALTH_PATH);
        paths.add("/ping");
        paths.add("/ready");
        paths.add("/");
        paths.add("/api/health");
        return new ArrayList<>(paths);
    }

    private void updateImageRuntimeHints(Long imageId, Integer port, String healthPath, StringBuilder deployLog)
    {
        if (imageId == null)
        {
            return;
        }
        try
        {
            MiningModelImage update = new MiningModelImage();
            update.setId(imageId);
            update.setPort(port);
            update.setHealthCheckPath(healthPath);
            imageService.updateMiningModelImage(update);
        }
        catch (Exception e)
        {
            deployLog.append("update image runtime hints failed: ").append(e.getMessage()).append('\n');
        }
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

    private void ensurePullSuccess(DockerCommandExecutor.CommandResult command, String fullImage,
            StringBuilder deployLog)
    {
        if (command.getExitCode() == 0)
        {
            return;
        }
        throw new ServiceException(pullFailureMessage(command, fullImage) + "\ndeployLog:\n" + deployLog);
    }

    private String pullFailureMessage(DockerCommandExecutor.CommandResult command, String fullImage)
    {
        String error = commandError(command).trim();
        String registry = imageRegistry(fullImage);
        StringBuilder message = new StringBuilder();
        message.append("无法拉取 Docker 镜像 ").append(fullImage).append("。");
        message.append("\nDocker 原始错误：").append(error);

        String lower = error.toLowerCase();
        if (lower.contains("server gave http response to https client")
                || lower.contains("head \"https://") && lower.contains("eof"))
        {
            message.append("\n诊断：镜像仓库 ").append(registry)
                    .append(" 很可能是 HTTP 私有仓库，或 HTTPS 证书/代理配置不匹配。")
                    .append("\n处理：在 Docker Desktop 或 daemon.json 中配置 insecure-registries: [\"")
                    .append(registry)
                    .append("\"]，重启 Docker 后先手动执行：docker pull ")
                    .append(fullImage);
        }
        else if (lower.contains("certificate") || lower.contains("x509"))
        {
            message.append("\n诊断：镜像仓库证书不被 Docker 信任。")
                    .append("\n处理：为 Docker 配置仓库 CA 证书，或将 ")
                    .append(registry)
                    .append(" 加入 insecure-registries 后重启 Docker。");
        }
        else if (lower.contains("no basic auth credentials")
                || lower.contains("authentication required")
                || lower.contains("unauthorized"))
        {
            message.append("\n诊断：镜像仓库需要登录认证。")
                    .append("\n处理：在部署机器上执行 docker login ")
                    .append(registry)
                    .append(" 后重试。");
        }
        else if (lower.contains("pull access denied") || lower.contains("repository does not exist"))
        {
            message.append("\n诊断：镜像不存在、项目/名称/tag 填写错误，或当前账号无权限。")
                    .append("\n处理：确认镜像地址和 tag，或在部署机器上执行 docker pull ")
                    .append(fullImage)
                    .append(" 验证。");
        }
        else if (lower.contains("manifest unknown") || lower.contains("not found"))
        {
            message.append("\n诊断：镜像仓库中没有这个 tag。")
                    .append("\n处理：确认 tag 是否存在：").append(fullImage);
        }
        else
        {
            message.append("\n处理：请在部署机器上手动执行 docker pull ")
                    .append(fullImage)
                    .append("，根据 Docker 返回结果修复仓库网络、认证或镜像地址。");
        }
        return message.toString();
    }

    private String imageRegistry(String fullImage)
    {
        int slash = fullImage.indexOf('/');
        if (slash <= 0)
        {
            return "docker.io";
        }
        String first = fullImage.substring(0, slash);
        return first.contains(".") || first.contains(":") || "localhost".equals(first)
                ? first : "docker.io";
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

    private static RestTemplate createHealthRestTemplate()
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(1500);
        return new RestTemplate(factory);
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
