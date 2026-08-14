package com.ruoyi.mining.service.impl;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.deploy.AlgorithmArtifactImageBuilder;
import com.ruoyi.mining.deploy.DeployResult;
import com.ruoyi.mining.deploy.DeployStatusResult;
import com.ruoyi.mining.deploy.ModelImageArchiveImporter;
import com.ruoyi.mining.deploy.ModelImageRefParser;
import com.ruoyi.mining.deploy.ModelPackageArchiveImporter;
import com.ruoyi.mining.deploy.ModelDeployProvider;
import com.ruoyi.mining.deploy.ModelDeployProviderSelector;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelApiConfig;
import com.ruoyi.mining.domain.MiningModelDeploy;
import com.ruoyi.mining.domain.ResourceCategoryStandard;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.domain.MiningModelIoTemplate;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;
import com.ruoyi.mining.domain.MiningTrainingJob;
import com.ruoyi.mining.mapper.MiningModelApiConfigMapper;
import com.ruoyi.mining.mapper.MiningModelDeployMapper;
import com.ruoyi.mining.mapper.MiningModelImageMapper;
import com.ruoyi.mining.mapper.MiningModelMapper;
import com.ruoyi.mining.mapper.MiningModelVersionMapper;
import com.ruoyi.mining.mapper.ResourceCategoryStandardMapper;
import com.ruoyi.mining.mapper.MiningTrainingAlgorithmMapper;
import com.ruoyi.mining.mapper.MiningTrainingJobMapper;
import com.ruoyi.mining.domain.MiningModelVersion;
import com.ruoyi.mining.service.IMiningModelVersionService;
import com.ruoyi.mining.service.IMiningModelImageService;
import com.ruoyi.mining.service.IMiningModelDeployService;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.service.IMiningModelService;
import com.ruoyi.mining.service.IMiningModelService.DeploymentProgressListener;
import com.ruoyi.mining.service.IMiningModelIoTemplateService;
import com.ruoyi.mining.service.IMiningTaskService;
import com.ruoyi.mining.service.TaskQueueService;
import com.ruoyi.mining.training.TrainingImageEnsureService;

@Service
public class MiningModelServiceImpl implements IMiningModelService
{
    private static final Logger log = LoggerFactory.getLogger(MiningModelServiceImpl.class);
    private static final Pattern MARKDOWN_LINK_NAME = Pattern.compile("^\\[([^\\]]+)]\\([^)]+\\)$");
    private static final String SOURCE_TYPE_ARCHIVE = MiningConstants.SOURCE_TYPE_ARCHIVE;
    private static final String SOURCE_TYPE_IMAGE_REF = MiningConstants.SOURCE_TYPE_IMAGE_REF;
    private static final String SOURCE_TYPE_MODEL_PACKAGE = MiningConstants.SOURCE_TYPE_MODEL_PACKAGE;
    private static final String SOURCE_TYPE_ALGORITHM_ARTIFACT = MiningConstants.SOURCE_TYPE_ALGORITHM_ARTIFACT;
    private static final String DEFAULT_HEALTH_PATH = "/health";
    private static final String IMAGE_STATUS_PENDING_IMPORT = "PENDING_IMPORT";
    private static final String MODEL_CONTAINER_WORK_DIR = "/workspace";
    private final RestTemplate runtimeHealthRestTemplate = createRuntimeHealthRestTemplate();

    @Autowired
    private MiningModelMapper miningModelMapper;

    @Autowired
    private ResourceCategoryStandardMapper categoryStandardMapper;

    @Autowired
    private MiningModelVersionMapper versionMapper;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private IMiningModelImageService miningModelImageService;

    @Autowired
    private TaskQueueService taskQueueService;

    @Autowired
    private IMiningModelVersionService versionService;

    @Autowired
    private MiningModelDeployMapper deployMapper;

    @Autowired
    private MiningModelImageMapper imageMapper;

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
    private ModelPackageArchiveImporter modelPackageArchiveImporter;

    @Autowired
    private AlgorithmArtifactImageBuilder algorithmArtifactImageBuilder;

    @Autowired
    private IMiningModelIoTemplateService ioTemplateService;

    @Autowired
    private ModelSchemaDetector modelSchemaDetector;

    @Autowired
    private ModelImageRefParser imageRefParser;

    @Autowired
    private MiningTrainingAlgorithmMapper trainingAlgorithmMapper;

    @Autowired
    private MiningTrainingJobMapper trainingJobMapper;

    @Autowired
    private TrainingImageEnsureService trainingImageEnsureService;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    @Autowired
    @Lazy
    private MiningModelServiceImpl self;

    @Override
    public MiningModel selectMiningModelById(Long id)
    {
        return miningModelMapper.selectMiningModelById(id);
    }

