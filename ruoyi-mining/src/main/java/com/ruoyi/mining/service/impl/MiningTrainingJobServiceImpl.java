package com.ruoyi.mining.service.impl;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import org.apache.commons.io.FilenameUtils;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.mining.config.StorageProperties;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningDatasetVersion;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.domain.MiningTaskLog;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;
import com.ruoyi.mining.domain.MiningTrainingJob;
import com.ruoyi.mining.mapper.MiningDatasetVersionMapper;
import com.ruoyi.mining.mapper.MiningFileRecordMapper;
import com.ruoyi.mining.mapper.MiningTrainingAlgorithmMapper;
import com.ruoyi.mining.mapper.MiningTrainingJobMapper;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.IMiningTaskService;
import com.ruoyi.mining.service.IMiningTrainingJobService;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.training.TrainingImageEnsureService;
import com.ruoyi.mining.training.TrainingProcessRegistry;
import com.ruoyi.mining.training.dataset.PreparedDataset;
import com.ruoyi.mining.training.dataset.TrainingDatasetPreparationService;
import com.ruoyi.mining.training.manifest.AlgorithmManifest;

@Service
public class MiningTrainingJobServiceImpl implements IMiningTrainingJobService
{
    private static final DateTimeFormatter JOB_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter DATE_PATH_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd");
    private static final DateTimeFormatter DISPLAY_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final long DEFAULT_TIMEOUT_MINUTES = 720L;
    private static final int HEARTBEAT_TIMEOUT_MINUTES = 10;
    private static final String DEFAULT_ENTRYPOINT = "python train.py";
    private static final String DEFAULT_PYTHON_COMMAND = "python";
    private static final Pattern YOLO_EPOCH_PATTERN = Pattern.compile("\\b(\\d+)\\s*/\\s*(\\d+)\\b");
    private static final int RESOURCE_TREE_NODE_LIMIT = 500;
    private static final String LOCAL_RESOURCE_AVAILABLE = "AVAILABLE";
    private static final String LOCAL_RESOURCE_MISSING = "MISSING";
    private static final String LOCAL_RESOURCE_CLEANED = "CLEANED";
    private static final String LOCAL_RESOURCE_UNKNOWN = "UNKNOWN";
    private static final String LOCAL_RESOURCE_RUNNING = "RUNNING";
    private static final String CONTAINER_WORKSPACE = "/workspace";
    private static final String CONTAINER_SNAPSHOT_FILE = "container-snapshot.json";

    @Value("${platform.script.python-command:python}")
    private String pythonCommand;

    @Value("${mining.training.container.shm-size:2g}")
    private String trainingContainerShmSize;

    @Value("${mining.training.container.default-memory:8g}")
    private String trainingDefaultMemoryLimit;

    @Value("${mining.training.container.min-memory:4g}")
    private String trainingMinMemoryLimit;

    @Value("${mining.training.defaults.batch:4}")
    private Integer trainingDefaultBatch;

    @Value("${mining.training.defaults.workers:0}")
    private Integer trainingDefaultWorkers;

    @Value("${mining.training.defaults.max-batch:8}")
    private Integer trainingMaxBatch;

    @Value("${mining.training.defaults.max-workers:0}")
    private Integer trainingMaxWorkers;

    @Autowired
    private MiningTrainingJobMapper jobMapper;

    @Autowired
    private MiningTrainingAlgorithmMapper algorithmMapper;

    @Autowired
    private MiningDatasetVersionMapper datasetVersionMapper;

    @Autowired
    private MiningFileRecordMapper fileRecordMapper;

    @Autowired
    private IMiningTaskService taskService;

    @Autowired
    private IMiningTaskLogService taskLogService;

    @Autowired
    private IOssService ossService;

    @Autowired
    private StorageProperties storageProperties;

    @Autowired
    private TrainingDatasetPreparationService datasetPreparationService;

    @Autowired
    private TrainingProcessRegistry processRegistry;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    @Autowired
    private TrainingImageEnsureService trainingImageEnsureService;

    @Override
    public MiningTrainingJob selectMiningTrainingJobById(Long id)
    {
        return jobMapper.selectMiningTrainingJobById(id);
    }

    @Override
    public List<MiningTrainingJob> selectMiningTrainingJobList(MiningTrainingJob job)
    {
        return jobMapper.selectMiningTrainingJobList(job);
    }

    @Override
    public MiningTrainingJob createTrainingJob(MiningTrainingJob job, String createBy)
    {
        MiningTrainingAlgorithm algorithm = algorithmMapper.selectMiningTrainingAlgorithmById(job.getAlgorithmId());
        if (algorithm == null || "DELETED".equals(algorithm.getStatus()))
        {
            throw new ServiceException("Training algorithm does not exist");
        }
        if (!"ENABLED".equals(algorithm.getStatus()))
        {
            throw new ServiceException("Training algorithm is not enabled");
        }

        MiningDatasetVersion version = datasetVersionMapper.selectMiningDatasetVersionById(job.getDatasetVersionId());
        if (version == null)
        {
            throw new ServiceException("Dataset version does not exist");
        }
        if (job.getDatasetId() == null)
        {
            job.setDatasetId(version.getDatasetId());
        }
        if (!version.getDatasetId().equals(job.getDatasetId()))
        {
            throw new ServiceException("Dataset version does not match dataset");
        }
        if (StringUtils.isEmpty(job.getParamsJson()))
        {
            job.setParamsJson(StringUtils.isEmpty(algorithm.getDefaultParamsJson()) ? "{}" : algorithm.getDefaultParamsJson());
        }
        normalizeResourceConfig(job);
        job.setJobNo(generateJobNo());
        job.setStatus(MiningConstants.STATUS_PENDING);
        job.setStage("PENDING");
        job.setProgress(0);
        job.setCreateBy(createBy);
        jobMapper.insertMiningTrainingJob(job);

        MiningTask task = taskService.createTask(MiningConstants.TASK_TRAINING_JOB_RUN, "TRAINING_JOB", job.getId(), createBy);
        MiningTrainingJob update = new MiningTrainingJob();
        update.setId(job.getId());
        update.setTaskId(task.getId());
        update.setStatus(MiningConstants.STATUS_QUEUED);
        update.setStage("QUEUED");
        update.setProgress(5);
        jobMapper.updateMiningTrainingJob(update);
        taskService.enqueueTask(task.getId());
        return jobMapper.selectMiningTrainingJobById(job.getId());
    }

    @Override
    public int updateMiningTrainingJob(MiningTrainingJob job)
    {
        return jobMapper.updateMiningTrainingJob(job);
    }

    @Override
    public List<MiningTaskLog> selectJobLogs(Long id)
    {
        MiningTrainingJob job = jobMapper.selectMiningTrainingJobById(id);
        if (job == null || job.getTaskId() == null)
        {
            return java.util.Collections.emptyList();
        }
        return taskLogService.selectLogsByTaskId(job.getTaskId());
    }

    @Override
    public MiningTrainingJob restartTrainingJob(Long id, String createBy)
    {
        MiningTrainingJob old = jobMapper.selectMiningTrainingJobById(id);
        if (old == null)
        {
            throw new ServiceException("Training job does not exist");
        }
        MiningTrainingJob next = new MiningTrainingJob();
        next.setAlgorithmId(old.getAlgorithmId());
        next.setDatasetId(old.getDatasetId());
        next.setDatasetVersionId(old.getDatasetVersionId());
        next.setParamsJson(old.getParamsJson());
        next.setCpuLimit(old.getCpuLimit());
        next.setMemoryLimit(old.getMemoryLimit());
        next.setGpuCount(old.getGpuCount());
        next.setGpuDeviceIds(old.getGpuDeviceIds());
        next.setTimeoutMinutes(old.getTimeoutMinutes());
        next.setRemark("Restarted from " + old.getJobNo());
        return createTrainingJob(next, createBy);
    }

    @Override
    public int cancelTrainingJob(Long id, String updateBy)
    {
        MiningTrainingJob job = jobMapper.selectMiningTrainingJobById(id);
        if (job == null)
        {
            throw new ServiceException("Training job does not exist");
        }
        if (isTerminal(job.getStatus()))
        {
            throw new ServiceException("Training job is already finished");
        }

        boolean killed = processRegistry.cancel(id);
        String containerName = processRegistry.getContainerName(id);
        boolean dockerContainerRemoved = false;
        if (!StringUtils.isEmpty(containerName))
        {
            DockerCommandExecutor.CommandResult removed = dockerCommandExecutor.execute(30, "docker", "rm", "-f", containerName);
            dockerContainerRemoved = removed.getExitCode() == 0;
        }
        MiningTrainingJob update = new MiningTrainingJob();
        update.setId(id);
        update.setStatus(MiningConstants.STATUS_CANCELLED);
        update.setStage("CANCELLED");
        update.setFailReason((killed || dockerContainerRemoved) ? "Cancelled by user" : "Cancelled before process started or process is not alive");
        update.setFinishedTime(new Date());
        update.setUpdateBy(updateBy);
        int rows = jobMapper.updateMiningTrainingJob(update);

        if (job.getTaskId() != null)
        {
            MiningTask task = new MiningTask();
            task.setId(job.getTaskId());
            task.setStatus(MiningConstants.STATUS_CANCELLED);
            task.setFailReason(update.getFailReason());
            task.setFinishedTime(new Date());
            taskService.updateMiningTask(task);
            taskLogService.log(job.getTaskId(), "WARN", update.getFailReason());
        }
        return rows;
    }

    @Override
    public Map<String, Object> selectJobResources(Long id)
    {
        MiningTrainingJob job = jobMapper.selectMiningTrainingJobById(id);
        if (job == null)
        {
            throw new ServiceException("Training job does not exist");
        }
        return buildResourceView(job);
    }

    @Override
    public Map<String, Object> listContainerFiles(Long id, String path)
    {
        MiningTrainingJob job = jobMapper.selectMiningTrainingJobById(id);
        if (job == null)
        {
            throw new ServiceException("Training job does not exist");
        }
        String containerName = trainingContainerName(id);
        String requestPath = normalizeContainerPath(path);
        DockerCommandExecutor.CommandResult status = dockerCommandExecutor.execute(10,
                "docker", "inspect", "--format", "{{.State.Status}}", containerName);
        if (status.getExitCode() != 0)
        {
            throw new ServiceException("Training container does not exist: " + containerName);
        }
        String statusText = status.getStdout() == null ? "" : status.getStdout().trim();
        if ("running".equals(statusText))
        {
            return listRunningContainerFiles(containerName, requestPath);
        }
        return listExportedContainerFiles(containerName, requestPath);
    }

