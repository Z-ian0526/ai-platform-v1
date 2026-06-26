package com.ruoyi.mining.service.impl;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelBuildTask;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.service.IMiningModelBuildTaskService;
import com.ruoyi.mining.service.IMiningModelImageService;
import com.ruoyi.mining.service.IMiningModelService;

/**
 * Simulates Docker image build. Accumulates build log in memory and
 * writes the final result (SUCCESS/FAILED) to the build task record.
 * Replace with real Docker/Harbor API calls when ready.
 */
@Service
public class MockImageBuilderService
{
    private static final Logger log = LoggerFactory.getLogger(MockImageBuilderService.class);

    @Autowired
    private IMiningModelBuildTaskService buildTaskService;

    @Autowired
    private IMiningModelImageService imageService;

    @Autowired
    private IMiningModelService modelService;

    /**
     * Execute a simulated image build.
     *
     * @param buildTaskId the mining_model_build_task.id to update
     * @param modelId     the associated model id
     * @param versionId   the associated version id
     * @param imageId     the associated image id
     */
    public void buildImage(Long buildTaskId, Long modelId, Long versionId, Long imageId)
    {
        MiningModelBuildTask task = buildTaskService.selectById(buildTaskId);
        if (task == null)
        {
            log.error("Build task not found: {}", buildTaskId);
            return;
        }

        // Mark as BUILDING
        task.setStatus(MiningConstants.BUILD_TASK_STATUS_BUILDING);
        task.setStartedTime(new Date());
        buildTaskService.update(task);

        StringBuilder buildLog = new StringBuilder();
        buildLog.append("[BUILD] Starting image build for model ").append(modelId).append("...\n");
        buildLog.append("[BUILD] Target image id: ").append(imageId).append("\n");

        try
        {
            // Step 1: prepare
            Thread.sleep(800);
            buildLog.append("[BUILD] Validating build context... OK\n");

            // Step 2: pull base
            Thread.sleep(1200);
            buildLog.append("[BUILD] Pulling base image from registry... OK\n");

            // Step 3: build
            Thread.sleep(1500);
            buildLog.append("[BUILD] Building model layer...\n");
            buildLog.append("[BUILD] Installing dependencies...\n");
            Thread.sleep(1000);
            buildLog.append("[BUILD] Copying model weights...\n");

            // Step 4: result
            boolean success = Math.random() > 0.2;

            if (success)
            {
                Thread.sleep(800);
                buildLog.append("[BUILD] Pushing image to registry... OK\n");
                buildLog.append("[BUILD] Image build completed successfully.\n");
                buildLog.append("[BUILD] Image is now READY for deployment.\n");

                task.setStatus(MiningConstants.BUILD_TASK_STATUS_SUCCESS);
                task.setBuildLog(buildLog.toString());
                task.setFinishedTime(new Date());
                buildTaskService.update(task);

                // Update image status
                MiningModelImage img = new MiningModelImage();
                img.setId(imageId);
                img.setStatus(MiningConstants.IMAGE_STATUS_IMAGE_READY);
                imageService.updateMiningModelImage(img);

                updateModelStatusIfBuildOwnsState(modelId, MiningConstants.MODEL_STATUS_IMAGE_READY);

                log.info("Build task {} completed: SUCCESS", buildTaskId);
            }
            else
            {
                String failReason = "Simulated build failure: dependency resolution error";
                buildLog.append("[BUILD] ERROR: ").append(failReason).append("\n");
                buildLog.append("[BUILD] Build failed. Check dependencies and retry.\n");

                task.setStatus(MiningConstants.BUILD_TASK_STATUS_FAILED);
                task.setBuildLog(buildLog.toString());
                task.setFailReason(failReason);
                task.setFinishedTime(new Date());
                buildTaskService.update(task);

                // Update image status
                MiningModelImage img = new MiningModelImage();
                img.setId(imageId);
                img.setStatus(MiningConstants.IMAGE_STATUS_BUILD_FAILED);
                imageService.updateMiningModelImage(img);

                updateModelStatusIfBuildOwnsState(modelId, MiningConstants.MODEL_STATUS_BUILD_FAILED);

                log.info("Build task {} completed: FAILED", buildTaskId);
            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            task.setStatus(MiningConstants.BUILD_TASK_STATUS_FAILED);
            task.setBuildLog(buildLog.toString());
            task.setFailReason("Build interrupted");
            task.setFinishedTime(new Date());
            buildTaskService.update(task);

            MiningModelImage img = new MiningModelImage();
            img.setId(imageId);
            img.setStatus(MiningConstants.IMAGE_STATUS_BUILD_FAILED);
            imageService.updateMiningModelImage(img);

            updateModelStatusIfBuildOwnsState(modelId, MiningConstants.MODEL_STATUS_BUILD_FAILED);
        }
    }

    private void updateModelStatusIfBuildOwnsState(Long modelId, String newStatus)
    {
        MiningModel model = modelService.selectMiningModelById(modelId);
        if (model == null)
        {
            return;
        }
        if (!MiningConstants.MODEL_STATUS_IMAGE_BUILDING.equals(model.getStatus()))
        {
            log.info("Skip build status update for model {}: current={}, target={}",
                    modelId, model.getStatus(), newStatus);
            return;
        }
        modelService.changeStatus(modelId, newStatus, "worker");
    }
}
