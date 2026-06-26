package com.ruoyi.mining.deploy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningHarborConfig;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelDeploy;
import com.ruoyi.mining.domain.MiningModelVersion;
import com.ruoyi.mining.mapper.MiningFileRecordMapper;
import com.ruoyi.mining.mapper.MiningHarborConfigMapper;
import com.ruoyi.mining.mapper.MiningModelDeployMapper;
import com.ruoyi.mining.mapper.MiningModelMapper;
import com.ruoyi.mining.mapper.MiningModelVersionMapper;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.service.impl.DockerCommandExecutor;

@Component
public class ModelBuildExecutor
{
    private static final int CONTAINER_PORT = 8000;
    public static final String DOCKER_NOT_AVAILABLE = "DOCKER_NOT_AVAILABLE";
    private static final DateTimeFormatter TAG_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Value("${mining.deploy.harbor.registry:harbor.example.com}")
    private String harborRegistry;

    @Value("${mining.deploy.harbor.project:mining}")
    private String harborProject;

    @Value("${mining.deploy.docker.base-port:18000}")
    private Integer basePort;

    @Value("${mining.deploy.docker.deploy-timeout-seconds:120}")
    private Integer timeoutSeconds;

    @Autowired
    private MiningModelMapper modelMapper;

    @Autowired
    private MiningModelVersionMapper versionMapper;

    @Autowired
    private MiningHarborConfigMapper harborConfigMapper;

    @Autowired
    private MiningModelDeployMapper deployMapper;

    @Autowired
    private MiningFileRecordMapper fileRecordMapper;

    @Autowired
    private IOssService ossService;

    @Autowired
    private DockerCommandExecutor commandExecutor;

    public ApiResult deploy(Long modelId, Long versionId)
    {
        StringBuilder log = new StringBuilder();
        try
        {
            ensureDockerAvailable(log);
            MiningModel model = requireModel(modelId);
            MiningModelVersion version = requireVersion(modelId, versionId);

            String tag = tag(model, version);
            String localImage = buildImage(modelId, version.getId(), tag, log);

            updateDeployStage(modelId, "DEPLOYING", log);
            ApiResult result = runContainer(modelId, localImage, log);
            healthCheck(result.getServiceUrl() + "/health", log);
            result.setImageTag(localImage);
            result.setDeployLog(log.toString());
            return result;
        }
        catch (DeployExecutionException e)
        {
            throw e;
        }
        catch (RuntimeException e)
        {
            throw new DeployExecutionException("DEPLOY_FAILED", e.getMessage(), log.toString(), e);
        }
    }

    /**
     * Build Docker image and push to Harbor registry.
     * Requires Harbor login (uploader/admin role).
     * Falls at PUSHING stage if Harbor login is missing.
     */
    public ApiResult buildAndPush(Long modelId, Long versionId)
    {
        StringBuilder log = new StringBuilder();
        try
        {
            MiningModel model = requireModel(modelId);
            MiningModelVersion version = requireVersion(modelId, versionId);
            MiningHarborConfig harborConfig = requireHarborLogin(modelId, log);

            updateDeployStage(modelId, "BUILDING", log);
            String tag = tag(model, version);
            String localImage = buildImage(modelId, version.getId(), tag, log);

            updateDeployStage(modelId, "PUSHING", log);
            String harborImage = pushImage(localImage, model, tag, harborConfig, log);
            pullImage(modelId, harborImage, log);

            ApiResult result = new ApiResult();
            result.setImageTag(harborImage);
            result.setDeployLog(log.toString());
            return result;
        }
        catch (DeployExecutionException e)
        {
            throw e;
        }
        catch (RuntimeException e)
        {
            throw new DeployExecutionException("BUILD_PUSH_FAILED", e.getMessage(), log.toString(), e);
        }
    }

    public String buildImage(Long modelId, Long versionId)
    {
        return buildImage(modelId, versionId, tag(requireModel(modelId), requireVersion(modelId, versionId)), new StringBuilder());
    }

    public String buildImage(Long modelId, Long versionId, String tag, StringBuilder log)
    {
        MiningModel model = requireModel(modelId);
        MiningModelVersion version = requireVersion(modelId, versionId);
        MiningFileRecord packageFile = requirePackageFile(model, version);
        Path contextDir = null;
        try
        {
            log.append("[BUILDING] Prepare Docker build context\n");
            updateDeployStage(modelId, "BUILDING", log);
            contextDir = Files.createTempDirectory("mining-model-build-" + modelId + "-");
            unzipPackage(packageFile, contextDir);
            writeFastApiTemplate(contextDir);
            String localImage = modelCode(model) + ":" + tag;
            ensureDockerAvailable(log);
            runRequired(log, "docker", "build", "-t", localImage, contextDir.toString());
            return localImage;
        }
        catch (IOException e)
        {
            throw new DeployExecutionException("BUILD_CONTEXT_ERROR", "Build context error: " + e.getMessage(),
                    log.toString(), e);
        }
    }