    private Map<String, Object> listRunningContainerFiles(String containerName, String requestPath)
    {
        DockerCommandExecutor.CommandResult pathType = dockerCommandExecutor.execute(10,
                "docker", "exec", containerName, "stat", "-c", "%F", requestPath);
        if (pathType.getExitCode() != 0)
        {
            String error = commandError(pathType);
            if (isMissingContainerFileTool(error))
            {
                throw new ServiceException("Container lacks stat/find command, cannot browse files");
            }
            throw new ServiceException("Container path does not exist: " + requestPath);
        }
        String typeText = pathType.getStdout() == null ? "" : pathType.getStdout().trim().toLowerCase(Locale.ROOT);
        if (!typeText.contains("directory"))
        {
            throw new ServiceException("Container path is not a directory: " + requestPath);
        }
        DockerCommandExecutor.CommandResult find = dockerCommandExecutor.execute(15,
                "docker", "exec", containerName, "find", requestPath, "-mindepth", "1", "-maxdepth", "1");
        if (find.getExitCode() != 0)
        {
            String error = commandError(find);
            if (isMissingContainerFileTool(error))
            {
                throw new ServiceException("Container lacks stat/find command, cannot browse files");
            }
            throw new ServiceException("Container file scan failed: " + error);
        }
        List<Map<String, Object>> children = new ArrayList<>();
        boolean truncated = false;
        String stdout = find.getStdout() == null ? "" : find.getStdout();
        for (String childPath : stdout.split("\\R"))
        {
            if (childPath == null || childPath.isEmpty())
            {
                continue;
            }
            if (children.size() >= RESOURCE_TREE_NODE_LIMIT)
            {
                truncated = true;
                break;
            }
            DockerCommandExecutor.CommandResult childStat = dockerCommandExecutor.execute(10,
                    "docker", "exec", containerName, "stat", "-c", "%F\\t%s", childPath);
            if (childStat.getExitCode() != 0)
            {
                continue;
            }
            String statText = childStat.getStdout() == null ? "" : childStat.getStdout().trim();
            String[] statParts = statText.split("\\t", -1);
            String childType = statParts.length > 0 ? statParts[0].toLowerCase(Locale.ROOT) : "";
            boolean directory = childType.contains("directory");
            Map<String, Object> child = new LinkedHashMap<>();
            child.put("name", containerFileName(childPath));
            child.put("path", childPath);
            child.put("type", directory ? "DIR" : "FILE");
            child.put("size", directory ? 0L : (statParts.length > 1 ? parseLong(statParts[1]) : 0L));
            child.put("leaf", !directory);
            child.put("containerName", containerName);
            children.add(child);
        }
        return containerFileResult(containerName, requestPath, children, truncated);
    }

    private Map<String, Object> listExportedContainerFiles(String containerName, String requestPath)
    {
        Process process = null;
        ExecutorService stderrExecutor = Executors.newSingleThreadExecutor();
        Future<String> stderrFuture = null;
        try
        {
            ProcessBuilder builder = new ProcessBuilder("docker", "export", containerName);
            builder.environment().put("DOCKER_CONFIG", dockerCommandExecutor.dockerConfigPath().toString());
            process = builder.start();
            Process runningProcess = process;
            stderrFuture = stderrExecutor.submit(() -> readText(runningProcess.getErrorStream()));
            TarDirectoryScan scan = scanExportedContainerDirectory(process.getInputStream(), requestPath, containerName);
            boolean exited = process.waitFor(90, TimeUnit.SECONDS);
            if (!exited)
            {
                process.destroyForcibly();
                throw new ServiceException("Container export timed out");
            }
            String stderr = stderrFuture.get(5, TimeUnit.SECONDS);
            if (process.exitValue() != 0)
            {
                throw new ServiceException("Container export failed: " + stderr);
            }
            if (!scan.exists)
            {
                throw new ServiceException("Container path does not exist: " + requestPath);
            }
            if (scan.file)
            {
                throw new ServiceException("Container path is not a directory: " + requestPath);
            }
            return containerFileResult(containerName, requestPath, new ArrayList<>(scan.children.values()), scan.truncated);
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            if (process != null && process.isAlive())
            {
                process.destroyForcibly();
            }
            throw new ServiceException("Container file scan failed: " + e.getMessage());
        }
        finally
        {
            stderrExecutor.shutdownNow();
        }
    }

    private TarDirectoryScan scanExportedContainerDirectory(InputStream stream, String requestPath,
            String containerName) throws Exception
    {
        TarDirectoryScan scan = new TarDirectoryScan();
        String requested = "/".equals(requestPath) ? "" : requestPath.substring(1);
        scan.exists = requested.isEmpty();
        byte[] header;
        while ((header = readTarHeader(stream)) != null)
        {
            String rawName = tarText(header, 0, 100);
            String prefix = tarText(header, 345, 155);
            String name = normalizeTarName(prefix.isEmpty() ? rawName : prefix + "/" + rawName);
            long size = tarSize(header, 124, 12);
            char type = (char) header[156];
            boolean entryDirectory = type == '5' || name.endsWith("/");
            String cleanName = name.endsWith("/") && name.length() > 1 ? name.substring(0, name.length() - 1) : name;
            if (!cleanName.isEmpty())
            {
                addTarEntry(scan, requested, cleanName, entryDirectory, size, containerName);
            }
            skipFully(stream, paddedTarSize(size));
        }
        return scan;
    }

    private void addTarEntry(TarDirectoryScan scan, String requested, String entryName,
            boolean entryDirectory, long size, String containerName)
    {
        String childRelative;
        if (requested.isEmpty())
        {
            childRelative = entryName;
        }
        else if (entryName.equals(requested))
        {
            scan.exists = true;
            scan.file = !entryDirectory;
            return;
        }
        else if (entryName.startsWith(requested + "/"))
        {
            scan.exists = true;
            scan.file = false;
            childRelative = entryName.substring(requested.length() + 1);
        }
        else
        {
            return;
        }
        if (childRelative.isEmpty())
        {
            return;
        }
        int slash = childRelative.indexOf('/');
        String childName = slash >= 0 ? childRelative.substring(0, slash) : childRelative;
        if (childName.isEmpty())
        {
            return;
        }
        boolean directory = slash >= 0 || entryDirectory;
        String basePath = requested.isEmpty() ? "" : "/" + requested;
        String childPath = basePath + "/" + childName;
        Map<String, Object> child = scan.children.get(childPath);
        if (child == null)
        {
            if (scan.children.size() >= RESOURCE_TREE_NODE_LIMIT)
            {
                scan.truncated = true;
                return;
            }
            child = new LinkedHashMap<>();
            child.put("name", childName);
            child.put("path", childPath);
            child.put("type", directory ? "DIR" : "FILE");
            child.put("size", directory ? 0L : size);
            child.put("leaf", !directory);
            child.put("containerName", containerName);
            scan.children.put(childPath, child);
            return;
        }
        if (directory)
        {
            child.put("type", "DIR");
            child.put("size", 0L);
            child.put("leaf", false);
        }
    }

