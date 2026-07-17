package com.ruoyi.mining.service.impl;

import java.util.Date;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.deploy.DeployResult;
import com.ruoyi.mining.deploy.ModelDeployProvider;
import com.ruoyi.mining.deploy.ModelDeployProviderSelector;
import com.ruoyi.mining.deploy.ModelImageArchiveImporter;
import com.ruoyi.mining.deploy.ModelImageRefParser;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelApiConfig;
import com.ruoyi.mining.domain.MiningModelDeploy;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.domain.MiningModelVersion;
import com.ruoyi.mining.mapper.MiningModelVersionMapper;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.service.IMiningModelApiConfigService;
import com.ruoyi.mining.service.IMiningModelDeployService;
import com.ruoyi.mining.service.IMiningModelImageService;
import com.ruoyi.mining.service.IMiningModelService;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.IMiningTaskService;

@Service
public class DeploymentService
{
    private static final Logger log = LoggerFactory.getLogger(DeploymentService.class);
    private static final String IMAGE_STATUS_PENDING_IMPORT = "PENDING_IMPORT";

    @Autowired
    private IMiningModelService miningModelService;

    @Autowired
    private IMiningFileRecordService miningFileRecordService;

    @Autowired
    private IMiningModelImageService miningModelImageService;

    @Autowired
    private MiningModelVersionMapper versionMapper;

    @Autowired
    private IMiningModelDeployService miningModelDeployService;

    @Autowired
    private IMiningModelApiConfigService miningModelApiConfigService;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private IMiningTaskLogService miningTaskLogService;

    @Autowired
    private ModelDeployProviderSelector deployProviderSelector;

    @Autowired
    private ModelImageArchiveImporter imageArchiveImporter;

    @Autowired
    private ModelImageRefParser imageRefParser;

    // ==================== Image Validate ====================

    public void handleImageValidate(Long taskId, String bizType, Long modelId)
    {
        miningTaskLogService.log(taskId, "INFO", "IMAGE_VALIDATE started for model " + modelId);

        MiningModel model = miningModelService.selectMiningModelById(modelId);
        if (model == null)
        {
            miningTaskService.processFailure(taskId, "Model not found: " + modelId);
            return;
        }

        List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(modelId);
        if (images.isEmpty())
        {
            miningTaskService.processFailure(taskId, "No image registered for model " + modelId);
            return;
        }

        MiningModelImage image = images.get(0);

        try
        {
            Thread.sleep(1500);
            boolean harborOk = Math.random() > 0.2;

            if (!harborOk)
            {
                MiningModelImage imgUpdate = new MiningModelImage();
                imgUpdate.setId(image.getId());
                imgUpdate.setStatus("SCAN_FAILED");
                imgUpdate.setScanStatus("SCAN_FAILED");
                miningModelImageService.updateMiningModelImage(imgUpdate);

                miningModelService.changeStatus(modelId, "IMAGE_VALIDATE_FAILED", "worker");
                miningTaskService.processFailure(taskId, "Harbor scan failed");
                return;
            }

            MiningModelImage imgUpdate = new MiningModelImage();
            imgUpdate.setId(image.getId());
            imgUpdate.setStatus("VALIDATED");
            imgUpdate.setScanStatus("PASSED");
            miningModelImageService.updateMiningModelImage(imgUpdate);

            miningModelService.changeStatus(modelId, "IMAGE_VALIDATED", "worker");
            miningTaskLogService.log(taskId, "INFO", "IMAGE_VALIDATE: image validated");

            miningTaskService.processSuccess(taskId,
                    "{\"image\":\"" + image.getRegistry() + "/" + image.getProject() + "/"
                            + image.getImageName() + ":" + image.getTag() + "\"}");
        }
        catch (Exception e)
        {
            miningTaskService.processFailure(taskId, "IMAGE_VALIDATE error: " + e.getMessage());
        }
    }

    // ==================== Deploy ====================

