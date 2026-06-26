package com.ruoyi.mining.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.deploy.DeployResult;
import com.ruoyi.mining.deploy.ModelImageArchiveImporter;
import com.ruoyi.mining.deploy.ModelImageRefParser;
import com.ruoyi.mining.deploy.ModelDeployProvider;
import com.ruoyi.mining.deploy.ModelDeployProviderSelector;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelApiConfig;
import com.ruoyi.mining.domain.MiningModelBuildTask;
import com.ruoyi.mining.domain.MiningModelDeploy;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.domain.MiningModelIoTemplate;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.mapper.MiningModelApiConfigMapper;
import com.ruoyi.mining.mapper.MiningModelDeployMapper;
import com.ruoyi.mining.mapper.MiningModelMapper;
import com.ruoyi.mining.mapper.MiningModelVersionMapper;
import com.ruoyi.mining.domain.MiningModelVersion;
import com.ruoyi.mining.service.IMiningModelBuildTaskService;
import com.ruoyi.mining.service.IMiningModelVersionService;
import com.ruoyi.mining.service.IMiningModelImageService;
import com.ruoyi.mining.service.IMiningModelDeployService;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.service.IMiningModelService;
import com.ruoyi.mining.service.IMiningModelIoTemplateService;
import com.ruoyi.mining.service.IMiningTaskService;
import com.ruoyi.mining.service.TaskQueueService;

@Service
public class MiningModelServiceImpl implements IMiningModelService
{
    private static final Logger log = LoggerFactory.getLogger(MiningModelServiceImpl.class);
    private static final DateTimeFormatter BT_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Pattern MARKDOWN_LINK_NAME = Pattern.compile("^\\[([^\\]]+)]\\([^)]+\\)$");
    private static final String SOURCE_TYPE_ARCHIVE = "ARCHIVE";
    private static final String SOURCE_TYPE_IMAGE_REF = "IMAGE_REF";

    @Autowired
    private MiningModelMapper miningModelMapper;

    @Autowired
    private MiningModelVersionMapper versionMapper;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private IMiningModelImageService miningModelImageService;

    @Autowired
    private IMiningModelBuildTaskService buildTaskService;

    @Autowired
    private TaskQueueService taskQueueService;

    @Autowired
    private IMiningModelVersionService versionService;

    @Autowired
    private MiningModelDeployMapper deployMapper;

    @Autowired
    private MiningModelApiConfigMapper apiConfigMapper;

    @Autowired
    private ModelDeployProviderSelector deployProviderSelector;

    @Autowired
    private IMiningModelDeployService miningModelDeployService;

    @Autowired
    private IMiningFileRecordService miningFileRecordService;

    @Autowired
    private ModelImageArchiveImporter imageArchiveImporter;

    @Autowired
    private IMiningModelIoTemplateService ioTemplateService;

    @Autowired
    private ModelSchemaDetector modelSchemaDetector;

    @Override
    public MiningModel selectMiningModelById(Long id)
    {
        return miningModelMapper.selectMiningModelById(id);
    }

    @Override
    public List<MiningModel> selectMiningModelList(MiningModel miningModel)
    {
        return miningModelMapper.selectMiningModelList(miningModel);
    }

    @Override
    public int insertMiningModel(MiningModel miningModel)
    {
        if (miningModel.getStatus() == null || miningModel.getStatus().isEmpty())
        {
            miningModel.setStatus(MiningConstants.MODEL_STATUS_PENDING_PARSE);
        }
        int rows = miningModelMapper.insertMiningModel(miningModel);
        // Auto-create default version record so API config has a valid version_id
        if (miningModel.getId() != null)
        {
            try
            {
                ensureCurrentVersionId(miningModel.getId(), miningModel.getCreateBy());
            }
            catch (Exception e)
            {
                log.warn("Failed to auto-create version for model {}: {}", miningModel.getId(), e.getMessage());
            }
        }
        return rows;
    }

    @Override
    public int updateMiningModel(MiningModel miningModel)
    {
        return miningModelMapper.updateMiningModel(miningModel);
    }