    private Map<String, Object> containerFileResult(String containerName, String path,
            List<Map<String, Object>> children, boolean truncated)
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("containerName", containerName);
        result.put("path", path);
        result.put("children", children);
        result.put("truncated", truncated);
        return result;
    }

    private String normalizeContainerPath(String path)
    {
        String value = path == null || path.trim().isEmpty() ? "/" : path.trim();
        if (!value.startsWith("/") || value.startsWith("//") || value.contains("\r") || value.contains("\n"))
        {
            throw new ServiceException("Container path must be an absolute path");
        }
        return value.length() > 1 && value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private boolean isMissingContainerFileTool(String error)
    {
        String text = error == null ? "" : error.toLowerCase(Locale.ROOT);
        return text.contains("executable file not found")
                || text.contains("stat: not found")
                || text.contains("find: not found");
    }

    private String containerFileName(String path)
    {
        if (path == null || path.isEmpty() || "/".equals(path))
        {
            return "/";
        }
        String value = path.endsWith("/") && path.length() > 1 ? path.substring(0, path.length() - 1) : path;
        int slash = value.lastIndexOf('/');
        return slash >= 0 ? value.substring(slash + 1) : value;
    }

    private Long parseLong(String value)
    {
        try
        {
            return Long.valueOf(value == null ? "0" : value.trim());
        }
        catch (Exception e)
        {
            return 0L;
        }
    }

    private byte[] readTarHeader(InputStream stream) throws Exception
    {
        byte[] header = new byte[512];
        int offset = 0;
        while (offset < header.length)
        {
            int read = stream.read(header, offset, header.length - offset);
            if (read < 0)
            {
                return offset == 0 ? null : header;
            }
            offset += read;
        }
        for (byte item : header)
        {
            if (item != 0)
            {
                return header;
            }
        }
        return null;
    }

    private String tarText(byte[] header, int offset, int length)
    {
        int end = offset;
        int max = offset + length;
        while (end < max && header[end] != 0)
        {
            end++;
        }
        return new String(header, offset, end - offset, StandardCharsets.UTF_8).trim();
    }

    private long tarSize(byte[] header, int offset, int length)
    {
        String text = tarText(header, offset, length).trim();
        if (text.isEmpty())
        {
            return 0L;
        }
        try
        {
            return Long.parseLong(text.replaceAll("[^0-7]", ""), 8);
        }
        catch (Exception e)
        {
            return 0L;
        }
    }

    private String normalizeTarName(String name)
    {
        String value = name == null ? "" : name.replace('\\', '/');
        while (value.startsWith("./"))
        {
            value = value.substring(2);
        }
        while (value.startsWith("/"))
        {
            value = value.substring(1);
        }
        return value;
    }

    private long paddedTarSize(long size)
    {
        return size <= 0 ? 0 : ((size + 511) / 512) * 512;
    }

    private void skipFully(InputStream stream, long size) throws Exception
    {
        long remaining = size;
        byte[] buffer = new byte[8192];
        while (remaining > 0)
        {
            int read = stream.read(buffer, 0, (int) Math.min(buffer.length, remaining));
            if (read < 0)
            {
                return;
            }
            remaining -= read;
        }
    }

    private String readText(InputStream stream) throws IOException
    {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                text.append(line).append('\n');
            }
        }
        return text.toString();
    }

    private static class TarDirectoryScan
    {
        private boolean exists;
        private boolean file;
        private boolean truncated;
        private final Map<String, Map<String, Object>> children = new LinkedHashMap<>();
    }
    @Override
    public Map<String, Object> uploadTrainingArtifact(Long id, boolean force, String updateBy)
    {
        MiningTrainingJob job = jobMapper.selectMiningTrainingJobById(id);
        if (job == null)
        {
            throw new ServiceException("Training job does not exist");
        }
        if (!MiningConstants.STATUS_SUCCESS.equals(job.getStatus()))
        {
            throw new ServiceException("Only successful training jobs can upload artifacts");
        }
        if (job.getArtifactFileId() != null && !force)
        {
            MiningFileRecord existing = fileRecordMapper.selectMiningFileRecordById(job.getArtifactFileId());
            if (existing != null)
            {
                return buildArtifactUploadResult(existing, false);
            }
        }
        if (LOCAL_RESOURCE_CLEANED.equals(job.getLocalResourceStatus()))
        {
            throw new ServiceException("Training workspace has been cleaned. Please retrain or restore resources before uploading artifacts.");
        }
        try
        {
            Path workDir = resolveWorkDir(job);
            Path outputDir = workDir == null ? null : workDir.resolve("output");
            if (outputDir == null || !Files.isDirectory(outputDir))
            {
                throw new ServiceException("Training output directory is not available. Please retrain or restore resources before uploading artifacts.");
            }
            Long artifactFileId = uploadOutputZip(outputDir, id);
            MiningFileRecord artifact = fileRecordMapper.selectMiningFileRecordById(artifactFileId);
            MiningTrainingJob update = new MiningTrainingJob();
            update.setId(id);
            update.setArtifactFileId(artifactFileId);
            update.setOutputSummary(buildArtifactOutputSummary(job.getOutputSummary(), outputDir, artifact));
            update.setLocalResourceStatus(LOCAL_RESOURCE_AVAILABLE);
            update.setLocalResourceSize(calculateDirectorySize(workDir));
            update.setLocalResourceFileCount(countDirectoryFiles(workDir));
            update.setUpdateBy(updateBy);
            jobMapper.updateMiningTrainingJob(update);
            if (job.getTaskId() != null)
            {
                taskLogService.log(job.getTaskId(), "INFO", "Training artifact uploaded to MinIO: fileId=" + artifactFileId);
            }
            return buildArtifactUploadResult(artifact, true);
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("Training artifact upload failed: " + e.getMessage());
        }
    }
    @Override
    public int cleanupTrainingJob(Long id, String updateBy)
    {
        MiningTrainingJob job = jobMapper.selectMiningTrainingJobById(id);
        if (job == null)
        {
            throw new ServiceException("Training job does not exist");
        }
        if (!isTerminal(job.getStatus()))
        {
            throw new ServiceException("Please cancel the running training job before cleanup");
        }
        try
        {
            Path workDir = resolveWorkDir(job);
            boolean cleaned = workDir != null && processRegistry.cleanup(id, workDir);
            String cleanupMessage = cleaned ? "Training workspace cleaned" : "No local training workspace found to clean";
            if (job.getTaskId() != null)
            {
                taskLogService.log(job.getTaskId(), "INFO", cleanupMessage);
            }
            MiningTrainingJob update = new MiningTrainingJob();
            update.setId(id);
            update.setUpdateBy(updateBy);
            update.setLocalResourceStatus(cleaned ? LOCAL_RESOURCE_CLEANED : LOCAL_RESOURCE_MISSING);
            update.setLocalResourceSize(0L);
            update.setLocalResourceFileCount(0);
            update.setCleanedTime(new Date());
            update.setOutputSummary(buildCleanupOutputSummary(job.getOutputSummary(), cleaned, cleanupMessage));
            update.setRemark(cleanupMessage);
            return jobMapper.updateMiningTrainingJob(update);
        }
        catch (Exception e)
        {
            throw new ServiceException("Training cleanup failed: " + e.getMessage());
        }
    }

    @Override
    public int deleteTrainingJob(Long id, String updateBy)
    {
        MiningTrainingJob job = jobMapper.selectMiningTrainingJobById(id);
        if (job == null)
        {
            throw new ServiceException("Training job does not exist");
        }
        if (!isTerminal(job.getStatus()))
        {
            throw new ServiceException("Please cancel the running training job before deleting the record");
        }
        try
        {
            processRegistry.cleanup(id);
        }
        catch (Exception e)
        {
            if (job.getTaskId() != null)
            {
                taskLogService.log(job.getTaskId(), "WARN", "Training workspace cleanup skipped during delete: " + e.getMessage());
            }
        }
        removeTrainingContainerQuietly(id, job.getTaskId());
        if (job.getTaskId() != null)
        {
            taskLogService.log(job.getTaskId(), "INFO", "Training job record deleted by " + updateBy);
        }
        return jobMapper.deleteMiningTrainingJobById(id);
    }

    @Override
    @Scheduled(fixedDelay = 60000)
    public void recoverStaleRunningJobs()
    {
        List<MiningTrainingJob> staleJobs = jobMapper.selectStaleRunningTrainingJobs(HEARTBEAT_TIMEOUT_MINUTES);
        if (staleJobs == null || staleJobs.isEmpty())
        {
            return;
        }
        for (MiningTrainingJob job : staleJobs)
        {
            String reason = "Training heartbeat timeout: no log output for "
                    + HEARTBEAT_TIMEOUT_MINUTES + " minutes";
            processRegistry.cancel(job.getId());
            timeoutJob(job.getId(), reason);
            if (job.getTaskId() != null)
            {
                MiningTask task = new MiningTask();
                task.setId(job.getTaskId());
                task.setStatus(MiningConstants.STATUS_TIMEOUT);
                task.setFailReason(reason);
                task.setFinishedTime(new Date());
                taskService.updateMiningTask(task);
                taskLogService.log(job.getTaskId(), "ERROR", reason);
            }
        }
    }

    @Override
    public void runTrainingJob(Long taskId, Long jobId)
    {
        MiningTrainingJob job = jobMapper.selectMiningTrainingJobById(jobId);
        if (job == null)
        {
            throw new ServiceException("Training job does not exist");
        }
        if (MiningConstants.STATUS_CANCELLED.equals(job.getStatus()))
        {
            taskLogService.log(taskId, "INFO", "Training job was cancelled before worker started");
            return;
        }
        MiningTrainingAlgorithm algorithm = algorithmMapper.selectMiningTrainingAlgorithmById(job.getAlgorithmId());
        MiningDatasetVersion datasetVersion = datasetVersionMapper.selectMiningDatasetVersionById(job.getDatasetVersionId());
        if (algorithm == null || datasetVersion == null)
        {
            throw new ServiceException("Algorithm or dataset version does not exist");
        }

        Path workDir = null;
        Path trainLog = null;
        try
        {
            updateStage(jobId, MiningConstants.STATUS_RUNNING, "PREPARE_WORKSPACE", 10, null);
            taskLogService.log(taskId, "INFO", "Preparing training workspace");
            workDir = Files.createTempDirectory("mining-training-" + jobId + "-");
            processRegistry.registerWorkDir(jobId, workDir);
            MiningTrainingJob workDirUpdate = new MiningTrainingJob();
            workDirUpdate.setId(jobId);
            workDirUpdate.setLocalWorkDir(workDir.toAbsolutePath().normalize().toString());
            workDirUpdate.setLocalResourceStatus(LOCAL_RESOURCE_RUNNING);
            jobMapper.updateMiningTrainingJob(workDirUpdate);
            Path algorithmDir = workDir.resolve("algorithm");
            Path dataDir = workDir.resolve("data");
            Path outputDir = workDir.resolve("output");
            Files.createDirectories(algorithmDir);
            Files.createDirectories(dataDir);
            Files.createDirectories(outputDir);
            trainLog = outputDir.resolve("train.log");

            if (algorithm.getPackageFileId() == null)
            {
                throw new ServiceException("Training algorithm package is missing");
            }
            unpackFileRecord(algorithm.getPackageFileId(), algorithmDir, true);

            updateStage(jobId, MiningConstants.STATUS_RUNNING, "BUILD_IMAGE", 20, null);
            taskLogService.log(taskId, "INFO", "Ensuring training image before container training");
            algorithm = trainingImageEnsureService.ensureReady(algorithm.getId(), "training-worker",
                    message -> taskLogService.log(taskId, "INFO", message));
            updateStage(jobId, MiningConstants.STATUS_RUNNING, "SMOKE_TEST", 28, null);
            taskLogService.log(taskId, "INFO", "Training image smoke test passed: " + algorithm.getTrainingImageRef());

            updateStage(jobId, MiningConstants.STATUS_RUNNING, "PREPARE_DATA", 35, null);
            Long datasetFileId = datasetVersion.getArchiveFileId() != null
                    ? datasetVersion.getArchiveFileId() : datasetVersion.getFileRecordId();
            if (datasetFileId == null)
            {
                throw new ServiceException("Dataset version has no downloadable file");
            }
            unpackFileRecord(datasetFileId, dataDir, false);

            PreparedDataset preparedDataset = datasetPreparationService.prepare(dataDir, buildAlgorithmManifest(algorithm));
            Path datasetYaml = preparedDataset.getDatasetConfig();
            Path paramsFile = workDir.resolve("params.json");
            Files.writeString(paramsFile, safeJson(job.getParamsJson()), StandardCharsets.UTF_8);

            updateStage(jobId, MiningConstants.STATUS_RUNNING, "TRAINING", 50, null);
            taskLogService.log(taskId, "INFO", "Starting training process: " + algorithm.getEntrypoint());
            MiningTrainingJob runtimeJob = jobMapper.selectMiningTrainingJobById(jobId);
            int exitCode = runTrainingContainer(taskId, runtimeJob == null ? job : runtimeJob,
                    algorithm, dataDir, outputDir, paramsFile, datasetYaml, trainLog);
            captureContainerSnapshotQuietly(taskId, jobId, workDir);
            if (exitCode != 0)
            {
                MiningTrainingJob latest = jobMapper.selectMiningTrainingJobById(jobId);
                if (latest != null && MiningConstants.STATUS_CANCELLED.equals(latest.getStatus()))
                {
                    taskLogService.log(taskId, "WARN", "Training process stopped after user cancellation");
                    return;
                }
                throw new ServiceException(trainingExitFailureReason(exitCode, trainLog));
            }

            updateStage(jobId, MiningConstants.STATUS_RUNNING, "COLLECT_ARTIFACTS", 85, null);
            validateTrainingOutput(outputDir, algorithm);
            String metricsJson = readMetrics(outputDir);
            Long modelFileId = uploadBestModel(outputDir, jobId);
            Long artifactFileId = null;
            Long logFileId = Files.exists(trainLog)
                    ? uploadLocalFile(trainLog, "TRAINING_LOG", jobId, "train.log", "text/plain") : null;

            MiningTrainingJob success = new MiningTrainingJob();
            success.setId(jobId);
            success.setStatus(MiningConstants.STATUS_SUCCESS);
            success.setStage("FINISHED");
            success.setProgress(100);
            success.setMetricsJson(metricsJson);
            success.setModelFileId(modelFileId);
            success.setArtifactFileId(artifactFileId);
            success.setLogFileId(logFileId);
            success.setOutputSummary(buildOutputSummary(outputDir, modelFileId, artifactFileId));
            success.setLocalResourceStatus(LOCAL_RESOURCE_AVAILABLE);
            success.setLocalResourceSize(calculateDirectorySize(workDir));
            success.setLocalResourceFileCount(countDirectoryFiles(workDir));
            success.setFinishedTime(new Date());
            jobMapper.updateMiningTrainingJob(success);
            taskLogService.log(taskId, "INFO", "Training finished successfully");
            taskService.processSuccess(taskId, "{\"jobId\":" + jobId + ",\"artifactFileId\":" + artifactFileId + "}");
        }
        catch (Exception e)
        {
            String reason = truncate(e.getMessage(), 1000);
            MiningTrainingJob latest = jobMapper.selectMiningTrainingJobById(jobId);
            if (latest != null && MiningConstants.STATUS_CANCELLED.equals(latest.getStatus()))
            {
                taskLogService.log(taskId, "WARN", "Training cancelled: " + reason);
                return;
            }
            if (TrainingImageEnsureService.isImageError(reason))
            {
                handleTrainingImageFailure(taskId, jobId, reason);
            }
            else
            {
                handleTrainingFailure(taskId, jobId, reason);
            }
        }
    }


    private void normalizeResourceConfig(MiningTrainingJob job)
    {
        String gpuDeviceIds = normalizeGpuDeviceIds(job.getGpuDeviceIds());
        job.setParamsJson(normalizeTrainingParams(job.getParamsJson()));
        job.setCpuLimit(normalizeCpuLimit(job.getCpuLimit()));
        job.setMemoryLimit(normalizeMemoryLimit(job.getMemoryLimit()));
        job.setGpuDeviceIds(gpuDeviceIds);
        job.setGpuCount(normalizeGpuCount(job.getGpuCount(), gpuDeviceIds));
        job.setTimeoutMinutes(normalizeTimeoutMinutes(job.getTimeoutMinutes()));
    }

    private Double normalizeCpuLimit(Double cpuLimit)
    {
        double value = cpuLimit == null ? 1D : cpuLimit;
        if (value < 0.1D || value > 128D)
        {
            throw new ServiceException("CPU 数量必须在 0.1 到 128 之间");
        }
        return value;
    }

    private String normalizeMemoryLimit(String memoryLimit)
    {
        String value = normalizeDockerSize(memoryLimit, "内存上限");
        if (value.isEmpty())
        {
            return defaultMemoryLimit();
        }
        String minMemory = normalizeDockerSize(trainingMinMemoryLimit, "最低内存上限");
        if (!minMemory.isEmpty() && dockerSizeToMiB(value) < dockerSizeToMiB(minMemory))
        {
            return minMemory;
        }
        return value;
    }

    private String defaultMemoryLimit()
    {
        String defaultMemory = normalizeDockerSize(trainingDefaultMemoryLimit, "默认内存上限");
        return defaultMemory.isEmpty() ? "8g" : defaultMemory;
    }

    private String normalizeTrainingParams(String paramsJson)
    {
        JSONObject params = parseJsonObject(paramsJson);
        if (!params.containsKey("batch") && trainingDefaultBatch != null && trainingDefaultBatch > 0)
        {
            params.put("batch", trainingDefaultBatch);
        }
        Integer batch = integerParam(params, "batch");
        if (batch != null && trainingMaxBatch != null && trainingMaxBatch > 0 && batch > trainingMaxBatch)
        {
            params.put("batch", trainingMaxBatch);
        }
        if (!params.containsKey("workers") && trainingDefaultWorkers != null && trainingDefaultWorkers >= 0)
        {
            params.put("workers", trainingDefaultWorkers);
        }
        Integer workers = integerParam(params, "workers");
        if (workers != null && trainingMaxWorkers != null && trainingMaxWorkers >= 0 && workers > trainingMaxWorkers)
        {
            params.put("workers", trainingMaxWorkers);
        }
        return params.toJSONString();
    }

    private Integer integerParam(JSONObject params, String name)
    {
        try
        {
            Object value = params.get(name);
            if (value == null || StringUtils.isEmpty(String.valueOf(value)))
            {
                return null;
            }
            return Integer.parseInt(String.valueOf(value));
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private String normalizeGpuDeviceIds(String gpuDeviceIds)
    {
        String value = gpuDeviceIds == null ? "" : gpuDeviceIds.trim();
        if (value.isEmpty())
        {
            return null;
        }
        if (!value.matches("[0-9]+(,[0-9]+)*"))
        {
            throw new ServiceException("GPU 设备编号格式不正确，例如 0,1,3");
        }
        Set<String> ids = new LinkedHashSet<>();
        for (String id : value.split(","))
        {
            ids.add(id);
        }
        if (ids.size() > 16)
        {
            throw new ServiceException("GPU 设备数量不能超过 16");
        }
        return String.join(",", ids);
    }

    private String normalizeDockerSize(String value, String label)
    {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty())
        {
            return "";
        }
        if (!normalized.matches("[1-9][0-9]*(m|g|mi|gi)"))
        {
            throw new ServiceException(label + "格式不正确，例如 512m、2g、16gi");
        }
        return normalized;
    }

    private long dockerSizeToMiB(String value)
    {
        String normalized = normalizeDockerSize(value, "Docker 资源大小");
        if (normalized.isEmpty())
        {
            return 0L;
        }
        String number = normalized.replaceAll("[a-z]+$", "");
        long amount = Long.parseLong(number);
        if (normalized.endsWith("g") || normalized.endsWith("gi"))
        {
            return amount * 1024L;
        }
        return amount;
    }

    private Integer normalizeGpuCount(Integer gpuCount, String gpuDeviceIds)
    {
        int value = gpuDeviceIds == null ? (gpuCount == null ? 0 : gpuCount) : gpuDeviceIds.split(",").length;
        if (value < 0 || value > 16)
        {
            throw new ServiceException("GPU 数量不能小于 0 且不超过 16");
        }
        return value;
    }

    private Integer normalizeTimeoutMinutes(Integer timeoutMinutes)
    {
        int value = timeoutMinutes == null ? (int) DEFAULT_TIMEOUT_MINUTES : timeoutMinutes;
        if (value < 1 || value > 10080)
        {
            throw new ServiceException("最长运行时长必须在 1 到 10080 分钟之间");
        }
        return value;
    }

    private long resolveTimeoutMinutes(MiningTrainingJob job)
    {
        return job.getTimeoutMinutes() == null ? DEFAULT_TIMEOUT_MINUTES : job.getTimeoutMinutes();
    }

    private int runTrainingContainer(Long taskId, MiningTrainingJob job, MiningTrainingAlgorithm algorithm,
            Path dataDir, Path outputDir, Path paramsFile, Path datasetYaml, Path trainLog) throws Exception
    {
        Long jobId = job.getId();
        String containerName = trainingContainerName(jobId);
        String entrypoint = StringUtils.isEmpty(algorithm.getEntrypoint()) ? DEFAULT_ENTRYPOINT : algorithm.getEntrypoint();
        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("run");
        command.add("--name");
        command.add(containerName);
        String shmSize = normalizeDockerSize(trainingContainerShmSize, "共享内存大小");
        if (!StringUtils.isEmpty(shmSize))
        {
            command.add("--shm-size");
            command.add(shmSize);
        }
        if (job.getCpuLimit() != null && job.getCpuLimit() > 0D)
        {
            command.add("--cpus");
            command.add(String.valueOf(job.getCpuLimit()));
        }
        if (!StringUtils.isEmpty(job.getMemoryLimit()))
        {
            command.add("--memory");
            command.add(job.getMemoryLimit());
        }
        if (!StringUtils.isEmpty(job.getGpuDeviceIds()))
        {
            command.add("--gpus");
            command.add("device=" + job.getGpuDeviceIds());
        }
        else if (job.getGpuCount() != null && job.getGpuCount() > 0)
        {
            command.add("--gpus");
            command.add(String.valueOf(job.getGpuCount()));
        }
        command.add("-v");
        command.add(dockerBind(dataDir, "/workspace/data"));
        command.add("-v");
        command.add(dockerBind(outputDir, "/workspace/output"));
        command.add("-v");
        command.add(dockerBind(paramsFile, "/workspace/params.json"));
        command.add("-v");
        command.add(dockerBind(datasetYaml, "/workspace/dataset.yaml"));
        command.add("-e");
        command.add("MINING_DATA_DIR=/workspace/data");
        command.add("-e");
        command.add("MINING_OUTPUT_DIR=/workspace/output");
        command.add("-e");
        command.add("MINING_PARAMS_FILE=/workspace/params.json");
        command.add("-e");
        command.add("MINING_DATASET_YAML=/workspace/dataset.yaml");
        command.add("-e");
        command.add("DATA_DIR=/workspace/data");
        command.add("-e");
        command.add("OUTPUT_DIR=/workspace/output");
        command.add("-e");
        command.add("DATASET_YAML=/workspace/dataset.yaml");
        command.add("-w");
        command.add("/workspace/algorithm");
        command.add(algorithm.getTrainingImageRef());
        command.add("sh");
        command.add("-c");
        command.add(entrypoint);
        taskLogService.log(taskId, "INFO", "Resolved training container command: " + String.join(" ", command));
        processRegistry.registerContainerName(jobId, containerName);
        try (java.io.BufferedWriter logWriter = Files.newBufferedWriter(trainLog, StandardCharsets.UTF_8))
        {
            Object lock = new Object();
            DockerCommandExecutor.CommandResult result = dockerCommandExecutor.execute(
                    (int) TimeUnit.MINUTES.toSeconds(resolveTimeoutMinutes(job)), line -> {
                        synchronized (lock)
                        {
                            try
                            {
                                logWriter.write(DISPLAY_TIME_FORMATTER.format(LocalDateTime.now()) + " " + line);
                                logWriter.newLine();
                                logWriter.flush();
                            }
                            catch (IOException e)
                            {
                                throw new RuntimeException(e);
                            }
                        }
                        taskLogService.log(taskId, "INFO", line);
                        updateTrainingDetailFromLog(jobId, line);
                    }, command.toArray(new String[0]));
            if (result.getExitCode() != 0 && !StringUtils.isEmpty(result.getStderr()))
            {
                taskLogService.log(taskId, "ERROR", result.getStderr());
            }
            return result.getExitCode();
        }
        finally
        {
            processRegistry.unregisterContainerName(jobId, containerName);
        }
    }

    private String dockerBind(Path hostPath, String containerPath)
    {
        return hostPath.toAbsolutePath().normalize().toString().replace("\\", "/") + ":" + containerPath;
    }

    private String trainingContainerName(Long jobId)
    {
        return "mining-training-" + jobId;
    }

    private void removeTrainingContainerQuietly(Long jobId, Long taskId)
    {
        DockerCommandExecutor.CommandResult removed = dockerCommandExecutor.execute(30, "docker", "rm", "-f", trainingContainerName(jobId));
        if (taskId != null)
        {
            if (removed.getExitCode() == 0)
            {
                taskLogService.log(taskId, "INFO", "Training container removed: " + trainingContainerName(jobId));
            }
            else if (!isNoSuchContainer(removed))
            {
                taskLogService.log(taskId, "WARN", "Training container cleanup skipped: " + commandError(removed));
            }
        }
    }

    private boolean isNoSuchContainer(DockerCommandExecutor.CommandResult result)
    {
        if (result == null)
        {
            return false;
        }
        String text = ((result.getStdout() == null ? "" : result.getStdout()) + " "
                + (result.getStderr() == null ? "" : result.getStderr())).toLowerCase(Locale.ROOT);
        return text.contains("no such container") || text.contains("no such object");
    }

    private String commandError(DockerCommandExecutor.CommandResult result)
    {
        if (result == null)
        {
            return "unknown docker error";
        }
        if (!StringUtils.isEmpty(result.getStderr()))
        {
            return result.getStderr();
        }
        if (!StringUtils.isEmpty(result.getStdout()))
        {
            return result.getStdout();
        }
        return "docker command exited with code " + result.getExitCode();
    }

    private String trainingExitFailureReason(int exitCode, Path trainLog)
    {
        String defaultReason = "Training process exited with code " + exitCode;
        if (trainLog == null || !Files.isRegularFile(trainLog))
        {
            return defaultReason;
        }
        try
        {
            String logText = Files.readString(trainLog, StandardCharsets.UTF_8);
            String lower = logText.toLowerCase(Locale.ROOT);
            if (lower.contains("unable to allocate shared memory")
                    || lower.contains("/dev/shm")
                    || (lower.contains("shm") && lower.contains("no space left on device")))
            {
                return "训练容器共享内存不足：请增大 mining.training.container.shm-size（建议 2g/4g），"
                        + "或降低训练参数 batch/workers。";
            }
        }
        catch (Exception ignored)
        {
            // Keep the original exit-code message if the training log cannot be read.
        }
        return defaultReason;
    }

    private int runProcess(Long taskId, Long jobId, Path algorithmDir, Path dataDir, Path outputDir, Path paramsFile,
            Path datasetYaml, String entrypoint, Path trainLog) throws Exception
    {
        List<String> command = buildCommand(entrypoint);
        validateTrainingCommand(command);
        taskLogService.log(taskId, "INFO", "Resolved training command: " + formatCommand(command));
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(algorithmDir.toFile());
        builder.redirectErrorStream(true);
        builder.environment().put("MINING_DATA_DIR", dataDir.toAbsolutePath().toString());
        builder.environment().put("MINING_OUTPUT_DIR", outputDir.toAbsolutePath().toString());
        builder.environment().put("MINING_PARAMS_FILE", paramsFile.toAbsolutePath().toString());
        builder.environment().put("MINING_DATASET_YAML", datasetYaml.toAbsolutePath().toString());
        builder.environment().put("DATA_DIR", dataDir.toAbsolutePath().toString());
        builder.environment().put("OUTPUT_DIR", outputDir.toAbsolutePath().toString());
        builder.environment().put("DATASET_YAML", datasetYaml.toAbsolutePath().toString());
        Process process;
        try
        {
            process = builder.start();
        }
        catch (IOException e)
        {
            throw new ServiceException("Failed to start training process. Resolved command: "
                    + formatCommand(command) + ". Please check platform.script.python-command or MINING_PYTHON_COMMAND. "
                    + e.getMessage());
        }
        processRegistry.registerProcess(jobId, process);
        ExecutorService logExecutor = Executors.newSingleThreadExecutor();
        Future<?> logFuture = logExecutor.submit(() -> streamProcessLog(taskId, jobId, process, trainLog));
        try
        {
            boolean finished = process.waitFor(DEFAULT_TIMEOUT_MINUTES, TimeUnit.MINUTES);
            if (!finished)
            {
                process.destroyForcibly();
                logExecutor.shutdownNow();
                throw new ServiceException("Training timeout after " + DEFAULT_TIMEOUT_MINUTES + " minutes");
            }
            logFuture.get(30, TimeUnit.SECONDS);
            logExecutor.shutdown();
            return process.exitValue();
        }
        finally
        {
            processRegistry.unregisterProcess(jobId, process);
        }
    }

    private void streamProcessLog(Long taskId, Long jobId, Process process, Path trainLog)
    {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
             java.io.BufferedWriter logWriter = Files.newBufferedWriter(trainLog, StandardCharsets.UTF_8))
        {
            String line;
            while ((line = reader.readLine()) != null)
            {
                logWriter.write(line);
                logWriter.newLine();
                taskLogService.log(taskId, "INFO", truncate(line, 1000));
                updateTrainingDetailFromLog(jobId, line);
            }
        }
        catch (Exception e)
        {
            taskLogService.log(taskId, "WARN", "Training log stream interrupted: " + truncate(e.getMessage(), 500));
        }
    }

    private Path prepareYoloDatasetYaml(Path dataDir) throws Exception
    {
        Path existing = findExistingDatasetYaml(dataDir);
        if (existing != null)
        {
            return existing;
        }

        Path datasetRoot = findYoloDatasetRoot(dataDir);
        if (!Files.isDirectory(datasetRoot.resolve("images")) || !Files.isDirectory(datasetRoot.resolve("labels")))
        {
            Path cocoYaml = prepareCocoDatasetYaml(dataDir);
            if (cocoYaml != null)
            {
                return cocoYaml;
            }
        }
        Path trainImages = findSplitImages(datasetRoot, "train");
        Path valImages = findSplitImages(datasetRoot, "val");
        if (trainImages == null)
        {
            throw unsupportedDetectionDataset(dataDir);
        }
        if (valImages == null)
        {
            valImages = trainImages;
        }

        Path yaml = dataDir.resolve("dataset.yaml");
        String content = "path: " + toYamlPath(datasetRoot) + "\n"
                + "train: " + toRelativeYamlPath(datasetRoot, trainImages) + "\n"
                + "val: " + toRelativeYamlPath(datasetRoot, valImages) + "\n"
                + "test:\n"
                + "names:\n"
                + defaultClassNames(datasetRoot);
        Files.writeString(yaml, content, StandardCharsets.UTF_8);
        return yaml;
    }

    private Path prepareCocoDatasetYaml(Path dataDir) throws Exception
    {
        Path cocoJson = findCocoJson(dataDir);
        if (cocoJson == null)
        {
            return null;
        }

        JSONObject root = JSON.parseObject(Files.readString(cocoJson, StandardCharsets.UTF_8));
        JSONArray images = root.getJSONArray("images");
        JSONArray categories = root.getJSONArray("categories");
        JSONArray annotations = root.getJSONArray("annotations");
        if (images == null || images.isEmpty() || categories == null || categories.isEmpty())
        {
            return null;
        }
        if (annotations == null || annotations.isEmpty())
        {
            throw new ServiceException("COCO dataset is missing annotations/bbox. It has images/categories only and cannot train object detection.");
        }

        Path imageOutputDir = dataDir.resolve("images").resolve("train");
        Path labelOutputDir = dataDir.resolve("labels").resolve("train");
        Files.createDirectories(imageOutputDir);
        Files.createDirectories(labelOutputDir);

        Map<Integer, String> imageIdToName = new HashMap<>();
        Map<Integer, Path> imageIdToOutput = new HashMap<>();
        for (int i = 0; i < images.size(); i++)
        {
            JSONObject image = images.getJSONObject(i);
            Integer id = image.getInteger("id");
            String fileName = image.getString("file_name");
            if (id == null || StringUtils.isEmpty(fileName))
            {
                continue;
            }
            Path source = findImageFile(dataDir, fileName);
            if (source == null)
            {
                continue;
            }
            Path target = imageOutputDir.resolve(source.getFileName().toString());
            if (!Files.exists(target))
            {
                Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            }
            imageIdToName.put(id, stripExtension(target.getFileName().toString()));
            imageIdToOutput.put(id, target);
        }

        Map<Integer, Integer> categoryIdToIndex = new LinkedHashMap<>();
        Map<Integer, String> names = new LinkedHashMap<>();
        for (int i = 0; i < categories.size(); i++)
        {
            JSONObject category = categories.getJSONObject(i);
            Integer id = category.getInteger("id");
            String name = category.getString("name");
            if (id == null || StringUtils.isEmpty(name))
            {
                continue;
            }
            int index = categoryIdToIndex.size();
            categoryIdToIndex.put(id, index);
            names.put(index, name);
        }

        Map<Integer, List<String>> labelRows = new HashMap<>();
        for (int i = 0; i < annotations.size(); i++)
        {
            JSONObject annotation = annotations.getJSONObject(i);
            Integer imageId = annotation.getInteger("image_id");
            Integer categoryId = annotation.getInteger("category_id");
            JSONArray bbox = annotation.getJSONArray("bbox");
            if (imageId == null || categoryId == null || bbox == null || bbox.size() < 4)
            {
                continue;
            }
            Path imagePath = imageIdToOutput.get(imageId);
            Integer classIndex = categoryIdToIndex.get(categoryId);
            if (imagePath == null || classIndex == null)
            {
                continue;
            }
            String row = toYoloLabelRow(classIndex, bbox, imagePath);
            if (row != null)
            {
                labelRows.computeIfAbsent(imageId, key -> new ArrayList<>()).add(row);
            }
        }
        if (labelRows.isEmpty())
        {
            throw new ServiceException("COCO dataset annotations do not contain usable bbox labels.");
        }

        for (Map.Entry<Integer, List<String>> entry : labelRows.entrySet())
        {
            String baseName = imageIdToName.get(entry.getKey());
            if (baseName != null)
            {
                Files.write(labelOutputDir.resolve(baseName + ".txt"), entry.getValue(), StandardCharsets.UTF_8);
            }
        }

        Path yaml = dataDir.resolve("dataset.yaml");
        StringBuilder content = new StringBuilder();
        content.append("path: ").append(toYamlPath(dataDir)).append("\n");
        content.append("train: images/train\n");
        content.append("val: images/train\n");
        content.append("test:\n");
        content.append("names:\n");
        for (Map.Entry<Integer, String> entry : names.entrySet())
        {
            content.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        Files.writeString(yaml, content.toString(), StandardCharsets.UTF_8);
        return yaml;
    }

    private Path findCocoJson(Path dataDir) throws Exception
    {
        try (java.util.stream.Stream<Path> stream = Files.walk(dataDir))
        {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                    .filter(this::looksLikeCocoJson)
                    .findFirst()
                    .orElse(null);
        }
    }

    private boolean looksLikeCocoJson(Path json)
    {
        try
        {
            JSONObject root = JSON.parseObject(Files.readString(json, StandardCharsets.UTF_8));
            return root.getJSONArray("images") != null && root.getJSONArray("categories") != null;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private Path findImageFile(Path dataDir, String fileName) throws Exception
    {
        Path direct = dataDir.resolve(fileName).normalize();
        if (direct.startsWith(dataDir) && Files.isRegularFile(direct))
        {
            return direct;
        }
        String expected = Path.of(fileName).getFileName().toString();
        try (java.util.stream.Stream<Path> stream = Files.walk(dataDir))
        {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals(expected))
                    .findFirst()
                    .orElse(null);
        }
    }

    private String toYoloLabelRow(int classIndex, JSONArray bbox, Path imagePath)
    {
        try
        {
            BufferedImage image = ImageIO.read(imagePath.toFile());
            if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0)
            {
                return null;
            }
            double x = bbox.getDoubleValue(0);
            double y = bbox.getDoubleValue(1);
            double w = bbox.getDoubleValue(2);
            double h = bbox.getDoubleValue(3);
            if (w <= 0 || h <= 0)
            {
                return null;
            }
            double cx = (x + w / 2.0) / image.getWidth();
            double cy = (y + h / 2.0) / image.getHeight();
            double nw = w / image.getWidth();
            double nh = h / image.getHeight();
            return String.format(Locale.ROOT, "%d %.6f %.6f %.6f %.6f", classIndex, cx, cy, nw, nh);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private String stripExtension(String filename)
    {
        int dot = filename.lastIndexOf('.');
        return dot > 0 ? filename.substring(0, dot) : filename;
    }

    private ServiceException unsupportedDetectionDataset(Path dataDir)
    {
        return new ServiceException("Unsupported object detection dataset under " + dataDir
                + ". Please upload a YOLO dataset with images/labels directories, or a COCO dataset with annotations[].bbox.");
    }

    private Path findExistingDatasetYaml(Path dataDir) throws Exception
    {
        try (java.util.stream.Stream<Path> stream = Files.walk(dataDir))
        {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
                        return name.endsWith(".yaml") || name.endsWith(".yml");
                    })
                    .filter(this::looksLikeYoloDatasetYaml)
                    .findFirst()
                    .orElse(null);
        }
    }

    private boolean looksLikeYoloDatasetYaml(Path yaml)
    {
        try
        {
            String text = Files.readString(yaml, StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
            return text.contains("train:") && text.contains("val:") && text.contains("names:");
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private Path findYoloDatasetRoot(Path dataDir) throws Exception
    {
        if (Files.isDirectory(dataDir.resolve("images")) && Files.isDirectory(dataDir.resolve("labels")))
        {
            return dataDir;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(dataDir, 3))
        {
            Path root = stream
                    .filter(Files::isDirectory)
                    .filter(path -> Files.isDirectory(path.resolve("images")) && Files.isDirectory(path.resolve("labels")))
                    .findFirst()
                    .orElse(null);
            return root == null ? dataDir : root;
        }
    }

    private Path findSplitImages(Path datasetRoot, String split) throws Exception
    {
        Path direct = datasetRoot.resolve("images").resolve(split);
        if (containsImages(direct))
        {
            return direct;
        }
        if ("train".equals(split))
        {
            Path train2017 = datasetRoot.resolve("images").resolve("train2017");
            if (containsImages(train2017))
            {
                return train2017;
            }
        }
        if ("val".equals(split))
        {
            Path val2017 = datasetRoot.resolve("images").resolve("val2017");
            if (containsImages(val2017))
            {
                return val2017;
            }
            Path train2017 = datasetRoot.resolve("images").resolve("train2017");
            if (containsImages(train2017))
            {
                return train2017;
            }
        }
        Path imagesDir = datasetRoot.resolve("images");
        if (!Files.isDirectory(imagesDir))
        {
            return null;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(imagesDir, 2))
        {
            return stream
                    .filter(Files::isDirectory)
                    .filter(this::containsImages)
                    .findFirst()
                    .orElse(null);
        }
    }

    private boolean containsImages(Path dir)
    {
        if (dir == null || !Files.isDirectory(dir))
        {
            return false;
        }
        try (java.util.stream.Stream<Path> stream = Files.list(dir))
        {
            return stream.anyMatch(path -> {
                String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")
                        || name.endsWith(".bmp") || name.endsWith(".webp");
            });
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private String toYamlPath(Path path)
    {
        return path.toAbsolutePath().normalize().toString().replace("\\", "/");
    }

    private String toRelativeYamlPath(Path root, Path path)
    {
        return root.relativize(path).toString().replace("\\", "/");
    }

    private String defaultClassNames(Path datasetRoot)
    {
        if (Files.isDirectory(datasetRoot.resolve("images").resolve("train2017")))
        {
            String[] names = {
                    "person", "bicycle", "car", "motorcycle", "airplane", "bus", "train", "truck", "boat",
                    "traffic light", "fire hydrant", "stop sign", "parking meter", "bench", "bird", "cat", "dog",
                    "horse", "sheep", "cow", "elephant", "bear", "zebra", "giraffe", "backpack", "umbrella",
                    "handbag", "tie", "suitcase", "frisbee", "skis", "snowboard", "sports ball", "kite",
                    "baseball bat", "baseball glove", "skateboard", "surfboard", "tennis racket", "bottle",
                    "wine glass", "cup", "fork", "knife", "spoon", "bowl", "banana", "apple", "sandwich",
                    "orange", "broccoli", "carrot", "hot dog", "pizza", "donut", "cake", "chair", "couch",
                    "potted plant", "bed", "dining table", "toilet", "tv", "laptop", "mouse", "remote",
                    "keyboard", "cell phone", "microwave", "oven", "toaster", "sink", "refrigerator", "book",
                    "clock", "vase", "scissors", "teddy bear", "hair drier", "toothbrush"
            };
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < names.length; i++)
            {
                builder.append("  ").append(i).append(": ").append(names[i]).append("\n");
            }
            return builder.toString();
        }
        return "  0: target\n";
    }

    private void unpackFileRecord(Long fileId, Path targetDir, boolean requireZip) throws Exception
    {
        MiningFileRecord record = fileRecordMapper.selectMiningFileRecordById(fileId);
        if (record == null)
        {
            throw new ServiceException("File record does not exist: " + fileId);
        }
        String ext = record.getFileExt() == null ? "" : record.getFileExt().toLowerCase(Locale.ROOT);
        try (InputStream input = ossService.download(record.getObjectKey()))
        {
            if ("zip".equals(ext))
            {
                unzip(input, targetDir);
            }
            else
            {
                if (requireZip)
                {
                    throw new ServiceException("Algorithm package must be a zip file");
                }
                String filename = StringUtils.isEmpty(record.getOriginalName()) ? "dataset." + ext : record.getOriginalName();
                Files.copy(input, targetDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private void unzip(InputStream input, Path targetDir) throws Exception
    {
        try (ZipInputStream zis = new ZipInputStream(input, StandardCharsets.UTF_8))
        {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null)
            {
                Path resolved = targetDir.resolve(entry.getName()).normalize();
                if (!resolved.startsWith(targetDir))
                {
                    throw new ServiceException("Illegal zip entry: " + entry.getName());
                }
                if (entry.isDirectory())
                {
                    Files.createDirectories(resolved);
                }
                else
                {
                    Files.createDirectories(resolved.getParent());
                    Files.copy(zis, resolved, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private void ensureEntrypointExists(Path algorithmDir, String entrypoint)
    {
        List<String> command = buildCommand(entrypoint);
        for (String token : command)
        {
            if (token.endsWith(".py"))
            {
                Path script = algorithmDir.resolve(token).normalize();
                if (!script.startsWith(algorithmDir) || !Files.exists(script))
                {
                    throw new ServiceException("Entrypoint script not found: " + token);
                }
                return;
            }
        }
    }

    private Long uploadBestModel(Path outputDir, Long jobId) throws Exception
    {
        List<String> preferred = List.of("best.pth", "best.pt", "model.pth", "model.pt", "model.keras", "model.h5", "model.onnx");
        for (String name : preferred)
        {
            Path file = outputDir.resolve(name);
            if (Files.isRegularFile(file))
            {
                return uploadLocalFile(file, "TRAINING_MODEL", jobId, name, guessMime(name));
            }
        }
        Path first = Files.walk(outputDir)
                .filter(Files::isRegularFile)
                .filter(path -> isModelFile(path.getFileName().toString()))
                .findFirst()
                .orElse(null);
        return first == null ? null : uploadLocalFile(first, "TRAINING_MODEL", jobId,
                first.getFileName().toString(), guessMime(first.getFileName().toString()));
    }

    private void validateTrainingOutput(Path outputDir, MiningTrainingAlgorithm algorithm) throws Exception
    {
        if (outputDir == null || !Files.isDirectory(outputDir))
        {
            throw new ServiceException("训练产物校验失败：output 目录不存在，请将训练结果写入 OUTPUT_DIR 或 MINING_OUTPUT_DIR");
        }
        long usefulFiles;
        try (java.util.stream.Stream<Path> stream = Files.walk(outputDir))
        {
            usefulFiles = stream.filter(Files::isRegularFile)
                    .filter(path -> !"train.log".equalsIgnoreCase(path.getFileName().toString()))
                    .count();
        }
        if (usefulFiles == 0)
        {
            throw new ServiceException("训练产物校验失败：/workspace/output 为空，请确认算法代码将模型或指标写入 OUTPUT_DIR");
        }
        List<String> modelPatterns = configuredModelPatterns(algorithm);
        boolean hasModel = false;
        try (java.util.stream.Stream<Path> stream = Files.walk(outputDir))
        {
            hasModel = stream.filter(Files::isRegularFile)
                    .anyMatch(path -> matchesDeclaredModelOutput(outputDir, path, modelPatterns));
        }
        if (!hasModel)
        {
            throw new ServiceException("训练产物校验失败：未在 /workspace/output 找到 algorithm.yaml outputs.required 声明的模型产物，当前要求："
                    + String.join(", ", modelPatterns));
        }
    }

    private List<String> configuredModelPatterns(MiningTrainingAlgorithm algorithm)
    {
        List<String> patterns = new ArrayList<>();
        if (algorithm != null && !StringUtils.isEmpty(algorithm.getDefaultParamsJson()))
        {
            try
            {
                JSONObject params = JSON.parseObject(algorithm.getDefaultParamsJson());
                JSONArray values = params.getJSONArray("modelPatterns");
                if (values != null)
                {
                    for (Object value : values)
                    {
                        if (value != null && !StringUtils.isEmpty(String.valueOf(value)))
                        {
                            patterns.add(String.valueOf(value));
                        }
                    }
                }
            }
            catch (Exception ignored)
            {
                // Legacy algorithms may have non-standard params; fall back to common model names.
            }
        }
        if (patterns.isEmpty())
        {
            patterns.add("best.pt");
            patterns.add("runs/**/weights/best.pt");
            patterns.add("model.pt");
            patterns.add("model.onnx");
        }
        return patterns;
    }

    private boolean matchesDeclaredModelOutput(Path outputDir, Path file, List<String> modelPatterns)
    {
        String name = file.getFileName().toString();
        String relative = outputDir.relativize(file).toString().replace("\\", "/");
        for (String rawPattern : modelPatterns)
        {
            String pattern = rawPattern == null ? "" : rawPattern.replace("\\", "/").trim();
            if (StringUtils.isEmpty(pattern))
            {
                continue;
            }
            if (relative.equals(pattern) || name.equals(pattern))
            {
                return true;
            }
            try
            {
                if (java.nio.file.FileSystems.getDefault().getPathMatcher("glob:" + pattern).matches(Path.of(relative)))
                {
                    return true;
                }
            }
            catch (Exception ignored)
            {
                // Invalid glob patterns are ignored here; upload validation already requires a declared model output.
            }
        }
        return false;
    }

    private Long uploadOutputZip(Path outputDir, Long jobId) throws Exception
    {
        Path zip = Files.createTempFile("training-output-" + jobId + "-", ".zip");
        zipDirectory(outputDir, zip);
        return uploadLocalFile(zip, "TRAINING_ARTIFACT", jobId, "training-output-" + jobId + ".zip", "application/zip");
    }

    private void zipDirectory(Path sourceDir, Path zipFile) throws Exception
    {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile), StandardCharsets.UTF_8))
        {
            Files.walk(sourceDir)
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try
                        {
                            ZipEntry entry = new ZipEntry(sourceDir.relativize(path).toString().replace("\\", "/"));
                            zos.putNextEntry(entry);
                            Files.copy(path, zos);
                            zos.closeEntry();
                        }
                        catch (Exception e)
                        {
                            throw new RuntimeException(e);
                        }
                    });
        }
    }

    private Long uploadLocalFile(Path file, String bizType, Long bizId, String originalName, String contentType) throws Exception
    {
        String ext = FilenameUtils.getExtension(originalName);
        String objectKey = bizType + "/" + LocalDate.now().format(DATE_PATH_FORMATTER) + "/"
                + UUID.randomUUID().toString().replace("-", "").toLowerCase()
                + (StringUtils.isEmpty(ext) ? "" : "." + ext);
        long size = Files.size(file);
        try (InputStream input = new FileInputStream(file.toFile()))
        {
            ossService.upload(objectKey, input, size, contentType);
        }
        MiningFileRecord record = new MiningFileRecord();
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setOriginalName(originalName);
        record.setStorageType(storageProperties.isMinioAvailable() ? "MINIO" : "LOCAL");
        record.setBucketName(storageProperties.getBucket());
        record.setObjectKey(objectKey);
        record.setFileSize(size);
        record.setFileExt(ext);
        record.setMimeType(contentType);
        record.setUploadStatus("UPLOADED");
        record.setFileType("zip".equalsIgnoreCase(ext) ? "ZIP" : null);
        record.setCreateBy("training-worker");
        fileRecordMapper.insertMiningFileRecord(record);
        return record.getId();
    }

    private void captureContainerSnapshotQuietly(Long taskId, Long jobId, Path workDir)
    {
        if (workDir == null)
        {
            return;
        }
        try
        {
            buildAndSaveContainerSnapshot(jobId, workDir);
            if (taskId != null)
            {
                taskLogService.log(taskId, "INFO", "Training container snapshot saved: " + containerSnapshotPath(workDir));
            }
        }
        catch (Exception e)
        {
            if (taskId != null)
            {
                taskLogService.log(taskId, "WARN", "Training container snapshot skipped: " + truncate(e.getMessage(), 500));
            }
        }
    }

    private Map<String, Object> buildAndSaveContainerSnapshot(Long jobId, Path workDir) throws Exception
    {
        String containerName = trainingContainerName(jobId);
        DockerCommandExecutor.CommandResult inspect = dockerCommandExecutor.execute(10,
                "docker", "inspect", "--format", "{{.Id}}", containerName);
        if (inspect.getExitCode() != 0)
        {
            throw new ServiceException("Training container does not exist: " + containerName);
        }
        Process process = null;
        ExecutorService stderrExecutor = Executors.newSingleThreadExecutor();
        Future<String> stderrFuture = null;
        try
        {
            ProcessBuilder builder = new ProcessBuilder("docker", "export", containerName);
            builder.environment().put("DOCKER_CONFIG", dockerCommandExecutor.dockerConfigPath().toString());
            process = builder.start();
            Process runningProcess = process;
            stderrFuture = stderrExecutor.submit(() -> readText(runningProcess.getErrorStream()));
            ContainerSnapshotBuilder snapshot = buildContainerSnapshotFromTar(process.getInputStream(), containerName);
            boolean exited = process.waitFor(120, TimeUnit.SECONDS);
            if (!exited)
            {
                process.destroyForcibly();
                throw new ServiceException("Container export timed out");
            }
            String stderr = stderrFuture.get(5, TimeUnit.SECONDS);
            if (process.exitValue() != 0)
            {
                throw new ServiceException("Container export failed: " + stderr);
            }
            Map<String, Object> view = containerSnapshotView(jobId, containerName, snapshot);
            Files.writeString(containerSnapshotPath(workDir), JSON.toJSONString(view), StandardCharsets.UTF_8);
            return view;
        }
        finally
        {
            if (process != null && process.isAlive())
            {
                process.destroyForcibly();
            }
            stderrExecutor.shutdownNow();
        }
    }

    private ContainerSnapshotBuilder buildContainerSnapshotFromTar(InputStream stream, String containerName) throws Exception
    {
        ContainerSnapshotBuilder snapshot = new ContainerSnapshotBuilder(containerName);
        byte[] header;
        while ((header = readTarHeader(stream)) != null)
        {
            String rawName = tarText(header, 0, 100);
            String prefix = tarText(header, 345, 155);
            String name = normalizeTarName(prefix.isEmpty() ? rawName : prefix + "/" + rawName);
            long size = tarSize(header, 124, 12);
            char type = (char) header[156];
            boolean directory = type == '5' || name.endsWith("/");
            String cleanName = name.endsWith("/") && name.length() > 1 ? name.substring(0, name.length() - 1) : name;
            if (!cleanName.isEmpty())
            {
                snapshot.add(cleanName, directory, size);
            }
            skipFully(stream, paddedTarSize(size));
        }
        return snapshot;
    }

    private Map<String, Object> containerSnapshotView(Long jobId, String containerName, ContainerSnapshotBuilder snapshot)
    {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("jobId", jobId);
        view.put("containerName", containerName);
        view.put("workspacePath", "/");
        view.put("workDir", "/");
        view.put("resourceSource", "DOCKER_CONTAINER_SNAPSHOT");
        view.put("exists", true);
        view.put("status", LOCAL_RESOURCE_AVAILABLE);
        view.put("fileCount", snapshot.fileCount);
        view.put("totalSize", snapshot.totalSize);
        view.put("truncated", snapshot.truncated);
        view.put("tree", snapshot.rootChildren());
        return view;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> readContainerSnapshot(Path workDir) throws Exception
    {
        Path snapshot = containerSnapshotPath(workDir);
        if (!Files.isRegularFile(snapshot))
        {
            return null;
        }
        return JSON.parseObject(Files.readString(snapshot, StandardCharsets.UTF_8), Map.class);
    }

    private Path containerSnapshotPath(Path workDir)
    {
        return workDir.resolve(CONTAINER_SNAPSHOT_FILE);
    }

    private boolean trainingContainerExists(Long jobId)
    {
        DockerCommandExecutor.CommandResult inspect = dockerCommandExecutor.execute(10,
                "docker", "inspect", "--format", "{{.Id}}", trainingContainerName(jobId));
        return inspect.getExitCode() == 0;
    }

    private static class ContainerSnapshotBuilder
    {
        private final String containerName;
        private final Map<String, Map<String, Object>> nodes = new LinkedHashMap<>();
        private int nodeCount;
        private int fileCount;
        private long totalSize;
        private boolean truncated;

        private ContainerSnapshotBuilder(String containerName)
        {
            this.containerName = containerName;
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("name", "/");
            root.put("path", "/");
            root.put("directory", true);
            root.put("type", "DIR");
            root.put("leaf", false);
            root.put("containerName", containerName);
            root.put("children", new ArrayList<Map<String, Object>>());
            nodes.put("/", root);
        }

        private void add(String entryName, boolean directory, long size)
        {
            String[] parts = entryName.split("/");
            String current = "";
            for (int i = 0; i < parts.length; i++)
            {
                String part = parts[i];
                if (part == null || part.isEmpty())
                {
                    continue;
                }
                current += "/" + part;
                boolean last = i == parts.length - 1;
                boolean currentDirectory = !last || directory;
                Map<String, Object> existing = nodes.get(current);
                if (existing == null)
                {
                    if (nodeCount >= RESOURCE_TREE_NODE_LIMIT)
                    {
                        truncated = true;
                        return;
                    }
                    existing = new LinkedHashMap<>();
                    existing.put("name", part);
                    existing.put("path", current);
                    existing.put("directory", currentDirectory);
                    existing.put("type", currentDirectory ? "DIR" : "FILE");
                    existing.put("size", currentDirectory ? 0L : size);
                    existing.put("leaf", !currentDirectory);
                    existing.put("containerName", containerName);
                    if (currentDirectory)
                    {
                        existing.put("children", new ArrayList<Map<String, Object>>());
                    }
                    nodes.put(current, existing);
                    addChild(parentPath(current), existing);
                    nodeCount++;
                    if (!currentDirectory)
                    {
                        fileCount++;
                        totalSize += size;
                    }
                }
                else if (currentDirectory)
                {
                    existing.put("directory", true);
                    existing.put("type", "DIR");
                    existing.put("size", 0L);
                    existing.put("leaf", false);
                    if (!existing.containsKey("children"))
                    {
                        existing.put("children", new ArrayList<Map<String, Object>>());
                    }
                }
            }
        }

        @SuppressWarnings("unchecked")
        private void addChild(String parentPath, Map<String, Object> child)
        {
            Map<String, Object> parent = nodes.get(parentPath);
            if (parent == null)
            {
                return;
            }
            List<Map<String, Object>> children = (List<Map<String, Object>>) parent.get("children");
            if (children != null)
            {
                children.add(child);
            }
        }

        @SuppressWarnings("unchecked")
        private List<Map<String, Object>> rootChildren()
        {
            return (List<Map<String, Object>>) nodes.get("/").get("children");
        }

        private String parentPath(String path)
        {
            int slash = path.lastIndexOf('/');
            return slash <= 0 ? "/" : path.substring(0, slash);
        }
    }
    private Map<String, Object> buildResourceView(MiningTrainingJob job)
    {
        Map<String, Object> view = new LinkedHashMap<>();
        Path workDir = resolveWorkDir(job);
        boolean exists = workDir != null && Files.exists(workDir);
        String status = resourceStatus(job, exists);
        view.put("jobId", job.getId());
        view.put("containerName", trainingContainerName(job.getId()));
        view.put("workspacePath", exists ? CONTAINER_WORKSPACE : "");
        view.put("workDir", exists ? CONTAINER_WORKSPACE : "");
        view.put("resourceSource", "DOCKER_BIND_MOUNT");
        view.put("exists", exists);
        view.put("status", status);
        view.put("cleanedTime", job.getCleanedTime());
        if (!exists)
        {
            view.put("fileCount", 0);
            view.put("totalSize", 0L);
            view.put("truncated", false);
            view.put("tree", new ArrayList<>());
            return view;
        }
        try
        {
            view.put("fileCount", countDirectoryFiles(workDir));
            view.put("totalSize", calculateDirectorySize(workDir));
            int[] visited = new int[] { 0 };
            Map<String, Object> root = buildContainerWorkspaceNode(workDir, visited);
            view.put("truncated", visited[0] >= RESOURCE_TREE_NODE_LIMIT);
            view.put("tree", root.get("children"));
        }
        catch (Exception e)
        {
            throw new ServiceException("Training resource scan failed: " + e.getMessage());
        }
        return view;
    }

    private Map<String, Object> buildContainerWorkspaceNode(Path workDir, int[] visited) throws Exception
    {
        visited[0]++;
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("name", CONTAINER_WORKSPACE);
        root.put("path", CONTAINER_WORKSPACE);
        root.put("directory", true);
        List<Map<String, Object>> children = new ArrayList<>();
        addContainerResource(children, workDir.resolve("algorithm"), CONTAINER_WORKSPACE + "/algorithm", visited);
        addContainerResource(children, workDir.resolve("data"), CONTAINER_WORKSPACE + "/data", visited);
        addContainerResource(children, workDir.resolve("output"), CONTAINER_WORKSPACE + "/output", visited);
        addContainerResource(children, workDir.resolve("params.json"), CONTAINER_WORKSPACE + "/params.json", visited);
        addContainerResource(children, resolveDatasetYaml(workDir), CONTAINER_WORKSPACE + "/dataset.yaml", visited);
        root.put("children", children);
        return root;
    }

    private void addContainerResource(List<Map<String, Object>> children, Path hostPath,
            String containerPath, int[] visited) throws Exception
    {
        if (hostPath == null || !Files.exists(hostPath) || visited[0] >= RESOURCE_TREE_NODE_LIMIT)
        {
            return;
        }
        children.add(buildResourceNode(hostPath, hostPath, containerPath, visited));
    }

    private Path resolveDatasetYaml(Path workDir)
    {
        Path direct = workDir.resolve("dataset.yaml");
        if (Files.exists(direct))
        {
            return direct;
        }
        Path prepared = workDir.resolve("data").resolve("dataset.yaml");
        return Files.exists(prepared) ? prepared : direct;
    }

    private String resourceStatus(MiningTrainingJob job, boolean exists)
    {
        if (!isTerminal(job.getStatus()))
        {
            return LOCAL_RESOURCE_RUNNING;
        }
        if (LOCAL_RESOURCE_CLEANED.equals(job.getLocalResourceStatus()))
        {
            return LOCAL_RESOURCE_CLEANED;
        }
        if (StringUtils.isEmpty(job.getLocalWorkDir()) && processRegistry.getWorkDir(job.getId()) == null)
        {
            return LOCAL_RESOURCE_UNKNOWN;
        }
        return exists ? LOCAL_RESOURCE_AVAILABLE : LOCAL_RESOURCE_MISSING;
    }

    private Path resolveWorkDir(MiningTrainingJob job)
    {
        Path workDir = null;
        if (!StringUtils.isEmpty(job.getLocalWorkDir()))
        {
            workDir = Path.of(job.getLocalWorkDir()).toAbsolutePath().normalize();
        }
        if (workDir == null)
        {
            workDir = processRegistry.getWorkDir(job.getId());
            if (workDir != null)
            {
                workDir = workDir.toAbsolutePath().normalize();
            }
        }
        if (workDir != null)
        {
            validateTrainingWorkDir(job.getId(), workDir);
        }
        return workDir;
    }

    private void validateTrainingWorkDir(Long jobId, Path workDir)
    {
        String filename = workDir.getFileName() == null ? "" : workDir.getFileName().toString();
        if (!filename.startsWith("mining-training-" + jobId + "-"))
        {
            throw new ServiceException("Training workspace path is invalid for job " + jobId);
        }
    }

    private Map<String, Object> buildResourceNode(Path root, Path path, String containerRoot, int[] visited) throws Exception
    {
        visited[0]++;
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("name", path.equals(root) ? path.getFileName().toString() : path.getFileName().toString());
        Path relative = root.relativize(path);
        String relativePath = relative.toString().replace("\\", "/");
        node.put("path", relativePath.isEmpty() ? containerRoot : containerRoot + "/" + relativePath);
        node.put("directory", Files.isDirectory(path));
        if (Files.isDirectory(path))
        {
            List<Map<String, Object>> children = new ArrayList<>();
            try (java.util.stream.Stream<Path> stream = Files.list(path))
            {
                List<Path> items = stream
                        .sorted(Comparator.comparing((Path item) -> !Files.isDirectory(item))
                                .thenComparing(item -> item.getFileName().toString().toLowerCase(Locale.ROOT)))
                        .collect(Collectors.toList());
                for (Path item : items)
                {
                    if (visited[0] >= RESOURCE_TREE_NODE_LIMIT)
                    {
                        break;
                    }
                    children.add(buildResourceNode(root, item, containerRoot, visited));
                }
            }
            node.put("children", children);
        }
        else
        {
            node.put("size", Files.size(path));
        }
        return node;
    }

    private long calculateDirectorySize(Path dir) throws Exception
    {
        if (dir == null || !Files.exists(dir))
        {
            return 0L;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(dir))
        {
            return stream.filter(Files::isRegularFile).mapToLong(path -> {
                try { return Files.size(path); } catch (Exception e) { return 0L; }
            }).sum();
        }
    }

    private int countDirectoryFiles(Path dir) throws Exception
    {
        if (dir == null || !Files.exists(dir))
        {
            return 0;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(dir))
        {
            return (int) stream.filter(Files::isRegularFile).count();
        }
    }
    private String readMetrics(Path outputDir) throws Exception
    {
        Path metrics = outputDir.resolve("metrics.json");
        if (Files.exists(metrics))
        {
            return Files.readString(metrics, StandardCharsets.UTF_8);
        }
        return "{}";
    }

    private String buildOutputSummary(Path outputDir, Long modelFileId, Long artifactFileId) throws Exception
    {
        long fileCount = Files.walk(outputDir).filter(Files::isRegularFile).count();
        return "{\"fileCount\":" + fileCount + ",\"modelFileId\":"
                + (modelFileId == null ? "null" : modelFileId)
                + ",\"artifactFileId\":" + artifactFileId + "}";
    }

    private Map<String, Object> buildArtifactUploadResult(MiningFileRecord artifact, boolean uploaded)
    {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("uploaded", uploaded);
        if (artifact != null)
        {
            result.put("artifactFileId", artifact.getId());
            result.put("originalName", artifact.getOriginalName());
            result.put("objectKey", artifact.getObjectKey());
            result.put("fileSize", artifact.getFileSize());
            result.put("storageType", artifact.getStorageType());
            result.put("bucketName", artifact.getBucketName());
        }
        return result;
    }

    private String buildArtifactOutputSummary(String outputSummary, Path outputDir, MiningFileRecord artifact) throws Exception
    {
        JSONObject root = parseJsonObject(outputSummary);
        long fileCount = Files.walk(outputDir).filter(Files::isRegularFile).count();
        root.put("fileCount", fileCount);
        root.put("artifactFileId", artifact == null ? null : artifact.getId());
        JSONObject artifactJson = new JSONObject();
        if (artifact != null)
        {
            artifactJson.put("fileId", artifact.getId());
            artifactJson.put("originalName", artifact.getOriginalName());
            artifactJson.put("objectKey", artifact.getObjectKey());
            artifactJson.put("fileSize", artifact.getFileSize());
            artifactJson.put("storageType", artifact.getStorageType());
            artifactJson.put("uploadedTime", LocalDateTime.now().format(DISPLAY_TIME_FORMATTER));
        }
        root.put("artifact", artifactJson);
        return root.toJSONString();
    }
    private boolean isModelFile(String name)
    {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".pt") || lower.endsWith(".pth") || lower.endsWith(".keras")
                || lower.endsWith(".h5") || lower.endsWith(".onnx") || lower.endsWith(".pb");
    }

    private String guessMime(String name)
    {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".zip")) return "application/zip";
        if (lower.endsWith(".json")) return "application/json";
        if (lower.endsWith(".log") || lower.endsWith(".txt")) return "text/plain";
        return "application/octet-stream";
    }

    private void updateStage(Long jobId, String status, String stage, Integer progress, String reason)
    {
        MiningTrainingJob update = new MiningTrainingJob();
        update.setId(jobId);
        update.setStatus(status);
        update.setStage(stage);
        update.setProgress(progress);
        update.setFailReason(reason == null ? "" : reason);
        if (MiningConstants.STATUS_RUNNING.equals(status))
        {
            update.setStartedTime(new Date());
        }
        jobMapper.updateMiningTrainingJob(update);
    }

    private void updateTrainingDetailFromLog(Long jobId, String line)
    {
        if (StringUtils.isEmpty(line))
        {
            return;
        }
        Matcher matcher = YOLO_EPOCH_PATTERN.matcher(line);
        if (!matcher.find())
        {
            return;
        }
        try
        {
            int current = Integer.parseInt(matcher.group(1));
            int total = Integer.parseInt(matcher.group(2));
            if (total <= 0 || current <= 0 || current > total)
            {
                return;
            }
            MiningTrainingJob update = new MiningTrainingJob();
            update.setId(jobId);
            update.setMetricsJson(buildTrainingDetailMetrics(current, total));
            jobMapper.updateMiningTrainingJob(update);
        }
        catch (Exception e)
        {
            // Ignore non-epoch numeric fragments in third-party training output.
        }
    }

    private String buildTrainingDetailMetrics(int current, int total)
    {
        JSONObject root = new JSONObject();
        JSONObject epoch = new JSONObject();
        epoch.put("current", current);
        epoch.put("total", total);
        root.put("epoch", epoch);
        root.put("phase", "TRAINING");
        return root.toJSONString();
    }

    private String buildCleanupOutputSummary(String outputSummary, boolean cleaned, String message)
    {
        JSONObject root = parseJsonObject(outputSummary);
        JSONObject cleanup = new JSONObject();
        cleanup.put("checked", true);
        cleanup.put("cleaned", cleaned);
        cleanup.put("message", message);
        cleanup.put("time", LocalDateTime.now().format(DISPLAY_TIME_FORMATTER));
        root.put("cleanup", cleanup);
        return root.toJSONString();
    }

    private JSONObject parseJsonObject(String value)
    {
        if (StringUtils.isEmpty(value))
        {
            return new JSONObject();
        }
        try
        {
            return JSON.parseObject(value);
        }
        catch (Exception e)
        {
            return new JSONObject();
        }
    }

    private void handleTrainingImageFailure(Long taskId, Long jobId, String reason)
    {
        taskLogService.log(taskId, "ERROR", reason);
        MiningTask task = new MiningTask();
        task.setId(taskId);
        task.setStatus(MiningConstants.STATUS_FAILED);
        task.setFailReason(reason);
        task.setFinishedTime(new Date());
        taskService.updateMiningTask(task);
        failJob(jobId, reason);
    }
    private void handleTrainingFailure(Long taskId, Long jobId, String reason)
    {
        taskLogService.log(taskId, "ERROR", "Training failed: " + reason);
        taskService.processFailure(taskId, reason);
        MiningTask latestTask = taskService.selectMiningTaskById(taskId);
        if (latestTask != null && MiningConstants.STATUS_RETRYING.equals(latestTask.getStatus()))
        {
            retryingJob(jobId, reason);
        }
        else
        {
            failJob(jobId, reason);
        }
    }

    private void retryingJob(Long jobId, String reason)
    {
        MiningTrainingJob update = new MiningTrainingJob();
        update.setId(jobId);
        update.setStatus(MiningConstants.STATUS_RETRYING);
        update.setStage("RETRYING");
        update.setFailReason(reason);
        jobMapper.updateMiningTrainingJob(update);
    }

    private void failJob(Long jobId, String reason)
    {
        MiningTrainingJob update = new MiningTrainingJob();
        update.setId(jobId);
        update.setStatus(MiningConstants.STATUS_FAILED);
        update.setStage("FAILED");
        update.setFailReason(reason);
        update.setFinishedTime(new Date());
        jobMapper.updateMiningTrainingJob(update);
    }

    private void timeoutJob(Long jobId, String reason)
    {
        MiningTrainingJob update = new MiningTrainingJob();
        update.setId(jobId);
        update.setStatus(MiningConstants.STATUS_TIMEOUT);
        update.setStage("TIMEOUT");
        update.setFailReason(reason);
        update.setFinishedTime(new Date());
        jobMapper.updateMiningTrainingJob(update);
    }

    private boolean isTerminal(String status)
    {
        return MiningConstants.STATUS_SUCCESS.equals(status)
                || MiningConstants.STATUS_FAILED.equals(status)
                || MiningConstants.STATUS_CANCELLED.equals(status)
                || MiningConstants.STATUS_TIMEOUT.equals(status);
    }

    private String generateJobNo()
    {
        return "TR" + LocalDateTime.now().format(JOB_NO_FORMATTER)
                + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    private String safeJson(String json)
    {
        return StringUtils.isEmpty(json) ? "{}" : json;
    }

    private String truncate(String value, int max)
    {
        if (value == null) return "";
        return value.length() > max ? value.substring(0, max) : value;
    }
    private List<String> buildCommand(String entrypoint)
    {
        List<String> command = splitCommand(StringUtils.isEmpty(entrypoint) ? DEFAULT_ENTRYPOINT : entrypoint);
        if (command.isEmpty() || !"python".equalsIgnoreCase(command.get(0)))
        {
            return command;
        }
        List<String> resolved = splitCommand(StringUtils.isEmpty(pythonCommand) ? DEFAULT_PYTHON_COMMAND : pythonCommand);
        if (resolved.isEmpty())
        {
            return command;
        }
        resolved.addAll(command.subList(1, command.size()));
        return resolved;
    }


    private void validateTrainingCommand(List<String> command)
    {
        if (command == null || command.isEmpty())
        {
            throw new ServiceException("Training command is empty. Please check algorithm entrypoint.");
        }
        String executable = command.get(0);
        if (StringUtils.isEmpty(executable))
        {
            throw new ServiceException("Training executable is empty. Please check algorithm entrypoint.");
        }
        Path executablePath = Path.of(executable);
        if (executablePath.isAbsolute() && !Files.isRegularFile(executablePath))
        {
            throw new ServiceException("Configured training Python executable does not exist: " + executable
                    + ". Please set MINING_PYTHON_COMMAND to an available Python command, such as 'python' or a valid python.exe path.");
        }
        if (isPythonCommand(command))
        {
            validatePythonRuntime(command);
        }
    }

    private boolean isPythonCommand(List<String> command)
    {
        String executableName = Path.of(command.get(0)).getFileName().toString().toLowerCase(Locale.ROOT);
        return "python".equals(executableName) || "python.exe".equals(executableName)
                || "py".equals(executableName) || "py.exe".equals(executableName);
    }

    private void validatePythonRuntime(List<String> command)
    {
        List<String> versionCommand = buildPythonVersionCommand(command);
        try
        {
            Process process = new ProcessBuilder(versionCommand).redirectErrorStream(true).start();
            boolean finished = process.waitFor(10, TimeUnit.SECONDS);
            if (!finished)
            {
                process.destroyForcibly();
                throw new ServiceException("Training Python precheck timed out. Command: " + formatCommand(versionCommand));
            }
            String output = readProcessOutput(process);
            if (process.exitValue() != 0)
            {
                throw new ServiceException("Training Python precheck failed. Command: " + formatCommand(versionCommand)
                        + ". Output: " + truncate(output, 500));
            }
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("Training Python precheck failed. Command: " + formatCommand(versionCommand)
                    + ". " + e.getMessage());
        }
    }

    private List<String> buildPythonVersionCommand(List<String> command)
    {
        List<String> versionCommand = new ArrayList<>();
        versionCommand.add(command.get(0));
        for (int i = 1; i < command.size(); i++)
        {
            String token = command.get(i);
            if ("-m".equals(token) || "-c".equals(token) || !token.startsWith("-"))
            {
                break;
            }
            versionCommand.add(token);
        }
        versionCommand.add("--version");
        return versionCommand;
    }

    private String readProcessOutput(Process process) throws IOException
    {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8)))
        {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    private String formatCommand(List<String> command)
    {
        return command.stream()
                .map(token -> token.contains(" ") ? "\"" + token + "\"" : token)
                .collect(Collectors.joining(" "));
    }
    private List<String> splitCommand(String command)
    {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuote = false;
        char quote = 0;
        for (int i = 0; i < command.length(); i++)
        {
            char ch = command.charAt(i);
            if ((ch == '"' || ch == '\'') && (!inQuote || quote == ch))
            {
                inQuote = !inQuote;
                quote = inQuote ? ch : 0;
            }
            else if (Character.isWhitespace(ch) && !inQuote)
            {
                if (current.length() > 0)
                {
                    result.add(current.toString());
                    current.setLength(0);
                }
            }
            else
            {
                current.append(ch);
            }
        }
        if (current.length() > 0)
        {
            result.add(current.toString());
        }
        return result;
    }

    private AlgorithmManifest buildAlgorithmManifest(MiningTrainingAlgorithm algorithm)
    {
        AlgorithmManifest manifest = new AlgorithmManifest();
        manifest.setName(algorithm.getAlgorithmName());
        manifest.setTaskType(algorithm.getAlgorithmType());
        manifest.setFramework(algorithm.getFramework());
        manifest.setEntrypoint(algorithm.getEntrypoint());
        if ("OBJECT_DETECTION".equalsIgnoreCase(algorithm.getAlgorithmType()))
        {
            manifest.getAcceptedFormats().add("YOLO_DETECT");
            manifest.getAcceptedFormats().add("COCO_DETECT");
        }
        return manifest;
    }
}

















