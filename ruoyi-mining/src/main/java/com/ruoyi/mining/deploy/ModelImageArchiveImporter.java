package com.ruoyi.mining.deploy;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.service.impl.DockerCommandExecutor;

@Component
public class ModelImageArchiveImporter
{
    private static final Pattern LOADED_IMAGE = Pattern.compile("Loaded image(?:s)?:\\s*(.+)");

    @Value("${mining.deploy.docker.deploy-timeout-seconds:120}")
    private Integer timeoutSeconds;

    @Autowired
    private IOssService ossService;

    @Autowired
    private DockerCommandExecutor commandExecutor;

    public ImportResult importArchive(MiningFileRecord archive)
    {
        Path tempFile = null;
        try
        {
            String suffix = archive.getOriginalName() != null && archive.getOriginalName().toLowerCase().endsWith(".tar.gz")
                    ? ".tar.gz" : archive.getOriginalName() != null && archive.getOriginalName().toLowerCase().endsWith(".tgz")
                    ? ".tgz" : ".tar";
            tempFile = Files.createTempFile("mining-model-image-", suffix);
            try (InputStream input = ossService.download(archive.getObjectKey()))
            {
                Files.copy(input, tempFile, StandardCopyOption.REPLACE_EXISTING);
            }

            DockerCommandExecutor.CommandResult load = commandExecutor.execute(
                    Math.max(timeoutSeconds, 300), "docker", "load", "-i", tempFile.toString());
            if (load.getExitCode() != 0)
            {
                throw new ServiceException("镜像导入失败: " + commandError(load));
            }

            String imageRef = parseImageRef(load.getStdout());
            DockerCommandExecutor.CommandResult inspect = commandExecutor.execute(
                    timeoutSeconds, "docker", "image", "inspect", "-f",
                    "{{.Id}}", imageRef);
            if (inspect.getExitCode() != 0)
            {
                throw new ServiceException("镜像信息读取失败: " + commandError(inspect));
            }

            ImportResult result = new ImportResult();
            result.setImageRef(imageRef);
            result.setImageId(inspect.getStdout() == null ? "" : inspect.getStdout().trim());
            result.setImportLog("$ " + load.getCommand() + "\n" + load.getStdout());
            return result;
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("镜像归档处理失败: " + e.getMessage());
        }
        finally
        {
            if (tempFile != null)
            {
                try { Files.deleteIfExists(tempFile); } catch (Exception ignored) {}
            }
        }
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
            throw new ServiceException("镜像归档必须包含带名称和 Tag 的镜像");
        }
        return imageRef;
    }

    private String commandError(DockerCommandExecutor.CommandResult command)
    {
        if (command.getStderr() != null && !command.getStderr().trim().isEmpty())
        {
            return command.getStderr().trim();
        }
        return command.getStdout() == null ? "unknown error" : command.getStdout().trim();
    }

    public static class ImportResult
    {
        private String imageRef;
        private String imageId;
        private String importLog;

        public String getImageRef() { return imageRef; }
        public void setImageRef(String imageRef) { this.imageRef = imageRef; }
        public String getImageId() { return imageId; }
        public void setImageId(String imageId) { this.imageId = imageId; }
        public String getImportLog() { return importLog; }
        public void setImportLog(String importLog) { this.importLog = importLog; }
    }
}
