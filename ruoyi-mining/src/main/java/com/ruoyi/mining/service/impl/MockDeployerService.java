package com.ruoyi.mining.service.impl;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModelDeploy;
import com.ruoyi.mining.service.IMiningModelDeployService;

/**
 * Simulates service deployment (Docker run / K8s apply).
 * Writes deploy log steps and final result to the deploy record.
 * Replace with real Docker/K8s API calls when ready.
 */
@Service
public class MockDeployerService
{
    private static final Logger log = LoggerFactory.getLogger(MockDeployerService.class);

    @Autowired
    private IMiningModelDeployService deployService;

    /**
     * Execute a simulated deployment.
     *
     * @param deployId  the deploy record id to update
     * @param serviceUrl the generated service URL to set on success
     */
    public void deploy(Long deployId, String serviceUrl)
    {
        MiningModelDeploy deploy = deployService.findById(deployId);
        if (deploy == null)
        {
            log.error("Deploy record not found: {}", deployId);
            return;
        }

        // Mark as DEPLOYING
        deploy.setDeployStatus(MiningConstants.MODEL_STATUS_DEPLOYING);
        deployService.update(deploy);

        StringBuilder deployLog = new StringBuilder();
        deployLog.append("[DEPLOY] Starting deployment...\n");
        deployLog.append("[DEPLOY] Target: ").append(serviceUrl).append("\n");

        try
        {
            // Step 1: allocate
            Thread.sleep(800);
            deployLog.append("[DEPLOY] Allocating resources... OK\n");

            // Step 2: pull image
            Thread.sleep(1200);
            deployLog.append("[DEPLOY] Pulling container image... OK\n");

            // Step 3: start
            Thread.sleep(1000);
            deployLog.append("[DEPLOY] Starting service container...\n");

            // Step 4: health check
            Thread.sleep(500);
            boolean success = Math.random() > 0.15;
            deployLog.append("[DEPLOY] Health check: ").append(success ? "PASS" : "FAIL").append("\n");

            if (success)
            {
                deployLog.append("[DEPLOY] Service deployed successfully.\n");
                deployLog.append("[DEPLOY] Status: RUNNING\n");
                deployLog.append("[DEPLOY] Endpoint: ").append(serviceUrl).append("\n");

                MiningModelDeploy update = new MiningModelDeploy();
                update.setId(deployId);
                update.setDeployStatus(MiningConstants.MODEL_STATUS_RUNNING);
                update.setHealthStatus("HEALTHY");
                update.setServiceUrl(serviceUrl);
                update.setDeployedTime(new Date());
                update.setFailReason(null);
                deployService.update(update);

                log.info("Deploy {} completed: RUNNING", deployId);
            }
            else
            {
                String failReason = "Simulated deployment failure: health check timeout";
                deployLog.append("[DEPLOY] ERROR: ").append(failReason).append("\n");

                MiningModelDeploy update = new MiningModelDeploy();
                update.setId(deployId);
                update.setDeployStatus(MiningConstants.MODEL_STATUS_DEPLOY_FAILED);
                update.setFailReason(failReason);
                update.setDeployedTime(new Date());
                deployService.update(update);

                log.info("Deploy {} completed: FAILED", deployId);
            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();

            MiningModelDeploy update = new MiningModelDeploy();
            update.setId(deployId);
            update.setDeployStatus(MiningConstants.MODEL_STATUS_DEPLOY_FAILED);
            update.setFailReason("Deployment interrupted");
            deployService.update(update);
        }
    }

    /**
     * Simulate stopping a deployed service.
     */
    public void undeploy(Long deployId)
    {
        MiningModelDeploy deploy = deployService.findById(deployId);
        if (deploy == null) return;

        try
        {
            Thread.sleep(800);

            MiningModelDeploy update = new MiningModelDeploy();
            update.setId(deployId);
            update.setDeployStatus(MiningConstants.MODEL_STATUS_STOPPED);
            update.setHealthStatus(null);
            update.setStoppedTime(new Date());
            update.setServiceUrl(null);
            deployService.update(update);

            log.info("Deploy {} stopped", deployId);
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }
}