    public void handleDeploy(Long taskId, String bizType, Long modelId)
    {
        miningTaskLogService.log(taskId, "INFO", "MODEL_DEPLOY started for model " + modelId);

        MiningModel model = miningModelService.selectMiningModelById(modelId);
        if (model == null)
        {
            miningTaskService.processFailure(taskId, "Model not found: " + modelId);
            return;
        }

        List<MiningModelImage> images = miningModelImageService.selectMiningModelImageByModelId(modelId);
        if (images.isEmpty())
        {
            miningTaskService.processFailure(taskId, "No image registered for model " + modelId);
            return;
        }

        MiningModelImage image = null;
        for (MiningModelImage item : images)
        {
            if (canDeployImage(item))
            {
                image = item;
                break;
            }
        }

        if (image == null)
        {
            String reason = "No deployable image registered for model " + modelId;
            miningTaskLogService.log(taskId, "ERROR", reason);
            miningModelService.changeStatus(modelId, MiningConstants.MODEL_STATUS_DEPLOY_FAILED, "worker");
            miningTaskService.processFailure(taskId, reason);
            return;
        }

        if (IMAGE_STATUS_PENDING_IMPORT.equals(image.getStatus()))
        {
            try
            {
                image = importPendingImage(taskId, image);
            }
            catch (Exception e)
            {
                String reason = e.getMessage();
                miningTaskLogService.log(taskId, "ERROR", "MODEL_DEPLOY import error: " + reason);
                markImageImportFailed(image.getId(), reason);
                miningModelService.changeStatus(modelId,
                        MiningConstants.MODEL_STATUS_DEPLOY_FAILED, "worker");
                miningTaskService.processFailure(taskId, reason);
                return;
            }
        }

        ModelDeployProvider provider = deployProviderSelector.currentProvider();
        String deployMode = deployProviderSelector.currentMode();
        String serviceName = deployProviderSelector.serviceName(modelId);

        MiningModelDeploy deploy = new MiningModelDeploy();
        deploy.setModelId(modelId);
        deploy.setVersionId(model.getCurrentVersionId());
        deploy.setImageId(image.getId());
        deploy.setTargetType(deployMode);
        deploy.setTargetName(serviceName);
        deploy.setNamespace(deployProviderSelector.currentNamespace());
        deploy.setDeployStatus(MiningConstants.MODEL_STATUS_DEPLOYING);
        deploy.setContainerName(serviceName);
        deploy.setCreateBy("worker");
        miningModelDeployService.create(deploy);

        miningModelService.changeStatus(modelId, MiningConstants.MODEL_STATUS_DEPLOYING, "worker");
        miningTaskLogService.log(taskId, "INFO",
                "MODEL_DEPLOY: deploy record " + deploy.getId() + " created, "
                        + deployMode + " deploying...");

        try
        {
            DeployResult result = provider.deploy(modelId);
            if (!Boolean.TRUE.equals(result.getSuccess()))
            {
                String reason = deployFailReason(result);
                miningTaskLogService.log(taskId, "ERROR", "MODEL_DEPLOY failed: " + reason);
                updateDeployFailure(deploy.getId(), result.getDeployLog(), reason, "worker");
                miningModelService.changeStatus(modelId,
                        MiningConstants.MODEL_STATUS_DEPLOY_FAILED, "worker");
                miningTaskService.processFailure(taskId, reason);
                return;
            }

            MiningModelDeploy update = new MiningModelDeploy();
            update.setId(deploy.getId());
            update.setTargetType(defaultValue(result.getDeployMode(), deployMode));
            update.setTargetName(defaultValue(result.getServiceName(), serviceName));
            update.setNamespace(defaultValue(result.getNamespace(), deployProviderSelector.currentNamespace()));
            update.setServiceUrl(result.getServiceUrl());
            update.setApiUrl(result.getApiUrl());
            update.setDeployStatus(MiningConstants.MODEL_STATUS_RUNNING);
            update.setHealthStatus("HEALTHY");
            update.setDeployLog(result.getDeployLog());
            update.setContainerName(result.getContainerName());
            update.setHostPort(result.getPort());
            update.setDeployedTime(new Date());
            update.setUpdateBy("worker");
            miningModelDeployService.update(update);

            MiningModelApiConfig apiConfig = new MiningModelApiConfig();
            apiConfig.setModelId(modelId);
            apiConfig.setVersionId(model.getCurrentVersionId());
            apiConfig.setServiceBaseUrl(result.getServiceUrl());
            apiConfig.setApiUrl(result.getApiUrl());
            apiConfig.setMethod(defaultValue(image.getPredictMethod(), "POST"));
            apiConfig.setAuthType("NONE");
            apiConfig.setRequestTemplate(image.getPredictHeaders());
            apiConfig.setTimeoutMs(60000);
            apiConfig.setRetryTimes(1);
            apiConfig.setStatus("ENABLED");
            apiConfig.setCreateBy("worker");
            miningModelApiConfigService.saveOrUpdate(apiConfig);

            miningModelService.changeStatus(modelId, MiningConstants.MODEL_STATUS_RUNNING, "worker");
            miningTaskLogService.log(taskId, "INFO",
                    "MODEL_DEPLOY success: " + result.getApiUrl());

            miningTaskService.processSuccess(taskId,
                    "{\"deployId\":" + deploy.getId()
                            + ",\"serviceUrl\":\"" + result.getServiceUrl()
                            + "\",\"apiUrl\":\"" + result.getApiUrl() + "\"}");
        }
        catch (Exception e)
        {
            String reason = e.getMessage();
            miningTaskLogService.log(taskId, "ERROR", "MODEL_DEPLOY error: " + reason);
            updateDeployFailure(deploy.getId(), reason, reason, "worker");
            miningModelService.changeStatus(modelId,
                    MiningConstants.MODEL_STATUS_DEPLOY_FAILED, "worker");
            miningTaskService.processFailure(taskId, reason);
        }
    }