    public String pushImage(String imageTag)
    {
        return pushImage(imageTag, null, imageTag.substring(imageTag.lastIndexOf(':') + 1), new StringBuilder());
    }

    public String pushImage(String localImage, MiningModel model, String tag, StringBuilder log)
    {
        return pushImage(localImage, model, tag, latestHarborConfig(), log);
    }

    public String pushImage(String localImage, MiningModel model, String tag, MiningHarborConfig harborConfig, StringBuilder log)
    {
        log.append("[PUSHING] Push image to Harbor\n");
        if (model != null)
        {
            updateDeployStage(model.getId(), "PUSHING", log);
        }
        ensureDockerAvailable(log);
        String imageName = model != null ? modelCode(model) : "model";
        String registry = harborConfig != null ? harborConfig.getRegistryUrl() : harborRegistry;
        String harborImage = trimSlash(registry) + "/" + trimSlash(harborProject) + "/" + imageName + ":" + tag;
        runRequired(log, "docker", "tag", localImage, harborImage);
        runRequired(log, "docker", "push", harborImage);
        if (model != null)
        {
            log.append("[PUSHED] ").append(harborImage).append('\n');
            updateDeployStage(model.getId(), "PUSHED", log);
        }
        return harborImage;
    }

    public void pullImage(Long modelId, String harborImage, StringBuilder log)
    {
        log.append("[PULL] Pull image from Harbor\n");
        ensureDockerAvailable(log);
        runRequired(log, "docker", "pull", harborImage);
    }

    public ApiResult runContainer(String imageTag)
    {
        return runContainer(0L, imageTag, new StringBuilder());
    }

    public ApiResult runContainer(Long modelId, String imageTag, StringBuilder log)
    {
        log.append("[RUN_CONTAINER] Start local Docker container\n");
        ensureDockerAvailable(log);
        int port = basePort + modelId.intValue();
        String containerName = "mining-model-" + modelId;
        runCommand(log, "docker", "rm", "-f", containerName);
        DockerCommandExecutor.CommandResult run = runRequired(log, "docker", "run", "-d",
                "--name", containerName, "-p", port + ":" + CONTAINER_PORT, imageTag);

        ApiResult result = new ApiResult();
        result.setContainerId(run.getStdout() == null ? "" : run.getStdout().trim());
        result.setContainerName(containerName);
        result.setServiceUrl("http://localhost:" + port);
        result.setApiUrl("http://localhost:" + port + "/predict");
        result.setMappedPort(port);
        return result;
    }

    public void healthCheck(String url)
    {
        healthCheck(url, new StringBuilder());
    }

    public void healthCheck(String url, StringBuilder log)
    {
        log.append("[HEALTH_CHECK] ").append(url).append('\n');
        long end = System.currentTimeMillis() + timeoutSeconds * 1000L;
        Exception last = null;
        while (System.currentTimeMillis() < end)
        {
            try
            {
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
                conn.setConnectTimeout(2000);
                conn.setReadTimeout(2000);
                conn.setRequestMethod("GET");
                int code = conn.getResponseCode();
                log.append("GET ").append(url).append(" -> ").append(code).append('\n');
                if (code == 200)
                {
                    return;
                }
            }
            catch (Exception e)
            {
                last = e;
                log.append("GET ").append(url).append(" failed: ").append(e.getMessage()).append('\n');
            }
            sleep(2000);
        }
        throw new DeployExecutionException("HEALTH_CHECK_FAILED",
                "Health check failed: " + url + (last != null ? "; " + last.getMessage() : ""),
                log.toString(), last);
    }