    @Override
    @Transactional
    public MiningModel uploadModel(String modelName, String modelType, String versionNo,
            Integer containerPort, String healthCheckPath, String predictPath,
            String inputSchema, String outputSchema, String sourceType, String imageRef,
            MultipartFile file, String createBy)
    {
        String normalizedName = normalizeModelName(modelName);
        String normalizedSourceType = normalizeSourceType(sourceType);
        int servicePort = containerPort == null || containerPort <= 0 ? 8000 : containerPort;
        String normalizedHealthPath = normalizePath(healthCheckPath, "/health");
        String normalizedPredictPath = normalizePath(predictPath, "/predict");
        String normalizedVersion = versionNo == null || versionNo.trim().isEmpty() ? "1.0.0" : versionNo.trim();

        MiningModel model = new MiningModel();
        model.setModelName(normalizedName);
        model.setModelType(modelType);
        model.setStatus(MiningConstants.MODEL_STATUS_UPLOADED);
        model.setVisibility("PUBLIC");
        model.setCreateBy(createBy);
        miningModelMapper.insertMiningModel(model);

        MiningFileRecord fileRecord = null;
        try
        {
            Long packageFileId = null;
            if (SOURCE_TYPE_ARCHIVE.equals(normalizedSourceType))
            {
                validateImageArchive(file);
                fileRecord = miningFileRecordService.uploadFile(file, "MODEL_IMAGE_ARCHIVE", model.getId(), createBy);
                packageFileId = fileRecord.getId();
            }

            com.ruoyi.mining.domain.MiningModelVersion version = versionService.createVersion(
                    model.getId(), normalizedVersion, packageFileId, createBy);

            MiningModelImage image = SOURCE_TYPE_IMAGE_REF.equals(normalizedSourceType)
                    ? createImageFromRef(model.getId(), version.getId(), imageRef, servicePort,
                            normalizedHealthPath, normalizedPredictPath, createBy)
                    : createImageFromArchive(model.getId(), version.getId(), fileRecord, servicePort,
                            normalizedHealthPath, normalizedPredictPath, createBy);

            miningModelImageService.insertMiningModelImage(image);

            MiningModelIoTemplate template = new MiningModelIoTemplate();
            template.setModelId(model.getId());
            template.setVersionId(version.getId());
            template.setInputSchema(normalizeJson(inputSchema));
            template.setOutputSchema(normalizeJson(outputSchema));
            template.setExampleRequest("{}");
            template.setExampleResponse("{}");
            ioTemplateService.saveOrUpdate(template);

            changeStatus(model.getId(), MiningConstants.MODEL_STATUS_IMAGE_READY, createBy);
            deployNow(model.getId(), createBy);
            return miningModelMapper.selectMiningModelById(model.getId());
        }
        catch (RuntimeException e)
        {
            if (fileRecord != null && fileRecord.getId() != null)
            {
                miningFileRecordService.deleteMiningFileRecordById(fileRecord.getId());
            }
            throw e;
        }
    }

    private MiningModelImage createImageFromArchive(Long modelId, Long versionId, MiningFileRecord fileRecord,
            int servicePort, String healthCheckPath, String predictPath, String createBy)
    {
        changeStatus(modelId, "IMPORTING", createBy);
        ModelImageArchiveImporter.ImportResult imported = imageArchiveImporter.importArchive(fileRecord);
        String[] imageParts = splitImageRef(imported.getImageRef());

        MiningModelImage image = new MiningModelImage();
        image.setModelId(modelId);
        image.setVersionId(versionId);
        image.setRegistry("local");
        image.setProject("archive");
        image.setImageName(imageParts[0]);
        image.setTag(imageParts[1]);
        image.setDigest(imported.getImageId());
        image.setPort(servicePort);
        image.setHealthCheckPath(healthCheckPath);
        image.setPredictPath(predictPath);
        image.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
        image.setScanStatus("LOADED");
        image.setCreateBy(createBy);
        return image;
    }

    private MiningModelImage createImageFromRef(Long modelId, Long versionId, String imageRef,
            int servicePort, String healthCheckPath, String predictPath, String createBy)
    {
        ModelImageRefParser.ImageRef parsed = new ModelImageRefParser().parse(imageRef);

        MiningModelImage image = new MiningModelImage();
        image.setModelId(modelId);
        image.setVersionId(versionId);
        image.setRegistry(parsed.getRegistry());
        image.setProject(parsed.getProject());
        image.setImageName(parsed.getImageName());
        image.setTag(parsed.getTag());
        image.setDigest(parsed.getDigest());
        image.setPort(servicePort);
        image.setHealthCheckPath(healthCheckPath);
        image.setPredictPath(predictPath);
        image.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
        image.setScanStatus("REGISTERED");
        image.setCreateBy(createBy);
        return image;
    }

