package com.ruoyi.mining.deploy;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.service.impl.DockerCommandExecutor;

@Component
public class ModelImageArchiveValidator
{
    private static final Pattern LOADED_IMAGE = Pattern.compile("Loaded image(?:s)?:\\s*(.+)");

    @Value("${mining.deploy.docker.deploy-timeout-seconds:120}")
    private Integer timeoutSeconds;

    @Autowired
    private DockerCommandExecutor commandExecutor;

    public ValidationResult validate(MultipartFile file, Integer configuredPort)
    {
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("请选择镜像压缩包");
        }
        Path tempFile = null;
        try
        {
            tempFile = Files.createTempFile("mining-model-image-validate-", suffix(file.getOriginalFilename()));
            try (InputStream input = file.getInputStream())
            {
                Files.copy(input, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }

            DockerCommandExecutor.CommandResult load = commandExecutor.execute(
                    Math.max(timeoutSeconds == null ? 120 : timeoutSeconds, 300),
                    "docker", "load", "-i", tempFile.toString());
            if (load.getExitCode() != 0)
            {
                throw new ServiceException("镜像包导入失败：" + commandError(load));
            }

            String imageRef = parseImageRef(load.getStdout());
            DockerCommandExecutor.CommandResult inspect = commandExecutor.execute(
                    timeoutSeconds == null ? 120 : timeoutSeconds,
                    "docker", "image", "inspect", imageRef);
            if (inspect.getExitCode() != 0)
            {
                throw new ServiceException("镜像信息读取失败：" + commandError(inspect));
            }

            return inspectServingImage(imageRef, inspect.getStdout(), configuredPort);
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("镜像包校验失败：" + e.getMessage());
        }
        finally
        {
            if (tempFile != null)
            {
                try { Files.deleteIfExists(tempFile); } catch (Exception ignored) {}
            }
        }
    }

    ValidationResult inspectServingImage(String imageRef, String inspectJson, Integer configuredPort)
    {
        JSONArray images = JSON.parseArray(inspectJson);
        if (images == null || images.isEmpty())
        {
            throw new ServiceException("镜像信息为空");
        }
        JSONObject image = images.getJSONObject(0);
        JSONObject config = image.getJSONObject("Config");
        if (config == null)
        {
            throw new ServiceException("镜像缺少运行配置");
        }

        ValidationResult result = new ValidationResult();
        result.setValid(true);
        result.setImageRef(imageRef);
        result.setImageId(image.getString("Id"));
        result.setCmd(commandText(config.getJSONArray("Cmd")));
        result.setEntrypoint(commandText(config.getJSONArray("Entrypoint")));
        result.setExposedPorts(portKeys(config.getJSONObject("ExposedPorts")));
        result.setHealthcheck(config.getJSONObject("Healthcheck") != null);

        List<String> reasons = new ArrayList<>();
        if (isInteractiveCommand(result.getEntrypoint(), result.getCmd()))
        {
            reasons.add("镜像默认启动命令为 "
                    + firstNonEmpty(result.getEntrypoint(), result.getCmd())
                    + "，容器启动后通常会直接退出，不能作为模型服务部署");
        }
        if (result.getExposedPorts().isEmpty() && (configuredPort == null || configuredPort <= 0))
        {
            reasons.add("镜像未声明服务端口，且上传表单未提供有效容器端口");
        }
        if (!result.isHealthcheck())
        {
            result.getWarnings().add("镜像未声明 Docker Healthcheck，平台将使用上传表单中的健康检查路径进行检测");
        }

        if (!reasons.isEmpty())
        {
            result.setValid(false);
            result.setRejectReason(String.join("；", reasons));
        }
        return result;
    }

    private String parseImageRef(String stdout)
    {
        String value = stdout == null ? "" : stdout;
        Matcher matcher = LOADED_IMAGE.matcher(value);
        String imageRef = null;
        while (matcher.find())
        {
            imageRef = matcher.group(1).trim();
        }
        if (imageRef == null || imageRef.isEmpty() || imageRef.startsWith("sha256:"))
        {
            throw new ServiceException("镜像包必须包含带名称和 Tag 的镜像");
        }
        return imageRef;
    }

    private boolean isInteractiveCommand(String entrypoint, String cmd)
    {
        String command = firstNonEmpty(entrypoint, cmd).trim().toLowerCase();
        return "/bin/bash".equals(command) || "bash".equals(command)
                || "/bin/sh".equals(command) || "sh".equals(command)
                || "python".equals(command) || "python3".equals(command);
    }

    private String commandText(JSONArray command)
    {
        if (command == null || command.isEmpty())
        {
            return "";
        }
        List<String> parts = new ArrayList<>();
        for (int i = 0; i < command.size(); i++)
        {
            parts.add(command.getString(i));
        }
        return String.join(" ", parts);
    }

    private List<String> portKeys(JSONObject exposedPorts)
    {
        List<String> ports = new ArrayList<>();
        if (exposedPorts != null)
        {
            ports.addAll(exposedPorts.keySet());
        }
        return ports;
    }

    private String firstNonEmpty(String first, String second)
    {
        return first != null && !first.isEmpty() ? first : (second == null ? "" : second);
    }

    private String suffix(String name)
    {
        String lower = name == null ? "" : name.toLowerCase();
        if (lower.endsWith(".tar.gz"))
        {
            return ".tar.gz";
        }
        if (lower.endsWith(".tgz"))
        {
            return ".tgz";
        }
        return ".tar";
    }

    private String commandError(DockerCommandExecutor.CommandResult command)
    {
        String stderr = command.getStderr() == null ? "" : command.getStderr().trim();
        if (!stderr.isEmpty())
        {
            return stderr;
        }
        String stdout = command.getStdout() == null ? "" : command.getStdout().trim();
        return stdout.isEmpty() ? "exitCode=" + command.getExitCode() : stdout;
    }

    public static class ValidationResult
    {
        private boolean valid;
        private String imageRef;
        private String imageId;
        private String entrypoint;
        private String cmd;
        private List<String> exposedPorts = new ArrayList<>();
        private boolean healthcheck;
        private String rejectReason;
        private List<String> warnings = new ArrayList<>();

        public boolean isValid() { return valid; }
        public void setValid(boolean valid) { this.valid = valid; }
        public String getImageRef() { return imageRef; }
        public void setImageRef(String imageRef) { this.imageRef = imageRef; }
        public String getImageId() { return imageId; }
        public void setImageId(String imageId) { this.imageId = imageId; }
        public String getEntrypoint() { return entrypoint; }
        public void setEntrypoint(String entrypoint) { this.entrypoint = entrypoint; }
        public String getCmd() { return cmd; }
        public void setCmd(String cmd) { this.cmd = cmd; }
        public List<String> getExposedPorts() { return exposedPorts; }
        public void setExposedPorts(List<String> exposedPorts) { this.exposedPorts = exposedPorts; }
        public boolean isHealthcheck() { return healthcheck; }
        public void setHealthcheck(boolean healthcheck) { this.healthcheck = healthcheck; }
        public String getRejectReason() { return rejectReason; }
        public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
        public List<String> getWarnings() { return warnings; }
        public void setWarnings(List<String> warnings) { this.warnings = warnings; }
    }
}