    @Override
    public List<MiningModel> selectMiningModelList(MiningModel miningModel)
    {
        List<MiningModel> list = miningModelMapper.selectMiningModelList(miningModel);
        for (int i = 0; i < list.size(); i++)
        {
            MiningModel model = list.get(i);
            if (!isRuntimeMarkedRunning(model))
            {
                continue;
            }
            try
            {
                MiningModel synced = syncRuntimeStatus(model.getId(), false, "system");
                if (synced != null)
                {
                    list.set(i, synced);
                }
            }
            catch (Exception e)
            {
                log.warn("Failed to sync runtime status for model {} while listing: {}",
                        model.getId(), e.getMessage());
            }
        }
        return list;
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
    public MiningModel uploadModel(String modelName, String description, Long datasetSceneId, String modelType, String taskScene, String versionNo,
            Integer containerPort, Double cpuLimit, String memoryLimit, Integer gpuCount, String gpuDeviceIds,
            String healthCheckPath, String predictPath, String predictMethod, String predictHeaders, String inputSchema, String outputSchema,
            String sourceType, String imageRef, MultipartFile file, Long algorithmId, Long trainingJobId, String createBy)
    {
        String normalizedName = normalizeModelName(modelName);
        validateDatasetScene(datasetSceneId);
        String normalizedSourceType = normalizeSourceType(sourceType);
        int servicePort = containerPort == null || containerPort <= 0 ? 8000 : containerPort;
        Double normalizedCpuLimit = normalizeCpuLimit(cpuLimit);
        String normalizedMemoryLimit = normalizeMemoryLimit(memoryLimit);
        String normalizedGpuDeviceIds = normalizeGpuDeviceIds(gpuDeviceIds);
        Integer normalizedGpuCount = normalizeGpuCount(gpuCount, normalizedGpuDeviceIds);
        String normalizedHealthPath = normalizePath(healthCheckPath, "/health");
        String normalizedPredictPath = normalizePath(predictPath, "/predict");
        String normalizedPredictMethod = normalizePredictMethod(predictMethod);
        String normalizedPredictHeaders = normalizeHeaderJson(predictHeaders);
        String normalizedVersion = versionNo == null || versionNo.trim().isEmpty() ? "1.0.0" : versionNo.trim();

        MiningModel model = new MiningModel();
        model.setModelName(normalizedName);
        model.setDescription(description);
        model.setDatasetSceneId(datasetSceneId);
        model.setModelType(modelType);
        model.setTaskScene(normalizeTaskScene(taskScene));
        model.setStatus(MiningConstants.MODEL_STATUS_UPLOADED);
        model.setVisibility("PUBLIC");
        model.setCreateBy(createBy);
        miningModelMapper.insertMiningModel(model);

        MiningFileRecord fileRecord = null;
        MiningTrainingAlgorithm artifactAlgorithm = null;
        MiningTrainingJob artifactJob = null;
        Long packageFileId = null;
        if (SOURCE_TYPE_ARCHIVE.equals(normalizedSourceType))
        {
            validateImageArchive(file);
            fileRecord = miningFileRecordService.uploadFile(file, "MODEL_IMAGE_ARCHIVE", model.getId(), createBy);
            packageFileId = fileRecord.getId();
        }
        else if (SOURCE_TYPE_MODEL_PACKAGE.equals(normalizedSourceType))
        {
            validateModelPackage(file);
            fileRecord = miningFileRecordService.uploadFile(file, "MODEL_PACKAGE_ARCHIVE", model.getId(), createBy);
            packageFileId = fileRecord.getId();
        }
        else if (SOURCE_TYPE_ALGORITHM_ARTIFACT.equals(normalizedSourceType))
        {
            artifactAlgorithm = validateAlgorithmArtifact(algorithmId, trainingJobId);
            artifactJob = trainingJobMapper.selectMiningTrainingJobById(trainingJobId);
            fileRecord = miningFileRecordService.selectMiningFileRecordById(artifactJob.getArtifactFileId());
            packageFileId = artifactJob.getArtifactFileId();
        }

        com.ruoyi.mining.domain.MiningModelVersion version = versionService.createVersion(
                model.getId(), normalizedVersion, packageFileId, createBy);

        MiningModelImage image = SOURCE_TYPE_IMAGE_REF.equals(normalizedSourceType)
                ? createImageFromRef(model.getId(), version.getId(), imageRef, servicePort,
                        normalizedHealthPath, normalizedPredictPath, normalizedPredictMethod,
                        normalizedPredictHeaders, createBy)
                : createPendingImportImage(model.getId(), version.getId(), servicePort,
                        normalizedHealthPath, normalizedPredictPath, normalizedPredictMethod,
                        normalizedPredictHeaders, createBy);
        miningModelImageService.insertMiningModelImage(image);

        MiningModelIoTemplate template = new MiningModelIoTemplate();
        template.setModelId(model.getId());
        template.setVersionId(version.getId());
        template.setInputSchema(normalizeJson(inputSchema));
        template.setOutputSchema(normalizeJson(outputSchema));
        template.setExampleRequest("{}");
        template.setExampleResponse("{}");
        ioTemplateService.saveOrUpdate(template);

        if (SOURCE_TYPE_ARCHIVE.equals(normalizedSourceType) && fileRecord != null)
        {
            Long modelId = model.getId();
            Long versionId = version.getId();
            Long fileRecordId = fileRecord.getId();
            runAfterCommit(() -> self.asyncArchiveDeploy(modelId, versionId, fileRecordId,
                    servicePort, normalizedHealthPath, normalizedPredictPath,
                    normalizedPredictMethod, normalizedPredictHeaders,
                    normalizedCpuLimit, normalizedMemoryLimit, normalizedGpuCount,
                    normalizedGpuDeviceIds, createBy));
        }
        else if (SOURCE_TYPE_MODEL_PACKAGE.equals(normalizedSourceType) && fileRecord != null)
        {
            Long modelId = model.getId();
            Long versionId = version.getId();
            Long fileRecordId = fileRecord.getId();
            runAfterCommit(() -> self.asyncModelPackageDeploy(modelId, versionId, fileRecordId,
                    servicePort, normalizedHealthPath, normalizedPredictPath,
                    normalizedPredictMethod, normalizedPredictHeaders,
                    normalizedCpuLimit, normalizedMemoryLimit, normalizedGpuCount,
                    normalizedGpuDeviceIds, createBy));
        }
        else if (SOURCE_TYPE_ALGORITHM_ARTIFACT.equals(normalizedSourceType) && fileRecord != null)
        {
            Long modelId = model.getId();
            Long versionId = version.getId();
            Long selectedAlgorithmId = artifactAlgorithm.getId();
            Long selectedJobId = artifactJob.getId();
            Long artifactFileId = fileRecord.getId();
            runAfterCommit(() -> self.asyncAlgorithmArtifactDeploy(modelId, versionId, selectedAlgorithmId, selectedJobId, artifactFileId,
                    servicePort, normalizedHealthPath, normalizedPredictPath,
                    normalizedPredictMethod, normalizedPredictHeaders,
                    normalizedCpuLimit, normalizedMemoryLimit, normalizedGpuCount,
                    normalizedGpuDeviceIds, createBy));
        }
        else
        {
            changeStatus(model.getId(), MiningConstants.MODEL_STATUS_IMAGE_READY, createBy);
            Long modelId = model.getId();
            runAfterCommit(() -> self.asyncDeploy(modelId, normalizedCpuLimit, normalizedMemoryLimit,
                    normalizedGpuCount, normalizedGpuDeviceIds, createBy));
        }
        return miningModelMapper.selectMiningModelById(model.getId());
    }

    private MiningModelImage createPendingImportImage(Long modelId, Long versionId,
            int servicePort, String healthCheckPath, String predictPath, String predictMethod,
            String predictHeaders, String createBy)
    {
        MiningModelImage image = new MiningModelImage();
        image.setModelId(modelId);
        image.setVersionId(versionId);
        image.setRegistry("local");
        image.setProject("archive");
        image.setImageName("pending-import-" + modelId + "-" + versionId);
        image.setTag("latest");
        image.setPort(servicePort);
        image.setHealthCheckPath(healthCheckPath);
        image.setPredictPath(predictPath);
        image.setPredictMethod(predictMethod);
        image.setPredictHeaders(predictHeaders);
        image.setStatus(IMAGE_STATUS_PENDING_IMPORT);
        image.setScanStatus("UPLOADED");
        image.setCreateBy(createBy);
        return image;
    }

    @Async("modelDeployExecutor")
    public void asyncArchiveDeploy(Long modelId, Long versionId, Long fileRecordId,
            int servicePort, String healthCheckPath, String predictPath,
            String predictMethod, String predictHeaders,
            Double cpuLimit, String memoryLimit, Integer gpuCount, String gpuDeviceIds, String createBy)
    {
        try
        {
            log.info("Async archive deploy started for model {}", modelId);
            changeStatus(modelId, "IMPORTING", createBy);

            MiningFileRecord fileRecord = miningFileRecordService.selectMiningFileRecordById(fileRecordId);
            if (fileRecord == null)
            {
                markImageFailed(modelId, versionId, "IMPORT_FAILED", "Image archive file record not found");
                changeStatus(modelId, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
                return;
            }

            ModelImageArchiveImporter.ImportResult imported = imageArchiveImporter.importArchive(fileRecord);
            ModelImageRefParser.ImageRef parsed = imageRefParser.parseStructure(imported.getImageRef());

            MiningModelImage update = new MiningModelImage();
            update.setModelId(modelId);
            update.setVersionId(versionId);
            update.setRegistry("local");
            update.setProject(emptyIfNull(parsed.getProject()));
            update.setImageName(parsed.getImageName());
            update.setTag(parsed.getTag());
            update.setDigest(imported.getImageId());
            update.setPort(servicePort);
            update.setHealthCheckPath(healthCheckPath);
            update.setPredictPath(predictPath);
            update.setPredictMethod(predictMethod);
            update.setPredictHeaders(predictHeaders);
            update.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
            update.setScanStatus("LOADED");
            update.setCreateBy(createBy);

            List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(modelId);
            for (MiningModelImage image : images)
            {
                if (IMAGE_STATUS_PENDING_IMPORT.equals(image.getStatus())
                        || (image.getVersionId() != null && image.getVersionId().equals(versionId)))
                {
                    update.setId(image.getId());
                    imageMapper.updateLoadedImageInfo(update);
                    break;
                }
            }

            if (update.getId() == null)
            {
                miningModelImageService.insertMiningModelImage(update);
            }

            changeStatus(modelId, MiningConstants.MODEL_STATUS_IMAGE_READY, createBy);
            self.asyncDeploy(modelId, cpuLimit, memoryLimit, gpuCount, gpuDeviceIds, createBy);
        }
        catch (Exception e)
        {
            log.error("Async archive deploy failed for model {}: {}", modelId, e.getMessage(), e);
            markImageFailed(modelId, versionId, "IMPORT_FAILED", e.getMessage());
            changeStatus(modelId, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
        }
    }

    @Async("modelDeployExecutor")
    public void asyncModelPackageDeploy(Long modelId, Long versionId, Long fileRecordId,
            int servicePort, String healthCheckPath, String predictPath,
            String predictMethod, String predictHeaders,
            Double cpuLimit, String memoryLimit, Integer gpuCount, String gpuDeviceIds, String createBy)
    {
        try
        {
            log.info("Async model package deploy started for model {}", modelId);
            changeStatus(modelId, "IMAGE_BUILDING", createBy);
            markImageBuilding(modelId, versionId);

            MiningFileRecord fileRecord = miningFileRecordService.selectMiningFileRecordById(fileRecordId);
            if (fileRecord == null)
            {
                markImageFailed(modelId, versionId, "BUILD_FAILED", "Model package file record not found");
                changeStatus(modelId, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
                return;
            }

            ModelPackageArchiveImporter.ImportResult imported = modelPackageArchiveImporter.importPackage(
                    modelId, versionId, fileRecord, servicePort, healthCheckPath, predictPath, predictMethod);

            MiningModelImage update = new MiningModelImage();
            update.setModelId(modelId);
            update.setVersionId(versionId);
            update.setRegistry(imported.getRegistry());
            update.setProject(emptyIfNull(imported.getProject()));
            update.setImageName(imported.getImageName());
            update.setTag(imported.getTag());
            update.setDigest(imported.getImageId());
            update.setPort(imported.getPort());
            update.setHealthCheckPath(imported.getHealthCheckPath());
            update.setPredictPath(imported.getPredictPath());
            update.setPredictMethod(imported.getPredictMethod());
            update.setPredictHeaders(predictHeaders);
            update.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
            update.setScanStatus("BUILT_FROM_MODEL_PACKAGE");
            update.setCreateBy(createBy);

            List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(modelId);
            for (MiningModelImage image : images)
            {
                if (image.getVersionId() != null && image.getVersionId().equals(versionId))
                {
                    update.setId(image.getId());
                    imageMapper.updateLoadedImageInfo(update);
                    break;
                }
            }

            if (update.getId() == null)
            {
                miningModelImageService.insertMiningModelImage(update);
            }

            changeStatus(modelId, MiningConstants.MODEL_STATUS_IMAGE_READY, createBy);
            self.asyncDeploy(modelId, cpuLimit, memoryLimit, gpuCount, gpuDeviceIds, createBy);
        }
        catch (Exception e)
        {
            log.error("Async model package deploy failed for model {}: {}", modelId, e.getMessage(), e);
            markImageFailed(modelId, versionId, "BUILD_FAILED", e.getMessage());
            changeStatus(modelId, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
        }
    }


    @Async("modelDeployExecutor")
    public void asyncAlgorithmArtifactDeploy(Long modelId, Long versionId, Long algorithmId, Long trainingJobId,
            Long artifactFileId, int servicePort, String healthCheckPath, String predictPath,
            String predictMethod, String predictHeaders,
            Double cpuLimit, String memoryLimit, Integer gpuCount, String gpuDeviceIds, String createBy)
    {
        try
        {
            log.info("Async algorithm artifact deploy started for model {}", modelId);
            changeStatus(modelId, "IMAGE_BUILDING", createBy);
            markImageBuilding(modelId, versionId);

            MiningTrainingAlgorithm algorithm = trainingImageEnsureService.ensureReady(algorithmId, createBy,
                    message -> log.info("Algorithm artifact deploy model {}: {}", modelId, message));
            MiningTrainingJob job = trainingJobMapper.selectMiningTrainingJobById(trainingJobId);
            MiningFileRecord artifact = miningFileRecordService.selectMiningFileRecordById(artifactFileId);
            MiningFileRecord algorithmPackage = algorithm == null ? null
                    : miningFileRecordService.selectMiningFileRecordById(algorithm.getPackageFileId());
            AlgorithmArtifactImageBuilder.ImportResult imported = algorithmArtifactImageBuilder.build(
                    modelId, versionId, algorithm, job, algorithmPackage, artifact,
                    servicePort, healthCheckPath, predictPath, predictMethod);

            MiningModelImage update = new MiningModelImage();
            update.setModelId(modelId);
            update.setVersionId(versionId);
            update.setRegistry(imported.getRegistry());
            update.setProject(emptyIfNull(imported.getProject()));
            update.setImageName(imported.getImageName());
            update.setTag(imported.getTag());
            update.setDigest(imported.getImageId());
            update.setPort(imported.getPort());
            update.setHealthCheckPath(imported.getHealthCheckPath());
            update.setPredictPath(imported.getPredictPath());
            update.setPredictMethod(imported.getPredictMethod());
            update.setPredictHeaders(predictHeaders);
            update.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
            update.setScanStatus("BUILT_FROM_ALGORITHM_ARTIFACT");
            update.setCreateBy(createBy);

            List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(modelId);
            for (MiningModelImage image : images)
            {
                if (image.getVersionId() != null && image.getVersionId().equals(versionId))
                {
                    update.setId(image.getId());
                    imageMapper.updateLoadedImageInfo(update);
                    break;
                }
            }
            if (update.getId() == null)
            {
                miningModelImageService.insertMiningModelImage(update);
            }

            changeStatus(modelId, MiningConstants.MODEL_STATUS_IMAGE_READY, createBy);
            self.asyncDeploy(modelId, cpuLimit, memoryLimit, gpuCount, gpuDeviceIds, createBy);
        }
        catch (Exception e)
        {
            log.error("Async algorithm artifact deploy failed for model {}: {}", modelId, e.getMessage(), e);
            markImageFailed(modelId, versionId, "BUILD_FAILED", e.getMessage());
            changeStatus(modelId, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
        }
    }
    @Async("modelDeployExecutor")
    public void asyncDeploy(Long modelId, Double cpuLimit, String memoryLimit,
            Integer gpuCount, String gpuDeviceIds, String createBy)
    {
        try
        {
            log.info("Async deploy started for model {}", modelId);
            deployNowInternal(modelId, createBy, false, cpuLimit, memoryLimit, gpuCount, gpuDeviceIds, null);
        }
        catch (Exception e)
        {
            log.error("Async deploy failed for model {}: {}", modelId, e.getMessage(), e);
        }
    }

    @Async("modelDeployExecutor")
    public void asyncDetectSchema(Long modelId, Long versionId, String serviceUrl, String apiUrl)
    {
        try
        {
            modelSchemaDetector.detectIfMissing(modelId, versionId, serviceUrl, apiUrl, 1, 0);
        }
        catch (Exception e)
        {
            log.warn("Async schema detection skipped for model {}: {}", modelId, e.getMessage());
        }
    }

    private MiningModelImage createImageFromArchive(Long modelId, Long versionId, MiningFileRecord fileRecord,
            int servicePort, String healthCheckPath, String predictPath, String predictMethod,
            String predictHeaders, String createBy)
    {
        changeStatus(modelId, "IMPORTING", createBy);
        ModelImageArchiveImporter.ImportResult imported = imageArchiveImporter.importArchive(fileRecord);
        ModelImageRefParser.ImageRef parsed = imageRefParser.parseStructure(imported.getImageRef());

        MiningModelImage image = new MiningModelImage();
        image.setModelId(modelId);
        image.setVersionId(versionId);
        image.setRegistry("local");
        image.setProject(emptyIfNull(parsed.getProject()));
        image.setImageName(parsed.getImageName());
        image.setTag(parsed.getTag());
        image.setDigest(imported.getImageId());
        image.setPort(servicePort);
        image.setHealthCheckPath(healthCheckPath);
        image.setPredictPath(predictPath);
        image.setPredictMethod(predictMethod);
        image.setPredictHeaders(predictHeaders);
        image.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
        image.setScanStatus("LOADED");
        image.setCreateBy(createBy);
        return image;
    }

    private MiningModelImage createImageFromRef(Long modelId, Long versionId, String imageRef,
            int servicePort, String healthCheckPath, String predictPath, String predictMethod,
            String predictHeaders, String createBy)
    {
        ModelImageRefParser.ImageRef parsed = imageRefParser.parse(imageRef);

        MiningModelImage image = new MiningModelImage();
        image.setModelId(modelId);
        image.setVersionId(versionId);
        image.setRegistry(parsed.getRegistry());
        image.setProject(emptyIfNull(parsed.getProject()));
        image.setImageName(parsed.getImageName());
        image.setTag(parsed.getTag());
        image.setDigest(parsed.getDigest());
        image.setPort(servicePort);
        image.setHealthCheckPath(healthCheckPath);
        image.setPredictPath(predictPath);
        image.setPredictMethod(predictMethod);
        image.setPredictHeaders(predictHeaders);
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

        try
        {
            miningModelDeployService.removeForDelete(id);
        }
        catch (Exception e)
        {
            log.warn("Runtime cleanup failed while deleting model {}: {}", id, e.getMessage());
        }
        miningModelMapper.deleteModelCallLogs(id);
        miningModelMapper.deleteModelDeploys(id);
        miningModelMapper.deleteModelApiConfigs(id);
        miningModelMapper.deleteModelIoTemplates(id);
        miningModelMapper.deleteModelTestRecords(id);
        miningModelMapper.clearDatasetCallModelReferences(id);
        miningModelMapper.deleteModelImages(id);
        miningModelMapper.deleteModelVersions(id);
        return miningModelMapper.deleteMiningModelById(id);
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
        return deployNow(id, createBy, null);
    }

    @Override
    public Map<String, Object> deployNow(Long id, String createBy, DeploymentProgressListener listener)
    {
        return deployNowInternal(id, createBy, false, null, null, null, null, listener);
    }

    @Override
    public Map<String, Object> redeployNow(Long id, String createBy)
    {
        return deployNowInternal(id, createBy, true, null, null, null, null, null);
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
    public MiningModel syncRuntimeStatus(Long id, boolean autoStart, String updateBy)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (!isRuntimeMarkedRunning(model))
        {
            return model;
        }

        DeployStatusResult statusResult = deployProviderSelector.currentProvider().status(id);
        if (!Boolean.TRUE.equals(statusResult.getSuccess()) || !isProviderRunning(statusResult.getStatus()))
        {
            if (autoStart)
            {
                DeployResult startResult = deployProviderSelector.currentProvider().restart(id);
                if (Boolean.TRUE.equals(startResult.getSuccess()))
                {
                    updateRuntimeState(id, MiningConstants.MODEL_STATUS_RUNNING, "HEALTHY",
                            "ENABLED", updateBy, startResult);
                    updateRuntimeUrls(id, updateBy, startResult);
                    return miningModelMapper.selectMiningModelById(id);
                }
                updateRuntimeState(id, MiningConstants.MODEL_STATUS_STOPPED, "STOPPED",
                        "DISABLED", updateBy, startResult);
                throw new ServiceException("Model service is not actually running. Auto start failed: "
                        + normalizeDeployError(startResult));
            }

            DeployResult stoppedResult = new DeployResult();
            stoppedResult.setDeployLog(statusResult.getDeployLog());
            stoppedResult.setFailReason(defaultValue(statusResult.getFailReason(), statusResult.getMessage()));
            updateRuntimeState(id, MiningConstants.MODEL_STATUS_STOPPED, "STOPPED",
                    "DISABLED", updateBy, stoppedResult);
            return miningModelMapper.selectMiningModelById(id);
        }

        if (!isHealthy(model, id))
        {
            DeployResult unhealthyResult = new DeployResult();
            unhealthyResult.setDeployLog(statusResult.getDeployLog());
            unhealthyResult.setFailReason("Model container is running, but health check failed");
            updateRuntimeState(id, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, "UNHEALTHY",
                    "DISABLED", updateBy, unhealthyResult);
            return miningModelMapper.selectMiningModelById(id);
        }

        markLastHealthCheck(id, updateBy, "HEALTHY", null);
        return miningModelMapper.selectMiningModelById(id);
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

    public Map<String, Object> deployNowInternal(Long id, String createBy, boolean restart,
            Double cpuLimit, String memoryLimit, Integer gpuCount, String gpuDeviceIds)
    {
        return deployNowInternal(id, createBy, restart, cpuLimit, memoryLimit, gpuCount, gpuDeviceIds, null);
    }

    public Map<String, Object> deployNowInternal(Long id, String createBy, boolean restart,
            Double cpuLimit, String memoryLimit, Integer gpuCount, String gpuDeviceIds,
            DeploymentProgressListener listener)
    {
        progress(listener, "LOADING_MODEL", "Loading model metadata: modelId=" + id);
        MiningModel model = miningModelMapper.selectMiningModelById(id);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        progress(listener, "ENSURING_VERSION", "Ensuring current model version");
        Long versionId = ensureCurrentVersionId(id, createBy);
        model.setCurrentVersionId(versionId);

        progress(listener, "FINDING_IMAGE", "Finding ready serving image");
        MiningModelImage image = findReadyImage(id);
        progress(listener, "IMAGE_READY", "Ready image found: imageId=" + image.getId()
                + ", image=" + image.getRegistry() + "/" + image.getProject() + "/"
                + image.getImageName() + ":" + image.getTag());
        progress(listener, "SELECTING_PROVIDER", "Selecting deploy provider");
        ModelDeployProvider provider = deployProviderSelector.currentProvider();
        String deployMode = deployProviderSelector.currentMode();
        progress(listener, "CREATING_DEPLOY_RECORD", "Creating deploy record, mode=" + deployMode);
        MiningModelDeploy deploy = createDeployRecord(model, image, createBy, deployMode,
                cpuLimit, memoryLimit, gpuCount, gpuDeviceIds);
        progress(listener, "DEPLOY_RECORD_CREATED", "Deploy record created: deployId=" + deploy.getId()
                + ", container=" + deploy.getContainerName());
        changeStatus(id, MiningConstants.MODEL_STATUS_DEPLOYING, createBy);

        DeployResult result = null;
        try
        {
            progress(listener, "STARTING_CONTAINER",
                    restart ? "Starting existing model container" : "Creating and starting model container");
            result = restart ? provider.restart(id) : provider.deploy(id, listener);
            if (!Boolean.TRUE.equals(result.getSuccess()))
            {
                String reason = normalizeDeployError(result);
                progress(listener, "DEPLOY_FAILED", "Deploy provider failed: " + reason);
                recordDeployFailure(deploy, createBy, result.getDeployLog(), reason);
                changeStatus(id, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
                throw new ServiceException("Deploy failed: " + reason);
            }

            progress(listener, "REGISTERING_API", "Container is healthy, registering API config");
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
            config.setMethod(defaultValue(image.getPredictMethod(), "POST"));
            config.setAuthType("NONE");
            config.setRequestTemplate(image.getPredictHeaders());
            config.setTimeoutMs(60000);
            config.setRetryTimes(1);
            config.setStatus("ENABLED");
            config.setCreateBy(createBy);
            saveOrUpdateApiConfig(config);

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
            progress(listener, "DEPLOYED", "Model deployed successfully: " + result.getServiceUrl());
            self.asyncDetectSchema(id, model.getCurrentVersionId(), result.getServiceUrl(), result.getApiUrl());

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
            progress(listener, "DEPLOY_FAILED", "Deploy failed: " + reason);
            recordDeployFailure(deploy, createBy, reason, reason);
            changeStatus(id, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, createBy);
            throw new ServiceException("Deploy failed: " + reason);
        }
    }

    private void progress(DeploymentProgressListener listener, String step, String message)
    {
        if (listener != null)
        {
            listener.onProgress(step, message);
        }
        log.info("Model deploy progress [{}]: {}", step, message);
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

    private void runAfterCommit(Runnable action)
    {
        if (TransactionSynchronizationManager.isSynchronizationActive())
        {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization()
            {
                @Override
                public void afterCommit()
                {
                    action.run();
                }
            });
            return;
        }
        action.run();
    }

    private void markImageFailed(Long modelId, Long versionId, String status, String reason)
    {
        List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(modelId);
        for (MiningModelImage image : images)
        {
            if (image.getVersionId() != null && image.getVersionId().equals(versionId))
            {
                MiningModelImage update = new MiningModelImage();
                update.setId(image.getId());
                update.setStatus(status);
                update.setFailReason(truncateReason(reason));
                miningModelImageService.updateMiningModelImage(update);
                return;
            }
        }
    }

    private String truncateReason(String reason)
    {
        if (reason == null || reason.trim().isEmpty())
        {
            return "Unknown error";
        }
        return reason.length() > 2000 ? reason.substring(0, 2000) : reason;
    }

    @Override
    public List<MiningModelImage> listImages(Long modelId)
    {
        return miningModelImageService.selectMiningModelImageByModelId(modelId);
    }

    @Override
    public Map<String, Object> listContainerFiles(Long modelId, String path)
    {
        MiningModel model = miningModelMapper.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        MiningModelDeploy deploy = deployMapper.selectByModelId(modelId);
        if (deploy == null || isBlank(deploy.getContainerName()))
        {
            throw new ServiceException("Model container is not available");
        }
        if (!MiningConstants.MODEL_STATUS_RUNNING.equals(deploy.getDeployStatus()))
        {
            throw new ServiceException("Model container is not running");
        }

        String containerName = deploy.getContainerName().trim();
        String requestPath = normalizeContainerPath(path);
        DockerCommandExecutor.CommandResult status = dockerCommandExecutor.execute(10,
                "docker", "inspect", "--format", "{{.State.Status}}", containerName);
        if (status.getExitCode() != 0)
        {
            throw new ServiceException("Container does not exist: " + containerName);
        }
        if (status.getStdout() == null || !"running".equals(status.getStdout().trim()))
        {
            throw new ServiceException("Container is not running: " + containerName);
        }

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
        String typeText = pathType.getStdout() == null ? "" : pathType.getStdout().trim().toLowerCase();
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
            if (children.size() >= 500)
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
            String childType = statParts.length > 0 ? statParts[0].toLowerCase() : "";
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
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("containerName", containerName);
        result.put("path", requestPath);
        result.put("children", children);
        result.put("truncated", truncated);
        return result;
    }
    private boolean isMissingContainerFileTool(String error)
    {
        String text = error == null ? "" : error.toLowerCase();
        return text.contains("executable file not found")
                || text.contains("no such file or directory") && (text.contains("stat") || text.contains("find"))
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
    private String normalizeContainerPath(String path)
    {
        String value = path == null || path.trim().isEmpty() || "/".equals(path.trim())
                ? MODEL_CONTAINER_WORK_DIR : path.trim();
        if (!value.startsWith("/") || value.startsWith("//") || value.contains("\r") || value.contains("\n"))
        {
            throw new ServiceException("Container path must be an absolute path");
        }
        value = value.length() > 1 && value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
        if (!MODEL_CONTAINER_WORK_DIR.equals(value) && !value.startsWith(MODEL_CONTAINER_WORK_DIR + "/"))
        {
            throw new ServiceException("Only model workspace files can be browsed");
        }
        return value;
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

    private boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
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
        throw new ServiceException("No ready image registered for model " + modelId);
    }

    private void markImageBuilding(Long modelId, Long versionId)
    {
        List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(modelId);
        for (MiningModelImage image : images)
        {
            if (image.getVersionId() != null && image.getVersionId().equals(versionId))
            {
                MiningModelImage update = new MiningModelImage();
                update.setId(image.getId());
                update.setStatus("IMAGE_BUILDING");
                update.setScanStatus("BUILDING");
                miningModelImageService.updateMiningModelImage(update);
                return;
            }
        }
    }

    private MiningModelDeploy createDeployRecord(MiningModel model, MiningModelImage image, String createBy,
            String deployMode, Double cpuLimit, String memoryLimit, Integer gpuCount, String gpuDeviceIds)
    {
        MiningModelDeploy previous = deployMapper.selectByModelId(model.getId());
        MiningModelDeploy deploy = new MiningModelDeploy();
        deploy.setModelId(model.getId());
        deploy.setVersionId(model.getCurrentVersionId());
        deploy.setImageId(image.getId());
        deploy.setTargetType(deployMode);
        deploy.setTargetName(deployProviderSelector.serviceName(model.getId()));
        deploy.setNamespace(deployProviderSelector.currentNamespace());
        deploy.setDeployStatus(MiningConstants.MODEL_STATUS_DEPLOYING);
        deploy.setContainerName(deployProviderSelector.serviceName(model.getId()));
        deploy.setCpuLimit(cpuLimit != null ? cpuLimit : (previous == null ? null : previous.getCpuLimit()));
        deploy.setMemoryLimit(memoryLimit != null ? memoryLimit : (previous == null ? null : previous.getMemoryLimit()));
        deploy.setGpuCount(gpuCount != null ? gpuCount : (previous == null ? null : previous.getGpuCount()));
        deploy.setGpuDeviceIds(gpuDeviceIds != null ? gpuDeviceIds : (previous == null ? null : previous.getGpuDeviceIds()));
        deploy.setCreateBy(createBy);
        deployMapper.insertMiningModelDeploy(deploy);
        return deploy;
    }

    private void validateDatasetScene(Long datasetSceneId)
    {
        if (datasetSceneId == null)
        {
            throw new ServiceException("请选择模型使用专业");
        }
        ResourceCategoryStandard standard = categoryStandardMapper.selectResourceCategoryStandardById(datasetSceneId);
        if (standard == null || !"SPECIALTY".equals(standard.getCategoryType()))
        {
            throw new ServiceException("模型使用专业不存在");
        }
    }

    private Double normalizeCpuLimit(Double cpuLimit)
    {
        double value = cpuLimit == null ? 1D : cpuLimit;
        if (value <= 0D || value > 128D)
        {
            throw new ServiceException("CPU 数量必须大于 0 且不超过 128");
        }
        return value;
    }

    private String normalizeMemoryLimit(String memoryLimit)
    {
        String value = memoryLimit == null ? "" : memoryLimit.trim().toLowerCase();
        if (value.isEmpty())
        {
            return null;
        }
        if (!value.matches("[1-9][0-9]*(m|g|mi|gi)"))
        {
            throw new ServiceException("内存大小格式不正确，例如 512m、1g、1gi");
        }
        return value;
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

    private Integer normalizeGpuCount(Integer gpuCount, String gpuDeviceIds)
    {
        int value = gpuDeviceIds == null ? (gpuCount == null ? 0 : gpuCount) : gpuDeviceIds.split(",").length;
        if (value < 0 || value > 16)
        {
            throw new ServiceException("GPU 数量不能小于 0 且不超过 16");
        }
        return value;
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

    private void updateRuntimeUrls(Long modelId, String updateBy, DeployResult result)
    {
        if (result == null)
        {
            return;
        }
        MiningModelDeploy deploy = deployMapper.selectByModelId(modelId);
        if (deploy != null)
        {
            MiningModelDeploy deployUpdate = new MiningModelDeploy();
            deployUpdate.setId(deploy.getId());
            deployUpdate.setServiceUrl(result.getServiceUrl());
            deployUpdate.setApiUrl(result.getApiUrl());
            deployUpdate.setContainerName(result.getContainerName());
            deployUpdate.setHostPort(result.getPort());
            deployUpdate.setUpdateBy(updateBy);
            deployMapper.updateMiningModelDeploy(deployUpdate);
        }

        MiningModelApiConfig config = apiConfigMapper.selectConfigByModelId(modelId);
        if (config != null)
        {
            config.setServiceBaseUrl(result.getServiceUrl());
            config.setApiUrl(result.getApiUrl());
            config.setStatus("ENABLED");
            config.setUpdateBy(updateBy);
            apiConfigMapper.updateMiningModelApiConfig(config);
        }
    }

    private void markLastHealthCheck(Long modelId, String updateBy, String healthStatus, String deployLog)
    {
        MiningModelDeploy deploy = deployMapper.selectByModelId(modelId);
        if (deploy == null)
        {
            return;
        }
        MiningModelDeploy update = new MiningModelDeploy();
        update.setId(deploy.getId());
        update.setHealthStatus(healthStatus);
        update.setDeployLog(deployLog);
        update.setLastHealthCheckTime(new Date());
        update.setUpdateBy(updateBy);
        deployMapper.updateMiningModelDeploy(update);
    }

    private boolean isProviderRunning(String status)
    {
        return status != null && "running".equalsIgnoreCase(status.trim());
    }

    private boolean isRuntimeMarkedRunning(MiningModel model)
    {
        return model != null && (MiningConstants.MODEL_STATUS_RUNNING.equals(model.getDeployStatus())
                || MiningConstants.MODEL_STATUS_RUNNING.equals(model.getStatus()));
    }

    private boolean isHealthy(MiningModel model, Long modelId)
    {
        String serviceUrl = model.getServiceUrl();
        if (serviceUrl == null || serviceUrl.trim().isEmpty())
        {
            return false;
        }
        String healthPath = DEFAULT_HEALTH_PATH;
        MiningModelImage image = null;
        try
        {
            image = findReadyImage(modelId);
            healthPath = normalizePath(image.getHealthCheckPath(), DEFAULT_HEALTH_PATH);
        }
        catch (Exception e)
        {
            log.warn("Runtime health check uses default path for model {}: {}", modelId, e.getMessage());
        }
        for (String candidatePath : healthCheckPaths(healthPath))
        {
            try
            {
                ResponseEntity<String> response = runtimeHealthRestTemplate.getForEntity(
                        serviceUrl + candidatePath, String.class);
                if (response.getStatusCode().is2xxSuccessful())
                {
                    if (image != null && !candidatePath.equals(healthPath))
                    {
                        MiningModelImage update = new MiningModelImage();
                        update.setId(image.getId());
                        update.setHealthCheckPath(candidatePath);
                        miningModelImageService.updateMiningModelImage(update);
                    }
                    return true;
                }
            }
            catch (Exception e)
            {
                log.warn("Runtime health check failed for model {} path {}: {}",
                        modelId, candidatePath, e.getMessage());
            }
        }
        return false;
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

    private static RestTemplate createRuntimeHealthRestTemplate()
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(1500);
        factory.setReadTimeout(1500);
        return new RestTemplate(factory);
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
                ? SOURCE_TYPE_IMAGE_REF : value.trim().toUpperCase();
        if (!SOURCE_TYPE_ARCHIVE.equals(type) && !SOURCE_TYPE_IMAGE_REF.equals(type)
                && !SOURCE_TYPE_MODEL_PACKAGE.equals(type)
                && !SOURCE_TYPE_ALGORITHM_ARTIFACT.equals(type))
        {
            throw new ServiceException("Unsupported model source type");
        }
        return type;
    }


    private MiningTrainingAlgorithm validateAlgorithmArtifact(Long algorithmId, Long trainingJobId)
    {
        if (algorithmId == null || trainingJobId == null)
        {
            throw new ServiceException("Algorithm and training record are required");
        }
        MiningTrainingAlgorithm algorithm = trainingAlgorithmMapper.selectMiningTrainingAlgorithmById(algorithmId);
        if (algorithm == null || "DELETED".equals(algorithm.getStatus()))
        {
            throw new ServiceException("Training algorithm does not exist");
        }
        MiningTrainingJob job = trainingJobMapper.selectMiningTrainingJobById(trainingJobId);
        if (job == null || !algorithmId.equals(job.getAlgorithmId()))
        {
            throw new ServiceException("Training record does not match selected algorithm");
        }
        if (!MiningConstants.STATUS_SUCCESS.equals(job.getStatus()) || job.getArtifactFileId() == null)
        {
            throw new ServiceException("Only successful training records with artifacts can be deployed");
        }
        return algorithm;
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

    private void validateModelPackage(MultipartFile file)
    {
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("Model package zip is required");
        }
        String originalName = file.getOriginalFilename();
        String lowerName = originalName == null ? "" : originalName.toLowerCase();
        if (!lowerName.endsWith(".zip"))
        {
            throw new ServiceException("Only .zip model packages are supported");
        }
    }

    private String emptyIfNull(String value)
    {
        return value == null ? "" : value;
    }

    private String normalizePath(String value, String defaultValue)
    {
        String path = value == null || value.trim().isEmpty() ? defaultValue : value.trim();
        return path.startsWith("/") ? path : "/" + path;
    }

    private String normalizePredictMethod(String value)
    {
        String method = value == null || value.trim().isEmpty() ? "POST" : value.trim().toUpperCase();
        if (!"GET".equals(method) && !"POST".equals(method))
        {
            throw new ServiceException("Predict method must be GET or POST");
        }
        return method;
    }

    private String normalizeHeaderJson(String value)
    {
        if (value == null || value.trim().isEmpty())
        {
            return null;
        }
        try
        {
            com.alibaba.fastjson2.JSON.parseObject(value);
            return value.trim();
        }
        catch (Exception e)
        {
            throw new ServiceException("Predict headers must be valid JSON object");
        }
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

    private String normalizeTaskScene(String value)
    {
        if (value == null)
        {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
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
                || name.matches("(?i).*\\.(tar|tar\\.gz|tgz|zip)$"))
        {
            throw new ServiceException("Model name cannot contain a file path or image archive name");
        }
        return name;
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

}