    @Override
    @Transactional
    public int deleteMiningModel(Long id)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }

        miningModelDeployService.stopForDelete(id);
        miningModelMapper.deleteModelCallLogs(id);
        miningModelMapper.deleteModelDeploys(id);
        miningModelMapper.deleteModelApiConfigs(id);
        miningModelMapper.deleteModelIoTemplates(id);
        miningModelMapper.deleteModelBuildTasks(id);
        miningModelMapper.deleteModelTestRecords(id);
        miningModelMapper.clearDatasetCallModelReferences(id);
        miningModelMapper.deleteModelImages(id);
        miningModelMapper.deleteModelVersions(id);
        return miningModelMapper.deleteMiningModelById(id);
    }

    @Override
    public MiningTask createParseTask(Long id, String createBy)
    {
        return createModelTask(id, createBy, MiningConstants.TASK_MODEL_PACKAGE_PARSE,
                MiningConstants.MODEL_STATUS_PENDING_PARSE);
    }

    @Override
    public MiningTask createImageValidateTask(Long id, String createBy)
    {
        return createModelTask(id, createBy, MiningConstants.TASK_IMAGE_VALIDATE,
                MiningConstants.MODEL_STATUS_PENDING_IMAGE_VALIDATE);
    }

    @Override
    public MiningTask createImageBuildTask(Long id, String createBy)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }

        List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(id);
        if (images.isEmpty())
        {
            throw new ServiceException("No image registered for this model. Please register a Harbor image first.");
        }

        MiningModelImage image = images.get(0);

        // Create build task record
        MiningModelBuildTask buildTask = new MiningModelBuildTask();
        buildTask.setTaskNo(generateBuildTaskNo());
        buildTask.setModelId(id);
        buildTask.setVersionId(ensureCurrentVersionId(id, createBy));
        buildTask.setImageId(image.getId());
        buildTask.setStatus(MiningConstants.BUILD_TASK_STATUS_PENDING);
        buildTask.setCreateBy(createBy);
        buildTaskService.create(buildTask);

        // Set model to IMAGE_BUILDING and image to BUILDING
        changeStatus(id, MiningConstants.MODEL_STATUS_IMAGE_BUILDING, createBy);

        MiningModelImage imgUpdate = new MiningModelImage();
        imgUpdate.setId(image.getId());
        imgUpdate.setStatus(MiningConstants.IMAGE_STATUS_BUILDING);
        miningModelImageService.updateMiningModelImage(imgUpdate);

        // Create generic task for worker consumption
        MiningTask task = miningTaskService.createTask(MiningConstants.TASK_IMAGE_BUILD,
                "BUILD_TASK", buildTask.getId(), createBy);

        // Enqueue to Redis Stream
        taskQueueService.enqueueTask(task.getId());

        log.info("Image build task created: buildTaskId={}, modelId={}, imageId={}",
                buildTask.getId(), id, image.getId());

        return task;
    }

    @Override
    public MiningTask createDeployTask(Long id, String createBy)
    {
        return createModelTask(id, createBy, MiningConstants.TASK_MODEL_DEPLOY,
                MiningConstants.MODEL_STATUS_PENDING_DEPLOY);
    }

    @Override
    public MiningTask createUndeployTask(Long id, String createBy)
    {
        return createModelTask(id, createBy, MiningConstants.TASK_MODEL_UNDEPLOY, null);
    }

    @Override
    public MiningTask createRedeployTask(Long id, String createBy)
    {
        return createModelTask(id, createBy, MiningConstants.TASK_MODEL_REDEPLOY,
                MiningConstants.MODEL_STATUS_PENDING_DEPLOY);
    }

    @Override
    public Map<String, Object> deployNow(Long id, String createBy)
    {
        return deployNowInternal(id, createBy, false);
    }

    @Override
    public Map<String, Object> redeployNow(Long id, String createBy)
    {
        return deployNowInternal(id, createBy, true);
    }

    @Override
    public Map<String, Object> stopNow(Long id, String createBy)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        if (!MiningConstants.MODEL_STATUS_RUNNING.equals(model.getDeployStatus()))
        {
            throw new ServiceException("Only running models can be stopped");
        }
        DeployResult result = deployProviderSelector.currentProvider().stop(id);
        if (!Boolean.TRUE.equals(result.getSuccess()))
        {
            throw new ServiceException("Stop failed: " + normalizeDeployError(result));
        }
        updateRuntimeState(id, MiningConstants.MODEL_STATUS_STOPPED, "STOPPED", "DISABLED", createBy, result);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", MiningConstants.MODEL_STATUS_STOPPED);
        return data;
    }

    @Override
    public Map<String, Object> startNow(Long id, String createBy)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        if (!MiningConstants.MODEL_STATUS_STOPPED.equals(model.getDeployStatus()))
        {
            throw new ServiceException("Only stopped models can be started");
        }
        DeployResult result = deployProviderSelector.currentProvider().restart(id);
        if (!Boolean.TRUE.equals(result.getSuccess()))
        {
            throw new ServiceException("Start failed: " + normalizeDeployError(result));
        }
        updateRuntimeState(id, MiningConstants.MODEL_STATUS_RUNNING, "HEALTHY", "ENABLED", createBy, result);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", MiningConstants.MODEL_STATUS_RUNNING);
        data.put("serviceUrl", result.getServiceUrl());
        data.put("apiUrl", result.getApiUrl());
        return data;
    }

    @Override
    public Map<String, Object> detectIoTemplate(Long id, String updateBy)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        MiningModelApiConfig config = apiConfigMapper.selectConfigByModelId(id);
        String serviceUrl = config != null && config.getServiceBaseUrl() != null
                ? config.getServiceBaseUrl() : model.getServiceUrl();
        String apiUrl = config != null && config.getApiUrl() != null
                ? config.getApiUrl() : model.getApiUrl();

        ModelSchemaDetector.DetectionResult result = modelSchemaDetector.detectIfMissing(
                id, ensureCurrentVersionId(id, updateBy), serviceUrl, apiUrl, 5, 1000);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("success", result.isSuccess());
        data.put("skipped", result.isSkipped());
        data.put("message", result.getMessage());
        data.put("serviceUrl", serviceUrl);
        data.put("apiUrl", apiUrl);
        return data;
    }

    private Map<String, Object> deployNowInternal(Long id, String createBy, boolean restart)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        Long versionId = ensureCurrentVersionId(id, createBy);
        model.setCurrentVersionId(versionId);

        MiningModelImage image = findReadyImage(id);
        ModelDeployProvider provider = deployProviderSelector.currentProvider();
        String deployMode = deployProviderSelector.currentMode();
        MiningModelDeploy deploy = createDeployRecord(model, image, createBy, deployMode);
        changeStatus(id, MiningConstants.MODEL_STATUS_DEPLOYING, createBy);

        DeployResult result = null;
        try
        {
            result = restart ? provider.restart(id) : provider.deploy(id);
            if (!Boolean.TRUE.equals(result.getSuccess()))
            {
                String reason = normalizeDeployError(result);
                recordDeployFailure(deploy, createBy, result.getDeployLog(), reason);
                changeStatus(id, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
                throw new ServiceException("Deploy failed: " + reason);
            }

            MiningModelDeploy update = new MiningModelDeploy();
            update.setId(deploy.getId());
            update.setTargetType(defaultValue(result.getDeployMode(), deployMode));
            update.setTargetName(defaultValue(result.getServiceName(), deployProviderSelector.serviceName(id)));
            update.setNamespace(defaultValue(result.getNamespace(), deployProviderSelector.currentNamespace()));
            update.setDeployStatus(MiningConstants.MODEL_STATUS_RUNNING);
            update.setHealthStatus("HEALTHY");
            update.setServiceUrl(result.getServiceUrl());
            update.setApiUrl(result.getApiUrl());
            update.setDeployLog(result.getDeployLog());
            update.setContainerName(result.getContainerName());
            update.setHostPort(result.getPort());
            update.setDeployedTime(new Date());
            update.setUpdateBy(createBy);
            deployMapper.updateMiningModelDeploy(update);

            MiningModelApiConfig config = new MiningModelApiConfig();
            config.setModelId(id);
            config.setVersionId(model.getCurrentVersionId());
            config.setServiceBaseUrl(result.getServiceUrl());
            config.setApiUrl(result.getApiUrl());
            config.setMethod("POST");
            config.setAuthType("NONE");
            config.setTimeoutMs(60000);
            config.setRetryTimes(1);
            config.setStatus("ENABLED");
            config.setCreateBy(createBy);
            saveOrUpdateApiConfig(config);
            modelSchemaDetector.detectIfMissing(id, model.getCurrentVersionId(),
                    result.getServiceUrl(), result.getApiUrl());

            MiningModelImage imageUpdate = new MiningModelImage();
            imageUpdate.setId(image.getId());
            imageUpdate.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
            imageUpdate.setScanStatus("PUSHED");
            miningModelImageService.updateMiningModelImage(imageUpdate);

            MiningModel modelUrlUpdate = new MiningModel();
            modelUrlUpdate.setId(id);
            modelUrlUpdate.setServiceUrl(result.getServiceUrl());
            modelUrlUpdate.setApiUrl(result.getApiUrl());
            modelUrlUpdate.setUpdateBy(createBy);
            miningModelMapper.updateMiningModel(modelUrlUpdate);

            changeStatus(id, MiningConstants.MODEL_STATUS_RUNNING, createBy);

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("deployMode", result.getDeployMode());
            data.put("containerName", result.getContainerName());
            data.put("serviceName", result.getServiceName());
            data.put("namespace", result.getNamespace());
            data.put("host", result.getHost());
            data.put("port", result.getPort());
            data.put("serviceUrl", result.getServiceUrl());
            data.put("apiUrl", result.getApiUrl());
            return data;
        }
        catch (RuntimeException e)
        {
            if (result != null && !Boolean.TRUE.equals(result.getSuccess()))
            {
                throw e;
            }
            String reason = normalizeDeployError(e);
            recordDeployFailure(deploy, createBy, reason, reason);
            changeStatus(id, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
            throw new ServiceException("Deploy failed: " + reason);
        }
    }

    @Override
    public void changeStatus(Long id, String newStatus, String updateBy)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        MiningModel update = new MiningModel();
        update.setId(id);
        update.setStatus(newStatus);
        if (MiningConstants.MODEL_STATUS_DEPLOYING.equals(newStatus)
                || MiningConstants.MODEL_STATUS_RUNNING.equals(newStatus)
                || MiningConstants.MODEL_STATUS_DEPLOY_FAILED.equals(newStatus)
                || MiningConstants.MODEL_STATUS_STOPPED.equals(newStatus))
        {
            update.setDeployStatus(newStatus);
        }
        update.setUpdateBy(updateBy);
        miningModelMapper.updateMiningModel(update);
        log.info("Model {} status: {} -> {}", id, model.getStatus(), newStatus);
    }

    @Override
    public MiningModelImage registerImage(Long modelId, String registry, String project,
            String imageName, String tag, String digest, Integer port, String healthCheckPath,
            String predictPath, String createBy)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }

        MiningModelImage image = new MiningModelImage();
        image.setModelId(modelId);
        image.setVersionId(model.getCurrentVersionId());
        image.setRegistry(registry);
        image.setProject(project);
        image.setImageName(imageName);
        image.setTag(tag);
        image.setDigest(digest);
        image.setPort(port);
        image.setHealthCheckPath(healthCheckPath);
        image.setPredictPath(predictPath);
        image.setStatus("PENDING");
        image.setScanStatus("PENDING");
        miningModelImageService.insertMiningModelImage(image);

        log.info("Registered image for model {}: {}/{}/{}:{}",
                modelId, registry, project, imageName, tag);

        return image;
    }

    @Override
    public List<MiningModelImage> listImages(Long modelId)
    {
        return miningModelImageService.selectMiningModelImageByModelId(modelId);
    }

    private MiningTask createModelTask(Long id, String createBy, String taskType, String nextStatus)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        if (nextStatus != null)
        {
            MiningModel update = new MiningModel();
            update.setId(id);
            update.setStatus(nextStatus);
            update.setUpdateBy(createBy);
            miningModelMapper.updateMiningModel(update);
        }
        MiningTask task = miningTaskService.createTask(taskType, "MODEL", id, createBy);
        taskQueueService.enqueueTask(task.getId());
        return task;
    }

    private MiningModelImage findReadyImage(Long modelId)
    {
        List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(modelId);
        for (MiningModelImage image : images)
        {
            if (MiningConstants.IMAGE_STATUS_IMAGE_READY.equals(image.getStatus()))
            {
                return image;
            }
        }
        if (!images.isEmpty())
        {
            return images.get(0);
        }
        throw new ServiceException("No image metadata registered for model " + modelId);
    }

    private MiningModelDeploy createDeployRecord(MiningModel model, MiningModelImage image, String createBy,
            String deployMode)
    {
        MiningModelDeploy deploy = new MiningModelDeploy();
        deploy.setModelId(model.getId());
        deploy.setVersionId(model.getCurrentVersionId());
        deploy.setImageId(image.getId());
        deploy.setTargetType(deployMode);
        deploy.setTargetName(deployProviderSelector.serviceName(model.getId()));
        deploy.setNamespace(deployProviderSelector.currentNamespace());
        deploy.setDeployStatus(MiningConstants.MODEL_STATUS_DEPLOYING);
        deploy.setContainerName(deployProviderSelector.serviceName(model.getId()));
        deploy.setCreateBy(createBy);
        deployMapper.insertMiningModelDeploy(deploy);
        return deploy;
    }

    private void saveOrUpdateApiConfig(MiningModelApiConfig config)
    {
        MiningModelApiConfig existing = apiConfigMapper.selectConfigByModelId(config.getModelId());
        if (existing != null)
        {
            config.setId(existing.getId());
            config.setUpdateBy(config.getCreateBy());
            apiConfigMapper.updateMiningModelApiConfig(config);
        }
        else
        {
            apiConfigMapper.insertMiningModelApiConfig(config);
        }
    }

    private void updateRuntimeState(Long modelId, String status, String healthStatus,
            String apiStatus, String updateBy, DeployResult result)
    {
        MiningModelDeploy deploy = deployMapper.selectByModelId(modelId);
        if (deploy != null)
        {
            MiningModelDeploy update = new MiningModelDeploy();
            update.setId(deploy.getId());
            update.setDeployStatus(status);
            update.setHealthStatus(healthStatus);
            update.setDeployLog(result.getDeployLog());
            update.setUpdateBy(updateBy);
            if (MiningConstants.MODEL_STATUS_STOPPED.equals(status)) update.setStoppedTime(new Date());
            if (MiningConstants.MODEL_STATUS_RUNNING.equals(status)) update.setDeployedTime(new Date());
            deployMapper.updateMiningModelDeploy(update);
        }
        changeStatus(modelId, status, updateBy);
        MiningModelApiConfig config = apiConfigMapper.selectConfigByModelId(modelId);
        if (config != null)
        {
            config.setStatus(apiStatus);
            config.setUpdateBy(updateBy);
            apiConfigMapper.updateMiningModelApiConfig(config);
        }
    }

    private void recordDeployFailure(MiningModelDeploy deploy, String updateBy, String deployLog, String reason)
    {
        MiningModelDeploy update = new MiningModelDeploy();
        update.setId(deploy.getId());
        update.setDeployStatus(MiningConstants.MODEL_STATUS_DEPLOY_FAILED);
        update.setHealthStatus("UNHEALTHY");
        update.setDeployLog(defaultValue(deployLog, reason));
        update.setFailReason(reason);
        update.setUpdateBy(updateBy);
        deployMapper.updateMiningModelDeploy(update);
    }

    private String normalizeDeployError(DeployResult result)
    {
        if (result == null)
        {
            return "Deploy failed";
        }
        String reason = defaultValue(result.getFailReason(), result.getMessage());
        return defaultValue(reason, "Deploy failed");
    }

    private String normalizeDeployError(Exception e)
    {
        String message = e.getMessage();
        if (message == null || message.trim().isEmpty())
        {
            return "Deploy failed";
        }
        return message;
    }

    private String defaultValue(String value, String defaultValue)
    {
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }

    private String normalizeSourceType(String value)
    {
        String type = value == null || value.trim().isEmpty()
                ? SOURCE_TYPE_ARCHIVE : value.trim().toUpperCase();
        if (!SOURCE_TYPE_ARCHIVE.equals(type) && !SOURCE_TYPE_IMAGE_REF.equals(type))
        {
            throw new ServiceException("Unsupported model image source type");
        }
        return type;
    }

    private void validateImageArchive(MultipartFile file)
    {
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("Docker image archive is required");
        }
        String originalName = file.getOriginalFilename();
        String lowerName = originalName == null ? "" : originalName.toLowerCase();
        if (!(lowerName.endsWith(".tar") || lowerName.endsWith(".tar.gz") || lowerName.endsWith(".tgz")))
        {
            throw new ServiceException("Only .tar, .tar.gz or .tgz Docker image archives are supported");
        }
    }

    private String normalizePath(String value, String defaultValue)
    {
        String path = value == null || value.trim().isEmpty() ? defaultValue : value.trim();
        return path.startsWith("/") ? path : "/" + path;
    }

    private String normalizeJson(String value)
    {
        if (value == null || value.trim().isEmpty()) return "{}";
        try
        {
            com.alibaba.fastjson2.JSON.parse(value);
            return value;
        }
        catch (Exception e)
        {
            throw new ServiceException("Input/output Schema must be valid JSON");
        }
    }

    private String normalizeModelName(String value)
    {
        String name = value == null ? "" : value.trim();
        Matcher matcher = MARKDOWN_LINK_NAME.matcher(name);
        if (matcher.matches())
        {
            name = matcher.group(1).trim();
        }
        if (name.isEmpty())
        {
            throw new ServiceException("Model name is required");
        }
        if (name.length() > 64)
        {
            throw new ServiceException("Model name cannot exceed 64 characters");
        }
        if (name.contains("/") || name.contains("\\")
                || name.matches("(?i).*\\.(tar|tar\\.gz|tgz)$"))
        {
            throw new ServiceException("Model name cannot contain a file path or image archive name");
        }
        return name;
    }

    private String[] splitImageRef(String imageRef)
    {
        int slash = imageRef.lastIndexOf('/');
        int colon = imageRef.lastIndexOf(':');
        if (colon <= slash)
        {
            return new String[] { imageRef, "latest" };
        }
        return new String[] { imageRef.substring(0, colon), imageRef.substring(colon + 1) };
    }

    /**
     * Ensure the model has a current_version_id. If not, auto-create or find one.
     * Returns the versionId (never null).
     */
    public Long ensureCurrentVersionId(Long modelId, String username)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model does not exist: " + modelId);
        }
        // Already has a version
        if (model.getCurrentVersionId() != null)
        {
            return model.getCurrentVersionId();
        }
        // Try to find latest version for this model
        MiningModelVersion query = new MiningModelVersion();
        query.setModelId(modelId);
        java.util.List<MiningModelVersion> versions = versionMapper.selectMiningModelVersionList(query);
        if (versions != null && !versions.isEmpty())
        {
            Long vid = versions.get(0).getId();
            MiningModel update = new MiningModel();
            update.setId(modelId);
            update.setCurrentVersionId(vid);
            miningModelMapper.updateMiningModel(update);
            log.info("Restored current_version_id for model {}: {}", modelId, vid);
            return vid;
        }
        // No version at all - create default
        MiningModelVersion newVer = new MiningModelVersion();
        newVer.setModelId(modelId);
        newVer.setVersionNo("1.0.0");
        newVer.setStatus(MiningConstants.MODEL_STATUS_UPLOADED);
        newVer.setCreateBy(username != null ? username : "system");
        versionMapper.insertMiningModelVersion(newVer);
        MiningModel update = new MiningModel();
        update.setId(modelId);
        update.setCurrentVersionId(newVer.getId());
        miningModelMapper.updateMiningModel(update);
        log.info("Auto-created default version for model {}: versionId={}", modelId, newVer.getId());
        return newVer.getId();
    }

    private String generateBuildTaskNo()
    {
        return "BT" + LocalDateTime.now().format(BT_FORMATTER)
                + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