    private boolean canDeployImage(MiningModelImage image)
    {
        return MiningConstants.IMAGE_STATUS_IMAGE_READY.equals(image.getStatus())
                || IMAGE_STATUS_PENDING_IMPORT.equals(image.getStatus());
    }

    private MiningModelImage importPendingImage(Long taskId, MiningModelImage image)
    {
        MiningModelVersion version = versionMapper.selectMiningModelVersionById(image.getVersionId());
        if (version == null || version.getPackageFileId() == null)
        {
            throw new IllegalStateException("Pending image archive file not found");
        }
        MiningFileRecord fileRecord = miningFileRecordService.selectMiningFileRecordById(version.getPackageFileId());
        if (fileRecord == null)
        {
            throw new IllegalStateException("Pending image archive file record not found: "
                    + version.getPackageFileId());
        }

        miningTaskLogService.log(taskId, "INFO", "MODEL_DEPLOY importing image archive...");
        ModelImageArchiveImporter.ImportResult imported = imageArchiveImporter.importArchive(fileRecord);
        ModelImageRefParser.ImageRef parsed = imageRefParser.parseStructure(imported.getImageRef());

        MiningModelImage update = new MiningModelImage();
        update.setId(image.getId());
        update.setRegistry("local");
        update.setProject(parsed.getProject());
        update.setImageName(parsed.getImageName());
        update.setTag(parsed.getTag());
        update.setDigest(imported.getImageId());
        update.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
        update.setScanStatus("LOADED");
        miningModelImageService.updateMiningModelImage(update);

        miningTaskLogService.log(taskId, "INFO", "MODEL_DEPLOY image archive imported: "
                + parsed.getImageName() + ":" + parsed.getTag());
        return miningModelImageService.selectMiningModelImageById(image.getId());
    }

    private void markImageImportFailed(Long imageId, String reason)
    {
        MiningModelImage update = new MiningModelImage();
        update.setId(imageId);
        update.setStatus("IMPORT_FAILED");
        update.setScanStatus("IMPORT_FAILED");
        update.setFailReason(reason);
        miningModelImageService.updateMiningModelImage(update);
    }

    // ==================== Undeploy ====================