    private MiningModel requireModel(Long modelId)
    {
        MiningModel model = modelMapper.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model does not exist: " + modelId);
        }
        return model;
    }

    private MiningModelVersion requireVersion(Long modelId, Long versionId)
    {
        MiningModelVersion version = null;
        if (versionId != null)
        {
            version = versionMapper.selectMiningModelVersionById(versionId);
        }
        if (version == null)
        {
            MiningModelVersion query = new MiningModelVersion();
            query.setModelId(modelId);
            java.util.List<MiningModelVersion> versions = versionMapper.selectMiningModelVersionList(query);
            if (versions != null && !versions.isEmpty())
            {
                version = versions.get(0);
            }
        }
        if (version == null)
        {
            throw new ServiceException("Model version does not exist for model: " + modelId);
        }
        return version;
    }

    private MiningFileRecord requirePackageFile(MiningModel model, MiningModelVersion version)
    {
        Long packageFileId = version.getPackageFileId();
        if (packageFileId == null)
        {
            packageFileId = parseFileIdFromDescription(model.getDescription());
        }
        if (packageFileId == null)
        {
            throw new ServiceException("Model package file is not linked. version_id=" + version.getId());
        }
        MiningFileRecord record = fileRecordMapper.selectMiningFileRecordById(packageFileId);
        if (record == null)
        {
            throw new ServiceException("Model package file not found: " + packageFileId);
        }
        return record;
    }

    private Long parseFileIdFromDescription(String description)
    {
        if (description == null)
        {
            return null;
        }
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(\\d+)").matcher(description);
        Long last = null;
        while (matcher.find())
        {
            last = Long.valueOf(matcher.group(1));
        }
        return last;
    }

    private void unzipPackage(MiningFileRecord packageFile, Path contextDir) throws IOException
    {
        try (InputStream input = ossService.download(packageFile.getObjectKey());
             ZipInputStream zip = new ZipInputStream(input, StandardCharsets.UTF_8))
        {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null)
            {
                Path target = contextDir.resolve(entry.getName()).normalize();
                if (!target.startsWith(contextDir))
                {
                    throw new IOException("Invalid zip entry: " + entry.getName());
                }
                if (entry.isDirectory())
                {
                    Files.createDirectories(target);
                }
                else
                {
                    Files.createDirectories(target.getParent());
                    Files.copy(zip, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private void writeFastApiTemplate(Path contextDir) throws IOException
    {
        Path app = contextDir.resolve("app.py");
        if (!Files.exists(app))
        {
            Files.write(app, fastApiApp().getBytes(StandardCharsets.UTF_8));
        }
        Path requirements = contextDir.resolve("requirements.txt");
        if (!Files.exists(requirements))
        {
            Files.write(requirements, "fastapi==0.115.6\nuvicorn==0.34.0\n".getBytes(StandardCharsets.UTF_8));
        }
        Path dockerfile = contextDir.resolve("Dockerfile");
        if (!Files.exists(dockerfile))
        {
            Files.write(dockerfile, dockerfile().getBytes(StandardCharsets.UTF_8));
        }
    }

    private String fastApiApp()
    {
        return "from fastapi import FastAPI\n"
                + "from pydantic import BaseModel\n"
                + "import importlib\n\n"
                + "app = FastAPI()\n\n"
                + "@app.get('/health')\n"
                + "def health():\n"
                + "    return {'status': 'ok'}\n\n"
                + "@app.post('/predict')\n"
                + "async def predict(payload: dict):\n"
                + "    mod = importlib.import_module('predict')\n"
                + "    if not hasattr(mod, 'predict'):\n"
                + "        raise RuntimeError('predict.py must define predict(payload)')\n"
                + "    return mod.predict(payload)\n";
    }

    private String dockerfile()
    {
        return "FROM python:3.10\n"
                + "WORKDIR /app\n"
                + "COPY . /app\n"
                + "RUN pip install fastapi uvicorn scikit-learn\n"
                + "CMD [\"uvicorn\", \"app:app\", \"--host\", \"0.0.0.0\", \"--port\", \"8000\"]\n";
    }

    private void ensureDockerAvailable(StringBuilder log)
    {
        DockerCommandExecutor.CommandResult version = runCommand(log, "docker", "version");
        if (version.getExitCode() != 0)
        {
            throw dockerUnavailable(version, log);
        }
        DockerCommandExecutor.CommandResult info = runCommand(log, "docker", "info");
        if (info.getExitCode() != 0)
        {
            throw dockerUnavailable(info, log);
        }
    }

    private DeployExecutionException dockerUnavailable(DockerCommandExecutor.CommandResult result, StringBuilder log)
    {
        String reason = DOCKER_NOT_AVAILABLE + ": " + commandError(result);
        return new DeployExecutionException(DOCKER_NOT_AVAILABLE, reason, log.toString(), null);
    }

    private MiningHarborConfig requireHarborLogin(Long modelId, StringBuilder log)
    {
        MiningHarborConfig config = latestHarborConfig();
        if (config == null)
        {
            String reason = "HARBOR_AUTH_REQUIRED: Harbor login is required before build/push";
            log.append(reason).append('\n');
            updateDeployStage(modelId, "FAILED", log);
            throw new DeployExecutionException("HARBOR_AUTH_REQUIRED", reason, log.toString(), null);
        }
        log.append("[HARBOR_AUTH_SUCCESS] registry=").append(config.getRegistryUrl())
                .append(", username=").append(config.getUsername()).append('\n');
        updateDeployStage(modelId, "HARBOR_AUTH_SUCCESS", log);
        return config;
    }

    private MiningHarborConfig latestHarborConfig()
    {
        return harborConfigMapper.selectLatestSuccess();
    }

    private DockerCommandExecutor.CommandResult runRequired(StringBuilder log, String... command)
    {
        DockerCommandExecutor.CommandResult result = runCommand(log, command);
        if (result.getExitCode() != 0)
        {
            throw new DeployExecutionException("DEPLOY_FAILED", "Command failed: " + result.getCommand()
                    + "\nstderr: " + result.getStderr()
                    + "\nstdout: " + result.getStdout(), log.toString(), null);
        }
        return result;
    }

    private DockerCommandExecutor.CommandResult runCommand(StringBuilder log, String... command)
    {
        DockerCommandExecutor.CommandResult result = commandExecutor.execute(timeoutSeconds, command);
        log.append("$ ").append(result.getCommand()).append('\n');
        log.append("exitCode: ").append(result.getExitCode()).append('\n');
        if (result.getStdout() != null && !result.getStdout().isEmpty()) log.append("stdout:\n").append(result.getStdout());
        if (result.getStderr() != null && !result.getStderr().isEmpty()) log.append("stderr:\n").append(result.getStderr());
        return result;
    }

    private String commandError(DockerCommandExecutor.CommandResult command)
    {
        if (command.getStderr() != null && !command.getStderr().trim().isEmpty())
        {
            return command.getStderr().trim();
        }
        if (command.getStdout() != null && !command.getStdout().trim().isEmpty())
        {
            return command.getStdout().trim();
        }
        return "exitCode=" + command.getExitCode();
    }

    private void updateDeployStage(Long modelId, String stage, StringBuilder log)
    {
        if (modelId == null)
        {
            return;
        }
        try
        {
            MiningModelDeploy latest = deployMapper.selectByModelId(modelId);
            if (latest == null)
            {
                return;
            }
            MiningModelDeploy update = new MiningModelDeploy();
            update.setId(latest.getId());
            update.setDeployStatus(stage);
            update.setDeployLog(log.toString());
            deployMapper.updateMiningModelDeploy(update);

            MiningModel modelUpdate = new MiningModel();
            modelUpdate.setId(modelId);
            modelUpdate.setStatus(stage);
            modelUpdate.setDeployStatus(stage);
            modelMapper.updateMiningModel(modelUpdate);
        }
        catch (Exception e)
        {
            log.append("[WARN] update deploy stage failed: ").append(e.getMessage()).append('\n');
        }
    }

    private String tag(MiningModel model, MiningModelVersion version)
    {
        String versionNo = sanitize(version.getVersionNo());
        return versionNo == null || versionNo.isEmpty() ? LocalDateTime.now().format(TAG_TIME) : versionNo;
    }

    private String modelCode(MiningModel model)
    {
        return sanitize(model.getModelName() != null ? model.getModelName() : "model-" + model.getId());
    }

    private String sanitize(String value)
    {
        String v = value == null ? "v1" : value.toLowerCase().replaceAll("[^a-z0-9._-]+", "-");
        return v.replaceAll("^-+", "").replaceAll("-+$", "");
    }

    private String trimSlash(String value)
    {
        return value == null ? "" : value.replaceAll("^/+", "").replaceAll("/+$", "");
    }

    private void sleep(long ms)
    {
        try
        {
            Thread.sleep(ms);
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            throw new ServiceException("Interrupted");
        }
    }

    public static class ApiResult
    {
        private String serviceUrl;
        private String apiUrl;
        private String containerId;
        private String containerName;
        private Integer mappedPort;
        private String imageTag;
        private String deployLog;

        public String getServiceUrl() { return serviceUrl; }
        public void setServiceUrl(String serviceUrl) { this.serviceUrl = serviceUrl; }
        public String getApiUrl() { return apiUrl; }
        public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }
        public String getContainerId() { return containerId; }
        public void setContainerId(String containerId) { this.containerId = containerId; }
        public String getContainerName() { return containerName; }
        public void setContainerName(String containerName) { this.containerName = containerName; }
        public Integer getMappedPort() { return mappedPort; }
        public void setMappedPort(Integer mappedPort) { this.mappedPort = mappedPort; }
        public String getImageTag() { return imageTag; }
        public void setImageTag(String imageTag) { this.imageTag = imageTag; }
        public String getDeployLog() { return deployLog; }
        public void setDeployLog(String deployLog) { this.deployLog = deployLog; }
    }

    public static class DeployExecutionException extends RuntimeException
    {
        private final String code;
        private final String deployLog;

        public DeployExecutionException(String code, String message, String deployLog, Throwable cause)
        {
            super(message, cause);
            this.code = code;
            this.deployLog = deployLog;
        }

        public String getCode()
        {
            return code;
        }

        public String getDeployLog()
        {
            return deployLog;
        }
    }
}