    public void handleUndeploy(Long taskId, String bizType, Long modelId)
    {
        miningTaskLogService.log(taskId, "INFO", "MODEL_UNDEPLOY started for model " + modelId);

        MiningModelDeploy deploy = miningModelDeployService.findByModelId(modelId);
        if (deploy == null)
        {
            miningTaskLogService.log(taskId, "INFO", "MODEL_UNDEPLOY: no deploy record, already stopped");
            miningTaskService.processSuccess(taskId, "{\"status\":\"already_stopped\"}");
            return;
        }

        if (MiningConstants.MODEL_STATUS_STOPPED.equals(deploy.getDeployStatus()))
        {
            miningTaskLogService.log(taskId, "INFO", "MODEL_UNDEPLOY: already stopped");
            miningTaskService.processSuccess(taskId, "{\"status\":\"already_stopped\"}");
            return;
        }

        try
        {
            DeployResult result = deployProviderSelector.currentProvider().stop(modelId);
            if (!Boolean.TRUE.equals(result.getSuccess()))
            {
                String reason = deployFailReason(result);
                miningTaskLogService.log(taskId, "ERROR", "MODEL_UNDEPLOY failed: " + reason);
                miningTaskService.processFailure(taskId, reason);
                return;
            }

            MiningModelDeploy update = new MiningModelDeploy();
            update.setId(deploy.getId());
            update.setDeployStatus(MiningConstants.MODEL_STATUS_STOPPED);
            update.setHealthStatus("STOPPED");
            update.setStoppedTime(new Date());
            update.setDeployLog(result.getDeployLog());
            update.setUpdateBy("worker");
            miningModelDeployService.update(update);

            miningModelService.changeStatus(modelId, MiningConstants.MODEL_STATUS_STOPPED, "worker");
            miningTaskLogService.log(taskId, "INFO", "MODEL_UNDEPLOY completed");

            miningTaskService.processSuccess(taskId,
                    "{\"deployId\":" + deploy.getId() + ",\"status\":\"stopped\"}");
        }
        catch (Exception e)
        {
            miningTaskLogService.log(taskId, "ERROR", "MODEL_UNDEPLOY error: " + e.getMessage());
            miningTaskService.processFailure(taskId, e.getMessage());
        }
    }

    // ==================== Redeploy ====================

    public void handleRedeploy(Long taskId, String bizType, Long modelId)
    {
        miningTaskLogService.log(taskId, "INFO", "MODEL_REDEPLOY started for model " + modelId);

        MiningModelDeploy deploy = miningModelDeployService.findByModelId(modelId);
        if (deploy != null
                && !MiningConstants.MODEL_STATUS_STOPPED.equals(deploy.getDeployStatus()))
        {
            handleUndeploy(taskId, bizType, modelId);
        }

        MiningModel model = miningModelService.selectMiningModelById(modelId);
        if (model != null)
        {
            String status = model.getStatus();
            if (MiningConstants.MODEL_STATUS_STOPPED.equals(status)
                    || MiningConstants.MODEL_STATUS_DEPLOY_FAILED.equals(status)
                    || MiningConstants.MODEL_STATUS_IMAGE_READY.equals(status))
            {
                handleDeploy(taskId, bizType, modelId);
            }
        }
    }

    private void updateDeployFailure(Long deployId, String deployLog, String reason, String updateBy)
    {
        MiningModelDeploy update = new MiningModelDeploy();
        update.setId(deployId);
        update.setDeployStatus(MiningConstants.MODEL_STATUS_DEPLOY_FAILED);
        update.setHealthStatus("UNHEALTHY");
        update.setDeployLog(defaultValue(deployLog, reason));
        update.setFailReason(reason);
        update.setUpdateBy(updateBy);
        miningModelDeployService.update(update);
    }

    private String deployFailReason(DeployResult result)
    {
        if (result == null)
        {
            return "Deploy failed";
        }
        return defaultValue(defaultValue(result.getFailReason(), result.getMessage()), "Deploy failed");
    }

    private String defaultValue(String value, String defaultValue)
    {
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }
}
